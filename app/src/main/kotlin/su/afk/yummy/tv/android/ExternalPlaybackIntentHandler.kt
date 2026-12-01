package su.afk.yummy.tv.android

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import org.json.JSONObject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import su.afk.yummy.tv.core.navigation.manager.INavigationManager
import su.afk.yummy.tv.feature.player.navigator.PlayerDestination
import su.afk.yummy.tv.source.anistar.domain.repository.AnistarRepository
import javax.inject.Inject

/**
 * Converts Android external-media intents into the YANIME player destination.
 *
 * External HTTP streams are not local files: preserve their request headers and keep normal
 * network playback semantics. AniStar CDN links require the current AniStar mirror as Referer;
 * use an explicit header from the sender when available, otherwise resolve the live mirror.
 */
internal class ExternalPlaybackIntentHandler @Inject constructor(
    private val anistarRepository: AnistarRepository,
) {

    fun handle(
        context: Context,
        intent: Intent,
        navigation: INavigationManager,
        scope: CoroutineScope,
    ): Boolean {
        val candidate = extractCandidates(intent)
            .firstOrNull { uri -> isSupportedMediaUri(context, uri, intent.type) }
            ?: return false

        val title = intent.getCharSequenceExtra(Intent.EXTRA_TITLE)?.toString()
            ?.takeIf(String::isNotBlank)
            ?: intent.getCharSequenceExtra(Intent.EXTRA_SUBJECT)?.toString()
                ?.takeIf(String::isNotBlank)
            ?: displayName(context, candidate)?.let { it.substringBeforeLast('.', it) }.orEmpty()

        val headers = extractHeaders(intent)
        scope.launch {
            if (candidate.isAniStarCdn() && headers.keys.none { it.equals("Referer", ignoreCase = true) }) {
                runCatching { anistarRepository.getCurrentMirror() }
                    .getOrNull()
                    ?.trimEnd('/')
                    ?.takeIf(String::isNotBlank)
                    ?.let { headers["Referer"] = "$it/" }
            }
            if (candidate.isAniStarCdn() && headers.keys.none { it.equals("User-Agent", ignoreCase = true) }) {
                headers["User-Agent"] = ANISTAR_CDN_USER_AGENT
            }

            navigation.navigate(
                PlayerDestination(
                    iframeUrl = "",
                    animeTitle = title,
                    episode = "",
                    playerName = "",
                    localFileUri = candidate.toString(),
                    externalStreamHeaders = headers.toMap(),
                ),
            )
        }
        return true
    }

    private fun extractCandidates(intent: Intent): List<Uri> {
        val candidates = LinkedHashSet<Uri>()

        fun add(value: Any?) {
            when (value) {
                is Uri -> candidates += value
                is String -> value.toUriOrNull()?.let(candidates::add)
                is Iterable<*> -> value.forEach(::add)
            }
        }

        when (intent.action) {
            Intent.ACTION_VIEW -> add(intent.data)
            Intent.ACTION_SEND -> {
                add(intent.extras?.get(Intent.EXTRA_STREAM))
                add(intent.clipData?.let { clip ->
                    (0 until clip.itemCount).mapNotNull { index -> clip.getItemAt(index).uri }
                })
                add(intent.extras?.get(Intent.EXTRA_TEXT)?.toString())
            }
            Intent.ACTION_SEND_MULTIPLE -> {
                add(intent.extras?.get(Intent.EXTRA_STREAM))
                add(intent.clipData?.let { clip ->
                    (0 until clip.itemCount).mapNotNull { index -> clip.getItemAt(index).uri }
                })
            }
        }

        return candidates.toList()
    }

    /**
     * Supports common external-player conventions: Bundle/Map/JSON header collections and
     * individual Referer, User-Agent, Cookie and Origin extras. Header names are case-insensitive.
     */
    private fun extractHeaders(intent: Intent): MutableMap<String, String> {
        val result = linkedMapOf<String, String>()

        fun put(name: String?, value: Any?) {
            val key = name?.trim()?.takeIf { HEADER_NAME.matches(it) } ?: return
            val text = value?.toString()?.trim()?.takeIf(String::isNotEmpty) ?: return
            if (key.lowercase() in FORBIDDEN_HEADERS || text.any { it == '\\r' || it == '\\n' }) return
            result.keys.firstOrNull { it.equals(key, ignoreCase = true) }?.let(result::remove)
            result[key] = text
        }

        fun parse(value: Any?) {
            when (value) {
                is Bundle -> value.keySet().forEach { key -> put(key, value.get(key)) }
                is Map<*, *> -> value.forEach { (key, item) -> put(key?.toString(), item) }
                is JSONObject -> value.keys().forEach { key -> put(key, value.opt(key)) }
                is Iterable<*> -> value.forEach { entry ->
                    val line = entry?.toString().orEmpty()
                    val separator = line.indexOf(':').takeIf { it > 0 }
                        ?: line.indexOf('=').takeIf { it > 0 }
                    if (separator != null) put(line.substring(0, separator), line.substring(separator + 1))
                }
                is String -> {
                    val text = value.trim()
                    if (text.startsWith("{") && text.endsWith("}")) {
                        runCatching { JSONObject(text) }.getOrNull()?.let(::parse)
                    } else {
                        text.lineSequence().forEach { line ->
                            val separator = line.indexOf(':').takeIf { it > 0 }
                                ?: line.indexOf('=').takeIf { it > 0 }
                            if (separator != null) put(line.substring(0, separator), line.substring(separator + 1))
                        }
                    }
                }
            }
        }

        val extras = intent.extras
        HEADER_CONTAINER_KEYS.forEach { key -> parse(extras?.get(key)) }
        HEADER_KEYS.forEach { key -> put(key, extras?.get(key)) }
        return result
    }

    private fun String.toUriOrNull(): Uri? {
        val text = trim()
        if (text.isEmpty()) return null
        val candidate = URL_PATTERN.find(text)?.value ?: text
        val normalized = candidate.trimEnd('.', ',', ';', ')', ']', '}', '>', '"')
        val uri = runCatching { Uri.parse(normalized) }.getOrNull() ?: return null
        return uri.takeIf { it.scheme?.lowercase()?.let(SUPPORTED_SCHEMES::contains) == true }
    }

    private fun isSupportedMediaUri(context: Context, uri: Uri, intentMime: String?): Boolean {
        val scheme = uri.scheme?.lowercase() ?: return false
        if (scheme !in SUPPORTED_SCHEMES) return false

        val mimeCandidates = listOf(
            intentMime,
            runCatching { context.contentResolver.getType(uri) }.getOrNull(),
        ).mapNotNull { it?.substringBefore(';')?.trim()?.lowercase() }
        val mime = mimeCandidates.firstOrNull {
            it.startsWith("video/") || it in mediaMimeTypes
        } ?: mimeCandidates.firstOrNull()

        val mediaMime = mime?.startsWith("video/") == true || mime?.let(mediaMimeTypes::contains) == true
        if (mediaMime) return true

        val extension = uri.lastPathSegment
            ?.substringAfterLast('.', "")
            ?.lowercase()
        if (extension?.let(mediaExtensions::contains) == true) return true

        // Content providers often expose opaque IDs rather than filenames. Trust display names
        // only for content:// URIs; never infer a video from an arbitrary web page.
        return scheme == CONTENT_RESOLVER_SCHEME && displayName(context, uri)
            ?.substringAfterLast('.', "")
            ?.lowercase()
            ?.let(mediaExtensions::contains) == true
    }

    private fun Uri.isAniStarCdn(): Boolean {
        val host = host?.lowercase() ?: return false
        return host == "an-media.org" || host.endsWith(".an-media.org")
    }

    private fun displayName(context: Context, uri: Uri): String? {
        if (uri.scheme != CONTENT_RESOLVER_SCHEME) {
            return uri.lastPathSegment
                ?.substringAfterLast('/')
                ?.substringBeforeLast('.', missingDelimiterValue = uri.lastPathSegment.orEmpty())
                ?.takeIf(String::isNotBlank)
        }
        return runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null,
            )?.use { cursor ->
                if (!cursor.moveToFirst()) return@use null
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index < 0) null else cursor.getString(index)
            }
        }.getOrNull()
    }

    private companion object {
        const val CONTENT_RESOLVER_SCHEME = "content"
        val SUPPORTED_SCHEMES = setOf("content", "file", "http", "https")
        val mediaExtensions = setOf(
            "mp4", "m4v", "mkv", "webm", "mov", "avi", "ts", "m2ts", "mpg", "mpeg",
            "3gp", "ogv", "m3u8", "mpd",
        )
        val mediaMimeTypes = setOf(
            "application/vnd.apple.mpegurl",
            "application/x-mpegurl",
            "audio/mpegurl",
            "audio/x-mpegurl",
            "application/dash+xml",
        )
        val HEADER_CONTAINER_KEYS = setOf(
            "headers", "http_headers", "httpHeaders", "requestHeaders", "extraHeaders", "extra_headers",
        )
        val HEADER_KEYS = setOf(
            "Referer", "referrer", "http_referer", "User-Agent", "userAgent", "user_agent", "Cookie", "Origin",
        )
        val FORBIDDEN_HEADERS = setOf(
            "host", "content-length", "connection", "transfer-encoding", "accept-encoding",
        )
        val HEADER_NAME = Regex("[!#$%&'*+.^_`|~0-9A-Za-z-]+")
        const val ANISTAR_CDN_USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/139.0.0.0 Safari/537.36"
        val URL_PATTERN = Regex("https?://[^\\s<>\"']+", RegexOption.IGNORE_CASE)
    }
}

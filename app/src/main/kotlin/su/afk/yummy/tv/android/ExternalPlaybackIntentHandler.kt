package su.afk.yummy.tv.android

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import su.afk.yummy.tv.core.navigation.manager.INavigationManager
import su.afk.yummy.tv.feature.player.navigator.PlayerDestination

/**
 * Converts Android's standard external-media intents into the existing YANIME player destination.
 *
 * The handler deliberately accepts only actual media URIs. A shared anime/detail webpage is not a
 * video stream and must continue through the regular deep-link pipeline.
 */
internal object ExternalPlaybackIntentHandler {

    private val mediaExtensions = setOf(
        "mp4", "m4v", "mkv", "webm", "mov", "avi", "ts", "m2ts", "mpg", "mpeg",
        "3gp", "ogv", "m3u8", "mpd",
    )

    private val mediaMimeTypes = setOf(
        "application/vnd.apple.mpegurl",
        "application/x-mpegurl",
        "audio/mpegurl",
        "audio/x-mpegurl",
        "application/dash+xml",
    )

    fun handle(context: Context, intent: Intent, navigation: INavigationManager): Boolean {
        val candidate = extractCandidates(intent)
            .firstOrNull { uri ->
                isSupportedMediaUri(context, uri, intent.type)
            } ?: return false

        val title = intent.getCharSequenceExtra(Intent.EXTRA_TITLE)?.toString()
            ?.takeIf(String::isNotBlank)
            ?: intent.getCharSequenceExtra(Intent.EXTRA_SUBJECT)?.toString()
                ?.takeIf(String::isNotBlank)
            ?: displayName(context, candidate)?.let { it.substringBeforeLast('.', it) }.orEmpty()

        navigation.navigate(
            PlayerDestination(
                iframeUrl = "",
                animeTitle = title,
                episode = "",
                playerName = "",
                localFileUri = candidate.toString(),
            ),
        )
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

        // Content providers often expose opaque IDs rather than filenames. Trust the provider's
        // display name only for content:// URIs; never infer a video from an arbitrary web page.
        return scheme == ContentResolverScheme && displayName(context, uri)
            ?.substringAfterLast('.', "")
            ?.lowercase()
            ?.let(mediaExtensions::contains) == true
    }

    private fun displayName(context: Context, uri: Uri): String? {
        if (uri.scheme != ContentResolverScheme) {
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

    private const val ContentResolverScheme = "content"
    private val SUPPORTED_SCHEMES = setOf("content", "file", "http", "https")
    private val URL_PATTERN = Regex("https?://[^\\s<>\"']+", RegexOption.IGNORE_CASE)
}

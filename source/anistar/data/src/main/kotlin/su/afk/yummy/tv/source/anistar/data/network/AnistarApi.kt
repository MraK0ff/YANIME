package su.afk.yummy.tv.source.anistar.data.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import su.afk.yummy.tv.core.network.di.UnauthenticatedJsonClient
import su.afk.yummy.tv.core.network.yummy.StaticMirrorAvailabilitySource
import su.afk.yummy.tv.source.anistar.data.dto.AnistarMirrorResponseDto
import su.afk.yummy.tv.source.anistar.data.utils.AnistarDiagnosticTrace
import java.io.IOException
import java.net.URI
import java.net.URLEncoder
import java.nio.charset.Charset
import javax.inject.Inject

/**
 * HTTP-клиент AniStar.
 *
 * Актуальное зеркало берётся из статического S3-зеркала (`availability/mirrors.json`), как в upstream.
 * Если статические источники не подключены или не вернули домен, используется официальный
 * bootstrap endpoint: домен не зашит в список зеркал, последующие URL строятся относительно
 * обнаруженного origin.
 */
internal class AnistarApi @Inject constructor(
    @param:UnauthenticatedJsonClient private val client: HttpClient,
    private val staticMirrorAvailabilitySources: Set<@JvmSuppressWildcards StaticMirrorAvailabilitySource> = emptySet(),
) {
    @Volatile
    private var cachedOrigin: CachedOrigin? = null
    private val originMutex = Mutex()

    /** Зеркало AniStar из статического S3/CDN-зеркала (`availability/mirrors.json`). */
    suspend fun getMirror(): AnistarMirrorResponseDto {
        val staticMirror = staticMirrorAvailabilitySources.firstOrNull()
        val mirror = staticMirror?.fetchMirrors()?.get("anistar")?.firstOrNull()
        if (mirror != null) return AnistarMirrorResponseDto(mirror = mirror)
        // Fallback на bootstrap-обнаружение домена, если статическое зеркало недоступно.
        return AnistarMirrorResponseDto(mirror = resolveOrigin())
    }

    /** Зеркала для каталога: статические из S3 плюс bootstrap-адрес как запасной. */
    suspend fun getMirrorUrls(): List<String> {
        val staticMirrors = runCatching {
            staticMirrorAvailabilitySources.firstOrNull()
                ?.fetchMirrors()
                ?.get("anistar")
                .orEmpty()
        }.getOrDefault(emptyList())
            .mapNotNull { it.trim().toOriginOrNull() }
        val bootstrap = runCatching { resolveOrigin().toOriginOrNull() }.getOrNull()
        return (staticMirrors + listOfNotNull(bootstrap)).distinct().also {
            if (it.isEmpty()) throw IOException("AniStar: no mirrors available")
        }
    }

    suspend fun getMirrorUrl(): String = resolveOrigin()

    /** Принудительно перечитывает bootstrap после сетевой ошибки на текущем origin. */
    suspend fun refreshMirrorUrl(): String = originMutex.withLock {
        val fresh = discoverOrigin()
        cachedOrigin = CachedOrigin(fresh, System.currentTimeMillis())
        fresh
    }

    private suspend fun resolveOrigin(): String {
        val now = System.currentTimeMillis()
        cachedOrigin?.takeIf { now - it.fetchedAtMs < ORIGIN_TTL_MS }?.let { return it.origin }
        return originMutex.withLock {
            val checkedAt = System.currentTimeMillis()
            cachedOrigin?.takeIf { checkedAt - it.fetchedAtMs < ORIGIN_TTL_MS }?.let { return@withLock it.origin }
            discoverOrigin().also { cachedOrigin = CachedOrigin(it, System.currentTimeMillis()) }
        }
    }

    /**
     * as_act.php является единственной bootstrap-точкой.
     * При HTTP redirect используем конечный URL ответа; если endpoint отдаёт страницу без
     * redirect, извлекаем ссылку из блока «Актуальный адрес сайта AniStar».
     */
    private suspend fun discoverOrigin(): String {
        val response = client.get(BOOTSTRAP_URL) {
            header(HttpHeaders.UserAgent, USER_AGENT)
            header(HttpHeaders.Accept, "text/html,application/xhtml+xml")
        }
        if (!response.status.isSuccess()) {
            throw IOException("AniStar bootstrap: HTTP ${response.status.value}")
        }

        val finalUrl = response.call.request.url.toString()
        val finalOrigin = finalUrl.toOriginOrNull()
        if (finalOrigin != null && !finalUrl.substringBefore('?').endsWith("/as_act.php")) {
            return finalOrigin
        }

        val html = response.body<ByteArray>().toString(responseCharset(response))
        val linkedOrigin = CURRENT_ADDRESS_LINK.find(html)
            ?.groupValues
            ?.getOrNull(1)
            ?.let { runCatching { URI(BOOTSTRAP_URL).resolve(it).toString() }.getOrNull() }
            ?.toOriginOrNull()

        return linkedOrigin
            ?: throw IOException("AniStar bootstrap did not provide a valid current origin")
    }

    suspend fun search(
        mirror: String,
        query: String,
        page: Int,
        trace: AnistarDiagnosticTrace? = null,
    ): String {
        val encodedQuery = URLEncoder.encode(query, Charsets.UTF_8.name())
        val url = buildString {
            append(mirror.trimEnd('/'))
            append("/?do=search&subaction=search")
            append("&search_start=").append(page.coerceAtLeast(1))
            append("&full_search=0&result_from=1&story=").append(encodedQuery)
        }
        return getPage(url, trace = trace)
    }

    suspend fun getAnimePage(
        url: String,
        trace: AnistarDiagnosticTrace? = null,
    ): String = getPage(url, trace = trace)

    /** HTML страницы плеера с JS-массивом серий и ссылками на потоки. */
    suspend fun getPlayerPage(
        mirror: String,
        newsId: Long,
        trace: AnistarDiagnosticTrace? = null,
    ): String = getPage(
        "${mirror.trimEnd('/')}/test/player2/videoas_p2p_new.php?id=$newsId",
        referer = "${mirror.trimEnd('/')}/",
        trace = trace,
    )

    private suspend fun getPage(
        url: String,
        referer: String? = null,
        trace: AnistarDiagnosticTrace? = null,
    ): String {
        val startedAt = System.nanoTime()
        val safeUrl = url.substringBefore('?')
        trace?.info("http", "GET $safeUrl started")
        try {
            val response = client.get(url) {
                header(HttpHeaders.UserAgent, USER_AGENT)
                header(HttpHeaders.Accept, "text/html,application/xhtml+xml")
                header(HttpHeaders.Cookie, SITE_COOKIE)
                referer?.let { header("Referer", it) }
            }
            val elapsedMs = (System.nanoTime() - startedAt) / 1_000_000
            trace?.info(
                "http",
                "GET $safeUrl completed: status=${response.status.value} elapsedMs=$elapsedMs",
            )
            if (!response.status.isSuccess()) {
                throw IOException("AniStar: HTTP ${response.status.value}")
            }
            val bytes = response.body<ByteArray>()
            val html = bytes.toString(responseCharset(response))
            trace?.info("http", "GET $safeUrl bodyBytes=${bytes.size}")
            return html
        } catch (error: CancellationException) {
            trace?.info("http", "GET $safeUrl cancelled")
            throw error
        } catch (error: Exception) {
            val elapsedMs = (System.nanoTime() - startedAt) / 1_000_000
            trace?.warning("http", "GET $safeUrl failed elapsedMs=$elapsedMs", error)
            throw error
        }
    }

    private fun responseCharset(response: HttpResponse): Charset {
        val contentType = response.headers[HttpHeaders.ContentType].orEmpty()
        val name = CHARSET.find(contentType)?.groupValues?.get(1)?.trim()
        return name?.let { runCatching { Charset.forName(it) }.getOrNull() } ?: WINDOWS_1251
    }

    private data class CachedOrigin(val origin: String, val fetchedAtMs: Long)

    private fun String.toOriginOrNull(): String? {
        val uri = runCatching { URI(this) }.getOrNull() ?: return null
        if (!uri.scheme.equals("https", ignoreCase = true)) return null
        val host = uri.host?.lowercase() ?: return null
        if (!ALLOWED_HOSTS.any { host == it || host.endsWith(".$it") }) return null
        return "https://$host" + (uri.port.takeIf { it != -1 && it != 443 }?.let { ":$it" } ?: "")
    }

    private companion object {
        const val BOOTSTRAP_URL = "https://v1.astar.pw/as_act.php"
        const val ORIGIN_TTL_MS = 10 * 60 * 1000L
        const val SITE_COOKIE = "3d3b81c3810f50abfa556d8a468c805b=1"
        const val USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/139.0.0.0 Safari/537.36"
        val WINDOWS_1251: Charset = Charset.forName("windows-1251")
        val CHARSET = Regex("""charset\s*=\s*"?([^;\s"']+)""", RegexOption.IGNORE_CASE)
        val ALLOWED_HOSTS = setOf("anistar.org", "astar.pw", "astar.bz")
        val CURRENT_ADDRESS_LINK = Regex(
            """(?is)Актуальный\s+адрес\s+сайта\s+AniStar.{0,500}?href\s*=\s*["']([^"']+)["']""",
        )
    }
}

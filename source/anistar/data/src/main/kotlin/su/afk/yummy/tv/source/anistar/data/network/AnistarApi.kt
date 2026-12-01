package su.afk.yummy.tv.source.anistar.data.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import su.afk.yummy.tv.core.network.di.UnauthenticatedJsonClient
import su.afk.yummy.tv.core.network.yummy.SiteApiConfig
import su.afk.yummy.tv.source.anistar.data.utils.AnistarDiagnosticTrace
import java.io.IOException
import java.net.URLEncoder
import java.nio.charset.Charset
import javax.inject.Inject

/**
 * HTTP-клиент AniStar. Запросы выполняются непосредственно к сайту, без backend-зависимостей.
 */
internal class AnistarApi @Inject constructor(
    @param:UnauthenticatedJsonClient private val client: HttpClient,
    private val siteApiConfig: SiteApiConfig,
) {
    /**
     * Актуальные публичные зеркала AniStar. Сайт указывает anistar.org для пользователей
     * вне России и v1.astar.pw как альтернативный адрес. Порядок задаёт основной и резервный хост.
     * Список хранится в приложении: никакой внешний backend для выбора зеркала не нужен.
     */
    suspend fun getMirrorUrls(): List<String> = MIRRORS

    /** Совместимость с вызывающим кодом, которому требуется одно зеркало. */
    suspend fun getMirrorUrl(): String = getMirrorUrls().first()

    suspend fun search(
        mirror: String,
        query: String,
        page: Int,
        trace: AnistarDiagnosticTrace? = null,
    ): String {
        val encodedQuery = URLEncoder.encode(query, Charsets.UTF_8.name())
        val url = buildString {
            append(mirror.trimEnd('/'))
            append("/index.php?do=search&subaction=search")
            append("&search_start=").append(page.coerceAtLeast(1))
            append("&full_search=0&result_from=1&story=").append(encodedQuery)
        }
        return getPage(url, trace = trace)
    }

    suspend fun getAnimePage(
        url: String,
        trace: AnistarDiagnosticTrace? = null,
    ): String = getPage(url, trace = trace)

    /** HTML плеер-страницы с JS-массивом серий и ссылками на потоки. */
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
            // Сайт отдаёт Windows-1251; декодируем явно, чтобы сохранить кириллицу.
            val html = response.body<ByteArray>().toString(WINDOWS_1251)
            trace?.info("http", "GET $safeUrl bodyBytes=${html.toByteArray(WINDOWS_1251).size}")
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

    private companion object {
        val MIRRORS = listOf(
            "https://anistar.org",
            "https://v1.astar.pw",
        )
        const val SITE_COOKIE = "3d3b81c3810f50abfa556d8a468c805b=1"
        const val USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/139.0.0.0 Safari/537.36"
        val WINDOWS_1251: Charset = Charset.forName("windows-1251")
    }
}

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
import su.afk.yummy.tv.source.anistar.data.dto.AnistarMirrorResponseDto
import java.io.IOException
import java.net.URLEncoder
import java.nio.charset.Charset
import javax.inject.Inject

/**
 * HTTP-клиент AniStar. Сначала использует актуальное зеркало YummyTV, а при недоступности
 * mirror endpoint возвращается к хосту из конфигурации парсера.
 */
internal class AnistarApi @Inject constructor(
    @param:UnauthenticatedJsonClient private val client: HttpClient,
    private val siteApiConfig: SiteApiConfig,
) {
    suspend fun getMirrorUrl(): String {
        val configured = try {
            val response = client.get("${siteApiConfig.baseUrl.trimEnd('/')}/anistar/mirror")
            if (response.status.isSuccess()) response.body<AnistarMirrorResponseDto>().mirror else null
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            null
        }

        return configured
            ?.trim()
            ?.trimEnd('/')
            ?.takeIf {
                val host = it.substringAfter("https://").substringBefore('/').lowercase()
                it.startsWith("https://") &&
                    (host == "astar.pw" || host.endsWith(".astar.pw") ||
                        host == "astar.bz" || host.endsWith(".astar.bz"))
            }
            ?: DEFAULT_HOST
    }

    suspend fun search(mirror: String, query: String, page: Int): String {
        val encodedQuery = URLEncoder.encode(query, Charsets.UTF_8.name())
        val url = buildString {
            append(mirror.trimEnd('/'))
            append("/index.php?do=search&subaction=search")
            append("&search_start=").append(page.coerceAtLeast(1))
            append("&full_search=0&result_from=1&story=").append(encodedQuery)
        }
        return getPage(url)
    }

    suspend fun getAnimePage(url: String): String = getPage(url)

    /** HTML плеер-страницы с JS-массивом серий и ссылками на потоки. */
    suspend fun getPlayerPage(mirror: String, newsId: Long): String =
        getPage("${mirror.trimEnd('/')}/test/player2/videoas_p2p_new.php?id=$newsId", referer = "${mirror.trimEnd('/')}/")

    private suspend fun getPage(url: String, referer: String? = null): String {
        val response = client.get(url) {
            header(HttpHeaders.UserAgent, USER_AGENT)
            header(HttpHeaders.Accept, "text/html,application/xhtml+xml")
            header(HttpHeaders.Cookie, SITE_COOKIE)
            referer?.let { header("Referer", it) }
        }
        if (!response.status.isSuccess()) {
            throw IOException("AniStar: HTTP ${response.status.value}")
        }
        // Конфигурация парсера указывает Windows-1251; декодируем явно, чтобы кириллица
        // не превращалась в нечитаемые символы на устройствах с UTF-8 по умолчанию.
        return response.body<ByteArray>().toString(WINDOWS_1251)
    }

    private companion object {
        const val DEFAULT_HOST = "https://v31.astar.bz"
        const val SITE_COOKIE = "3d3b81c3810f50abfa556d8a468c805b=1"
        const val USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/139.0.0.0 Safari/537.36"
        val WINDOWS_1251: Charset = Charset.forName("windows-1251")
    }
}

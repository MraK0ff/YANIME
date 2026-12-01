package su.afk.yummy.tv.source.anistar.data.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import su.afk.yummy.tv.core.network.yummy.SiteApiConfig
import su.afk.yummy.tv.core.testing.BaseUnitTest

class AnistarApiTest : BaseUnitTest() {

    private val requests = mutableListOf<HttpRequestData>()

    private fun api(
        status: HttpStatusCode = HttpStatusCode.OK,
        body: String = "{}",
    ): AnistarApi {
        val engine = MockEngine { request ->
            requests += request
            if (status.value in 200..299) {
                val contentType = if (body.trimStart().startsWith("{")) {
                    "application/json"
                } else {
                    "text/html; charset=windows-1251"
                }
                respond(body, status, headersOf(HttpHeaders.ContentType, contentType))
            } else {
                respondError(status)
            }
        }
        val client = HttpClient(engine) {
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        }
        return AnistarApi(client, SiteApiConfig())
    }

    @Test
    fun `mirror request is a plain get and validates the returned host`() = runTest {
        val mirror = api(body = """{"mirror":"https://v31.astar.bz"}""").getMirrorUrl()

        assertEquals(HttpMethod.Get, requests.single().method)
        assertEquals("/api/anistar/mirror", requests.single().url.encodedPath)
        assertEquals(null, requests.single().headers["X-Sig"])
        assertEquals("https://v31.astar.bz", mirror)
    }

    @Test
    fun `unavailable mirror endpoint falls back to parser host`() = runTest {
        val mirror = api(HttpStatusCode.BadGateway).getMirrorUrl()
        assertEquals("https://v31.astar.bz", mirror)
    }

    @Test
    fun `search uses encoded query and configured page`() = runTest {
        val html = api(body = "<html>search</html>").search("https://v31.astar.bz", "Фрирен", 2)

        assertEquals("<html>search</html>", html)
        assertEquals("/index.php", requests.single().url.encodedPath)
        assertEquals("2", requests.single().url.parameters["search_start"])
        assertEquals("Фрирен", requests.single().url.parameters["story"])
        assertEquals("0", requests.single().url.parameters["full_search"])
        assertEquals("3d3b81c3810f50abfa556d8a468c805b=1", requests.single().headers[HttpHeaders.Cookie])
    }

    @Test
    fun `player page is requested by news id on the given mirror`() = runTest {
        val html = api(body = "<html>pl</html>").getPlayerPage("https://v31.astar.bz", 2658)

        assertEquals("https://v31.astar.bz/test/player2/videoas_p2p_new.php?id=2658", requests.single().url.toString())
        assertEquals("<html>pl</html>", html)
        assertEquals("https://v31.astar.bz/", requests.single().headers["Referer"])
        assertEquals("3d3b81c3810f50abfa556d8a468c805b=1", requests.single().headers[HttpHeaders.Cookie])
    }

    @Test
    fun `page request includes browser headers`() = runTest {
        api(body = "<html>pl</html>").getAnimePage("https://v1.astar.pw/anime.html")

        assertTrue(requests.single().headers[HttpHeaders.UserAgent].orEmpty().contains("Chrome"))
        assertTrue(requests.single().headers[HttpHeaders.Accept].orEmpty().contains("text/html"))
        assertEquals("3d3b81c3810f50abfa556d8a468c805b=1", requests.single().headers[HttpHeaders.Cookie])
    }
}

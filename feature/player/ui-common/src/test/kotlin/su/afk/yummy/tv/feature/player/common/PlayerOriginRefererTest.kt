package su.afk.yummy.tv.feature.player.common

import okhttp3.Request
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import su.afk.yummy.tv.core.testing.BaseUnitTest
import su.afk.yummy.tv.feature.player.common.yanime.withOriginRefererWhenRequested
import su.afk.yummy.tv.feature.player.navigator.PLAYER_ORIGIN_REFERER_POLICY_HEADER

class PlayerOriginRefererTest : BaseUnitTest() {

    private fun externalRequest(url: String, referer: String? = null): Request =
        Request.Builder()
            .url(url)
            .apply { referer?.let { header("Referer", it) } }
            .header(PLAYER_ORIGIN_REFERER_POLICY_HEADER, "1")
            .build()

    @Test
    fun `uses the exact requested host as Referer origin`() {
        val result = externalRequest(
            "https://sf2.an-media.org/video/720.mp4/index.m3u8",
            "https://anistar.org/",
        ).withOriginRefererWhenRequested()

        assertEquals("https://sf2.an-media.org/", result.header("Referer"))
        assertNull(result.header(PLAYER_ORIGIN_REFERER_POLICY_HEADER))
    }

    @Test
    fun `replaces inherited Referer when HLS segment uses another host`() {
        val result = externalRequest(
            "https://segment-cdn.example.net/part-001.m4s",
            "https://sf2.an-media.org/",
        ).withOriginRefererWhenRequested()

        assertEquals("https://segment-cdn.example.net/", result.header("Referer"))
    }

    @Test
    fun `keeps non-default port in origin`() {
        val result = externalRequest("http://localhost:8088/media/index.m3u8")
            .withOriginRefererWhenRequested()

        assertEquals("http://localhost:8088/", result.header("Referer"))
    }

    @Test
    fun `removes path query and fragment from Referer`() {
        val result = externalRequest("https://www.youtube.com/watch?v=abc#details")
            .withOriginRefererWhenRequested()

        assertEquals("https://www.youtube.com/", result.header("Referer"))
    }

    @Test
    fun `does not override Referer for regular in-app source requests`() {
        val result = Request.Builder()
            .url("https://cdn.internal.example/video/index.m3u8")
            .header("Referer", "https://provider.example/")
            .build()
            .withOriginRefererWhenRequested()

        assertEquals("https://provider.example/", result.header("Referer"))
    }
}

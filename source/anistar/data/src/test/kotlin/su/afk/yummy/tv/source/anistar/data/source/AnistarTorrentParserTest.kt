package su.afk.yummy.tv.source.anistar.data.source

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import su.afk.yummy.tv.core.testing.BaseUnitTest

class AnistarTorrentParserTest : BaseUnitTest() {

    @Test
    fun `parses torrent blocks into normalized results`() {
        val html = """
            <div class="list_torrent">
              <div class="torrent">
                <a href="/engine/gettorrent.php?id=40488">Episode 12 END (490.32 Mb)</a>
                <span>Раздают: 7</span>
                <span>Качают: 3</span>
              </div>
            </div>
        """.trimIndent()

        val result = AnistarTorrentParser.parse(html, "https://anistar.org/title.html")

        assertEquals(1, result.size)
        assertEquals("Episode 12 END (490.32 Mb)", result.single().title)
        assertEquals(7, result.single().seeders)
        assertEquals(3, result.single().peers)
        assertEquals("AniStar", result.single().tracker)
        assertTrue(result.single().episodeScoped)
        assertEquals("https://anistar.org/engine/gettorrent.php?id=40488", result.single().link)
        assertTrue(result.single().sizeBytes > 490_000_000L)
    }

    @Test
    fun `rejects links outside official AniStar origins and duplicate links`() {
        val html = """
            <div class="list_torrent">
              <div class="torrent"><a href="https://example.com/file.torrent">External</a></div>
              <div class="torrent"><a href="/engine/gettorrent.php?id=1">Episode 1</a></div>
              <div class="torrent"><a href="/engine/gettorrent.php?id=1">Episode 1 duplicate</a></div>
            </div>
        """.trimIndent()

        val result = AnistarTorrentParser.parse(html, "https://anistar.org/title.html")

        assertEquals(1, result.size)
        assertEquals("Episode 1", result.single().title)
    }

    @Test
    fun `filters episode-specific releases and keeps multi-episode packs`() {
        val html = """
            <div class="list_torrent">
              <div class="torrent"><a href="/engine/gettorrent.php?id=1">Серия 1</a></div>
              <div class="torrent"><a href="/engine/gettorrent.php?id=2">Серия 2</a></div>
              <div class="torrent"><a href="/engine/gettorrent.php?id=3">Серия 1-3</a></div>
              <div class="torrent"><a href="/engine/gettorrent.php?id=4">Серия 12</a></div>
            </div>
        """.trimIndent()

        val result = AnistarTorrentParser.parse(html, "https://anistar.org/title.html", episode = "2")

        assertEquals(listOf("Серия 2", "Серия 1-3"), result.map { it.title })
    }

    @Test
    fun `ignores pages without torrent release blocks`() {
        assertTrue(
            AnistarTorrentParser.parse(
                "<a href='/engine/gettorrent.php?id=1'>download</a>",
                "https://anistar.org/a.html",
            ).isEmpty(),
        )
    }
}

package su.afk.yummy.tv.source.anistar.data.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import su.afk.yummy.tv.core.testing.BaseUnitTest

class AnistarCatalogParserTest : BaseUnitTest() {

    @Test
    fun `search results keep ordinary anime and preserve alternative title`() {
        val html = """
            <div class="short">
                <div class="news_header">
                    <a href="/7558-dvoryanstvo-noblesse.html">Noblesse / Дворянство</a>
                </div>
                <div class="news_avatar"><img src="/uploads/noblesse.jpg"></div>
                <p>Категория: <a>Аниме</a></p>
            </div>
        """.trimIndent()

        val result = AnistarCatalogParser.parseSearchPage(html, "https://v1.astar.pw")

        assertEquals(1, result.size)
        assertEquals("https://v1.astar.pw/7558-dvoryanstvo-noblesse.html", result.single().url)
        assertEquals("Noblesse", result.single().title)
        assertEquals("Дворянство", result.single().alternativeTitle)
    }

    @Test
    fun `search excludes pages not classified as ordinary anime`() {
        val html = """
            <div class="short">
                <div class="news_header"><a href="/7558-title.html">Title</a></div>
                <p>Категория: <a>Аниме</a>, <a>Хентай</a></p>
            </div>
            <div class="short">
                <div class="news_header"><a href="/7559-news.html">News</a></div>
                <p>Категория: <a>Новости сайта</a></p>
            </div>
            <div class="short">
                <div class="news_header"><a href="/7560-unknown.html">Unknown</a></div>
            </div>
        """.trimIndent()

        assertTrue(AnistarCatalogParser.parseSearchPage(html, "https://v1.astar.pw").isEmpty())
    }

    @Test
    fun `search supports DLE news_header results without short wrappers`() {
        val html = """
            <div id="dle-content">
                <div class="news_header">
                    <a href="/7558-dvoryanstvo-noblesse.html">Noblesse / Дворянство</a>
                </div>
                <p>Категория: <a>Аниме</a></p>
                <div class="news_header">
                    <a href="/7559-site-news.html">Site news</a>
                </div>
                <p>Категория: <a>Новости сайта</a></p>
            </div>
        """.trimIndent()

        val result = AnistarCatalogParser.parseSearchPage(html, "https://v31.astar.bz")

        assertEquals(1, result.size)
        assertEquals("Noblesse", result.single().title)
        assertEquals("Дворянство", result.single().alternativeTitle)
    }

    @Test
    fun `search parses every DLE news block inside dle-content`() {
        val html = """
            <div class="short">
                <div id='dle-content'>
                    <div><div class="news_header"><div class="title_left"><h2>Поиск по сайту</h2></div></div></div>
                    <div class="news" itemscope itemtype="http://schema.org/Movie">
                        <div class="news_header">
                            <div class="title_left"><a href="https://v1.astar.pw/10686-frieren-2.html" >Провожающая в последний путь Фрирен 2 сезон / Sousou no Frieren 2nd Season</a>
                            <p class="tags">Категория: <a href="https://v1.astar.pw/anime/">Аниме</a>, <a href="https://v1.astar.pw/anime/seinen/">Сёнен</a></p>
                            </div>
                        </div>
                    </div>
                    <div class="news" itemscope itemtype="http://schema.org/Movie">
                        <div class="news_header">
                            <div class="title_left"><a href="https://v1.astar.pw/9576-frieren.html" >Провожающая в последний путь Фрирен / Sousou no Frieren</a>
                            <p class="tags">Категория: <a href="https://v1.astar.pw/anime/">Аниме</a></p>
                            </div>
                        </div>
                    </div>
                    <div class="news" itemscope itemtype="http://schema.org/Movie">
                        <div class="news_header">
                            <div class="title_left"><a href="https://v1.astar.pw/100-news.html" >Новость сайта</a>
                            <p class="tags">Категория: <a href="https://v1.astar.pw/news/">Новости сайта</a></p>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        """.trimIndent()

        val result = AnistarCatalogParser.parseSearchPage(html, "https://v1.astar.pw")

        assertEquals(2, result.size)
        assertEquals("https://v1.astar.pw/10686-frieren-2.html", result[0].url)
        assertEquals("Провожающая в последний путь Фрирен 2 сезон", result[0].title)
        assertEquals("Sousou no Frieren 2nd Season", result[0].alternativeTitle)
        assertEquals("https://v1.astar.pw/9576-frieren.html", result[1].url)
        assertEquals("Провожающая в последний путь Фрирен", result[1].title)
        assertEquals("Sousou no Frieren", result[1].alternativeTitle)
    }

    @Test
    fun `anime page parser reads stable news id title and year`() {
        val html = """
            <h1 itemprop="name">Noblesse / Дворянство</h1>
            <p>Категория: <a>Аниме</a></p>
            <li>Год выпуска: <a>2020</a></li>
        """.trimIndent()

        val result = AnistarCatalogParser.parseAnimePage(
            html,
            "https://v1.astar.pw/7558-dvoryanstvo-noblesse.html",
        )

        assertEquals(7558L, result?.newsId)
        assertEquals("Noblesse", result?.title)
        assertEquals("Дворянство", result?.alternativeTitle)
        assertEquals(2020, result?.year)
    }

    @Test
    fun `anime page parser rejects non anime categories`() {
        val html = """
            <h1 itemprop="name">Title</h1>
            <p>Категория: <a>Хентай</a></p>
        """.trimIndent()

        assertNull(
            AnistarCatalogParser.parseAnimePage(
                html,
                "https://v1.astar.pw/7558-title.html",
            ),
        )
    }

    @Test
    fun `search accepts current anistar org mirror`() {
        val html = """
            <div class="short">
                <div class="news_header">
                    <a href="/11063-nia-liston.html">Nia Liston / Ния Листон</a>
                </div>
                <p>Категория: <a>Аниме</a></p>
            </div>
        """.trimIndent()

        val result = AnistarCatalogParser.parseSearchPage(html, "https://anistar.org")

        assertEquals(1, result.size)
        assertEquals("https://anistar.org/11063-nia-liston.html", result.single().url)
    }

    @Test
    fun `search rejects links outside official AniStar domains`() {
        val html = """
            <div class="short">
                <div class="news_header">
                    <a href="https://not-anistar.example/11063-nia-liston.html">Nia Liston</a>
                </div>
                <p>Категория: <a>Аниме</a></p>
            </div>
        """.trimIndent()

        assertTrue(AnistarCatalogParser.parseSearchPage(html, "https://anistar.org").isEmpty())
    }


}

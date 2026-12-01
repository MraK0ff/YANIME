package su.afk.yummy.tv.source.anistar.data.repository

import su.afk.yummy.tv.core.model.anime.AnimeDetails
import su.afk.yummy.tv.source.anistar.data.network.AnistarApi
import su.afk.yummy.tv.source.anistar.data.utils.AnistarCatalogParser
import su.afk.yummy.tv.source.anistar.data.utils.parseAnistarPlaylist
import su.afk.yummy.tv.source.anistar.domain.model.AnistarEpisode
import su.afk.yummy.tv.source.anistar.domain.model.AnistarTitle
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs

/**
 * Находит тайтл и актуальные серии непосредственно на AniStar.
 *
 * Это снимает зависимость появления озвучки от периодичности обновления общей availability-базы:
 * при открытии карточки приложение выполняет поиск по основному и альтернативным названиям,
 * проверяет страницу тайтла и читает текущий плейлист сайта.
 */
@Singleton
internal class AnistarCatalogRepository @Inject constructor(
    private val api: AnistarApi,
) {
    private data class CacheEntry(
        val title: AnistarTitle?,
        val savedAtMs: Long,
    )

    private val cache = ConcurrentHashMap<Int, CacheEntry>()

    suspend fun findTitle(details: AnimeDetails): AnistarTitle? {
        val now = System.currentTimeMillis()
        cache[details.id]?.takeIf { entry ->
            val ttl = if (entry.title == null) EMPTY_CACHE_TTL_MS else CACHE_TTL_MS
            now - entry.savedAtMs < ttl
        }
            ?.let { return it.title }

        val resolved = resolveTitle(details)
        cache[details.id] = CacheEntry(resolved, System.currentTimeMillis())
        return resolved
    }

    private suspend fun resolveTitle(details: AnimeDetails): AnistarTitle? {
        val mirror = api.getMirrorUrl()
        val names = (listOf(details.title) + details.otherTitles)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { normalizeTitle(it) }
            .take(MAX_SEARCH_ALIASES)
        if (names.isEmpty()) return null

        val expectedNames = names.map { normalizeTitle(it) }.filter { it.isNotBlank() }.toSet()
        val candidates = linkedMapOf<String, su.afk.yummy.tv.source.anistar.data.utils.AnistarCatalogEntry>()

        for (query in names) {
            for (page in FIRST_SEARCH_PAGE..LAST_SEARCH_PAGE) {
                val html = api.search(mirror, query, page)
                AnistarCatalogParser.parseSearchPage(html, mirror)
                    .filter { entry ->
                        normalizeTitle(entry.title) in expectedNames ||
                            normalizeTitle(entry.alternativeTitle.orEmpty()) in expectedNames
                    }
                    .forEach { entry -> candidates.putIfAbsent(entry.url, entry) }
            }
            if (candidates.isNotEmpty()) break
        }

        val expectedYear = details.year
        for (candidate in candidates.values) {
            val pageHtml = api.getAnimePage(candidate.url)
            val page = AnistarCatalogParser.parseAnimePage(pageHtml, candidate.url) ?: continue
            val pageNames = listOfNotNull(page.title, page.alternativeTitle).map(::normalizeTitle)
            if (pageNames.none { it in expectedNames }) continue
            val candidateYear = page.year
            if (expectedYear != null && candidateYear != null &&
                abs(expectedYear - candidateYear) > YEAR_TOLERANCE
            ) continue

            // Проверка категории выполняется до обращения к плееру: в каталог источника попадают
            // только страницы, которые сам сайт помечает как «Аниме».
            val playlist = api.getPlayerPage(mirror, page.newsId)
            val episodes = parseAnistarPlaylist(playlist)
                .distinctBy { it.number }
                .sortedBy { it.number }
            if (episodes.isEmpty()) continue

            return AnistarTitle(
                newsId = page.newsId,
                mirror = mirror,
                episodes = episodes.map { AnistarEpisode(it.number) },
            )
        }
        return null
    }

    private fun normalizeTitle(value: String): String = value
        .lowercase(Locale.ROOT)
        .filter { it.isLetterOrDigit() }

    private companion object {
        const val FIRST_SEARCH_PAGE = 1
        const val LAST_SEARCH_PAGE = 2
        const val MAX_SEARCH_ALIASES = 5
        const val YEAR_TOLERANCE = 1
        const val CACHE_TTL_MS = 5 * 60 * 1000L
        const val EMPTY_CACHE_TTL_MS = 60 * 1000L
    }
}

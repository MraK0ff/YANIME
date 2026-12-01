package su.afk.yummy.tv.source.anistar.data.repository

import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import su.afk.yummy.tv.core.model.anime.AnimeDetails
import su.afk.yummy.tv.core.storage.document.DocumentCacheStorage
import su.afk.yummy.tv.core.storage.document.getOrFetchJson
import su.afk.yummy.tv.source.anistar.data.network.AnistarApi
import su.afk.yummy.tv.source.anistar.data.utils.AnistarCatalogParser
import su.afk.yummy.tv.source.anistar.data.utils.parseAnistarPlaylist
import su.afk.yummy.tv.source.anistar.domain.model.AnistarEpisode
import su.afk.yummy.tv.source.anistar.domain.model.AnistarTitle
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs

/**
 * Клиентский поиск и сопоставление AniStar.
 *
 * Результат сохраняется в локальном DocumentCacheStorage (Room), поэтому для повторного открытия
 * карточки не требуется повторно обходить сайт. Источником истины остаётся сам AniStar: после TTL
 * запись обновляется прямыми запросами к сайту.
 */
@Singleton
internal class AnistarCatalogRepository @Inject constructor(
    private val api: AnistarApi,
    private val documentCache: DocumentCacheStorage,
) {
    suspend fun findTitle(details: AnimeDetails): AnistarTitle? {
        val key = CACHE_PREFIX + details.id
        val cached = documentCache.getOrFetchJson<AnistarCachedTitle?>(
            cacheKey = key,
            ttlMs = CACHE_TTL_MS,
        ) {
            resolveTitle(details)?.toCache()
        }
        return cached?.toDomain()
    }

    private suspend fun resolveTitle(details: AnimeDetails): AnistarTitle? {
        val mirror = api.getMirrorUrl()
        val names = (listOf(details.title) + details.otherTitles)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { normalizeTitle(it) }
            .take(MAX_SEARCH_ALIASES)
        if (names.isEmpty()) return null

        val expectedNames = names.map(::normalizeTitle).filter(String::isNotBlank).toSet()
        val candidates = linkedMapOf<String, su.afk.yummy.tv.source.anistar.data.utils.AnistarCatalogEntry>()

        for (query in names) {
            for (page in FIRST_SEARCH_PAGE..LAST_SEARCH_PAGE) {
                val html = try {
                    api.search(mirror, query, page)
                } catch (error: CancellationException) {
                    throw error
                } catch (_: Exception) {
                    // Если AniStar временно не отвечает, локальный кэш останется доступен.
                    break
                }
                AnistarCatalogParser.parseSearchPage(html, mirror)
                    .filter { entry ->
                        normalizeTitle(entry.title) in expectedNames ||
                            normalizeTitle(entry.alternativeTitle.orEmpty()) in expectedNames
                    }
                    .forEach { candidates.putIfAbsent(it.url, it) }
            }
            if (candidates.isNotEmpty()) break
        }

        val expectedYear = details.year
        for (candidate in candidates.values) {
            val page = try {
                AnistarCatalogParser.parseAnimePage(api.getAnimePage(candidate.url), candidate.url)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                null
            } ?: continue

            val pageNames = listOfNotNull(page.title, page.alternativeTitle).map(::normalizeTitle)
            if (pageNames.none { it in expectedNames }) continue
            val candidateYear = page.year
            if (expectedYear != null && candidateYear != null &&
                abs(expectedYear - candidateYear) > YEAR_TOLERANCE
            ) continue

            val playlist = try {
                api.getPlayerPage(mirror, page.newsId)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                continue
            }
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
        .filter(Char::isLetterOrDigit)

    private fun AnistarTitle.toCache() = AnistarCachedTitle(
        newsId = newsId,
        mirror = mirror,
        episodes = episodes.map(AnistarEpisode::number),
    )

    private fun AnistarCachedTitle.toDomain() = AnistarTitle(
        newsId = newsId,
        mirror = mirror,
        episodes = episodes.map(::AnistarEpisode),
    )

    @Serializable
    private data class AnistarCachedTitle(
        val newsId: Long,
        val mirror: String,
        val episodes: List<Int>,
    )

    private companion object {
        const val CACHE_PREFIX = "anistar-title-v2:"
        const val FIRST_SEARCH_PAGE = 1
        const val LAST_SEARCH_PAGE = 3
        const val MAX_SEARCH_ALIASES = 5
        const val YEAR_TOLERANCE = 1
        const val CACHE_TTL_MS = 5 * 60 * 1000L
    }
}

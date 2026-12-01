package su.afk.yummy.tv.source.anistar.data.repository

import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import su.afk.yummy.tv.core.model.anime.AnimeDetails
import su.afk.yummy.tv.core.storage.document.DocumentCacheStorage
import su.afk.yummy.tv.core.storage.document.getOrFetchJson
import su.afk.yummy.tv.source.anistar.data.network.AnistarApi
import su.afk.yummy.tv.source.anistar.data.utils.AnistarCatalogParser
import su.afk.yummy.tv.source.anistar.data.utils.AnistarDiagnosticTrace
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
 * Результат хранится в локальном DocumentCacheStorage. Подробная трассировка позволяет определить,
 * на каком этапе поиск остановился, не записывая HTML-ответы или URL потоков в системный лог.
 */
@Singleton
internal class AnistarCatalogRepository @Inject constructor(
    private val api: AnistarApi,
    private val documentCache: DocumentCacheStorage,
) {
    suspend fun findTitle(
        details: AnimeDetails,
        trace: AnistarDiagnosticTrace = AnistarDiagnosticTrace.start(details),
    ): AnistarTitle? {
        val key = CACHE_PREFIX + details.id
        var cacheLoaderExecuted = false
        trace.info("lookup", "started; cacheKey=$key")
        val cached = try {
            documentCache.getOrFetchJson<AnistarCachedTitle?>(
                cacheKey = key,
                ttlMs = CACHE_TTL_MS,
            ) {
                cacheLoaderExecuted = true
                trace.info("cache", "MISS or expired; resolving catalog from AniStar")
                resolveTitle(details, trace)?.toCache()
            }
        } catch (error: CancellationException) {
            trace.info("lookup", "cancelled")
            throw error
        } catch (error: Exception) {
            trace.warning("cache", "cache read/fetch failed", error)
            throw error
        }

        trace.info(
            "cache",
            if (cacheLoaderExecuted) "network lookup completed" else "HIT; cached result reused",
        )
        val result = cached?.toDomain()
        if (result == null) {
            trace.warning("result", "NOT_FOUND; no AniStar title or no playable episodes")
        } else {
            trace.info("result", "FOUND; newsId=${result.newsId}; episodes=${result.episodes.size}")
        }
        return result
    }

    private suspend fun resolveTitle(
        details: AnimeDetails,
        trace: AnistarDiagnosticTrace,
    ): AnistarTitle? {
        val mirror = api.getMirrorUrl()
        trace.info("catalog", "using mirror=$mirror")
        val names = (listOf(details.title) + details.otherTitles)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { normalizeTitle(it) }
            .take(MAX_SEARCH_ALIASES)
        if (names.isEmpty()) {
            trace.warning("search", "aborted: AnimeDetails has no usable title aliases")
            return null
        }

        val expectedNames = names.map(::normalizeTitle).filter(String::isNotBlank).toSet()
        trace.info("search", "aliases=${names.joinToString(" | ")}; pages=$FIRST_SEARCH_PAGE..$LAST_SEARCH_PAGE")
        val candidates = linkedMapOf<String, su.afk.yummy.tv.source.anistar.data.utils.AnistarCatalogEntry>()

        for (query in names) {
            for (pageNumber in FIRST_SEARCH_PAGE..LAST_SEARCH_PAGE) {
                val html = try {
                    api.search(mirror, query, pageNumber, trace)
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    trace.warning("search", "query=\"$query\" page=$pageNumber request failed; trying next alias", error)
                    break
                }

                val parsed = try {
                    AnistarCatalogParser.parseSearchPage(html, mirror)
                } catch (error: Exception) {
                    trace.warning("search-parser", "query=\"$query\" page=$pageNumber parser threw", error)
                    emptyList()
                }
                val matched = parsed.filter { entry ->
                    normalizeTitle(entry.title) in expectedNames ||
                        normalizeTitle(entry.alternativeTitle.orEmpty()) in expectedNames
                }
                trace.info(
                    "search-parser",
                    "query=\"$query\" page=$pageNumber parsed=${parsed.size} exactMatches=${matched.size}",
                )
                if (matched.isEmpty() && parsed.isNotEmpty()) {
                    trace.info(
                        "matching",
                        "no exact title match; sample=${parsed.take(MAX_DIAGNOSTIC_CANDIDATES).joinToString { it.title }}",
                    )
                }
                matched.forEach { candidates.putIfAbsent(it.url, it) }
            }
            if (candidates.isNotEmpty()) break
        }

        trace.info("matching", "unique candidates=${candidates.size}")
        if (candidates.isEmpty()) {
            trace.warning("result", "NOT_FOUND: search returned no exact title candidates")
            return null
        }

        val expectedYear = details.year
        for ((candidateIndex, candidate) in candidates.values.withIndex()) {
            trace.info("detail", "candidate ${candidateIndex + 1}/${candidates.size}: ${candidate.title}; url=${candidate.url}")
            val pageHtml = try {
                api.getAnimePage(candidate.url, trace)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                trace.warning("detail", "candidate page request failed: ${candidate.url}", error)
                continue
            }
            val page = try {
                AnistarCatalogParser.parseAnimePage(pageHtml, candidate.url)
            } catch (error: Exception) {
                trace.warning("detail-parser", "candidate page parser threw: ${candidate.url}", error)
                null
            }
            if (page == null) {
                trace.warning("detail-parser", "candidate rejected: page structure/category/ID/title was not recognized")
                continue
            }

            val pageNames = listOfNotNull(page.title, page.alternativeTitle).map(::normalizeTitle)
            if (pageNames.none { it in expectedNames }) {
                trace.warning(
                    "matching",
                    "candidate rejected after detail validation; AniStar title=${page.title}; alternative=${page.alternativeTitle}",
                )
                continue
            }
            val candidateYear = page.year
            if (expectedYear != null && candidateYear != null &&
                abs(expectedYear - candidateYear) > YEAR_TOLERANCE
            ) {
                trace.warning("matching", "candidate rejected by year: YANIME=$expectedYear AniStar=$candidateYear")
                continue
            }
            trace.info("detail", "validated newsId=${page.newsId}; year=${candidateYear ?: "unknown"}")

            val playlist = try {
                api.getPlayerPage(mirror, page.newsId, trace)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                trace.warning("playlist", "player page request failed; newsId=${page.newsId}", error)
                continue
            }
            val parsedEpisodes = try {
                parseAnistarPlaylist(playlist)
            } catch (error: Exception) {
                trace.warning("playlist-parser", "playlist parser threw; newsId=${page.newsId}", error)
                emptyList()
            }
            val episodes = parsedEpisodes.distinctBy { it.number }.sortedBy { it.number }
            trace.info(
                "playlist",
                "newsId=${page.newsId}; parsed=${parsedEpisodes.size}; uniqueSorted=${episodes.size}; numbers=${episodes.take(MAX_DIAGNOSTIC_EPISODES).joinToString { it.number.toString() }}",
            )
            if (episodes.isEmpty()) {
                trace.warning("playlist", "candidate rejected: no episodes parsed")
                continue
            }

            trace.info("result", "catalog resolution succeeded; newsId=${page.newsId}; episodes=${episodes.size}")
            return AnistarTitle(
                newsId = page.newsId,
                mirror = mirror,
                episodes = episodes.map { AnistarEpisode(it.number) },
            )
        }
        trace.warning("result", "NOT_FOUND: all ${candidates.size} candidates were rejected")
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
        const val MAX_DIAGNOSTIC_CANDIDATES = 8
        const val MAX_DIAGNOSTIC_EPISODES = 30
        const val YEAR_TOLERANCE = 1
        const val CACHE_TTL_MS = 5 * 60 * 1000L
    }
}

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
        val names = (listOf(details.title) + details.otherTitles)
            .map(String::trim)
            .filter(String::isNotBlank)
            .distinctBy(::normalizeTitle)
            .take(MAX_SEARCH_ALIASES)
        if (names.isEmpty()) {
            trace.warning("search", "aborted: AnimeDetails has no usable title aliases")
            return null
        }

        val expectedNames = names.map(::normalizeTitle).filter(String::isNotBlank).toSet()
        val expectedYear = details.year
        trace.info(
            "search",
            "aliases=${names.joinToString(" | ")}; mirrors=${api.getMirrorUrls().joinToString()}",
        )

        // Each mirror is a complete independent attempt. A failed or outdated mirror must not
        // prevent trying the next official address.
        for (mirror in api.getMirrorUrls()) {
            trace.info("catalog", "trying mirror=$mirror")
            val candidates =
                linkedMapOf<String, su.afk.yummy.tv.source.anistar.data.utils.AnistarCatalogEntry>()

            for (query in names) {
                for (pageNumber in FIRST_SEARCH_PAGE..LAST_SEARCH_PAGE) {
                    val html = try {
                        api.search(mirror, query, pageNumber, trace)
                    } catch (error: CancellationException) {
                        throw error
                    } catch (error: Exception) {
                        trace.warning(
                            "search",
                            "mirror=$mirror query=\"$query\" page=$pageNumber failed; trying next page/alias",
                            error,
                        )
                        break
                    }

                    val parsed = try {
                        AnistarCatalogParser.parseSearchPage(html, mirror)
                    } catch (error: Exception) {
                        trace.warning("search-parser", "mirror=$mirror query=\"$query\" page=$pageNumber parser threw", error)
                        emptyList()
                    }
                    val matched = parsed.filter { entry ->
                        normalizeTitle(entry.title) in expectedNames ||
                            normalizeTitle(entry.alternativeTitle.orEmpty()) in expectedNames
                    }
                    trace.info(
                        "search-parser",
                        "mirror=$mirror query=\"$query\" page=$pageNumber parsed=${parsed.size} exactMatches=${matched.size}",
                    )
                    matched.forEach { candidates.putIfAbsent(it.url, it) }
                }
                if (candidates.isNotEmpty()) break
            }

            trace.info("matching", "mirror=$mirror unique exact candidates=${candidates.size}")
            if (candidates.isEmpty()) {
                trace.warning("matching", "no exact candidates on $mirror; falling back to next official mirror")
                continue
            }

            for ((candidateIndex, candidate) in candidates.values.withIndex()) {
                trace.info(
                    "detail",
                    "candidate ${candidateIndex + 1}/${candidates.size}: ${candidate.title}; url=${candidate.url}",
                )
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
                    trace.warning("detail-parser", "candidate rejected: AniStar page structure/category/ID/title was not recognized")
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

                // Search results can redirect between official domains. Keep the player request
                // on the exact origin that supplied the anime page, not on a stale global mirror.
                val candidateMirror = runCatching {
                    java.net.URI(candidate.url).let { "${it.scheme}://${it.authority}" }
                }.getOrDefault(mirror)
                trace.info(
                    "detail",
                    "validated newsId=${page.newsId}; year=${candidateYear ?: "unknown"}; origin=$candidateMirror",
                )

                val playlist = try {
                    api.getPlayerPage(candidateMirror, page.newsId, trace)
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

                trace.info(
                    "result",
                    "catalog resolution succeeded; mirror=$candidateMirror newsId=${page.newsId}; episodes=${episodes.size}",
                )
                return AnistarTitle(
                    newsId = page.newsId,
                    mirror = candidateMirror,
                    episodes = episodes.map { AnistarEpisode(it.number) },
                )
            }
            trace.warning("matching", "all candidates on $mirror failed validation/playlist; trying next mirror")
        }

        trace.warning("result", "NOT_FOUND: all official mirrors were exhausted")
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
        const val CACHE_PREFIX = "anistar-title-v3:"
        const val FIRST_SEARCH_PAGE = 1
        const val LAST_SEARCH_PAGE = 3
        const val MAX_SEARCH_ALIASES = 5
        const val MAX_DIAGNOSTIC_CANDIDATES = 8
        const val MAX_DIAGNOSTIC_EPISODES = 30
        const val YEAR_TOLERANCE = 1
        const val CACHE_TTL_MS = 5 * 60 * 1000L
    }
}

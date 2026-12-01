package su.afk.yummy.tv.source.anistar.data.source

import org.jsoup.Jsoup
import su.afk.yummy.tv.source.anistar.data.network.AnistarApi
import su.afk.yummy.tv.source.anistar.data.utils.AnistarCatalogParser
import su.afk.yummy.tv.source.torrent.domain.model.TorrentResult
import su.afk.yummy.tv.source.torrent.domain.repository.TorrentSearchProvider
import java.net.URI
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Native AniStar torrent indexer.
 *
 * Search results are resolved through the site's own anime pages. The catalog parser accepts
 * the Anime category and rejects Hentai-category pages before torrent links are read.
 * TorrServer remains the only torrent engine and playback continues through the existing pipeline.
 */
@Singleton
internal class AnistarTorrentSearchProvider @Inject constructor(
    private val api: AnistarApi,
) : TorrentSearchProvider {

    override val id: String = "anistar"

    override suspend fun search(query: String, episode: String?): List<TorrentResult> {
        val normalizedQuery = query.trim()
        if (normalizedQuery.isEmpty()) return emptyList()

        val mirror = api.getMirrorUrl()
        val searchHtml = api.search(mirror, normalizedQuery, SEARCH_PAGE)
        val expectedTitle = normalizedQuery.normalizeTitle()
        val candidates = AnistarCatalogParser.parseSearchPage(searchHtml, mirror)
            .filter { candidate ->
                candidate.title.normalizeTitle() == expectedTitle ||
                    candidate.alternativeTitle.orEmpty().normalizeTitle() == expectedTitle
            }
            .take(MAX_TITLE_PAGES)

        return buildList {
            candidates.forEach { candidate ->
                val pageHtml = api.getAnimePage(candidate.url)
                val detail = AnistarCatalogParser.parseAnimePage(pageHtml, candidate.url)
                if (detail != null &&
                    (detail.title.normalizeTitle() == expectedTitle ||
                        detail.alternativeTitle.orEmpty().normalizeTitle() == expectedTitle)
                ) {
                    addAll(AnistarTorrentParser.parse(pageHtml, candidate.url, episode))
                }
            }
        }.distinctBy(TorrentResult::link)
    }

    private fun String.normalizeTitle(): String = lowercase(Locale.ROOT).filter(Char::isLetterOrDigit)

    private companion object {
        const val SEARCH_PAGE = 1
        const val MAX_TITLE_PAGES = 5
    }
}

/** Parses the site's div.list_torrent div.torrent blocks into the common torrent model. */
internal object AnistarTorrentParser {
    private val sizePattern = Regex(
        """([0-9]+(?:[.,][0-9]+)?)\s*(bytes?|B|KB|KБ|MB|MБ|GB|GБ|TB|TБ)\b""",
        RegexOption.IGNORE_CASE,
    )
    private val seedersPattern = Regex("""Раздают\s*:\s*(\d+)""", RegexOption.IGNORE_CASE)
    private val peersPattern = Regex("""Качают\s*:\s*(\d+)""", RegexOption.IGNORE_CASE)
    private val episodePattern = Regex(
        """(?:серия|эпизод|episode|ep\.?)\s*0*(\d{1,4})(?:\s*[-–—]\s*0*(\d{1,4}))?|0*(\d{1,4})\s*(?:серия|эпизод|episode|ep\.?)""",
        RegexOption.IGNORE_CASE,
    )

    fun parse(html: String, pageUrl: String, episode: String? = null): List<TorrentResult> {
        val document = Jsoup.parse(html, pageUrl)
        return document.select("div.list_torrent div.torrent").mapNotNull { block ->
            val anchor = block.selectFirst(
                "a[href*='gettorrent.php'], a[href$='.torrent'], a[href^='magnet:']",
            ) ?: return@mapNotNull null
            val link = resolveTorrentLink(pageUrl, anchor.attr("href")) ?: return@mapNotNull null
            val text = block.text()
            val title = anchor.text().trim()
                .ifBlank { anchor.attr("title").trim() }
                .ifBlank { "AniStar release" }

            TorrentResult(
                title = title,
                sizeBytes = parseSizeBytes(text),
                seeders = seedersPattern.find(text)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0,
                peers = peersPattern.find(text)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0,
                tracker = "AniStar",
                link = link,
                episodeScoped = true,
            )
        }.filterForEpisode(episode).distinctBy(TorrentResult::link)
    }

    private fun List<TorrentResult>.filterForEpisode(episode: String?): List<TorrentResult> {
        val requested = episode?.toIntOrNull() ?: return this
        return filter { result ->
            val match = episodePattern.find(result.title) ?: return@filter true
            val first = (match.groupValues[1].ifBlank { match.groupValues.getOrNull(3).orEmpty() })
                .toIntOrNull() ?: return@filter true
            val last = match.groupValues.getOrNull(2)?.toIntOrNull() ?: first
            requested in minOf(first, last)..maxOf(first, last)
        }
    }

    private fun resolveTorrentLink(pageUrl: String, rawHref: String): String? {
        val href = rawHref.trim()
        if (href.isEmpty()) return null
        if (href.startsWith("magnet:", ignoreCase = true)) {
            return href.takeIf { it.contains("xt=urn:btih:", ignoreCase = true) }
        }

        val uri = runCatching { URI(pageUrl).resolve(href).normalize() }.getOrNull() ?: return null
        if (!uri.scheme.equals("https", ignoreCase = true)) return null
        val host = uri.host?.lowercase(Locale.ROOT) ?: return null
        if (OFFICIAL_HOSTS.none { host == it || host.endsWith(".$it") }) return null
        val path = uri.rawPath.orEmpty().lowercase(Locale.ROOT)
        if (!path.endsWith(".torrent") && !path.contains("gettorrent.php")) return null
        return uri.toASCIIString()
    }

    private fun parseSizeBytes(text: String): Long {
        val match = sizePattern.find(text) ?: return 0L
        val amount = match.groupValues[1].replace(',', '.').toDoubleOrNull() ?: return 0L
        val unit = match.groupValues[2].uppercase(Locale.ROOT)
        val multiplier = when (unit) {
            "B", "BYTE", "BYTES" -> 1.0
            "KB", "KБ" -> 1024.0
            "MB", "MБ" -> 1024.0 * 1024.0
            "GB", "GБ" -> 1024.0 * 1024.0 * 1024.0
            "TB", "TБ" -> 1024.0 * 1024.0 * 1024.0 * 1024.0
            else -> 1.0
        }
        return (amount * multiplier).toLong().coerceAtLeast(0L)
    }

    private val OFFICIAL_HOSTS = setOf("anistar.org", "astar.pw", "astar.bz")
}

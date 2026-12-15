package su.afk.yummy.tv.source.anistar.data.utils

import java.net.URI

internal data class AnistarCatalogEntry(
    val url: String,
    val title: String,
    val alternativeTitle: String?,
)

internal data class AnistarAnimePage(
    val newsId: Long,
    val title: String,
    val alternativeTitle: String?,
    val year: Int?,
)

internal object AnistarCatalogParser {
    private val href = Regex("""href\s*=\s*["']([^"']+)["']""", RegexOption.IGNORE_CASE)
    private val year = Regex("""\b(19\d{2}|20\d{2})\b""")
    private val newsId = Regex("""/(\d+)-[^/?#]*\.html(?:[?#]|$)""", RegexOption.IGNORE_CASE)
    private val newsHeader = Regex("news_header", RegexOption.IGNORE_CASE)
    private val dleContent = "dle-content"

    fun parseSearchPage(html: String, baseUrl: String): List<AnistarCatalogEntry> {
        // В DLE-выдаче `class="short"` — общий wrapper, а элементы разделены `news_header`.
        // Ищем заголовки только после `dle-content`, чтобы не задеть шапку/поиск до результатов.
        val contentStart = html.indexOf(dleContent, ignoreCase = true).let { if (it >= 0) it else 0 }
        val starts = newsHeader.findAll(html, contentStart).map { it.range.first }.toList()
        if (starts.isEmpty()) return emptyList()

        return starts.mapIndexedNotNull { index, start ->
            val end = starts.getOrNull(index + 1) ?: html.length
            val block = html.substring(start, end)
            val category = categoryBlock(block) ?: return@mapIndexedNotNull null
            if (!category.isAnimeCategory()) return@mapIndexedNotNull null

            val headerOffset = block.indexOf("news_header", ignoreCase = true)
            if (headerOffset < 0) return@mapIndexedNotNull null
            val header = block.substring(headerOffset + "news_header".length)
            val linkMatch = href.find(header) ?: return@mapIndexedNotNull null
            val absoluteUrl = resolveUrl(baseUrl, linkMatch.groupValues[1]) ?: return@mapIndexedNotNull null
            val tagEnd = header.indexOf('>', linkMatch.range.last + 1)
            if (tagEnd < 0) return@mapIndexedNotNull null
            val closeTag = header.indexOf("</a>", tagEnd, ignoreCase = true)
            if (closeTag < 0) return@mapIndexedNotNull null
            val label = header.substring(tagEnd + 1, closeTag).stripHtml().decodeHtml().trim()
            if (label.isBlank()) return@mapIndexedNotNull null

            val names = label.split(Regex("\\s+/\\s+"), limit = 2)
            AnistarCatalogEntry(
                url = absoluteUrl,
                title = names.first().trim(),
                alternativeTitle = names.getOrNull(1)?.trim()?.takeIf { it.isNotBlank() },
            )
        }.distinctBy(AnistarCatalogEntry::url)
    }

    fun parseAnimePage(html: String, pageUrl: String): AnistarAnimePage? {
        val category = categoryBlock(html) ?: return null
        if (!category.isAnimeCategory()) return null

        val id = newsId.find(runCatching { URI(pageUrl).rawPath.orEmpty() }.getOrDefault(""))
            ?.groupValues?.get(1)?.toLongOrNull()
            ?.takeIf { it > 0 } ?: return null

        val titleRaw = html.substringAfter("itemprop=\"name", "")
            .substringAfter('>', "")
            .substringBefore("</", "")
            .stripHtml()
            .decodeHtml()
            .trim()
        if (titleRaw.isBlank()) return null

        val names = titleRaw.split(Regex("\\s+/\\s+"), limit = 2)
        val yearText = html.substringAfter(">Год выпуска:", "")
            .substringBefore("</li>", "")
        val parsedYear = year.find(yearText)?.groupValues?.get(1)?.toIntOrNull()

        return AnistarAnimePage(
            newsId = id,
            title = names.first().trim(),
            alternativeTitle = names.getOrNull(1)?.trim()?.takeIf(String::isNotBlank),
            year = parsedYear,
        )
    }

    private fun categoryBlock(html: String): String? {
        val start = html.indexOf(">Категория:", ignoreCase = true)
        if (start < 0) return null
        val end = html.indexOf("</p>", start, ignoreCase = true)
        if (end < 0) return null
        return html.substring(start, end)
    }

    private fun String.isAnimeCategory(): Boolean =
        contains(">Аниме<", ignoreCase = true) &&
            !contains(">Хентай<", ignoreCase = true)

    private fun resolveUrl(baseUrl: String, value: String): String? {
        val resolved = runCatching {
            val base = URI(baseUrl.trimEnd('/') + "/")
            base.resolve(value.trim()).normalize()
        }.getOrNull() ?: return null
        if (!resolved.scheme.equals("https", ignoreCase = true)) return null
        val host = resolved.host?.lowercase() ?: return null
        if (host != "anistar.org" && !host.endsWith(".anistar.org") &&
            host != "astar.pw" && !host.endsWith(".astar.pw") &&
            host != "astar.bz" && !host.endsWith(".astar.bz")
        ) return null
        return resolved.toASCIIString()
    }

    private fun String.stripHtml(): String = replace(Regex("<[^>]*>"), " ")
        .replace(Regex("\\s+"), " ")

    private fun String.decodeHtml(): String = this
        .replace("&nbsp;", " ", ignoreCase = true)
        .replace("&amp;", "&", ignoreCase = true)
        .replace("&quot;", "\"", ignoreCase = true)
        .replace("&#39;", "'", ignoreCase = true)
        .replace("&lt;", "<", ignoreCase = true)
        .replace("&gt;", ">", ignoreCase = true)
}

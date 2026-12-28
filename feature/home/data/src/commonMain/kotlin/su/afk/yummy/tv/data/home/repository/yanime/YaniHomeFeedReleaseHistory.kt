package su.afk.yummy.tv.data.home.repository.yanime

import su.afk.yummy.tv.core.storage.home.HomeFeedCache
import su.afk.yummy.tv.core.storage.home.HomeNewReleaseEntry
import su.afk.yummy.tv.core.storage.home.HOME_FEED_CONTAINER_NEW_RELEASES

/**
 * The old cache had one card per anime but no episode number. Convert it into a zero-episode
 * baseline so the first history-aware poll enriches it without producing false new-release moves.
 */
internal fun HomeFeedCache?.toLegacyReleaseHistory(now: Long): List<HomeNewReleaseEntry> {
    val baselineAt = this?.cachedAt?.takeIf { it > 0L } ?: now
    return this?.items
        .orEmpty()
        .asSequence()
        .filter { it.container == HOME_FEED_CONTAINER_NEW_RELEASES }
        .sortedBy { it.position }
        .distinctBy { it.itemId }
        .mapIndexed { index, item ->
            HomeNewReleaseEntry(
                animeId = item.itemId,
                title = item.title,
                animeUrl = "",
                description = item.description,
                episodeNumber = 0,
                episodeTitle = "",
                videoId = null,
                dubTitle = item.dubbing.takeIf(String::isNotBlank),
                playerTitle = item.playerName.takeIf(String::isNotBlank),
                posterSmallUrl = item.posterSmallUrl,
                posterMediumUrl = item.posterMediumUrl,
                posterBigUrl = item.posterBigUrl,
                posterFullsizeUrl = item.posterFullsizeUrl,
                posterMegaUrl = item.posterMegaUrl,
                firstSeenAt = baselineAt,
                lastDetectedAt = baselineAt,
                lastUpdatedAt = 0L,
                position = index,
            )
        }
        .toList()
}

/**
 * Returns a whole episode number only for plain numeric episode labels.
 * Fractional specials (for example "7.5") must not be counted as episode 7.
 */
internal fun String.toWholeEpisodeNumberOrNull(): Int? {
    val number = trim().toDoubleOrNull() ?: return null
    if (!number.isFinite() || number <= 0.0 || number % 1.0 != 0.0) return null
    return number.toInt()
}

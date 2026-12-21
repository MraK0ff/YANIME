package su.afk.yummy.tv.data.schedule.repository.yanime

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import su.afk.yummy.tv.domain.schedule.model.AnimeEpisodeRelease
import su.afk.yummy.tv.domain.schedule.model.AnimeScheduleDay

internal const val FEED_POLL_INTERVAL_MS = 60 * 1000L
internal const val EPISODE_RELEASE_HISTORY_KEY = "yummyanime:episode-release-history:v1"
internal val RELEASE_HISTORY_TTL_MS = Long.MAX_VALUE
internal val releaseHistoryJson = Json { ignoreUnknownKeys = true }

@Serializable
internal data class EpisodeReleaseHistoryDocument(
    val releases: List<EpisodeReleaseHistoryEntry> = emptyList(),
)

@Serializable
internal data class EpisodeReleaseHistoryEntry(
    val animeId: Int,
    val episodeNumber: Int,
    val firstVideoAtSeconds: Long,
    val firstVideoId: Int,
    val title: String = "",
    val posterUrl: String? = null,
    val dubbing: String = "",
    val playerName: String = "",
) {
    fun toDomain() = AnimeEpisodeRelease(
        animeId = animeId,
        episodeNumber = episodeNumber,
        firstVideoAtSeconds = firstVideoAtSeconds,
        firstVideoId = firstVideoId,
        title = title,
        posterUrl = posterUrl,
        dubbing = dubbing,
        playerName = playerName,
    )

    companion object {
        fun fromDomain(release: AnimeEpisodeRelease) = EpisodeReleaseHistoryEntry(
            animeId = release.animeId,
            episodeNumber = release.episodeNumber,
            firstVideoAtSeconds = release.firstVideoAtSeconds,
            firstVideoId = release.firstVideoId,
            title = release.title,
            posterUrl = release.posterUrl,
            dubbing = release.dubbing,
            playerName = release.playerName,
        )
    }
}

internal fun List<AnimeScheduleDay>.withAvailableEpisodeCounts(
    counts: Map<Int, Int>,
): List<AnimeScheduleDay> =
    map { day ->
        day.copy(
            items = day.items.map { item ->
                item.copy(
                    availableEpisodeCount = counts[item.animeId]?.takeIf { it > 0 },
                )
            },
        )
    }

internal fun List<AnimeScheduleDay>.withVideoReleaseHistory(
    releases: List<AnimeEpisodeRelease>,
): List<AnimeScheduleDay> {
    if (releases.isEmpty()) return this
    val byAnime = releases.groupBy { it.animeId }
    val existingIds = flatMap { it.items }.mapTo(mutableSetOf()) { it.animeId }
    val updated = map { day ->
        day.copy(items = day.items.map { item ->
            item.copy(videoReleases = byAnime[item.animeId].orEmpty().sortedBy { it.firstVideoAtSeconds })
        })
    }
    // Feed history enriches schedule entries only. It must never inject unrelated titles
    // (old catalog videos, specials, re-uploads) into the release calendar.
    return updated
}

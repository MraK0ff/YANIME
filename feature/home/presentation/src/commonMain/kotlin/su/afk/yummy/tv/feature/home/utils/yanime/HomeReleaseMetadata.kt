package su.afk.yummy.tv.feature.home.utils.yanime

import su.afk.yummy.tv.domain.home.model.HomeFeed
import su.afk.yummy.tv.domain.home.model.HomeFeedItem
import su.afk.yummy.tv.domain.home.model.HomeFeedSectionType

internal fun HomeFeed.withRecentReleaseMetadata(
    recentlyAired: List<HomeFeedItem>,
    prioritizedAnimeIds: Set<Int> = emptySet(),
): HomeFeed {
    if (recentlyAired.isEmpty() && prioritizedAnimeIds.isEmpty()) return this
    val latestById = recentlyAired.associateBy { it.id }
    return copy(
        sections = sections.map sectionMap@ { section ->
            if (section.type != HomeFeedSectionType.NEW_RELEASES) return@sectionMap section
            section.copy(
                items = section.items
                    .map itemMap@ { item ->
                        val release = latestById[item.id]
                        item.copy(
                            episodeNumber = release?.episodeNumber ?: item.episodeNumber,
                            airedAtSeconds = release?.airedAtSeconds ?: item.airedAtSeconds,
                            isFromSelectedList = item.id in prioritizedAnimeIds,
                        )
                    },
            )
        },
    )
}

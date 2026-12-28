package su.afk.yummy.tv.data.home.storage.mapper.yanime

import su.afk.yummy.tv.core.storage.home.HOME_FEED_ACTION_SERIES
import su.afk.yummy.tv.core.storage.home.HOME_FEED_CONTAINER_NEW_RELEASES
import su.afk.yummy.tv.core.storage.home.HomeFeedItemEntry
import su.afk.yummy.tv.core.storage.home.HomeNewReleaseEntry
import su.afk.yummy.tv.core.utils.network.toHttpsUrl

internal fun List<HomeNewReleaseEntry>.toNewReleaseEntries(
    language: String,
    watchSignature: String,
): List<HomeFeedItemEntry> =
    sortedBy { it.position }.mapIndexed { index, item ->
        HomeFeedItemEntry(
            language = language,
            watchSignature = watchSignature,
            container = HOME_FEED_CONTAINER_NEW_RELEASES,
            position = index,
            itemId = item.animeId,
            title = item.title,
            description = item.description,
            posterSmallUrl = item.posterSmallUrl?.toHttpsUrl(),
            posterMediumUrl = item.posterMediumUrl?.toHttpsUrl(),
            posterBigUrl = item.posterBigUrl?.toHttpsUrl(),
            posterFullsizeUrl = item.posterFullsizeUrl?.toHttpsUrl(),
            posterMegaUrl = item.posterMegaUrl?.toHttpsUrl(),
            rating = null,
            year = null,
            actionType = HOME_FEED_ACTION_SERIES,
            actionId = item.animeId,
            dubbing = item.dubTitle.orEmpty(),
            playerName = item.playerTitle.orEmpty(),
        )
    }

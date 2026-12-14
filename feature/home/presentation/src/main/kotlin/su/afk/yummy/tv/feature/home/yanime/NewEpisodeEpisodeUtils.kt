package su.afk.yummy.tv.feature.home.yanime

import su.afk.yummy.tv.domain.home.model.HomeFeedItem
import su.afk.yummy.tv.domain.home.model.HomeFeedItemAction

internal fun HomeFeedItem.seriesIdOrNull(): Int? =
    (action as? HomeFeedItemAction.OpenSeries)?.seriesId?.takeIf { it > 0 }

internal fun String.toWholeEpisodeNumberOrNull(): Int? =
    trim().toDoubleOrNull()
        ?.takeIf { it.isFinite() && it > 0.0 && it % 1.0 == 0.0 }
        ?.toInt()

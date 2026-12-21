package su.afk.yummy.tv.feature.details.details.view.yanime

internal fun String.isOngoingAnimeStatus(): Boolean =
    contains("ongoing", ignoreCase = true) || contains("онгоинг", ignoreCase = true) ||
        contains("airing", ignoreCase = true) || contains("виход", ignoreCase = true)

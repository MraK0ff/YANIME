package su.afk.yummy.tv.feature.details.utils

import su.afk.yummy.tv.core.common.episode.episodeNumberOrNull
import su.afk.yummy.tv.core.model.anime.AnimeEpisodes

/**
 * Номер следующей серии: вышедшие + 1. `null`, если число вышедших неизвестно или все серии уже
 * вышли.
 */
fun AnimeEpisodes.nextEpisodeNumber(): Int? {
    val next = (aired ?: return null) + 1
    val total = count?.takeIf { it > 0 } ?: return next
    return next.takeIf { it <= total }
}

/** Возвращает `true`, если фактический список видео уже содержит следующую серию из метаданных. */
fun AnimeEpisodes.nextEpisodeAlreadyAvailable(episodeLabels: Iterable<String>): Boolean {
    val availableNumbers = episodeLabels.mapNotNull(String::episodeNumberOrNull)
    val nextEpisode = nextEpisodeNumber()
    return if (nextEpisode != null) {
        availableNumbers.any { it >= nextEpisode.toDouble() }
    } else {
        val total = count?.takeIf { it > 0 } ?: return false
        availableNumbers.any { it >= total.toDouble() }
    }
}

/**
 * Время выхода по часам устройства: для серии в ближайшие 7 дней — «пт, 18:00»,
 * для более далёкой — «22 янв, 03:00».
 */
expect fun Long.formatReleaseWeekdayTime(nowEpochSeconds: Long): String

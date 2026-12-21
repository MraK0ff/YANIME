package su.afk.yummy.tv.domain.home.utils

import su.afk.yummy.tv.core.common.episode.episodeNumberOrNull
import su.afk.yummy.tv.core.model.anime.AnimeWatchProgress
import su.afk.yummy.tv.core.model.anime.isWatchedProgress
import su.afk.yummy.tv.domain.home.model.WatchedEpisode

/**
 * Целый номер серии или `null`. Спецвыпуски вроде «7.5» — не серия 7, иначе она ложно считалась
 * бы просмотренной.
 */
fun String.wholeEpisodeNumberOrNull(): Int? =
    episodeNumberOrNull()?.takeIf { it % 1.0 == 0.0 }?.toInt()

/** Досмотренные серии из прогресса: id тайтла → отметки с озвучкой и временем просмотра. */
fun List<AnimeWatchProgress>.watchedEpisodeNumbers(): Map<Int, Set<WatchedEpisode>> =
    asSequence()
        .filter { it.animeId > 0 && it.isWatchedProgress() }
        .groupBy({ it.animeId }, { progress ->
            progress.episode.wholeEpisodeNumberOrNull()?.let { number ->
                WatchedEpisode(
                    episodeNumber = number,
                    dubbing = progress.dubbing,
                    playerName = progress.playerName,
                    watchedAtMs = progress.updatedAt,
                )
            }
        })
        .mapValues { (_, marks) -> marks.filterNotNullTo(mutableSetOf()) }
        .filterValues { it.isNotEmpty() }

/** Объединяет две карты просмотренных серий по тайтлам. */
fun Map<Int, Set<WatchedEpisode>>.unionWatched(other: Map<Int, Set<WatchedEpisode>>): Map<Int, Set<WatchedEpisode>> {
    if (other.isEmpty()) return this
    if (isEmpty()) return other
    return (keys + other.keys).associateWith { id -> this[id].orEmpty() + other[id].orEmpty() }
}

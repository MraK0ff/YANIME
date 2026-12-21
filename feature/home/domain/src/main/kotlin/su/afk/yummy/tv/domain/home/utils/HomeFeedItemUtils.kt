package su.afk.yummy.tv.domain.home.utils

import su.afk.yummy.tv.domain.home.model.HomeFeedItem
import su.afk.yummy.tv.domain.home.model.WatchedEpisode

/**
 * Отмечена ли просмотренной именно та серия, которую показывает карточка.
 *
 * Если у карточки известна озвучка, засчитываются только отметки той же озвучки
 * (записи без озвучки — старый формат — засчитываются всегда). Если озвучка
 * карточки неизвестна, достаточно любой отметки с этим номером серии.
 */
fun HomeFeedItem.isEpisodeWatched(watchedEpisodes: Map<Int, Set<WatchedEpisode>>): Boolean {
    val episode = episodeNumber ?: return false
    val itemDubbing = dubbing?.trim()?.takeIf(String::isNotEmpty)
    return watchedEpisodes[id].orEmpty().any { mark ->
        mark.episodeNumber == episode && (
            itemDubbing == null ||
                mark.dubbing.isBlank() ||
                mark.dubbing.equals(itemDubbing, ignoreCase = true)
            )
    }
}

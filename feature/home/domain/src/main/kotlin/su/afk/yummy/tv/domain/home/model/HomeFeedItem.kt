package su.afk.yummy.tv.domain.home.model

import su.afk.yummy.tv.core.model.anime.AnimePoster

data class HomeFeedItem(
    val id: Int,
    val title: String,
    val description: String,
    val poster: AnimePoster?,
    val rating: Double?,
    val year: Int?,
    val action: HomeFeedItemAction,
    /** Номер последней вышедшей серии; заполнен только в секции новых серий. */
    val episodeNumber: Int? = null,
    /**
     * Когда вышла эта серия, epoch-секунды; заполнено вместе с [episodeNumber]. Ровная полночь UTC
     * означает, что у источника известен только день, без времени.
     */
    val airedAtSeconds: Long? = null,
    /** Серия [episodeNumber] уже отмечена просмотренной локально. */
    val isWatched: Boolean = false,
    /** Озвучка, в которой вышла серия; `null` — неизвестна, сверка просмотренного по номеру. */
    val dubbing: String? = null,
    /** Балансер/плеер, в котором вышла серия; `null` — неизвестен. */
    val playerName: String? = null,
    /** Тайтл входит в один из списков, выбранных в настройке «Учитывать списки». */
    val isFromSelectedList: Boolean = false,
    /** Заполнено только у коллекций. */
    val collection: HomeCollectionPreview? = null,
) {
    /**
     * Уникальный ключ карточки для lazy-layout и TV-фокуса: в секции новых серий один тайтл
     * может дать несколько карточек — отдельные серии в разных озвучках и на разных балансерах.
     */
    val cardKey: String
        get() = if (episodeNumber == null) {
            id.toString()
        } else {
            "$id:$episodeNumber:${dubbing.orEmpty()}:${playerName.orEmpty()}"
        }
}

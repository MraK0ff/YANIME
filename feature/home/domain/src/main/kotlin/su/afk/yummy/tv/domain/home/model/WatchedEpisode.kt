package su.afk.yummy.tv.domain.home.model

/**
 * Отметка «серия просмотрена» с привязкой к озвучке и плееру.
 *
 * Одна и та же серия может выходить в нескольких озвучках независимо: просмотр
 * серии 12 в одной озвучке не означает, что серия 12 другой озвучки просмотрена.
 * Пустые [dubbing]/[playerName] — записи старого формата без привязки: они
 * считаются просмотренными для любой озвучки (обратная совместимость).
 */
data class WatchedEpisode(
    val episodeNumber: Int,
    val dubbing: String = "",
    val playerName: String = "",
    val watchedAtMs: Long = 0L,
)

package su.afk.yummy.tv.feature.details.details.model

/**
 * Одна запись истории выхода серии: первое наблюдённое появление видео в ленте
 * в конкретной озвучке и на конкретном балансере.
 */
data class ReleaseHistoryEntry(
    val episodeNumber: Int,
    val releasedAtEpochSeconds: Long,
    val dubbing: String,
    val playerName: String,
)

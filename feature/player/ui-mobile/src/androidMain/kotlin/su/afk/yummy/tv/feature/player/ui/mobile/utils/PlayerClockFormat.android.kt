package su.afk.yummy.tv.feature.player.ui.mobile.utils

import java.time.Instant
import java.time.ZoneId

internal actual fun formatSystemClockHHmm(epochMillis: Long): String {
    val zoned = Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault())
    return "%02d:%02d".format(zoned.hour, zoned.minute)
}

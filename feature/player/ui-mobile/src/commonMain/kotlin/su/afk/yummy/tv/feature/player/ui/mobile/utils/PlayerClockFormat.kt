package su.afk.yummy.tv.feature.player.ui.mobile.utils

/** Wall-clock "HH:mm" in the system time zone for epoch milliseconds. */
internal expect fun formatSystemClockHHmm(epochMillis: Long): String

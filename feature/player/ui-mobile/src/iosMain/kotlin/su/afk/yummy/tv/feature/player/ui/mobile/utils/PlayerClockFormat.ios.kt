package su.afk.yummy.tv.feature.player.ui.mobile.utils

import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.dateWithTimeIntervalSince1970

internal actual fun formatSystemClockHHmm(epochMillis: Long): String =
    NSDateFormatter().apply {
        dateFormat = "HH:mm"
    }.stringFromDate(NSDate.dateWithTimeIntervalSince1970(epochMillis / 1000.0))

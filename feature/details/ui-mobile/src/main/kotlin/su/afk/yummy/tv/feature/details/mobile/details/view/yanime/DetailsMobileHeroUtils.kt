package su.afk.yummy.tv.feature.details.mobile.details.view.yanime

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper

/** Converts source age classifications into the compact label used by the app. */
internal fun String.toAgeRatingLabel(): String = when (trim().uppercase()) {
    "G", "ALL", "TV-Y", "TV-G" -> "0+"
    "PG", "TV-PG" -> "6+"
    "PG-13" -> "13+"
    "TV-14" -> "14+"
    "R", "R+" -> "17+"
    "RX", "NC-17", "TV-MA" -> "18+"
    else -> Regex("\\d+").find(this)?.value?.let { "$it+" } ?: trim()
}

internal tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

package su.afk.yummy.tv.feature.player.common.utils

import kotlin.math.abs

fun Long.formatSignedSeconds(): String {
    val totalSeconds = abs(this / 1_000L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    val sign = when {
        this > 0L -> "+"
        this < 0L -> "−"
        else -> ""
    }
    val value = if (minutes > 0L) "${minutes}м ${seconds}с" else "${seconds}с"
    return sign + value
}

const val STEP_SEEK_RESET_MS = 2_000L
val STEP_SEEK_OFFSETS_MS = longArrayOf(10_000L, 20_000L, 30_000L)

/** Шаг scrub'а таймлайна на ТВ-пульте: мелкий, чтобы позиция менялась плавно. */
const val TV_SLIDER_SCRUB_STEP_MS = 5_000L

/** Пауза после последнего изменения scrub'а, по которой позиция фиксируется. */
const val SEEK_SCRUB_COMMIT_DEBOUNCE_MS = 600L

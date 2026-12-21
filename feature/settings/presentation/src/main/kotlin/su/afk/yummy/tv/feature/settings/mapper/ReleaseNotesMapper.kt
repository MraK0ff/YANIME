package su.afk.yummy.tv.feature.settings.mapper

/** `2026-09-20` → `20.09.2026`; нераспознанную дату показываем как есть. */
internal fun String.toDisplayDate(): String {
    val parts = split('-')
    return if (parts.size == 3) parts.reversed().joinToString(".") else this
}

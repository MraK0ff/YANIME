package su.afk.yummy.tv.core.model.seasonal

import java.util.Calendar

private const val HALLOWEEN_FROM_DAY = 20
private const val HALLOWEEN_TO_DAY = 2
private const val CHRISTMAS_FROM_DAY = 15
private const val CHRISTMAS_TO_DAY = 30
private const val CHRISTMAS_JANUARY_TO_DAY = 7

/**
 * Хэллоуин: 20.10–02.11; Рождество: 15.12–30.12 и 02.01–07.01;
 * Новый год: только 31.12 и 01.01.
 */
actual fun seasonalThemeAt(nowMillis: Long): SeasonalTheme {
    val calendar = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val month = calendar.get(Calendar.MONTH)
    val day = calendar.get(Calendar.DAY_OF_MONTH)
    return when {
        month == Calendar.OCTOBER && day >= HALLOWEEN_FROM_DAY -> SeasonalTheme.HALLOWEEN
        month == Calendar.NOVEMBER && day <= HALLOWEEN_TO_DAY -> SeasonalTheme.HALLOWEEN
        month == Calendar.DECEMBER && day in CHRISTMAS_FROM_DAY..CHRISTMAS_TO_DAY -> SeasonalTheme.CHRISTMAS
        month == Calendar.DECEMBER && day == 31 -> SeasonalTheme.NEW_YEAR
        month == Calendar.JANUARY && day == 1 -> SeasonalTheme.NEW_YEAR
        month == Calendar.JANUARY && day in 2..CHRISTMAS_JANUARY_TO_DAY -> SeasonalTheme.CHRISTMAS
        else -> SeasonalTheme.NONE
    }
}

/**
 * Ключ праздничного периода для момента [nowMillis]: тема и год начала периода.
 * Январское продолжение относится к декабрьскому периоду прошлого года.
 */
actual fun seasonalAnnouncementKey(nowMillis: Long): String {
    val theme = seasonalThemeAt(nowMillis)
    if (theme == SeasonalTheme.NONE) return ""
    val calendar = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val year = calendar.get(Calendar.YEAR)
    val startYear = if (calendar.get(Calendar.MONTH) == Calendar.JANUARY) year - 1 else year
    return "${theme.name}-$startYear"
}

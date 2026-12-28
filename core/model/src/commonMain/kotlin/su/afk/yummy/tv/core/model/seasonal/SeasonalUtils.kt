package su.afk.yummy.tv.core.model.seasonal

/** Праздничная тема для момента [nowMillis]: Хэллоуин 20.10–02.11, Рождество 15.12–30.12 и 02.01–07.01,
 * Новый год — только 31.12 и 01.01. */
expect fun seasonalThemeAt(nowMillis: Long): SeasonalTheme

/**
 * Ключ праздничного периода для момента [nowMillis]: тема и год начала периода (январь относится
 * к декабрьскому периоду прошлого года). Пустая строка вне праздников.
 */
expect fun seasonalAnnouncementKey(nowMillis: Long): String

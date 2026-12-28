package su.afk.yummy.tv.core.designsystem.seasonal

import su.afk.yummy.tv.core.model.seasonal.SeasonalTheme
import androidx.compose.runtime.Composable
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.Color

/**
 * Акцентная пара цветов для бейджей и акцентного текста под текущую праздничную тему:
 * [container] — фон плашки, [content] — текст на нём (контрастная пара, читается на постерах).
 * Вне сезона возвращается `null` — вызывающий код берёт обычные `colorScheme.primary/onPrimary`.
 */
class SeasonalAccent(val container: Color, val content: Color)

/** Контрастный акцентный текст: светлый на тёмной поверхности, цвет контейнера на светлой. */
@Composable
fun SeasonalAccent.textColorForSurface(): Color =
    if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) content else container

// Праздничные оттенки, к которым подмешивается primary текущей темы пользователя.
private val HalloweenAccentColor = Color(0xFFFF7A1A)
private val ChristmasAccentColor = Color(0xFF2E7D4F)
private val NewYearAccentColor = Color(0xFF3E7CB1)

/**
 * Доля праздничного оттенка в акценте: достаточно, чтобы интерфейс «надел» праздник,
 * но цвет остаётся производным от темы пользователя, а не подменяет её целиком.
 */
private const val ACCENT_HOLIDAY_BLEND = 0.4f

@Composable
fun rememberSeasonalAccent(): SeasonalAccent? {
    val holiday = when (rememberSeasonalTheme()) {
        SeasonalTheme.HALLOWEEN -> HalloweenAccentColor
        SeasonalTheme.CHRISTMAS -> ChristmasAccentColor
        SeasonalTheme.NEW_YEAR -> NewYearAccentColor
        SeasonalTheme.NONE -> return null
    }
    val container = lerp(MaterialTheme.colorScheme.primary, holiday, ACCENT_HOLIDAY_BLEND)
    val content = if (container.luminance() < 0.5f) Color(0xFFF2F2F2) else Color(0xFF1C1C1E)
    return SeasonalAccent(container, content)
}

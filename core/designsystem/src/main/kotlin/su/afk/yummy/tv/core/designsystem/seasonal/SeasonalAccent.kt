package su.afk.yummy.tv.core.designsystem.seasonal

import su.afk.yummy.tv.core.model.seasonal.SeasonalTheme
import androidx.compose.runtime.Composable
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.luminance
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

// Тыквенный оранжевый с тёмно-коричневым текстом (как лицо тыквы) — читается на любом постере.
private val HalloweenAccent = SeasonalAccent(Color(0xFFFF7A1A), Color(0xFF2A1400))
// Морозно-синий с белым текстом.
private val ChristmasAccent = SeasonalAccent(Color(0xFF286344), Color(0xFFFFFFFF))
private val NewYearAccent = SeasonalAccent(Color(0xFF2E6FB0), Color(0xFFFFFFFF))

@Composable
fun rememberSeasonalAccent(): SeasonalAccent? = when (rememberSeasonalTheme()) {
    SeasonalTheme.HALLOWEEN -> HalloweenAccent
    SeasonalTheme.CHRISTMAS -> ChristmasAccent
    SeasonalTheme.NEW_YEAR -> NewYearAccent
    SeasonalTheme.NONE -> null
}

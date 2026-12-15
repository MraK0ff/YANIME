package su.afk.yummy.tv.core.designsystem.seasonal

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.core.model.seasonal.SeasonalTheme
import kotlin.math.abs

private const val CobwebToCardWidth = 0.42f
private val SnowBadgeColor = Color(0x80FFFFFF)
private val CobwebLastDigits = 1..3
private val SnowCapLastDigits = 4..7

/**
 * Праздничная накладка на постер карточки: не на каждой, а по последней цифре [itemId]: на Хэллоуин — паутина в углу при 1–3, на Новый год —
 * снежная шапка при 4–7. Вешать на само изображение постера (а не на контейнер с бейджами): декор ляжет
 * поверх картинки, но под номером серии, рейтингом и другими оверлеями.
 */
@Composable
fun Modifier.seasonalCardDecor(itemId: Int): Modifier {
    val theme = rememberSeasonalTheme()
    val lastDigit = abs(itemId % 10)
    return when (theme) {
        SeasonalTheme.NONE -> this
        SeasonalTheme.HALLOWEEN -> if (lastDigit !in CobwebLastDigits) this else drawWithContent {
            drawContent()
            drawCornerWeb(Offset.Zero, 1f, size.width * CobwebToCardWidth)
        }
        SeasonalTheme.NEW_YEAR -> if (lastDigit !in SnowCapLastDigits) this else drawWithContent {
            drawContent()
            drawSnowCap(capHeight = 4.dp.toPx())
        }
    }
}

/**
 * Тот же праздничный декор, но для мелкой плашки (капсула «Серия N», рейтинг): декор рисуется
 * поверх её фона (цепочка `background(...)` стоит раньше в модификаторе), а содержимое —
 * текст — остаётся поверх декора и читаемым. Раскладка та же, что у [seasonalCardDecor].
 */
@Composable
fun Modifier.seasonalCardDecorBadge(itemId: Int): Modifier {
    val theme = rememberSeasonalTheme()
    val lastDigit = abs(itemId % 10)
    return when (theme) {
        SeasonalTheme.NONE -> this
        SeasonalTheme.HALLOWEEN -> if (lastDigit !in CobwebLastDigits) this else drawWithContent {
            drawCornerWeb(Offset.Zero, 1f, size.width * CobwebToCardWidth)
            drawContent()
        }
        // Полупрозрачный снег: капсула остаётся в оформлении, но текст поверх читается.
        SeasonalTheme.NEW_YEAR -> if (lastDigit !in SnowCapLastDigits) this else drawWithContent {
            drawSnowCap(capHeight = 3.dp.toPx(), color = SnowBadgeColor)
            drawContent()
        }
    }
}

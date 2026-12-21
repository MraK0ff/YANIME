package su.afk.yummy.tv.core.designsystem.seasonal

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.core.model.seasonal.SeasonalTheme

/**
 * Накладка на главную кнопку: на Хэллоуин — паутина в углу, паук, изредка спускающийся на нити;
 * на Рождество и Новый год — снежная шапка. Рисуется поверх кнопки.
 */
@Composable
fun Modifier.seasonalButtonDecor(): Modifier {
    val theme = rememberSeasonalTheme()
    val phase = rememberSpiderPhase()
    return when (theme) {
        SeasonalTheme.NONE -> this
        SeasonalTheme.CHRISTMAS, SeasonalTheme.NEW_YEAR -> drawWithContent {
            drawContent()
            // Snow follows the rounded top edge and stays inside the button silhouette.
            val cornerInset = (size.height * 0.48f).coerceIn(12.dp.toPx(), 24.dp.toPx())
            drawSnowCap(
                capHeight = 7.dp.toPx(),
                inset = cornerInset,
                color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.96f),
            )
        }
        SeasonalTheme.HALLOWEEN -> drawWithContent {
            drawContent()
            drawCornerWeb(Offset(size.width, 0f), -1f, minOf(size.height * 0.95f, 64.dp.toPx()))
            drawSpiderOnThread(size.width - 56.dp.toPx(), size.height * 0.62f, phase.value)
        }
    }
}

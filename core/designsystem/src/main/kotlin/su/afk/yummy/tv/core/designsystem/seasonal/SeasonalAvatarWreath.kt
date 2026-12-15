package su.afk.yummy.tv.core.designsystem.seasonal

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.translate
import su.afk.yummy.tv.core.model.seasonal.SeasonalTheme

/**
 * Венок рисуется внутри границ круглой аватарки: уменьшенный слой центрируется по меньшей стороне,
 * поэтому хвоя и кольцо работают как настоящая рамка, а не как отдельный ореол с большим отступом.
 * Хэллоуинский декор рисует [SeasonalAvatarFrame].
 */
@Composable
fun Modifier.seasonalAvatarWreath(): Modifier = when (rememberSeasonalTheme()) {
    SeasonalTheme.CHRISTMAS, SeasonalTheme.NEW_YEAR -> drawWithContent {
        drawContent()
        val avatarSize = minOf(size.width, size.height)
        val wreathSize = avatarSize * 0.9f
        val inset = (avatarSize - wreathSize) / 2f
        translate(left = inset, top = inset) {
            drawNewYearWreath(wreathSize)
        }
    }
    SeasonalTheme.HALLOWEEN, SeasonalTheme.NONE -> this
}

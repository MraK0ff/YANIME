package su.afk.yummy.tv.core.designsystem.seasonal

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.translate
import su.afk.yummy.tv.core.model.seasonal.SeasonalTheme

/**
 * Венок рисуется внутри границ круглой аватарки и почти касается изображения.
 * В новогодние сутки поверх венка добавляется крупный колпак; в рождественский период остаётся
 * только хвойная рамка. Хэллоуинский декор рисует [SeasonalAvatarFrame].
 */
@Composable
fun Modifier.seasonalAvatarWreath(): Modifier = when (rememberSeasonalTheme()) {
    SeasonalTheme.CHRISTMAS -> drawWithContent {
        drawContent()
        val avatarSize = minOf(size.width, size.height)
        val wreathSize = avatarSize * 0.9f
        val inset = (avatarSize - wreathSize) / 2f
        translate(left = inset, top = inset) {
            drawNewYearWreath(wreathSize)
        }
    }
    SeasonalTheme.NEW_YEAR -> drawWithContent {
        drawContent()
        val avatarSize = minOf(size.width, size.height)
        val wreathSize = avatarSize * 0.9f
        val inset = (avatarSize - wreathSize) / 2f
        translate(left = inset, top = inset) {
            drawNewYearWreath(wreathSize)
        }
        // Крупный колпак располагается поверх венка, чтобы был заметен даже на компактной аватарке.
        val hatSize = avatarSize * 0.58f
        translate(left = size.width * 0.40f, top = size.height * 0.20f) {
            drawSantaHat(hatSize)
        }
    }
    SeasonalTheme.HALLOWEEN, SeasonalTheme.NONE -> this
}

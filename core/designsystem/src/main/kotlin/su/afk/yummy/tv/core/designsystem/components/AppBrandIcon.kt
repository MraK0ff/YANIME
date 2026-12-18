package su.afk.yummy.tv.core.designsystem.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.translate
import su.afk.yummy.tv.core.designsystem.seasonal.drawCornerWeb
import su.afk.yummy.tv.core.designsystem.seasonal.drawNewYearWreath
import androidx.compose.ui.res.painterResource
import su.afk.yummy.tv.core.designsystem.R
import su.afk.yummy.tv.core.designsystem.seasonal.rememberSeasonalTheme
import su.afk.yummy.tv.core.model.seasonal.SeasonalTheme

@Composable
fun AppBrandIcon(
    modifier: Modifier = Modifier,
) {
    // В Новый год лиса уже нарисована белой и носит колпак: тинт не нужен,
    // иначе шапка колпака обесцветится вместе с лисой.
    val theme = rememberSeasonalTheme()
    val festive = theme == SeasonalTheme.NEW_YEAR
    val decoratedModifier = when (theme) {
        SeasonalTheme.CHRISTMAS -> modifier.drawWithContent {
            drawContent()
            // Венок центрируется на лисе: drawNewYearWreath рисует от левого верхнего угла,
            // поэтому квадрат декора смещаем в середину значка.
            val wreathSize = minOf(size.width, size.height) * 0.82f
            translate(left = (size.width - wreathSize) / 2f, top = (size.height - wreathSize) / 2f) {
                drawNewYearWreath(wreathSize)
            }
        }
        SeasonalTheme.HALLOWEEN -> modifier.drawWithContent {
            drawContent()
            drawCornerWeb(Offset.Zero, 1f, minOf(size.width, size.height) * 0.46f)
        }
        SeasonalTheme.NEW_YEAR, SeasonalTheme.NONE -> modifier
    }
    Image(
        painter = painterResource(
            if (festive) R.drawable.ic_yummy_brand_new_year else R.drawable.ic_yummy_brand,
        ),
        contentDescription = null,
        modifier = decoratedModifier,
        colorFilter = if (festive) null else ColorFilter.tint(Color.White),
    )
}

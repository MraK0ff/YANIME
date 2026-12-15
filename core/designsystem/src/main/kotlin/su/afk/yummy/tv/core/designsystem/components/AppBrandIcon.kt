package su.afk.yummy.tv.core.designsystem.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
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
    val festive = rememberSeasonalTheme() == SeasonalTheme.NEW_YEAR
    Image(
        painter = painterResource(
            if (festive) R.drawable.ic_yummy_brand_new_year else R.drawable.ic_yummy_brand,
        ),
        contentDescription = null,
        modifier = modifier,
        colorFilter = if (festive) null else ColorFilter.tint(Color.White),
    )
}

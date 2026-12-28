package su.afk.yummy.tv.core.designsystem.seasonal

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRailItemColors
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import su.afk.yummy.tv.core.model.seasonal.SeasonalTheme

// Индикатор активной вкладки — тот же праздничный оттенок, что и у акцентов,
// но полупрозрачный и всегда производный от primary текущей темы.
private val HalloweenIndicatorColor = Color(0xFFFF7A1A)
private val ChristmasIndicatorColor = Color(0xFF2E7D4F)
private val NewYearIndicatorColor = Color(0xFF3E7CB1)
private const val INDICATOR_HOLIDAY_BLEND = 0.4f
private const val INDICATOR_ALPHA = 0.45f

@Composable
private fun seasonalIndicatorColor(): Color? {
    val holiday = when (rememberSeasonalTheme()) {
        SeasonalTheme.HALLOWEEN -> HalloweenIndicatorColor
        SeasonalTheme.CHRISTMAS -> ChristmasIndicatorColor
        SeasonalTheme.NEW_YEAR -> NewYearIndicatorColor
        SeasonalTheme.NONE -> return null
    }
    return lerp(MaterialTheme.colorScheme.primary, holiday, INDICATOR_HOLIDAY_BLEND)
        .copy(alpha = INDICATOR_ALPHA)
}

/** Цвета пунктов нижнего бара: на праздники индикатор активной вкладки подкрашивается оттенком сезона. */
@Composable
fun seasonalNavigationBarItemColors(): NavigationBarItemColors {
    val indicator = seasonalIndicatorColor() ?: return NavigationBarItemDefaults.colors()
    return NavigationBarItemDefaults.colors(indicatorColor = indicator)
}

/** Цвета пунктов боковой рейки: на праздники индикатор активной вкладки подкрашивается оттенком сезона. */
@Composable
fun seasonalNavigationRailItemColors(): NavigationRailItemColors {
    val indicator = seasonalIndicatorColor() ?: return NavigationRailItemDefaults.colors()
    return NavigationRailItemDefaults.colors(indicatorColor = indicator)
}

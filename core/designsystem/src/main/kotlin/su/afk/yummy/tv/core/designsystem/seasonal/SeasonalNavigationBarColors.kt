package su.afk.yummy.tv.core.designsystem.seasonal

import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRailItemColors
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import su.afk.yummy.tv.core.model.seasonal.SeasonalTheme

private val HalloweenIndicator = Color(0x66FF7A1A)
private val ChristmasIndicator = Color(0x6656A878)
private val NewYearIndicator = Color(0x668FC7FF)

/** Цвета пунктов нижнего бара: на Хэллоуин индикатор активной вкладки становится тыквенным, на Новый год — морозно-голубым. */
@Composable
fun seasonalNavigationBarItemColors(): NavigationBarItemColors = when (rememberSeasonalTheme()) {
    SeasonalTheme.HALLOWEEN -> NavigationBarItemDefaults.colors(indicatorColor = HalloweenIndicator)
    SeasonalTheme.CHRISTMAS -> NavigationBarItemDefaults.colors(indicatorColor = ChristmasIndicator)
    SeasonalTheme.NEW_YEAR -> NavigationBarItemDefaults.colors(indicatorColor = NewYearIndicator)
    SeasonalTheme.NONE -> NavigationBarItemDefaults.colors()
}

/** Цвета пунктов боковой рейки: на Хэллоуин индикатор активной вкладки становится тыквенным, на Новый год — морозно-голубым. */
@Composable
fun seasonalNavigationRailItemColors(): NavigationRailItemColors = when (rememberSeasonalTheme()) {
    SeasonalTheme.HALLOWEEN -> NavigationRailItemDefaults.colors(indicatorColor = HalloweenIndicator)
    SeasonalTheme.CHRISTMAS -> NavigationRailItemDefaults.colors(indicatorColor = ChristmasIndicator)
    SeasonalTheme.NEW_YEAR -> NavigationRailItemDefaults.colors(indicatorColor = NewYearIndicator)
    SeasonalTheme.NONE -> NavigationRailItemDefaults.colors()
}

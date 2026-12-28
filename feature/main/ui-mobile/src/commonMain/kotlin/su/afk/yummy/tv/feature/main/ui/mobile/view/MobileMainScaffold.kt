package su.afk.yummy.tv.feature.main.ui.mobile.view

import androidx.compose.runtime.Composable
import su.afk.yummy.tv.core.model.settings.MobileNavigationBarStyle
import su.afk.yummy.tv.feature.main.ui.mobile.model.MobileMenuItem

@Composable
internal expect fun <T> MobileMainScaffold(
    selectedDestination: T,
    navigationBarStyle: MobileNavigationBarStyle,
    menuItems: List<MobileMenuItem<T>>,
    showBottomBar: Boolean,
    showRail: Boolean,
    showHeader: Boolean,
    headerExpandedByDefault: Boolean = true,
    keepHeaderVisible: Boolean = false,
    overlayHeader: Boolean = false,
    contentDrawsBehindStatusBar: Boolean = false,
    classicBottomBar: Boolean = false,
    searchFabEnabled: Boolean = false,
    catalogFabEnabled: Boolean = false,
    onCatalogRandomSelected: () -> Unit = {},
    searchQuery: String = "",
    isCatalogSelected: Boolean = false,
    isSearchFocusRequested: Boolean = false,
    onSearchQueryChange: (String) -> Unit = {},
    onSearchSubmitted: () -> Unit = {},
    onSearchFiltersSelected: () -> Unit = {},
    onSearchFocusHandled: () -> Unit = {},
    headerAvatarUrl: String,
    unreadNotificationsCount: Int,
    onSearchSelected: () -> Unit,
    onNotificationsSelected: () -> Unit,
    onSettingsSelected: () -> Unit,
    onProfileSelected: () -> Unit,
    onDestinationSelected: (T) -> Unit,
    toastMessage: String?,
    showSeasonalOverlay: Boolean = true,
    content: @Composable () -> Unit,
)

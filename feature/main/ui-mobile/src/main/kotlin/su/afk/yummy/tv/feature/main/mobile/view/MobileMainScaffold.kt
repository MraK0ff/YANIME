package su.afk.yummy.tv.feature.main.mobile.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.core.designsystem.components.GlobalToastOverlay
import su.afk.yummy.tv.core.designsystem.skeleton.rememberAnimationsEnabled
import su.afk.yummy.tv.core.designsystem.theme.YummyMotion
import su.afk.yummy.tv.core.designsystem.mobile.bar.LocalMobileBottomBarUpFocusRequester
import su.afk.yummy.tv.core.designsystem.mobile.bar.LocalMobileNavigationLayout
import su.afk.yummy.tv.core.designsystem.mobile.bar.MobileBottomBarDefaults
import su.afk.yummy.tv.core.designsystem.mobile.bar.MobileNavigationLayout
import su.afk.yummy.tv.core.designsystem.seasonal.SeasonalOverlay
import su.afk.yummy.tv.core.model.settings.MobileHeaderScrollStyle
import su.afk.yummy.tv.core.model.settings.MobileTabSwitchStyle
import su.afk.yummy.tv.feature.main.mobile.model.MobileMenuItem

/**
 * Root mobile layout. The page draws edge-to-edge and the navigation is overlaid rather than
 * reserving a background row, keeping page content visible around the floating navigation surfaces.
 */
@Composable
internal fun <T> MobileMainScaffold(
    selectedDestination: T,
    menuItems: List<MobileMenuItem<T>>,
    showBottomBar: Boolean,
    showRail: Boolean,
    showHeader: Boolean,
    headerExpandedByDefault: Boolean = true,
    keepHeaderVisible: Boolean = false,
    overlayHeader: Boolean = false,
    contentDrawsBehindStatusBar: Boolean = false,
    classicBottomBar: Boolean = false,
    tabSwitchStyle: MobileTabSwitchStyle = MobileTabSwitchStyle.EXPAND,
    headerScrollStyle: MobileHeaderScrollStyle = MobileHeaderScrollStyle.SLIDE_FADE,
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
) {
    val bottomBarUpFocusRequester = LocalMobileBottomBarUpFocusRequester.current
    val headerVisible = remember { mutableStateOf(true) }
    val headerScrollConnection = remember(keepHeaderVisible) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                when {
                    keepHeaderVisible -> Unit
                    consumed.y < -1f -> headerVisible.value = false
                    consumed.y > 1f -> headerVisible.value = true
                }
                return Offset.Zero
            }
        }
    }
    val headerAnimationsEnabled = rememberAnimationsEnabled()
    val headerFadeSpec = if (headerAnimationsEnabled) {
        tween<Float>(YummyMotion.FastEffectsMillis)
    } else {
        snap()
    }
    val headerSlideSpec = if (headerAnimationsEnabled) {
        tween<IntOffset>(YummyMotion.FastEffectsMillis)
    } else {
        snap()
    }
    val (headerEnter, headerExit) = when (headerScrollStyle) {
        MobileHeaderScrollStyle.SLIDE_FADE ->
            (fadeIn(headerFadeSpec) + slideInVertically(headerSlideSpec) { -it / 2 }) to
                (fadeOut(headerFadeSpec) + slideOutVertically(headerSlideSpec) { -it / 2 })
        MobileHeaderScrollStyle.FADE ->
            fadeIn(headerFadeSpec) to fadeOut(headerFadeSpec)
        MobileHeaderScrollStyle.SLIDE ->
            slideInVertically(headerSlideSpec) { -it } to
                slideOutVertically(headerSlideSpec) { -it }
        MobileHeaderScrollStyle.INSTANT ->
            EnterTransition.None to ExitTransition.None
    }
    val suiteType = NavigationSuiteScaffoldDefaults.navigationSuiteType(currentWindowAdaptiveInfoV2())
    val isRail = suiteType != NavigationSuiteType.NavigationBar &&
        suiteType != NavigationSuiteType.ShortNavigationBarCompact &&
        suiteType != NavigationSuiteType.ShortNavigationBarMedium
    val isVisible = if (isRail) showRail else showBottomBar
    val layout = when {
        !isVisible -> MobileNavigationLayout.Hidden
        isRail -> MobileNavigationLayout.Rail
        else -> MobileNavigationLayout.BottomBar
    }
    val navigationSurface = MaterialTheme.colorScheme.surfaceContainerHigh

    LaunchedEffect(selectedDestination, headerExpandedByDefault, keepHeaderVisible) {
        headerVisible.value = keepHeaderVisible || headerExpandedByDefault
    }

    // Отступ контента под статус-бар появляется/исчезает вместе с header: анимируем его,
    // чтобы при скрытии шапки не возникало резкого пустого промежутка над контентом.
    val statusBarsTopInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val contentTopInset by animateDpAsState(
        targetValue = if ((!showHeader || !headerVisible.value) && !contentDrawsBehindStatusBar) {
            statusBarsTopInset
        } else {
            0.dp
        },
        animationSpec = if (headerAnimationsEnabled && headerScrollStyle != MobileHeaderScrollStyle.INSTANT) {
            tween(YummyMotion.FastEffectsMillis)
        } else {
            snap()
        },
        label = "mobileMainContentTopInset",
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) {
        Box(Modifier.fillMaxSize()) {
            CompositionLocalProvider(LocalMobileNavigationLayout provides layout) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(if (isRail) Modifier.padding(start = 80.dp) else Modifier),
                ) {
                    val barInsets = if (layout == MobileNavigationLayout.BottomBar) {
                        WindowInsets.navigationBars.add(
                            WindowInsets(bottom = MobileBottomBarDefaults.BarHeight),
                        )
                    } else {
                        WindowInsets(0.dp)
                    }

                    if (overlayHeader) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .nestedScroll(headerScrollConnection)
                                .consumeWindowInsets(barInsets)
                                .background(MaterialTheme.colorScheme.background),
                        ) {
                            content()
                            if (showSeasonalOverlay) SeasonalOverlay()
                            GlobalToastOverlay(
                                text = toastMessage,
                                modifier = Modifier.padding(
                                    bottom = MobileBottomBarDefaults.contentBottomPadding,
                                ),
                            )
                            AnimatedVisibility(
                                visible = showHeader && (keepHeaderVisible || headerVisible.value || isSearchFocusRequested),
                                modifier = Modifier.align(Alignment.TopCenter),
                                enter = headerEnter,
                                exit = headerExit,
                            ) {
                                MobileMainHeader(
                                    modifier = Modifier.fillMaxWidth(),
                                    containerColor = Color.Transparent,
                                    avatarUrl = headerAvatarUrl,
                                    unreadNotificationsCount = unreadNotificationsCount,
                                    showSearchBar = !searchFabEnabled,
                                    searchQuery = searchQuery,
                                    isCatalogSelected = isCatalogSelected,
                                    isSearchFocusRequested = isSearchFocusRequested,
                                    onSearchQueryChange = onSearchQueryChange,
                                    onSearchSubmitted = onSearchSubmitted,
                                    onSearchFiltersSelected = onSearchFiltersSelected,
                                    onSearchFocusHandled = onSearchFocusHandled,
                                    onSearchSelected = onSearchSelected,
                                    onNotificationsSelected = onNotificationsSelected,
                                    onSettingsSelected = onSettingsSelected,
                                    onProfileSelected = onProfileSelected,
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .nestedScroll(headerScrollConnection)
                                .consumeWindowInsets(barInsets)
                                .background(MaterialTheme.colorScheme.background),
                        ) {
                            AnimatedVisibility(
                                visible = showHeader && (keepHeaderVisible || headerVisible.value),
                                enter = headerEnter,
                                exit = headerExit,
                            ) {
                                MobileMainHeader(
                                    modifier = Modifier.fillMaxWidth(),
                                    containerColor = Color.Transparent,
                                    avatarUrl = headerAvatarUrl,
                                    unreadNotificationsCount = unreadNotificationsCount,
                                    showSearchBar = !searchFabEnabled,
                                    searchQuery = searchQuery,
                                    isCatalogSelected = isCatalogSelected,
                                    isSearchFocusRequested = isSearchFocusRequested,
                                    onSearchQueryChange = onSearchQueryChange,
                                    onSearchSubmitted = onSearchSubmitted,
                                    onSearchFiltersSelected = onSearchFiltersSelected,
                                    onSearchFocusHandled = onSearchFocusHandled,
                                    onSearchSelected = onSearchSelected,
                                    onNotificationsSelected = onNotificationsSelected,
                                    onSettingsSelected = onSettingsSelected,
                                    onProfileSelected = onProfileSelected,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    // Header already owns the status-bar inset. Prevent nested
                                    // page Scaffolds from inserting a second empty strip below it.
                                    // Profile hero draws its banner edge-to-edge behind the status bar.
                                    // Other headerless pages keep controls below system bars.
                                    .then(
                                        if (contentTopInset > 0.dp) {
                                            Modifier.padding(top = contentTopInset)
                                        } else {
                                            Modifier
                                        },
                                    )
                                    .consumeWindowInsets(if (contentDrawsBehindStatusBar) WindowInsets(0.dp) else WindowInsets.statusBars),
                            ) {
                                content()
                                if (showSeasonalOverlay) SeasonalOverlay()
                                GlobalToastOverlay(
                                    text = toastMessage,
                                    modifier = Modifier.padding(
                                        bottom = MobileBottomBarDefaults.contentBottomPadding,
                                    ),
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = isVisible,
                modifier = Modifier.align(
                    if (isRail) Alignment.CenterStart else Alignment.BottomCenter,
                ),
                enter = if (isRail) {
                    fadeIn() + slideInHorizontally { -it / 3 }
                } else {
                    fadeIn() + slideInVertically { it / 2 }
                },
                exit = if (isRail) {
                    fadeOut() + slideOutHorizontally { -it / 3 }
                } else {
                    fadeOut() + slideOutVertically { it / 2 }
                },
            ) {
                if (isRail) {
                    MobileMainNavigationRail(
                        selectedDestination = selectedDestination,
                        menuItems = menuItems,
                        containerColor = navigationSurface,
                        onDestinationSelected = onDestinationSelected,
                    )
                } else {
                    MobileMainNavigationBar(
                        selectedDestination = selectedDestination,
                        menuItems = menuItems,
                        containerColor = navigationSurface,
                        upFocusRequester = bottomBarUpFocusRequester,
                        classicStyle = classicBottomBar,
                        tabSwitchStyle = tabSwitchStyle,
                        searchFabEnabled = searchFabEnabled,
                        catalogFabEnabled = catalogFabEnabled,
                        onSearchSelected = onSearchSelected,
                        onCatalogRandomSelected = onCatalogRandomSelected,
                        onDestinationSelected = onDestinationSelected,
                    )
                }
            }
        }
    }
}

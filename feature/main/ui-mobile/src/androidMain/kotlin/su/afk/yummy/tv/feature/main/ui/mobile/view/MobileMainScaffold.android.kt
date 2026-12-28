package su.afk.yummy.tv.feature.main.ui.mobile.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.core.designsystem.components.GlobalToastOverlay
import su.afk.yummy.tv.core.designsystem.mobile.bar.LocalMobileBottomBarUpFocusRequester
import su.afk.yummy.tv.core.designsystem.mobile.bar.LocalMobileNavigationLayout
import su.afk.yummy.tv.core.designsystem.mobile.bar.MobileBottomBarDefaults
import su.afk.yummy.tv.core.designsystem.mobile.bar.MobileNavigationLayout
import su.afk.yummy.tv.core.model.settings.MobileNavigationBarStyle
import su.afk.yummy.tv.feature.main.ui.mobile.model.MobileMenuItem
import su.afk.yummy.tv.core.designsystem.seasonal.SeasonalOverlay
import su.afk.yummy.tv.feature.main.resources.Res
import su.afk.yummy.tv.feature.main.resources.main_header_random_anime
import su.afk.yummy.tv.feature.main.resources.main_header_search

/**
 * Root mobile layout. The page draws edge-to-edge and the navigation is overlaid rather than
 * reserving a background row, keeping page content visible around the floating navigation surfaces.
 */
@Composable
internal actual fun <T> MobileMainScaffold(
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
    showSeasonalOverlay: Boolean,
    content: @Composable () -> Unit,
) {
    val bottomBarUpFocusRequester = LocalMobileBottomBarUpFocusRequester.current
    // Шапка скрывается и появляется мгновенно: рендерим её без AnimatedVisibility,
    // иначе layout-анимация размера оставляет пустую полосу между шапкой и контентом.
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
    val suiteType = NavigationSuiteScaffoldDefaults.navigationSuiteType(currentWindowAdaptiveInfoV2())
    val isRail = suiteType != NavigationSuiteType.NavigationBar &&
        suiteType != NavigationSuiteType.ShortNavigationBarCompact &&
        suiteType != NavigationSuiteType.ShortNavigationBarMedium
    val isVisible = if (isRail) showRail else showBottomBar
    // FLOATING-стиль — капсула поверх контента; классический — обычный/«пилюля» бар.
    val isFloatingBar = isVisible && !isRail &&
        navigationBarStyle == MobileNavigationBarStyle.FLOATING && !classicBottomBar
    val layout = when {
        !isVisible -> MobileNavigationLayout.Hidden
        isRail -> MobileNavigationLayout.Rail
        isFloatingBar -> MobileNavigationLayout.FloatingBottomBar
        else -> MobileNavigationLayout.BottomBar
    }
    val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val navigationSurface = MaterialTheme.colorScheme.surfaceContainerHigh

    LaunchedEffect(selectedDestination, headerExpandedByDefault, keepHeaderVisible) {
        headerVisible.value = keepHeaderVisible || headerExpandedByDefault
    }

    // Отступ контента под статус-бар появляется/исчезает вместе с header: раз header
    // скрывается мгновенно, отступ тоже переключается без анимации.
    val statusBarsTopInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val contentTopInset = if ((!showHeader || !headerVisible.value) && !contentDrawsBehindStatusBar) {
        statusBarsTopInset
    } else {
        0.dp
    }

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
                            GlobalToastOverlay(
                                text = toastMessage,
                                modifier = Modifier.padding(
                                    bottom = MobileBottomBarDefaults.contentBottomPadding,
                                ),
                            )
                            if (showHeader && (keepHeaderVisible || headerVisible.value || isSearchFocusRequested)) {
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
                            if (showHeader && (keepHeaderVisible || headerVisible.value)) {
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
                visible = isVisible && !(isFloatingBar && isImeVisible),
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
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (isFloatingBar) {
                            MobileFloatingNavigationBar(
                                selectedDestination = selectedDestination,
                                menuItems = menuItems,
                                upFocusRequester = bottomBarUpFocusRequester,
                                onDestinationSelected = onDestinationSelected,
                                modifier = Modifier.align(Alignment.BottomCenter),
                            )
                            if (searchFabEnabled) {
                                val fabIcon = if (catalogFabEnabled) Icons.Default.Shuffle else Icons.Default.Search
                                val fabDescription = stringResource(
                                    if (catalogFabEnabled) {
                                        Res.string.main_header_random_anime
                                    } else {
                                        Res.string.main_header_search
                                    },
                                )
                                FloatingActionButton(
                                    onClick = if (catalogFabEnabled) onCatalogRandomSelected else onSearchSelected,
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .navigationBarsPadding()
                                        .padding(
                                            end = 16.dp,
                                            bottom = MobileBottomBarDefaults.BarHeight + 8.dp,
                                        )
                                        .testTag("main_navigation_fab"),
                                    shape = CircleShape,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ) {
                                    Icon(
                                        fabIcon,
                                        contentDescription = fabDescription,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            }
                        } else {
                            MobileMainNavigationBar(
                                selectedDestination = selectedDestination,
                                menuItems = menuItems,
                                containerColor = navigationSurface,
                                upFocusRequester = bottomBarUpFocusRequester,
                                classicStyle = classicBottomBar,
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
            if (showSeasonalOverlay) SeasonalOverlay()
        }
    }
}

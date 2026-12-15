package su.afk.yummy.tv.feature.main.mobile.view

import su.afk.yummy.tv.core.designsystem.seasonal.seasonalNavigationBarItemColors
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import su.afk.yummy.tv.core.designsystem.mobile.input.clickablePointer
import su.afk.yummy.tv.core.designsystem.onboarding.onboardingTarget
import su.afk.yummy.tv.core.designsystem.seasonal.SeasonalBarDecoration
import su.afk.yummy.tv.core.model.settings.MobileTabSwitchStyle
import su.afk.yummy.tv.feature.main.mobile.model.MobileMenuItem
import su.afk.yummy.tv.feature.main.mobile.utils.mobileMainTabTargetId
import su.afk.yummy.tv.feature.main.presentation.R

@Composable
internal fun <T> MobileMainNavigationBar(
    selectedDestination: T,
    menuItems: List<MobileMenuItem<T>>,
    containerColor: Color,
    upFocusRequester: FocusRequester?,
    classicStyle: Boolean = false,
    tabSwitchStyle: MobileTabSwitchStyle = MobileTabSwitchStyle.EXPAND,
    searchFabEnabled: Boolean = true,
    catalogFabEnabled: Boolean = false,
    onSearchSelected: () -> Unit,
    onCatalogRandomSelected: () -> Unit = {},
    onDestinationSelected: (T) -> Unit,
) {
    val orderedItems = remember(menuItems) { menuItems }
    val isClassic = classicStyle
    // Если экран не является вкладкой (например, CATALOG), ставим drag state в центр:
    // это не выбирает вкладку, но позволяет свайпать в обе стороны.
    val selectedItemIndex = orderedItems.indexOfFirst { it.destination == selectedDestination }
        .takeIf { it >= 0 } ?: (orderedItems.size / 2)
    val hasSelectedDestination = orderedItems.any { it.destination == selectedDestination }
    val dragState = remember(selectedDestination, orderedItems) {
        AnchoredDraggableState(initialValue = selectedItemIndex)
    }

    // Keep anchors tied to the measured navigation surface. The action tile is a
    // real slot in the classic bar, but never a destination in the swipe sequence.
    val dragModifier = Modifier
        .onSizeChanged { measuredSize ->
            val destinationCount = orderedItems.size
            if (destinationCount > 0 && measuredSize.width > 0) {
                val slotCount = destinationCount + if (isClassic && searchFabEnabled) 1 else 0
                val anchors = DraggableAnchors {
                    orderedItems.indices.forEach { index ->
                        val anchor = measuredSize.width.toFloat() *
                            (index + 0.5f) / slotCount.coerceAtLeast(1)
                        index at anchor
                    }
                }
                dragState.updateAnchors(anchors)
            }
        }
        .anchoredDraggable(
            state = dragState,
            orientation = Orientation.Horizontal,
        )

    // Игнорируем начальное значение drag state после открытия экрана/внешней навигации.
    // Это важно для CATALOG: он не является вкладкой, поэтому fallback-индекс 0 не должен
    // превращаться в автоматический переход на «Расписание». После первого settle реальные
    // свайпы работают и с экрана поиска.
    val hasObservedInitialSettle = remember(dragState) { mutableStateOf(false) }
    LaunchedEffect(dragState, dragState.settledValue) {
        if (!hasObservedInitialSettle.value) {
            hasObservedInitialSettle.value = true
            return@LaunchedEffect
        }
        if (orderedItems.isNotEmpty()) {
            val settledIndex = dragState.settledValue.coerceIn(0, orderedItems.lastIndex)
            val settledDestination = orderedItems.getOrNull(settledIndex)?.destination
            if (settledDestination != null && settledDestination != selectedDestination) {
                onDestinationSelected(settledDestination)
            }
        }
    }

    val actionEnabled = searchFabEnabled

    // Доля ширины, занятая активной вкладкой: сезонный декор бара (котёл и т.п.) смещается
    // в свободный просвет и не перекрывает выделенный пункт.
    val seasonalAvoidFraction = if (hasSelectedDestination && orderedItems.isNotEmpty()) {
        (dragState.currentValue.coerceIn(0, orderedItems.lastIndex) + 0.5f) / orderedItems.size
    } else {
        null
    }

    val onAction = {
        if (catalogFabEnabled) onCatalogRandomSelected() else onSearchSelected()
    }
    val actionIcon = if (catalogFabEnabled) Icons.Default.Shuffle else Icons.Default.Search
    val actionDescription = stringResource(
        if (catalogFabEnabled) R.string.main_header_random_anime else R.string.main_header_search,
    )


    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(
                start = if (isClassic) 0.dp else 8.dp,
                end = if (isClassic) 0.dp else 8.dp,
                bottom = if (isClassic) 0.dp else 8.dp,
            ),
    ) {
        if (isClassic) {
            Surface(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(80.dp),
                color = containerColor,
                contentColor = MaterialTheme.colorScheme.onSurface,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
            ) {
                NavigationBar(
                    modifier = Modifier.fillMaxSize().then(dragModifier),
                    containerColor = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    tonalElevation = 0.dp,
                    windowInsets = WindowInsets(0.dp),
                ) {
                    val itemColors = seasonalNavigationBarItemColors()
                    orderedItems.forEachIndexed { index, item ->
                        val selected = hasSelectedDestination && index == dragState.currentValue.coerceIn(0, orderedItems.lastIndex)
                        NavigationBarItem(
                            modifier = Modifier
                                .testTag("main_tab")
                                .onboardingTarget(mobileMainTabTargetId(item.destination))
                                .clickablePointer()
                                .focusProperties {
                                    upFocusRequester?.takeIf { selected }?.let { up = it }
                                },
                            selected = selected,
                            colors = itemColors,
                            onClick = { onDestinationSelected(item.destination) },
                            icon = { MobileMainNavigationIcon(item, selected) },
                            label = {
                                Text(
                                    item.label,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            alwaysShowLabel = true,
                        )
                    }

                    if (actionEnabled && isClassic) {
                        NavigationBarItem(
                            modifier = Modifier.testTag("main_navigation_action"),
                            selected = false,
                            onClick = onAction,
                            colors = itemColors,
                            icon = {
                                Surface(
                                    modifier = Modifier.size(40.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(actionIcon, contentDescription = actionDescription, modifier = Modifier.size(24.dp))
                                    }
                                }
                            },
                            label = {
                                Text(
                                    if (catalogFabEnabled) "Рандом" else "Поиск",
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            alwaysShowLabel = true,
                        )
                    }
                }
            }

        } else if (tabSwitchStyle == MobileTabSwitchStyle.PILL) {
            Row(
                modifier = Modifier.align(Alignment.BottomCenter),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box {
                    MobilePillNavigationBarContent(
                        orderedItems = orderedItems,
                        hasSelectedDestination = hasSelectedDestination,
                        dragState = dragState,
                        dragModifier = dragModifier,
                        upFocusRequester = upFocusRequester,
                        onDestinationSelected = onDestinationSelected,
                    )
                    SeasonalBarDecoration(
                        Modifier.align(Alignment.TopCenter),
                        edgeInset = 18.dp,
                        avoidFraction = seasonalAvoidFraction,
                    )
                }

                if (actionEnabled) {
                    FloatingActionButton(
                        onClick = onAction,
                        modifier = Modifier.size(56.dp),
                        shape = CircleShape,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ) {
                        Icon(actionIcon, contentDescription = actionDescription, modifier = Modifier.size(24.dp))
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.align(Alignment.BottomCenter),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box {
                    Surface(
                        modifier = Modifier.height(64.dp).then(dragModifier),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        tonalElevation = 0.dp,
                        shadowElevation = 2.dp,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            orderedItems.forEachIndexed { index, item ->
                                val selected = hasSelectedDestination && index == dragState.currentValue.coerceIn(0, orderedItems.lastIndex)
                                val itemShape = CircleShape
                                Box(
                                    modifier = Modifier
                                        .then(
                                            if (selected) Modifier
                                                .height(48.dp)
                                                .background(MaterialTheme.colorScheme.secondaryContainer, itemShape)
                                                .clickable { onDestinationSelected(item.destination) }
                                                .padding(horizontal = 10.dp)
                                            else Modifier
                                                .size(48.dp)
                                                .background(Color.Transparent, itemShape)
                                                .clickable { onDestinationSelected(item.destination) },
                                        )
                                        .onboardingTarget(mobileMainTabTargetId(item.destination))
                                        .testTag("main_tab")
                                        .focusProperties {
                                            upFocusRequester?.takeIf { selected }?.let { up = it }
                                        }
                                        .animateContentSize(animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        val iconScale by animateFloatAsState(
                                            targetValue = if (selected && tabSwitchStyle == MobileTabSwitchStyle.POP) 1.15f else 1f,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                stiffness = Spring.StiffnessMedium,
                                            ),
                                            label = "tab icon scale",
                                        )
                                        Box(
                                            modifier = Modifier.graphicsLayer {
                                                scaleX = iconScale
                                                scaleY = iconScale
                                            },
                                        ) {
                                            MobileMainNavigationIcon(item, selected)
                                        }
                                        AnimatedVisibility(
                                            visible = selected,
                                            enter = fadeIn(animationSpec = tween(160)),
                                            exit = fadeOut(animationSpec = tween(120)),
                                        ) {
                                            Text(
                                                text = item.label,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Clip,
                                                fontSize = 12.sp,
                                                lineHeight = 16.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    SeasonalBarDecoration(
                        Modifier.align(Alignment.TopCenter),
                        edgeInset = 18.dp,
                        avoidFraction = seasonalAvoidFraction,
                    )
                }

                if (actionEnabled) {
                    FloatingActionButton(
                        onClick = onAction,
                        modifier = Modifier.size(56.dp),
                        shape = CircleShape,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ) {
                        Icon(actionIcon, contentDescription = actionDescription, modifier = Modifier.size(24.dp))
                    }
                }
            }
        }

        if (isClassic) {
            SeasonalBarDecoration(
                Modifier.align(Alignment.TopCenter),
                avoidFraction = seasonalAvoidFraction,
            )
        }
    }
}

/**
 * Вариант панели «Пилюля»: все вкладки занимают равные слоты, а индикатор-пилюля
 * с пружинной анимацией переезжает под выбранную. Подпись видна только у выбранной
 * вкладки и появляется проявлением, не меняя ширину слота.
 */
@Composable
private fun <T> MobilePillNavigationBarContent(
    orderedItems: List<MobileMenuItem<T>>,
    hasSelectedDestination: Boolean,
    dragState: AnchoredDraggableState<Int>,
    dragModifier: Modifier,
    upFocusRequester: FocusRequester?,
    onDestinationSelected: (T) -> Unit,
) {
    val density = LocalDensity.current
    var rowWidthPx by remember { mutableStateOf(0) }
    val slotWidth = with(density) {
        (rowWidthPx / orderedItems.size.coerceAtLeast(1)).toDp()
    }
    val selectedIndex = if (orderedItems.isEmpty()) {
        0
    } else {
        dragState.currentValue.coerceIn(0, orderedItems.lastIndex)
    }
    val showPill = hasSelectedDestination && orderedItems.isNotEmpty()
    val pillOffset by animateDpAsState(
        targetValue = if (showPill) slotWidth * selectedIndex else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "tab pill offset",
    )
    Surface(
        modifier = Modifier
            .height(64.dp)
            .then(dragModifier)
            .onSizeChanged { rowWidthPx = it.width },
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
        shadowElevation = 2.dp,
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 8.dp)) {
            if (showPill) {
                Box(
                    modifier = Modifier
                        .offset(x = pillOffset)
                        .width(slotWidth)
                        .height(48.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                )
            }
            Row(modifier = Modifier.fillMaxSize()) {
                orderedItems.forEachIndexed { index, item ->
                    val selected = showPill && index == selectedIndex
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .onboardingTarget(mobileMainTabTargetId(item.destination))
                            .testTag("main_tab")
                            .focusProperties {
                                upFocusRequester?.takeIf { selected }?.let { up = it }
                            }
                            .clickable { onDestinationSelected(item.destination) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            MobileMainNavigationIcon(item, selected)
                            AnimatedVisibility(
                                visible = selected,
                                enter = fadeIn(animationSpec = tween(160)),
                                exit = fadeOut(animationSpec = tween(120)),
                            ) {
                                Text(
                                    text = item.label,
                                    modifier = Modifier
                                        .padding(start = 2.dp)
                                        .widthIn(max = (slotWidth - 44.dp).coerceAtLeast(0.dp)),
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

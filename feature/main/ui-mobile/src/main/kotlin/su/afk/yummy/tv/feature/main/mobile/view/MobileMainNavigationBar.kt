package su.afk.yummy.tv.feature.main.mobile.view

import su.afk.yummy.tv.core.designsystem.seasonal.seasonalNavigationBarItemColors
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import su.afk.yummy.tv.core.designsystem.mobile.input.clickablePointer
import su.afk.yummy.tv.core.designsystem.onboarding.onboardingTarget
import su.afk.yummy.tv.core.designsystem.seasonal.SeasonalBarDecoration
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

    val density = LocalDensity.current
    val selectedLabelStyle = MaterialTheme.typography.labelLarge.copy(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold,
    )
    val textMeasurer = rememberTextMeasurer()
    val selectedLabelWidthPx = if (hasSelectedDestination) {
        textMeasurer.measure(
            orderedItems.getOrNull(selectedItemIndex)?.label.orEmpty(),
            style = selectedLabelStyle,
            maxLines = 1,
            softWrap = false,
        ).size.width.toFloat()
    } else 0f

    // Keep the original floating capsule + separate FAB. Only its slot sizing is
    // adaptive: the active label gets its measured width, icon-only slots yield space.
    val dragModifier = Modifier
        .onSizeChanged { measuredSize ->
            val destinationCount = orderedItems.size
            if (destinationCount > 0 && measuredSize.width > 0) {
                if (isClassic) {
                    val slotCount = destinationCount + if (searchFabEnabled) 1 else 0
                    val anchors = DraggableAnchors {
                        orderedItems.indices.forEach { index ->
                            (index at (measuredSize.width.toFloat() *
                                (index + 0.5f) / slotCount.coerceAtLeast(1)))
                        }
                    }
                    dragState.updateAnchors(anchors)
                    return@onSizeChanged
                }
                val innerWidth = with(density) {
                    measuredSize.width.toDp() - 12.dp - 2.dp * (destinationCount - 1)
                }.coerceAtLeast(1.dp).let { with(density) { it.toPx() } }
                val minimumOtherSlot = with(density) { 40.dp.toPx() }
                val selectedWidth = if (!hasSelectedDestination) {
                    innerWidth / destinationCount
                } else if (destinationCount == 1) {
                    innerWidth
                } else {
                    (selectedLabelWidthPx + with(density) { 50.dp.toPx() })
                        .coerceAtMost((innerWidth - minimumOtherSlot * (destinationCount - 1)).coerceAtLeast(1f))
                }
                val otherWidth = if (destinationCount == 1) 0f
                    else (innerWidth - selectedWidth) / (destinationCount - 1)
                val anchors = DraggableAnchors {
                    orderedItems.indices.forEach { index ->
                        val center = when {
                            destinationCount == 1 -> 6.dp.toPx() + innerWidth / 2f
                            index < selectedItemIndex ->
                                6.dp.toPx() + otherWidth * (index + 0.5f) + 2.dp.toPx() * index
                            index == selectedItemIndex ->
                                6.dp.toPx() + otherWidth * selectedItemIndex +
                                    2.dp.toPx() * selectedItemIndex + selectedWidth / 2f
                            else ->
                                6.dp.toPx() + selectedWidth +
                                    otherWidth * (index - selectedItemIndex - 0.5f) +
                                    2.dp.toPx() * index
                        }
                        index at center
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

        } else {
            BoxWithConstraints(modifier = Modifier.align(Alignment.BottomCenter)) {
                val actionSpace = if (actionEnabled) 66.dp else 0.dp
                val navAvailableWidth = (maxWidth - actionSpace).coerceAtLeast(0.dp)
                val selectedIndex = dragState.currentValue.coerceIn(0, (orderedItems.size - 1).coerceAtLeast(0))
                val hasSelection = hasSelectedDestination && orderedItems.isNotEmpty()
                val labelWidth = with(density) { selectedLabelWidthPx.toDp() }
                val desiredSelectedWidth = if (hasSelection) labelWidth + 50.dp else 48.dp
                val gapsWidth = 2.dp * (orderedItems.size - 1).coerceAtLeast(0)
                val minimumOtherWidth = 40.dp
                val otherSlotWidth = if (orderedItems.size > 1) {
                    ((navAvailableWidth - 12.dp - gapsWidth - desiredSelectedWidth) /
                        (orderedItems.size - 1)).coerceIn(minimumOtherWidth, 48.dp)
                } else 48.dp
                val maxSelectedWidth = (navAvailableWidth - 12.dp - gapsWidth -
                    otherSlotWidth * (orderedItems.size - 1).coerceAtLeast(0)).coerceAtLeast(48.dp)
                val selectedSlotWidth = if (hasSelection) {
                    desiredSelectedWidth.coerceAtMost(maxSelectedWidth)
                } else {
                    48.dp
                }
                val surfaceWidth = if (orderedItems.isEmpty()) 0.dp else
                    (selectedSlotWidth + otherSlotWidth * (orderedItems.size - 1).coerceAtLeast(0) +
                        12.dp + gapsWidth).coerceAtMost(navAvailableWidth)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        modifier = Modifier
                            .width(surfaceWidth)
                            .height(64.dp)
                            .testTag("main_navigation_pill")
                            .then(dragModifier),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        tonalElevation = 0.dp,
                        shadowElevation = 2.dp,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            orderedItems.forEachIndexed { index, item ->
                                val selected = hasSelection && index == selectedIndex
                                Box(
                                    modifier = Modifier
                                        .width(if (selected) selectedSlotWidth else otherSlotWidth)
                                        .height(48.dp)
                                        .then(
                                            if (selected) Modifier.background(
                                                MaterialTheme.colorScheme.secondaryContainer,
                                                CircleShape,
                                            ) else Modifier.background(Color.Transparent, CircleShape),
                                        )
                                        .clickable { onDestinationSelected(item.destination) }
                                        .onboardingTarget(mobileMainTabTargetId(item.destination))
                                        .testTag("main_tab")
                                        .focusProperties {
                                            upFocusRequester?.takeIf { selected }?.let { up = it }
                                        }
                                        .animateContentSize(animationSpec = tween(280, easing = FastOutSlowInEasing)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        MobileMainNavigationIcon(item, selected)
                                        AnimatedVisibility(
                                            visible = selected,
                                            enter = fadeIn(animationSpec = tween(160)),
                                            exit = fadeOut(animationSpec = tween(120)),
                                        ) {
                                            Text(
                                                text = item.label,
                                                modifier = Modifier.widthIn(max = (selectedSlotWidth - 50.dp).coerceAtLeast(0.dp)),
                                                style = selectedLabelStyle,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (actionEnabled) {
                        FloatingActionButton(
                            onClick = onAction,
                            modifier = Modifier.size(56.dp).testTag("main_navigation_fab"),
                            shape = CircleShape,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ) {
                            Icon(actionIcon, contentDescription = actionDescription, modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }
        }

        if (isClassic) SeasonalBarDecoration(Modifier.align(Alignment.TopCenter))
    }
}

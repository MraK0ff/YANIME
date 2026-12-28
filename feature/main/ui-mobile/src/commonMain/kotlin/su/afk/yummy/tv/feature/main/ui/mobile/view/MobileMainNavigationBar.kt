package su.afk.yummy.tv.feature.main.ui.mobile.view

import su.afk.yummy.tv.core.designsystem.seasonal.seasonalNavigationBarItemColors
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import su.afk.yummy.tv.core.designsystem.mobile.input.clickablePointer
import su.afk.yummy.tv.core.designsystem.onboarding.onboardingTarget
import su.afk.yummy.tv.feature.main.ui.mobile.utils.mobileMainTabTargetId
import su.afk.yummy.tv.core.designsystem.seasonal.SeasonalBarDecoration
import su.afk.yummy.tv.core.model.settings.MobileNavigationBarStyle
import su.afk.yummy.tv.feature.main.ui.mobile.model.MobileMenuItem
import su.afk.yummy.tv.feature.main.resources.Res
import su.afk.yummy.tv.feature.main.resources.main_header_random_anime
import su.afk.yummy.tv.feature.main.resources.main_header_search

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
    val density = LocalDensity.current
    // У капсулы контентные слоты уже на 6 dp уже самой панели: якоря свайпа считаем
    // по видимым центрам вкладок, чтобы пилюля точно следовала за пальцем.
    val contentInsetPx = if (isClassic) 0f else with(density) { 6.dp.toPx() }
    // Если экран не является вкладкой (например, CATALOG), ставим drag state в центр:
    // это не выбирает вкладку, но позволяет свайпать в обе стороны.
    val selectedItemIndex = orderedItems.indexOfFirst { it.destination == selectedDestination }
        .takeIf { it >= 0 } ?: (orderedItems.size / 2)
    val hasSelectedDestination = orderedItems.any { it.destination == selectedDestination }
    val dragState = remember(selectedDestination, orderedItems) {
        AnchoredDraggableState(initialValue = selectedItemIndex)
    }

    // Give the selected destination enough room for its complete label.
    // Remaining destinations share the rest of the pill evenly.
    val selectedLabel = orderedItems.getOrNull(selectedItemIndex)?.label.orEmpty()
    val selectedLabelStyle = MaterialTheme.typography.labelLarge.copy(
        fontSize = 11.sp,
        lineHeight = 15.sp,
        fontWeight = FontWeight.SemiBold,
    )
    val textMeasurer = rememberTextMeasurer()
    val selectedLabelWidthPx = textMeasurer.measure(
        selectedLabel,
        style = selectedLabelStyle,
        maxLines = 1,
        softWrap = false,
    ).size.width.toFloat()

    val dragModifier = Modifier
        .onSizeChanged { measuredSize ->
            val destinationCount = orderedItems.size
            if (destinationCount > 0 && measuredSize.width > 0) {
                val innerWidth = (measuredSize.width - contentInsetPx * 2f).coerceAtLeast(1f)
                val minimumOtherSlot = with(density) { 32.dp.toPx() }
                val selectedWidth = if (!hasSelectedDestination) {
                    innerWidth / destinationCount
                } else if (destinationCount == 1) innerWidth else {
                    (selectedLabelWidthPx + with(density) { 38.dp.toPx() })
                        .coerceAtMost((innerWidth - minimumOtherSlot * (destinationCount - 1)).coerceAtLeast(1f))
                }
                val otherWidth = if (destinationCount == 1) 0f
                    else (innerWidth - selectedWidth) / (destinationCount - 1)
                val anchors = DraggableAnchors {
                    orderedItems.indices.forEach { index ->
                        val center = when {
                            destinationCount == 1 -> contentInsetPx + innerWidth / 2f
                            index < selectedItemIndex ->
                                contentInsetPx + otherWidth * (index + 0.5f)
                            index == selectedItemIndex ->
                                contentInsetPx + otherWidth * selectedItemIndex + selectedWidth / 2f
                            else ->
                                contentInsetPx + selectedWidth +
                                    otherWidth * (index - selectedItemIndex - 0.5f)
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
        if (catalogFabEnabled) Res.string.main_header_random_anime else Res.string.main_header_search,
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
                                Icon(actionIcon, contentDescription = actionDescription, modifier = Modifier.size(24.dp))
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
            Row(
                modifier = Modifier.align(Alignment.BottomCenter),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = if (actionEnabled) Alignment.Bottom else Alignment.CenterVertically,
            ) {
                // weight(1f): пилюля занимает всю ширину ряда и без этого вытесняла FAB за экран.
                Box(modifier = Modifier.weight(1f)) {
                    MobilePillNavigationBarContent(
                        orderedItems = orderedItems,
                        hasSelectedDestination = hasSelectedDestination,
                        selectedItemIndex = selectedItemIndex,
                        dragState = dragState,
                        dragModifier = dragModifier,
                        contentInsetPx = contentInsetPx,
                        upFocusRequester = upFocusRequester,
                        onDestinationSelected = onDestinationSelected,
                    )
                    SeasonalBarDecoration(
                        Modifier.align(Alignment.TopCenter),
                        edgeInset = 18.dp,
                        avoidFraction = seasonalAvoidFraction,
                        cornerRadius = 24.dp,
                    )
                }

                if (actionEnabled) {
                    FloatingActionButton(
                        onClick = onAction,
                        modifier = Modifier.size(56.dp).align(Alignment.Bottom).testTag("main_navigation_fab"),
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
 * Панель «Пилюля»: все вкладки занимают равные слоты, а индикатор-пилюля стоит
 * точно под пальцем во время свайпа и замирает на выбранной вкладке. Подпись видна
 * только у выбранной вкладки и появляется проявлением, не меняя ширину слота.
 */
@Composable
private fun <T> MobilePillNavigationBarContent(
    orderedItems: List<MobileMenuItem<T>>,
    hasSelectedDestination: Boolean,
    selectedItemIndex: Int,
    dragState: AnchoredDraggableState<Int>,
    dragModifier: Modifier,
    contentInsetPx: Float,
    upFocusRequester: FocusRequester?,
    onDestinationSelected: (T) -> Unit,
) {
    val density = LocalDensity.current
    var barWidthPx by remember { mutableStateOf(0) }
    val selectedIndex = if (orderedItems.isEmpty()) 0 else
        selectedItemIndex.coerceIn(0, orderedItems.lastIndex)
    val selectedLabel = orderedItems.getOrNull(selectedIndex)?.label.orEmpty()
    val selectedLabelStyle = MaterialTheme.typography.labelLarge.copy(
        fontSize = 11.sp,
        lineHeight = 15.sp,
        fontWeight = FontWeight.SemiBold,
    )
    val textMeasurer = rememberTextMeasurer()
    val selectedLabelWidthPx = textMeasurer.measure(
        selectedLabel,
        style = selectedLabelStyle,
        maxLines = 1,
        softWrap = false,
    ).size.width.toFloat()
    val innerWidthPx = (barWidthPx - contentInsetPx * 2f).coerceAtLeast(1f)
    val minimumOtherSlotPx = with(density) { 32.dp.toPx() }
    val selectedSlotWidthPx = if (!hasSelectedDestination) {
        innerWidthPx / orderedItems.size.coerceAtLeast(1)
    } else if (orderedItems.size <= 1) {
        innerWidthPx
    } else {
        (selectedLabelWidthPx + with(density) { 38.dp.toPx() })
            .coerceAtMost((innerWidthPx - minimumOtherSlotPx * (orderedItems.size - 1)).coerceAtLeast(1f))
    }
    val selectedSlotWidth = with(density) { selectedSlotWidthPx.toDp() }
    val showPill = hasSelectedDestination && orderedItems.isNotEmpty() && barWidthPx > 0

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .onSizeChanged { barWidthPx = it.width },
    ) {
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(64.dp)
                .testTag("main_navigation_pill")
                .then(dragModifier)
                .onSizeChanged { barWidthPx = it.width },
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            tonalElevation = 0.dp,
            shadowElevation = 2.dp,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
            ) {
                if (showPill) {
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (dragState.offset - selectedSlotWidthPx / 2f).roundToInt(),
                                    0,
                                )
                            }
                            .width(selectedSlotWidth)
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
                                .then(if (selected) Modifier.width(selectedSlotWidth) else Modifier.weight(1f))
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
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                MobileMainNavigationIcon(item, selected)
                                AnimatedVisibility(
                                    visible = selected,
                                    enter = fadeIn(animationSpec = tween(260, easing = FastOutSlowInEasing)) +
                                        expandHorizontally(
                                            animationSpec = tween(260, easing = FastOutSlowInEasing),
                                            expandFrom = Alignment.Start,
                                        ),
                                    exit = fadeOut(animationSpec = tween(220, easing = FastOutSlowInEasing)) +
                                        shrinkHorizontally(
                                            animationSpec = tween(220, easing = FastOutSlowInEasing),
                                            shrinkTowards = Alignment.Start,
                                        ),
                                ) {
                                    Text(
                                        text = item.label,
                                        modifier = Modifier.padding(start = 2.dp),
                                        style = selectedLabelStyle,
                                        maxLines = 1,
                                        softWrap = false,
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
}

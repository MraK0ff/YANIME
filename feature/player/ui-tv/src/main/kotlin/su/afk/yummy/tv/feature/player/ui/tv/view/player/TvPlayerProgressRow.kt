package su.afk.yummy.tv.feature.player.ui.tv.view.player

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.core.model.settings.PlayerTimeDisplayMode
import su.afk.yummy.tv.core.model.settings.PlayerTimeDisplaySettings
import su.afk.yummy.tv.core.utils.formatting.millisToClockTime
import su.afk.yummy.tv.feature.player.ui.common.android.utils.openingRange
import su.afk.yummy.tv.feature.player.ui.common.android.view.bufferedTrackOverlay
import su.afk.yummy.tv.feature.player.ui.common.android.utils.TV_SLIDER_SCRUB_STEP_MS

@Composable
internal fun TvPlayerProgressRow(
    wantsPlay: Boolean,
    displayTime: Long,
    duration: Long,
    timeDisplaySettings: PlayerTimeDisplaySettings,
    isSeeking: Boolean,
    seekProgress: Float,
    bufferedProgress: Float,
    currentPosition: Long,
    openingStartMs: Long?,
    openingEndMs: Long?,
    playFocusRequester: FocusRequester,
    playUpFocusRequester: FocusRequester?,
    progressFocusRequester: FocusRequester,
    progressDownFocusRequester: FocusRequester,
    onPlayPause: () -> Unit,
    onSeekChange: (Float) -> Unit,
    onSeekFinished: () -> Unit,
    onInteraction: () -> Unit,
    selectedPlaybackSpeed: Float = 1f,
) {
    var sliderJustFocused by remember { mutableStateOf(false) }
    var sliderFocused by remember { mutableStateOf(false) }

    val showElapsed = timeDisplaySettings.elapsed != PlayerTimeDisplayMode.NEVER
    val showDuration = timeDisplaySettings.duration != PlayerTimeDisplayMode.NEVER
    val elapsedText = displayTime.millisToClockTime()
    val durationText = duration.millisToClockTime()

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TvControlButton(
            onClick = { onPlayPause(); onInteraction() },
            onFocused = onInteraction,
            focusRequester = playFocusRequester,
            modifier = Modifier.focusProperties {
                if (playUpFocusRequester != null) up = playUpFocusRequester
                down = progressFocusRequester
            },
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        ) { color ->
            Icon(
                imageVector = if (wantsPlay) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(26.dp),
            )
        }
        if (showElapsed && !timeDisplaySettings.separateTimecodes) {
            Text(
                text = if (showDuration) "$elapsedText / $durationText" else elapsedText,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
            )
        } else if (showElapsed) {
            Text(
                text = elapsedText,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
            )
        } else if (showDuration && !timeDisplaySettings.separateTimecodes) {
            Text(
                text = durationText,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
            )
        }
        PlayerBufferedSlider(
            isPlaying = wantsPlay,
            selectedPlaybackSpeed = selectedPlaybackSpeed,
            value = when {
                isSeeking -> seekProgress
                duration > 0 -> currentPosition.toFloat() / duration
                else -> 0f
            },
            bufferedProgress = bufferedProgress,
            openingRange = openingRange(openingStartMs, openingEndMs, duration),
            onValueChange = { v ->
                if (sliderJustFocused) {
                    sliderJustFocused = false
                } else {
                    onSeekChange(v)
                    onInteraction()
                }
            },
            onValueChangeFinished = onSeekFinished,
            focused = sliderFocused,
            modifier = Modifier
                .weight(1f)
                .focusRequester(progressFocusRequester)
                .focusProperties {
                    up = playFocusRequester
                    down = progressDownFocusRequester
                }
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown) {
                        when (event.key) {
                            // Плавный scrub: сдвигаем ползунок на фиксированный шаг времени,
                            // живой предпросмотр и фиксация позиции — в родителе.
                            Key.DirectionLeft, Key.DirectionRight -> {
                                val base = if (isSeeking) {
                                    seekProgress
                                } else if (duration > 0) {
                                    currentPosition.toFloat() / duration
                                } else {
                                    0f
                                }.coerceIn(0f, 1f)
                                val step = if (duration > 0) {
                                    (TV_SLIDER_SCRUB_STEP_MS.toFloat() / duration)
                                        .coerceIn(0.005f, 0.2f)
                                } else {
                                    0.01f
                                }
                                val next = if (event.key == Key.DirectionLeft) {
                                    base - step
                                } else {
                                    base + step
                                }.coerceIn(0f, 1f)
                                onSeekChange(next)
                                onInteraction()
                                return@onPreviewKeyEvent true
                            }
                            else -> Unit
                        }
                    }
                    when (event.key) {
                        Key.DirectionUp -> {
                            when (event.type) {
                                KeyEventType.KeyDown -> playFocusRequester.requestFocus()
                                KeyEventType.KeyUp -> Unit
                                else -> return@onPreviewKeyEvent false
                            }
                            true
                        }
                        Key.DirectionDown -> {
                            when (event.type) {
                                KeyEventType.KeyDown -> progressDownFocusRequester.requestFocus()
                                KeyEventType.KeyUp -> Unit
                                else -> return@onPreviewKeyEvent false
                            }
                            true
                        }
                        else -> false
                    }
                }
                .onFocusChanged {
                    sliderFocused = it.isFocused
                    if (it.isFocused) sliderJustFocused = true
                },
        )
        if (showDuration && timeDisplaySettings.separateTimecodes) {
            Text(
                text = durationText,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
            )
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
private fun PlayerBufferedSlider(
    isPlaying: Boolean,
    selectedPlaybackSpeed: Float,
    value: Float,
    bufferedProgress: Float,
    openingRange: ClosedFloatingPointRange<Float>?,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    focused: Boolean,
    modifier: Modifier = Modifier,
) {
    val activeProgress = value.coerceIn(0f, 1f)
    val buffered = bufferedProgress.coerceIn(activeProgress, 1f)
    val focusedColor = MaterialTheme.colorScheme.primary
    val sliderColor by animateColorAsState(
        targetValue = focusedColor,
        animationSpec = tween(TV_PLAYER_FOCUS_ANIMATION_DURATION_MS),
        label = "tvPlayerProgressColor",
    )
    val bufferedColor by animateColorAsState(
        targetValue = focusedColor.copy(alpha = if (focused) 0.62f else 0.42f),
        animationSpec = tween(TV_PLAYER_FOCUS_ANIMATION_DURATION_MS),
        label = "tvPlayerBufferedProgressColor",
    )
    val inactiveTrackColor by animateColorAsState(
        targetValue = Color.White.copy(alpha = if (focused) 0.26f else 0.20f),
        animationSpec = tween(TV_PLAYER_FOCUS_ANIMATION_DURATION_MS),
        label = "tvPlayerInactiveProgressColor",
    )
    val colors = SliderDefaults.colors(
        thumbColor = sliderColor,
        activeTrackColor = sliderColor,
        inactiveTrackColor = inactiveTrackColor,
        activeTickColor = Color.Transparent,
        inactiveTickColor = Color.Transparent,
    )
    val sliderState = remember { SliderState(value = activeProgress) }
    sliderState.value = activeProgress
    Slider(
        state = sliderState,
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        modifier = modifier,
        colors = colors,
        // Keep the thumb hidden; played and future progress use separate vertical lanes.
        thumb = {},
        track = { state ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp),
            ) {
                Canvas(Modifier.matchParentSize()) {
                    val centerY = size.height / 2f
                    // Просмотренная волна и непросмотренная дорожка должны иметь одну ось.
                    // LinearWavyProgressIndicator смещён на -5.dp ниже, поэтому rail тоже
                    // располагаем на этой же высоте, а не поднимаем волну отдельно.
                    val futureTrackY = centerY - 5.dp.toPx()
                    val playedX = size.width * state.value.coerceIn(0f, 1f)
                    val bufferedX = size.width * buffered
                    drawLine(
                        color = inactiveTrackColor,
                        start = Offset(playedX, futureTrackY),
                        end = Offset(size.width, futureTrackY),
                        strokeWidth = 3.dp.toPx(),
                        cap = androidx.compose.ui.graphics.StrokeCap.Round,
                    )
                    if (bufferedX > playedX) {
                        drawLine(
                            color = bufferedColor,
                            start = Offset(playedX, futureTrackY),
                            end = Offset(bufferedX, futureTrackY),
                            strokeWidth = 3.dp.toPx(),
                            cap = androidx.compose.ui.graphics.StrokeCap.Round,
                        )
                    }
                    openingRange?.let { range ->
                        val markerColor = focusedColor.copy(alpha = 0.95f)
                        val markerHalfHeight = 5.dp.toPx()
                        val startX = size.width * range.start.coerceIn(0f, 1f)
                        val endX = size.width * range.endInclusive.coerceIn(0f, 1f)
                        drawLine(
                            color = markerColor,
                            start = Offset(startX, futureTrackY - markerHalfHeight),
                            end = Offset(startX, futureTrackY + markerHalfHeight),
                            strokeWidth = 2.dp.toPx(),
                        )
                        drawLine(
                            color = markerColor,
                            start = Offset(endX, futureTrackY - markerHalfHeight),
                            end = Offset(endX, futureTrackY + markerHalfHeight),
                            strokeWidth = 2.dp.toPx(),
                        )
                    }
                }
                LinearWavyProgressIndicator(
                    progress = { state.value.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().align(Alignment.CenterStart).offset(y = (-5).dp),
                    color = sliderColor,
                    trackColor = Color.Transparent,
                    gapSize = 0.dp,
                    stopSize = 0.dp,
                    amplitude = { 0.38f },
                    wavelength = 28.dp,
                    waveSpeed = if (isPlaying) {
                        6.dp * selectedPlaybackSpeed.coerceIn(0.25f, 3f)
                    } else {
                        0.dp
                    },
                )
            }
        },
    )
}

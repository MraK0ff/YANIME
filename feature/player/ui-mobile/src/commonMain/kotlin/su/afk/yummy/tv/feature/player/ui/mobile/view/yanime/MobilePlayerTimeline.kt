package su.afk.yummy.tv.feature.player.ui.mobile.view.yanime

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.core.utils.formatting.millisToClockTime
import su.afk.yummy.tv.feature.player.ui.mobile.view.mobilePlayerTimelinePlayedColor

/** Своя дорожка вместо Material Slider: тонкая линия, цвет темы, белый бегунок и буферизация. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MobilePlayerTimeline(
    progress: Float,
    bufferedProgress: Float,
    enabled: Boolean,
    duration: Long,
    onValueChange: (Float) -> Unit,
    onScrubStarted: () -> Unit,
    onValueChangeFinished: () -> Unit,
    isPlaying: Boolean,
    selectedPlaybackSpeed: Float,
    isSeeking: Boolean,
    modifier: Modifier = Modifier,
) {
    val playedColor = mobilePlayerTimelinePlayedColor(MaterialTheme.colorScheme.primary)
    val safeProgress = progress.coerceIn(0f, 1f)
    val safeBuffered = bufferedProgress.coerceIn(safeProgress, 1f)
    Box(
        modifier = modifier
            .height(32.dp)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(safeProgress, 0f..1f)
                if (enabled) setProgress { target ->
                    onValueChange(target.coerceIn(0f, 1f))
                    onValueChangeFinished()
                    true
                }
            }
            .pointerInput(enabled, onValueChange) {
                if (enabled) {
                    detectTapGestures { position ->
                        val fraction = (position.x / size.width.toFloat()).coerceIn(0f, 1f)
                        onValueChange(fraction)
                        onValueChangeFinished()
                    }
                }
            }
            .pointerInput(enabled, onValueChange, onValueChangeFinished) {
                if (enabled) {
                    detectDragGestures(
                        onDragStart = { position ->
                            onScrubStarted()
                            onValueChange((position.x / size.width.toFloat()).coerceIn(0f, 1f))
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            onValueChange((change.position.x / size.width.toFloat()).coerceIn(0f, 1f))
                        },
                        onDragEnd = onValueChangeFinished,
                        onDragCancel = onValueChangeFinished,
                    )
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        // Buffer rail remains distinct while the played segment is rendered by the
        // official Material 3 Expressive wavy indicator below.
        Canvas(Modifier.fillMaxWidth().height(32.dp)) {
            val centerY = size.height / 2f
            val trackStart = size.width * safeProgress
            val bufferEnd = size.width * safeBuffered
            drawLine(
                color = Color.White.copy(alpha = 0.20f),
                start = androidx.compose.ui.geometry.Offset(trackStart, centerY),
                end = androidx.compose.ui.geometry.Offset(size.width, centerY),
                strokeWidth = 3.dp.toPx(),
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
            )
            if (bufferEnd > trackStart) {
                drawLine(
                    color = Color.White.copy(alpha = 0.34f),
                    start = androidx.compose.ui.geometry.Offset(trackStart, centerY),
                    end = androidx.compose.ui.geometry.Offset(bufferEnd, centerY),
                    strokeWidth = 3.dp.toPx(),
                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                )
            }
        }
        if (isSeeking && duration > 0L) {
            Text(
                text = (duration * safeProgress).toLong().millisToClockTime(),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-24).dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.84f))
                    .padding(horizontal = 9.dp, vertical = 4.dp),
            )
        }
        LinearWavyProgressIndicator(
            progress = { safeProgress },
            modifier = Modifier.fillMaxWidth(),
            color = playedColor,
            trackColor = Color.Transparent,
            gapSize = 0.dp,
            stopSize = 0.dp,
            amplitude = { 0.38f },
            wavelength = 28.dp,
            // Keep the wave motion perceptually tied to playback speed.
            // Use the effective player rate (including temporary speed boost) and a calmer 1x baseline.
            // The wave advances linearly with playback: half speed = half motion, double = double.
            waveSpeed = if (isPlaying) (6.dp * selectedPlaybackSpeed.coerceIn(0.25f, 3f)) else 0.dp,
        )
    }
}

package su.afk.yummy.tv.feature.player.ui.mobile.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.core.model.settings.PlayerTimeDisplaySettings
import su.afk.yummy.tv.core.utils.formatting.millisToClockTime
import su.afk.yummy.tv.feature.player.ui.common.android.utils.openingRange
import su.afk.yummy.tv.feature.player.ui.common.android.view.bufferedTrackOverlay
import su.afk.yummy.tv.feature.player.ui.mobile.view.yanime.MobilePlayerTimeline

@Composable
internal fun MobilePlayerProgressRow(
    displayTime: Long,
    duration: Long,
    seekProgress: Float,
    bufferedProgress: Float,
    onSeekChange: (Float) -> Unit,
    onSeekStarted: () -> Unit,
    onSeekFinished: () -> Unit,
    seekEnabled: Boolean = true,
    videoWidthFraction: Float = 1f,
    videoBottomInset: Dp = 0.dp,
    timeDisplaySettings: PlayerTimeDisplaySettings = PlayerTimeDisplaySettings(),
    showRemainingTime: Boolean = false,
    onTimeCodeClick: () -> Unit = {},
    dubbingLabel: String = "",
    balancerLabel: String = "",
    onTrackSettings: () -> Unit = {},
    qualityLabel: String = "",
    selectedSpeed: Float = 1f,
    isSeeking: Boolean = false,
    isPlaying: Boolean,
    onQualityClick: () -> Unit = {},
    onSpeedClick: () -> Unit = {},
    onMoreActions: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    // Symmetric layout: timecode at the top, timeline below it, with matching outer spacing.
    Box(
        modifier = modifier
            .fillMaxWidth(videoWidthFraction.coerceIn(0.1f, 1f))
            .height(88.dp),
    ) {
        Box(
            modifier = Modifier.fillMaxSize().offset(y = -videoBottomInset).padding(horizontal = 20.dp),
        ) {
            MobilePlayerTimeline(
                progress = seekProgress.coerceIn(0f, 1f),
                bufferedProgress = bufferedProgress.coerceIn(seekProgress.coerceIn(0f, 1f), 1f),
                enabled = duration > 0L && seekEnabled,
                duration = duration,
                isPlaying = isPlaying,
                selectedPlaybackSpeed = selectedSpeed,
                isSeeking = isSeeking,
                onValueChange = onSeekChange,
                onScrubStarted = onSeekStarted,
                onValueChangeFinished = onSeekFinished,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp)
                    .fillMaxWidth()
                    .height(32.dp),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp)
                    .fillMaxWidth()
                    .height(32.dp),
            ) {
                val remaining = (duration - displayTime).coerceAtLeast(0L)
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .height(32.dp)
                        .clickable(role = Role.Button, onClick = onTimeCodeClick)
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (showRemainingTime) "-" + remaining.millisToClockTime().padStart(5, '0') else displayTime.millisToClockTime().padStart(5, '0'),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                    )
                    Text("/", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.58f))
                    Text(
                        text = duration.millisToClockTime().padStart(5, '0'),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.62f),
                    )
                }
                Row(
                    modifier = Modifier.align(Alignment.CenterEnd),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (qualityLabel.isNotBlank()) {
                        Row(
                            modifier = Modifier.height(40.dp).clickable(onClick = onQualityClick).padding(horizontal = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Filled.HighQuality, contentDescription = null, tint = Color.White, modifier = Modifier.size(21.dp))
                            Text(qualityLabel, style = MaterialTheme.typography.labelLarge, color = Color.White, maxLines = 1)
                        }
                    }
                    Row(
                        modifier = Modifier.height(40.dp).clickable(onClick = onSpeedClick).padding(horizontal = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Filled.Speed, contentDescription = null, tint = Color.White, modifier = Modifier.size(21.dp))
                        Text(
                            text = if (selectedSpeed % 1f == 0f) "${selectedSpeed.toInt()}x" else "${selectedSpeed}x",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            maxLines = 1,
                        )
                    }
                    Box(
                        modifier = Modifier.size(40.dp).clickable(onClick = onMoreActions),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                }
            }
        }
    }
}

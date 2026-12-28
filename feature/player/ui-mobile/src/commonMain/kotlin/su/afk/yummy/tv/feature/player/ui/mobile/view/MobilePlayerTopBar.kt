package su.afk.yummy.tv.feature.player.ui.mobile.view

import su.afk.yummy.tv.feature.player.resources.Res
import su.afk.yummy.tv.feature.player.resources.player_episode_flag_filler
import su.afk.yummy.tv.feature.player.resources.player_episode_flag_recap
import su.afk.yummy.tv.feature.player.resources.player_mobile_episode_number
import su.afk.yummy.tv.feature.player.resources.player_mobile_track_settings_title

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.core.model.anime.EpisodeFlags
import su.afk.yummy.tv.feature.player.ui.mobile.model.MobilePlayerSettingsPage

@Composable
internal fun MobilePlayerTopBar(
    title: String,
    episode: String,
    episodeTitle: String? = null,
    offlinePlayback: Boolean = false,
    episodeFlags: EpisodeFlags?,
    qualityLabel: String,
    qualityOptions: List<String>,
    dubbingLabel: String = "",
    balancerLabel: String = "",
    onTrackSettings: () -> Unit = {},
    trackSettingsExpanded: Boolean = false,
    onEpisodeClick: () -> Unit,
    onMoreMenuItem: (MobilePlayerSettingsPage) -> Unit,
    onQualityClick: () -> Unit,
    selectedSpeed: Float,
    onSpeedClick: () -> Unit,
    visible: Boolean,
    episodeExpanded: Boolean = false,
    modifier: Modifier = Modifier,
) {
    if (!visible) return
    // Одна и та же озвучка может прийти и как балансер: тогда показываем название один раз.
    val showBalancerLabel = balancerLabel.isNotBlank() &&
        !balancerLabel.trim().equals(dubbingLabel.trim(), ignoreCase = true)
    Box(modifier = modifier.fillMaxSize()) {
        // Remote dubbing/balancer choices are unavailable for a locally cached file.
        if (!offlinePlayback) Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .heightIn(min = 40.dp)
                .clickable(
                    role = Role.Button,
                    onClickLabel = stringResource(Res.string.player_mobile_track_settings_title),
                    onClick = onTrackSettings,
                )
                .padding(horizontal = 10.dp, vertical = 4.dp)
                .padding(top = 4.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (dubbingLabel.isNotBlank()) {
                Text(
                    text = dubbingLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (dubbingLabel.isNotBlank() && showBalancerLabel) {
                Text("|", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.55f))
            }
            if (showBalancerLabel) {
                Text(
                    text = balancerLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = if (trackSettingsExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.size(20.dp),
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth(0.94f)
                .padding(top = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            if (title.isNotBlank()) {
                Text(
                    text = title,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (episode.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .heightIn(min = 32.dp)
                        .clickable(
                            role = Role.Button,
                            onClickLabel = stringResource(Res.string.player_mobile_episode_number, episode),
                            onClick = onEpisodeClick,
                        )
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = buildString {
                            append(stringResource(Res.string.player_mobile_episode_number, episode))
                            episodeTitle?.takeIf { it.isNotBlank() }?.let { append(" • ").append(it) }
                        },
                        color = Color.White.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    )
                    Icon(
                        imageVector = if (episodeExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.78f),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            MobilePlayerEpisodeFlagLabel(episodeFlags, Modifier.padding(top = 1.dp))
        }
    }
}

private val FlagFillerColor = Color(0xFFFFC107)
private val FlagRecapColor = Color(0xFF90CAF9)

@Composable
private fun MobilePlayerEpisodeFlagLabel(flags: EpisodeFlags?, modifier: Modifier = Modifier) {
    val (text, color) = when {
        flags == null -> return
        flags.filler -> stringResource(Res.string.player_episode_flag_filler) to FlagFillerColor
        flags.recap -> stringResource(Res.string.player_episode_flag_recap) to FlagRecapColor
        else -> return
    }
    Text(
        text,
        color = color,
        maxLines = 1,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier.padding(horizontal = 4.dp, vertical = 2.dp),
    )
}

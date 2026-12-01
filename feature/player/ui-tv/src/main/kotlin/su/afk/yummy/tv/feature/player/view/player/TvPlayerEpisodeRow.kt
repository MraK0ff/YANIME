package su.afk.yummy.tv.feature.player.view.player

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.core.designsystem.focus.tvFocusRestorer
import su.afk.yummy.tv.core.designsystem.utils.dubbingDisplayName
import su.afk.yummy.tv.feature.player.model.PlayerFinalEpisodeAction
import su.afk.yummy.tv.feature.player.presentation.R
import su.afk.yummy.tv.feature.player.utils.speedLabel
import su.afk.yummy.tv.feature.player.utils.withoutDubbingTitlePrefix

@Composable
internal fun TvPlayerEpisodeRow(
    hasPrevEpisode: Boolean,
    hasNextEpisode: Boolean,
    finalEpisodeAction: PlayerFinalEpisodeAction,
    qualityCount: Int,
    showEpisodesButton: Boolean = false,
    allDubbingNames: List<String>,
    currentDubbingIndex: Int,
    allBalancerNames: List<String>,
    currentBalancerIndex: Int,
    playerName: String,
    dubbing: String,
    currentQualityLabel: String,
    speeds: List<Float>,
    activeSpeed: Float,
    onCycleSpeed: () -> Unit,
    onOpenSpeedPanel: () -> Unit,
    speedFocusRequester: FocusRequester? = null,
    adaptiveQuality: Boolean,
    qualityFocusRequester: FocusRequester? = null,
    dubbingFocusRequester: FocusRequester? = null,
    balancerFocusRequester: FocusRequester? = null,
    episodesFocusRequester: FocusRequester? = null,
    playerSettingsFocusRequester: FocusRequester? = null,
    allohaFocusRequester: FocusRequester? = null,
    nextEpisodeFocusRequester: FocusRequester? = null,
    showAllohaButton: Boolean = false,
    showSubtitleButton: Boolean = false,
    subtitlesFocusRequester: FocusRequester? = null,
    upFocusRequester: FocusRequester,
    onInteraction: () -> Unit,
    onPrevEpisode: () -> Unit,
    onNextEpisode: () -> Unit,
    onRateTitle: () -> Unit,
    onToggleQuality: () -> Unit,
    onToggleDubbing: () -> Unit,
    onToggleBalancer: () -> Unit,
    onToggleEpisodes: () -> Unit = {},
    onTogglePlayerSettings: () -> Unit = {},
    onToggleAlloha: () -> Unit = {},
    onToggleSubtitles: () -> Unit = {},
) {
    // Серии отдельной кнопки не имеют: «вниз» с ряда кнопок раскрывает ленту серий. Фокус-группа с
    // restorer'ом нужна, чтобы после закрытия ленты фокус вернулся на кнопку, с которой её открыли.
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (episodesFocusRequester != null) Modifier.focusRequester(episodesFocusRequester) else Modifier)
            .tvFocusRestorer()
            .onPreviewKeyEvent { event ->
                if (showEpisodesButton && event.type == KeyEventType.KeyDown && event.key == Key.DirectionDown) {
                    onToggleEpisodes()
                    true
                } else {
                    false
                }
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (hasPrevEpisode) {
            TvControlButton(
                onClick = onPrevEpisode,
                onFocused = onInteraction,
                modifier = Modifier
                    .focusProperties { up = upFocusRequester }
                    .width(44.dp),
                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 9.dp),
            ) { color ->
                Icon(
                    imageVector = Icons.Filled.SkipPrevious,
                    contentDescription = stringResource(R.string.player_previous_episode),
                    tint = color,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Spacer(Modifier.weight(1f))
        if (speeds.isNotEmpty()) {
            TvControlButton(
                onClick = onCycleSpeed,
                onLongClick = onOpenSpeedPanel,
                onFocused = onInteraction,
                focusRequester = speedFocusRequester,
                modifier = Modifier.focusProperties { up = upFocusRequester },
            ) { color ->
                Text(
                    text = activeSpeed.speedLabel(),
                    style = MaterialTheme.typography.labelLarge,
                    color = color,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.width(8.dp))
        }
        if (qualityCount > 0) {
            TvControlButton(
                onClick = onToggleQuality,
                onFocused = onInteraction,
                focusRequester = qualityFocusRequester,
                modifier = Modifier
                    .focusProperties { up = upFocusRequester }
                    .widthIn(min = 92.dp),
            ) { color ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Буква перед качеством: это выбор адаптации, а не пользователя.
                    if (adaptiveQuality) {
                        Text(
                            text = stringResource(R.string.player_adaptive_quality_badge),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = color,
                            maxLines = 1,
                        )
                    }
                    Text(
                        text = currentQualityLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = color,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
        }
        if (allDubbingNames.size > 1 || allBalancerNames.size > 1) {
            val dubbingLabel = allDubbingNames
                .getOrElse(currentDubbingIndex) { dubbing }
                .dubbingDisplayName()
                .withoutDubbingTitlePrefix(stringResource(R.string.player_dubbing_title))
            val balancerLabel = allBalancerNames.getOrElse(currentBalancerIndex) {
                playerName.removePrefix(stringResource(R.string.player_name_prefix))
            }
            val openBalancerByDefault = allDubbingNames.size <= 1 && allBalancerNames.size > 1
            TvControlButton(
                // Короткое нажатие открывает нужный раздел сразу; долгое — напрямую балансеры.
                onClick = if (openBalancerByDefault) onToggleBalancer else onToggleDubbing,
                onLongClick = onToggleBalancer.takeIf { allBalancerNames.size > 1 && !openBalancerByDefault },
                onFocused = onInteraction,
                focusRequester = dubbingFocusRequester,
                modifier = Modifier
                    .focusProperties { up = upFocusRequester }
                    .widthIn(min = 220.dp, max = 300.dp),
            ) { color ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(7.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.RecordVoiceOver,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = listOf(dubbingLabel, balancerLabel).filter { it.isNotBlank() }.joinToString("  ·  "),
                        style = MaterialTheme.typography.labelLarge,
                        color = color,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = null,
                        tint = color.copy(alpha = 0.85f),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
        }
        if (showSubtitleButton) {
            TvControlButton(
                onClick = onToggleSubtitles,
                onFocused = onInteraction,
                focusRequester = subtitlesFocusRequester,
                modifier = Modifier
                    .focusProperties { up = upFocusRequester }
                    .width(48.dp),
                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 9.dp),
            ) { color ->
                Icon(
                    imageVector = Icons.Filled.ClosedCaption,
                    contentDescription = stringResource(R.string.player_subtitle_track_title),
                    tint = color,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(8.dp))
        }
        if (showAllohaButton) {
            TvControlButton(
                onClick = onToggleAlloha,
                onFocused = onInteraction,
                focusRequester = allohaFocusRequester,
                modifier = Modifier
                    .focusProperties { up = upFocusRequester }
                    .width(48.dp),
                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 9.dp),
            ) { color ->
                Icon(
                    imageVector = Icons.Filled.RecordVoiceOver,
                    contentDescription = stringResource(R.string.player_audio_track_title),
                    tint = color,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(8.dp))
        }
        TvControlButton(
            onClick = onTogglePlayerSettings,
            onFocused = onInteraction,
            focusRequester = playerSettingsFocusRequester,
            modifier = Modifier
                .focusProperties { up = upFocusRequester }
                .width(48.dp),
            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 9.dp),
        ) { color ->
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = stringResource(R.string.player_side_panel_open),
                tint = color,
                modifier = Modifier.size(20.dp),
            )
        }
        val hasFinalEpisodeAction = finalEpisodeAction == PlayerFinalEpisodeAction.RateTitle
        // Оценка стоит рядом со «следующей», а не вместо: кнопка видна всегда, а если серии нет,
        // ViewModel объясняет это диалогом — как на мобилке.
        if (!hasNextEpisode && hasFinalEpisodeAction) {
            Spacer(Modifier.width(8.dp))
            TvControlButton(
                onClick = onRateTitle,
                onFocused = onInteraction,
                modifier = Modifier.focusProperties { up = upFocusRequester },
            ) { color ->
                Text(
                    text = stringResource(R.string.player_rate_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = color,
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        TvControlButton(
            onClick = onNextEpisode,
            onFocused = onInteraction,
            focusRequester = nextEpisodeFocusRequester,
            modifier = Modifier
                .focusProperties { up = upFocusRequester }
                .width(48.dp),
            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 9.dp),
        ) { color ->
            Icon(
                imageVector = Icons.Filled.SkipNext,
                contentDescription = stringResource(R.string.player_next_episode),
                tint = color,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

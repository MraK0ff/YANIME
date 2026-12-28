package su.afk.yummy.tv.feature.player.ui.tv.view.player

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.VerticalAlignBottom
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.core.model.settings.PlayerResizeMode
import su.afk.yummy.tv.core.model.settings.PlayerSubtitleBackground
import su.afk.yummy.tv.core.model.settings.PlayerSubtitleEdge
import su.afk.yummy.tv.core.model.settings.PlayerSubtitleStyleSettings
import su.afk.yummy.tv.core.model.settings.PlayerSubtitleTextColor
import su.afk.yummy.tv.core.model.settings.PlayerTimeDisplayMode
import su.afk.yummy.tv.core.model.settings.PlayerTimeDisplaySettings
import su.afk.yummy.tv.core.model.settings.PlayerZoomLevel
import su.afk.yummy.tv.core.model.settings.VideoEnhancementMode
import su.afk.yummy.tv.feature.player.ui.common.android.PlayerSubtitleStyleOptions
import su.afk.yummy.tv.feature.player.ui.common.android.icon
import su.afk.yummy.tv.feature.player.ui.common.android.label
import su.afk.yummy.tv.feature.player.ui.tv.model.TvPlayerSettingsPage
import su.afk.yummy.tv.feature.player.presentation.R
import su.afk.yummy.tv.feature.player.ui.tv.utils.isSelected
import su.afk.yummy.tv.feature.player.ui.tv.utils.tvIcon
import su.afk.yummy.tv.feature.player.ui.tv.utils.tvLabel
import su.afk.yummy.tv.feature.player.ui.tv.utils.tvPlayerScaleOptions

/** Подменю настроек: масштаб или поведение временных меток. */
@Composable
internal fun TvPlayerSettingsOptionsPage(
    page: TvPlayerSettingsPage,
    optionFocus: FocusRequester,
    resizeMode: PlayerResizeMode,
    zoomLevel: PlayerZoomLevel,
    onResizeModeSelected: (PlayerResizeMode) -> Unit,
    onZoomLevelSelected: (PlayerZoomLevel) -> Unit,
    subtitleTrackNames: List<String>,
    selectedSubtitleTrackIndex: Int,
    onSubtitleTrackSelected: (index: Int) -> Unit,
    subtitleStyle: PlayerSubtitleStyleSettings,
    onSubtitleStyleChange: (PlayerSubtitleStyleSettings) -> Unit,
    timeDisplaySettings: PlayerTimeDisplaySettings,
    videoEnhancementMode: VideoEnhancementMode,
    onVideoEnhancementModeChange: (VideoEnhancementMode) -> Unit,
    onTimeDisplaySettingsChange: (PlayerTimeDisplaySettings) -> Unit,
    onDone: () -> Unit,
) {

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(bottom = 8.dp),
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.size(28.dp),
        )
        TvPlayerSettingsTitle(
            when (page) {
                TvPlayerSettingsPage.Scale -> stringResource(R.string.player_resize_title)
                TvPlayerSettingsPage.TimeDisplay -> stringResource(R.string.player_time_display_title)
                TvPlayerSettingsPage.SubtitleTrack -> stringResource(R.string.player_subtitle_track_title)
                TvPlayerSettingsPage.OpenSubtitles -> stringResource(R.string.player_opensubtitles_title)
                TvPlayerSettingsPage.SubtitleSize -> stringResource(R.string.player_subtitle_size_title)
                TvPlayerSettingsPage.SubtitleOffset -> stringResource(R.string.player_subtitle_offset_title)
                TvPlayerSettingsPage.SubtitleColor -> stringResource(R.string.player_subtitle_color_title)
                TvPlayerSettingsPage.SubtitleBackground -> stringResource(R.string.player_subtitle_background_title)
                TvPlayerSettingsPage.SubtitleEdge -> stringResource(R.string.player_subtitle_edge_title)
                TvPlayerSettingsPage.VideoEnhancement -> stringResource(R.string.player_video_enhancement_title)
            },
        )
    }

    when (page) {
        TvPlayerSettingsPage.Scale -> {
            val selectedIndex = tvPlayerScaleOptions.indexOfFirst { it.isSelected(resizeMode, zoomLevel) }
            tvPlayerScaleOptions.forEachIndexed { index, option ->
                PlayerSelectionItem(
                    label = option.tvLabel(),
                    metaContent = {},
                    selected = index == selectedIndex,
                    enabled = true,
                    icon = option.tvIcon(),
                    modifier = if (index == selectedIndex) Modifier.focusRequester(optionFocus) else Modifier,
                    onExitDown = null,
                    onClick = {
                        val level = option.zoomLevel
                        if (level != null) onZoomLevelSelected(level) else onResizeModeSelected(option.mode)
                        onDone()
                    },
                )
            }
        }

        // OpenSubtitles перехватывается в TvPlayerSettingsPanel до этой страницы.
        TvPlayerSettingsPage.OpenSubtitles -> Unit

        TvPlayerSettingsPage.SubtitleTrack -> {
            val selectedIndex = selectedSubtitleTrackIndex
            subtitleTrackNames.forEachIndexed { index, label ->
                PlayerSelectionItem(
                    label = label,
                    metaContent = {},
                    selected = index == selectedIndex,
                    enabled = true,
                    modifier = if (index == selectedIndex) Modifier.focusRequester(optionFocus) else Modifier,
                    onExitDown = null,
                    onClick = {
                        if (index != selectedIndex) onSubtitleTrackSelected(index)
                        onDone()
                    },
                )
            }
        }

        TvPlayerSettingsPage.SubtitleSize -> {
            val values = PlayerSubtitleStyleOptions.textSizeValues
            val selectedIndex = values.indexOf(subtitleStyle.textSize)
            // Значение могло прийти не из списка (шаг 1% из экрана «Настройки») — фокус на первый вариант.
            val focusIndex = selectedIndex.takeIf { it in values.indices } ?: 0
            values.forEachIndexed { index, value ->
                PlayerSelectionItem(
                    label = "$value%",
                    metaContent = {},
                    selected = index == selectedIndex,
                    enabled = true,
                    icon = Icons.Filled.FormatSize,
                    modifier = if (index == focusIndex) Modifier.focusRequester(optionFocus) else Modifier,
                    onExitDown = null,
                    onClick = {
                        if (index != selectedIndex) {
                            onSubtitleStyleChange(subtitleStyle.copy(textSize = value))
                        }
                        onDone()
                    },
                )
            }
        }

        TvPlayerSettingsPage.SubtitleOffset -> {
            val values = PlayerSubtitleStyleOptions.offsetValues
            val selectedIndex = values.indexOf(subtitleStyle.offset)
            val focusIndex = selectedIndex.takeIf { it in values.indices } ?: 0
            values.forEachIndexed { index, value ->
                PlayerSelectionItem(
                    label = "$value%",
                    metaContent = {},
                    selected = index == selectedIndex,
                    enabled = true,
                    icon = Icons.Filled.VerticalAlignBottom,
                    modifier = if (index == focusIndex) Modifier.focusRequester(optionFocus) else Modifier,
                    onExitDown = null,
                    onClick = {
                        if (index != selectedIndex) {
                            onSubtitleStyleChange(subtitleStyle.copy(offset = value))
                        }
                        onDone()
                    },
                )
            }
        }

        TvPlayerSettingsPage.SubtitleColor -> {
            val values = PlayerSubtitleTextColor.entries
            val selectedIndex = values.indexOf(subtitleStyle.textColor)
            values.forEachIndexed { index, value ->
                PlayerSelectionItem(
                    label = value.label(),
                    metaContent = {},
                    selected = index == selectedIndex,
                    enabled = true,
                    swatchColor = Color(value.argb),
                    modifier = if (index == selectedIndex) Modifier.focusRequester(optionFocus) else Modifier,
                    onExitDown = null,
                    onClick = {
                        if (index != selectedIndex) {
                            onSubtitleStyleChange(subtitleStyle.copy(textColor = value))
                        }
                        onDone()
                    },
                )
            }
        }

        TvPlayerSettingsPage.SubtitleBackground -> {
            val values = PlayerSubtitleBackground.entries
            val selectedIndex = values.indexOf(subtitleStyle.background)
            values.forEachIndexed { index, value ->
                PlayerSelectionItem(
                    label = value.label(),
                    metaContent = {},
                    selected = index == selectedIndex,
                    enabled = true,
                    icon = value.icon(),
                    modifier = if (index == selectedIndex) Modifier.focusRequester(optionFocus) else Modifier,
                    onExitDown = null,
                    onClick = {
                        if (index != selectedIndex) {
                            onSubtitleStyleChange(subtitleStyle.copy(background = value))
                        }
                        onDone()
                    },
                )
            }
        }

        TvPlayerSettingsPage.SubtitleEdge -> {
            val values = PlayerSubtitleEdge.entries
            val selectedIndex = values.indexOf(subtitleStyle.edge)
            values.forEachIndexed { index, value ->
                PlayerSelectionItem(
                    label = value.label(),
                    metaContent = {},
                    selected = index == selectedIndex,
                    enabled = true,
                    icon = value.icon(),
                    modifier = if (index == selectedIndex) Modifier.focusRequester(optionFocus) else Modifier,
                    onExitDown = null,
                    onClick = {
                        if (index != selectedIndex) {
                            onSubtitleStyleChange(subtitleStyle.copy(edge = value))
                        }
                        onDone()
                    },
                )
            }
        }

        TvPlayerSettingsPage.VideoEnhancement -> {
            TvPlayerSettingsHeader(stringResource(R.string.player_settings_section_playback))
            val options = listOf(
                VideoEnhancementMode.OFF to R.string.player_toggle_off,
                VideoEnhancementMode.SHARPEN to R.string.player_video_enhancement_sharpen,
                VideoEnhancementMode.QUALITY to R.string.player_video_enhancement_quality,
            )
            options.forEach { (mode, labelRes) ->
                PlayerSelectionItem(
                    label = stringResource(labelRes),
                    metaContent = {},
                    selected = videoEnhancementMode == mode,
                    enabled = true,
                    modifier = if (videoEnhancementMode == mode) Modifier.focusRequester(optionFocus) else Modifier,
                    onExitDown = null,
                    onClick = {
                        onVideoEnhancementModeChange(mode)
                        onDone()
                    },
                )
            }
        }

        TvPlayerSettingsPage.TimeDisplay -> {
            @Composable
            fun modeLabel(mode: PlayerTimeDisplayMode): String = stringResource(
                when (mode) {
                    PlayerTimeDisplayMode.ALWAYS -> R.string.player_time_display_always
                    PlayerTimeDisplayMode.CONTROLS -> R.string.player_time_display_controls
                    PlayerTimeDisplayMode.NEVER -> R.string.player_time_display_never
                },
            )

            fun nextMode(current: PlayerTimeDisplayMode, direction: Int, allowNever: Boolean): PlayerTimeDisplayMode {
                val values = if (allowNever) PlayerTimeDisplayMode.entries else listOf(
                    PlayerTimeDisplayMode.ALWAYS,
                    PlayerTimeDisplayMode.CONTROLS,
                )
                val index = values.indexOf(current).coerceAtLeast(0)
                return values[(index + direction + values.size) % values.size]
            }

            TvPlayerSettingsHeader(stringResource(R.string.player_settings_section_playback))
            TvPlayerSettingsStepperRow(
                label = stringResource(R.string.player_time_display_system_clock),
                value = modeLabel(timeDisplaySettings.systemClock),
                modifier = Modifier.focusRequester(optionFocus),
                onStep = { direction ->
                    onTimeDisplaySettingsChange(
                        timeDisplaySettings.copy(systemClock = nextMode(timeDisplaySettings.systemClock, direction, true)),
                    )
                },
            )
            if (timeDisplaySettings.separateTimecodes) {
                TvPlayerSettingsStepperRow(
                    label = stringResource(R.string.player_time_display_elapsed),
                    value = modeLabel(timeDisplaySettings.elapsed),
                    onStep = { direction ->
                        onTimeDisplaySettingsChange(
                            timeDisplaySettings.copy(elapsed = nextMode(timeDisplaySettings.elapsed, direction, false)),
                        )
                    },
                )
                TvPlayerSettingsStepperRow(
                    label = stringResource(R.string.player_time_display_duration),
                    value = modeLabel(timeDisplaySettings.duration),
                    onStep = { direction ->
                        onTimeDisplaySettingsChange(
                            timeDisplaySettings.copy(duration = nextMode(timeDisplaySettings.duration, direction, false)),
                        )
                    },
                )
            } else {
                TvPlayerSettingsStepperRow(
                    label = stringResource(R.string.player_time_display_combined),
                    value = modeLabel(timeDisplaySettings.elapsed),
                    onStep = { direction ->
                        val mode = nextMode(timeDisplaySettings.elapsed, direction, false)
                        onTimeDisplaySettingsChange(timeDisplaySettings.copy(elapsed = mode, duration = mode))
                    },
                )
            }
            TvPlayerSettingsStepperRow(
                label = stringResource(R.string.player_time_display_finish_at),
                value = modeLabel(timeDisplaySettings.finishAt),
                onStep = { direction ->
                    onTimeDisplaySettingsChange(
                        timeDisplaySettings.copy(finishAt = nextMode(timeDisplaySettings.finishAt, direction, true)),
                    )
                },
            )
            TvPlayerSettingsMenuRow(
                label = stringResource(R.string.player_time_display_combine_clock_finish),
                value = stringResource(if (timeDisplaySettings.combineClockAndFinishAt) R.string.player_toggle_on else R.string.player_toggle_off),
                toggleChecked = timeDisplaySettings.combineClockAndFinishAt,
                showChevron = false,
                onClick = {
                    onTimeDisplaySettingsChange(
                        timeDisplaySettings.copy(combineClockAndFinishAt = !timeDisplaySettings.combineClockAndFinishAt),
                    )
                },
            )
            TvPlayerSettingsMenuRow(
                label = stringResource(R.string.player_time_display_separate),
                value = stringResource(if (timeDisplaySettings.separateTimecodes) R.string.player_toggle_on else R.string.player_toggle_off),
                toggleChecked = timeDisplaySettings.separateTimecodes,
                showChevron = false,
                onClick = {
                    onTimeDisplaySettingsChange(
                        timeDisplaySettings.copy(separateTimecodes = !timeDisplaySettings.separateTimecodes, duration = timeDisplaySettings.elapsed),
                    )
                },
            )
        }
    }
}

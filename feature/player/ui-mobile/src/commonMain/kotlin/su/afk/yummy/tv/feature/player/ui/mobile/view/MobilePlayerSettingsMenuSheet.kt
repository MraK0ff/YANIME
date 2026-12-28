package su.afk.yummy.tv.feature.player.ui.mobile.view

import su.afk.yummy.tv.feature.player.resources.Res
import su.afk.yummy.tv.feature.player.resources.player_brightness_auto_hint
import su.afk.yummy.tv.feature.player.resources.player_brightness_auto_title
import su.afk.yummy.tv.feature.player.resources.player_menu_audio_track
import su.afk.yummy.tv.feature.player.resources.player_menu_cast_pip
import su.afk.yummy.tv.feature.player.resources.player_menu_display
import su.afk.yummy.tv.feature.player.resources.player_menu_subtitles
import su.afk.yummy.tv.feature.player.resources.player_mobile_details
import su.afk.yummy.tv.feature.player.resources.player_mobile_orientation
import su.afk.yummy.tv.feature.player.resources.player_mobile_settings_title
import su.afk.yummy.tv.feature.player.resources.player_mobile_track_settings_title
import su.afk.yummy.tv.feature.player.resources.player_opensubtitles_find_action
import su.afk.yummy.tv.feature.player.resources.player_opensubtitles_title
import su.afk.yummy.tv.feature.player.resources.player_quality_title
import su.afk.yummy.tv.feature.player.resources.player_resize_title
import su.afk.yummy.tv.feature.player.resources.player_sleep_off
import su.afk.yummy.tv.feature.player.resources.player_sleep_title
import su.afk.yummy.tv.feature.player.resources.player_speed_title
import su.afk.yummy.tv.feature.player.resources.player_subtitles_off
import su.afk.yummy.tv.feature.player.resources.player_time_display_title
import su.afk.yummy.tv.feature.player.resources.player_video_enhancement_picture_mode_hint
import su.afk.yummy.tv.feature.player.resources.player_video_enhancement_title
import su.afk.yummy.tv.feature.player.resources.player_volume_stabilization_title

import su.afk.yummy.tv.feature.player.ui.mobile.PlatformBackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import su.afk.yummy.tv.core.designsystem.baseScreen.BaseBottomSheet
import su.afk.yummy.tv.core.designsystem.baseScreen.HideSheetWindowSystemBars
import su.afk.yummy.tv.core.model.settings.VideoEnhancementMode
import su.afk.yummy.tv.feature.player.ui.common.android.utils.icon
import su.afk.yummy.tv.feature.player.ui.common.android.utils.label
import su.afk.yummy.tv.feature.player.ui.mobile.model.MobilePlayerSettingsMenuActions
import su.afk.yummy.tv.feature.player.ui.mobile.model.MobilePlayerSettingsMenuModel
import su.afk.yummy.tv.feature.player.ui.mobile.model.MobilePlayerSettingsPage
import su.afk.yummy.tv.feature.player.ui.mobile.view.yanime.MobilePlayerPanelDragTitle
import su.afk.yummy.tv.feature.player.ui.mobile.view.MobilePlayerOrientationPage
import su.afk.yummy.tv.feature.player.ui.mobile.view.MobilePlayerSourcesPage
import su.afk.yummy.tv.feature.player.ui.mobile.view.MobilePlayerTimeDisplayPage

/**
 * Единое меню настроек воспроизведения с приоритетом часто используемых параметров и вложенными страницами.
 * Все изменения применяются сразу и используют те же настройки, что и экран «Настройки».
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MobilePlayerSettingsMenuSheet(
    model: MobilePlayerSettingsMenuModel,
    actions: MobilePlayerSettingsMenuActions,
    onDismiss: () -> Unit,
    /** Страница, на которой меню открывается: нижняя панель ведёт сразу на «Скорость». */
    initialPage: MobilePlayerSettingsPage = MobilePlayerSettingsPage.Root,
) {
    var pageStack by rememberSaveable { mutableStateOf(listOf(initialPage)) }
    val page = pageStack.last()
    androidx.compose.runtime.LaunchedEffect(initialPage) {
        pageStack = listOf(initialPage)
    }
    val goBack = {
        if (pageStack.size > 1) {
            pageStack = pageStack.dropLast(1)
        } else {
            onDismiss()
        }
    }
    val navigate: (MobilePlayerSettingsPage) -> Unit = { nextPage ->
        pageStack = pageStack + nextPage
    }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    val panelTitle = when (page) {
        MobilePlayerSettingsPage.Root -> stringResource(Res.string.player_mobile_settings_title)
        MobilePlayerSettingsPage.Quality -> stringResource(Res.string.player_quality_title)
        MobilePlayerSettingsPage.Speed -> stringResource(Res.string.player_speed_title)
        MobilePlayerSettingsPage.Subtitles -> stringResource(Res.string.player_menu_subtitles)
        MobilePlayerSettingsPage.AudioTrack -> stringResource(Res.string.player_menu_audio_track)
        MobilePlayerSettingsPage.Sources -> stringResource(Res.string.player_mobile_track_settings_title)
        MobilePlayerSettingsPage.SleepTimer -> stringResource(Res.string.player_sleep_title)
        MobilePlayerSettingsPage.Resize -> stringResource(Res.string.player_resize_title)
        MobilePlayerSettingsPage.Display -> stringResource(Res.string.player_menu_display)
        MobilePlayerSettingsPage.VideoEnhancement -> stringResource(Res.string.player_video_enhancement_title)
        MobilePlayerSettingsPage.Orientation -> stringResource(Res.string.player_mobile_orientation)
        MobilePlayerSettingsPage.TimeDisplay -> stringResource(Res.string.player_time_display_title)
        MobilePlayerSettingsPage.CastAndPip -> stringResource(Res.string.player_menu_cast_pip)
        MobilePlayerSettingsPage.OpenSubtitles -> stringResource(Res.string.player_opensubtitles_title)
    }
    BaseBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        scrollableContent = true,
        dragHandle = {
            MobilePlayerPanelDragTitle(
                title = panelTitle,
                onCollapse = {
                    coroutineScope.launch {
                        sheetState.hide()
                        onDismiss()
                    }
                },
            )
        },
    ) {
        HideSheetWindowSystemBars()
        // Back follows the actual nested page stack; direct toolbar entries close in one step.
        // The handler must live inside the sheet dialog: outside it the sheet's own back wins.
        PlatformBackHandler(enabled = pageStack.size > 1, onBack = goBack)
        when (page) {
            MobilePlayerSettingsPage.Root -> MobilePlayerMenuRoot(
                model = model,
                actions = actions,
                onNavigate = navigate,
                onDismiss = onDismiss,
            )

            MobilePlayerSettingsPage.Quality -> MobilePlayerQualityPage(model, actions, goBack)
            MobilePlayerSettingsPage.Speed -> MobilePlayerSpeedPage(
                speed = model.speed,
                onSpeedSelected = actions.onSpeedSelected,
                onBack = goBack,
            )

            MobilePlayerSettingsPage.Subtitles -> Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                MobilePlayerMenuPageHeader(
                    title = stringResource(Res.string.player_menu_subtitles),
                    onBack = goBack,
                )
                if (model.showSubtitleTracks) {
                    MobilePlayerSubtitleTrackSection(
                        trackNames = model.subtitleTrackNames,
                        selectedIndex = model.selectedSubtitleTrackIndex,
                        onTrackSelected = actions.onSubtitleTrackSelected,
                    )
                }
                if (model.openSubtitlesAvailable) {
                    MobilePlayerMenuRow(
                        icon = Icons.Filled.Search,
                        label = stringResource(Res.string.player_opensubtitles_find_action),
                        trailing = MobilePlayerMenuRowTrailing.Navigate(
                            model.openSubtitles.language.uppercase().takeIf { it.isNotBlank() },
                        ),
                        onClick = {
                            actions.onOpenSubtitlesOpened()
                            navigate(MobilePlayerSettingsPage.OpenSubtitles)
                        },
                    )
                }
                MobilePlayerSubtitleSyncSection(
                    offsetMs = model.subtitleSyncOffsetMs,
                    onOffsetChange = actions.onSubtitleSyncOffsetChange,
                )
                MobilePlayerSubtitleStyleSection(
                    style = model.subtitleStyle,
                    onStyleChange = actions.onSubtitleStyleChange,
                )
            }

            MobilePlayerSettingsPage.OpenSubtitles -> MobilePlayerOpenSubtitlesPage(
                state = model.openSubtitles,
                activeExternalSubtitleId = model.activeExternalSubtitleId,
                onLanguageChange = actions.onOpenSubtitlesLanguageChange,
                onQueryChange = actions.onOpenSubtitlesQueryChange,
                onSeasonChange = actions.onOpenSubtitlesSeasonChange,
                onEpisodeChange = actions.onOpenSubtitlesEpisodeChange,
                onMediaTypeChange = actions.onOpenSubtitlesMediaTypeChange,
                onCandidateSelected = actions.onOpenSubtitlesCandidateSelected,
                onSearchSubmit = actions.onOpenSubtitlesSearchSubmit,
                onItemSelected = actions.onOpenSubtitlesTrackSelected,
                onBack = goBack,
            )

            MobilePlayerSettingsPage.AudioTrack -> Column(modifier = Modifier.fillMaxWidth()) {
                MobilePlayerMenuPageHeader(
                    title = stringResource(Res.string.player_menu_audio_track),
                    onBack = goBack,
                )
                MobilePlayerAudioTrackSection(
                    trackNames = model.audioTrackNames,
                    selectedIndex = model.selectedAudioTrackIndex,
                    onTrackSelected = actions.onAudioTrackSelected,
                )
            }

            MobilePlayerSettingsPage.Sources -> MobilePlayerSourcesPage(
                dubbingNames = model.dubbingNames,
                dubbingEpisodeCounts = model.dubbingEpisodeCounts,
                dubbingViews = model.dubbingViews,
                dubbingAvailability = model.dubbingAvailability,
                selectedDubbingIndex = model.selectedDubbingIndex,
                dubbingBalancerNames = model.dubbingBalancerNames,
                dubbingBalancerIndices = model.dubbingBalancerIndices,
                recommendedDubbingBalancerIndices = model.recommendedDubbingBalancerIndices,
                selectedBalancerGraphIndex = model.selectedBalancerGraphIndex,
                onDubbingBalancerSelected = actions.onDubbingBalancerSelected,
                onBack = goBack,
            )

            MobilePlayerSettingsPage.SleepTimer -> MobilePlayerSleepTimerPage(
                selectedMinutes = model.sleepTimerMinutes,
                onSelected = actions.onSleepTimerSelected,
                onBack = goBack,
            )

            MobilePlayerSettingsPage.Resize -> Column(modifier = Modifier.fillMaxWidth()) {
                MobilePlayerMenuPageHeader(
                    title = stringResource(Res.string.player_resize_title),
                    onBack = goBack,
                )
                MobilePlayerScaleSelector(
                    selectedMode = model.resizeMode,
                    onModeSelected = actions.onResizeModeSelected,
                )
            }

            MobilePlayerSettingsPage.Orientation -> MobilePlayerOrientationPage(
                selected = model.orientationMode,
                onSelected = actions.onOrientationModeSelected,
                onBack = goBack,
            )

            MobilePlayerSettingsPage.CastAndPip -> MobilePlayerCastPipPage(
                showPictureInPicture = model.showPictureInPicture,
                showCast = model.showCast,
                pictureInPictureEnabled = model.pictureInPictureEnabled,
                onPictureInPictureChange = actions.onPictureInPictureChange,
                onBack = goBack,
            )

            MobilePlayerSettingsPage.TimeDisplay -> MobilePlayerTimeDisplayPage(
                settings = model.timeDisplaySettings,
                onSettingsChange = actions.onTimeDisplaySettingsChange,
                onBack = goBack,
            )

            MobilePlayerSettingsPage.Display -> Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                MobilePlayerMenuPageHeader(
                    title = stringResource(Res.string.player_menu_display),
                    onBack = goBack,
                )
                MobilePlayerMenuRow(
                    icon = Icons.Filled.ScreenRotation,
                    label = stringResource(Res.string.player_mobile_orientation),
                    trailing = MobilePlayerMenuRowTrailing.Navigate(),
                    onClick = { navigate(MobilePlayerSettingsPage.Orientation) },
                )
                MobilePlayerMenuRow(
                    icon = Icons.Filled.BrightnessMedium,
                    label = stringResource(Res.string.player_brightness_auto_title),
                    subtitle = stringResource(Res.string.player_brightness_auto_hint),
                    trailing = MobilePlayerMenuRowTrailing.Toggle(model.autoBrightness),
                    onClick = { actions.onAutoBrightnessChange(!model.autoBrightness) },
                )
                if (model.showVolume) {
                    // Стабилизация - отдельной строкой ниже, секция тут только про независимую громкость.
                    MobilePlayerVolumeSection(
                        showVolume = true,
                        volumePercent = model.volumePercent,
                        onVolumeChange = actions.onVolumeChange,
                        showStabilization = false,
                        stabilizationEnabled = model.stabilizationEnabled,
                        onStabilizationChange = actions.onStabilizationChange,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                }
                if (model.showStabilization) {
                    MobilePlayerMenuRow(
                        icon = Icons.Filled.GraphicEq,
                        label = stringResource(Res.string.player_volume_stabilization_title),
                        trailing = MobilePlayerMenuRowTrailing.Toggle(model.stabilizationEnabled),
                        onClick = { actions.onStabilizationChange(!model.stabilizationEnabled) },
                    )
                }
            }

            // Режимы взаимоисключающие: список с одной отметкой, как у масштаба.
            MobilePlayerSettingsPage.VideoEnhancement -> Column(modifier = Modifier.fillMaxWidth()) {
                MobilePlayerMenuPageHeader(
                    title = stringResource(Res.string.player_video_enhancement_title),
                    onBack = goBack,
                )
                Text(
                    text = stringResource(Res.string.player_video_enhancement_picture_mode_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 4.dp),
                )
                VideoEnhancementMode.entries.forEach { mode ->
                    MobilePlayerMenuRow(
                        icon = mode.icon(),
                        label = mode.label(),
                        trailing = MobilePlayerMenuRowTrailing.Choice(model.videoEnhancementMode == mode),
                        onClick = { actions.onVideoEnhancementModeChange(mode) },
                    )
                }
            }
        }
    }
}

@Composable
private fun MobilePlayerMenuRoot(
    model: MobilePlayerSettingsMenuModel,
    actions: MobilePlayerSettingsMenuActions,
    onNavigate: (MobilePlayerSettingsPage) -> Unit,
    onDismiss: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        // First show settings that do not have a dedicated shortcut on the player surface.
        if (model.showAudioTracks) {
            MobilePlayerMenuRow(
                icon = Icons.Filled.Audiotrack,
                label = stringResource(Res.string.player_menu_audio_track),
                trailing = MobilePlayerMenuRowTrailing.Navigate(
                    model.audioTrackNames.getOrNull(model.selectedAudioTrackIndex),
                ),
                onClick = { onNavigate(MobilePlayerSettingsPage.AudioTrack) },
            )
        }
        if (model.showSubtitleTracks || model.openSubtitlesAvailable) {
            MobilePlayerMenuRow(
                icon = Icons.Filled.Subtitles,
                label = stringResource(Res.string.player_menu_subtitles),
                trailing = MobilePlayerMenuRowTrailing.Navigate(
                    if (model.showSubtitleTracks) {
                        model.subtitleTrackNames.getOrNull(model.selectedSubtitleTrackIndex)
                    } else {
                        stringResource(Res.string.player_subtitles_off)
                    },
                ),
                onClick = { onNavigate(MobilePlayerSettingsPage.Subtitles) },
            )
        }
        if (model.showDetails) {
            MobilePlayerMenuRow(
                icon = Icons.Filled.Info,
                label = stringResource(Res.string.player_mobile_details),
                trailing = MobilePlayerMenuRowTrailing.None,
                onClick = {
                    onDismiss()
                    actions.onDetails()
                },
            )
        }
        MobilePlayerMenuRow(
            icon = Icons.Filled.Bedtime,
            label = stringResource(Res.string.player_sleep_title),
            trailing = MobilePlayerMenuRowTrailing.Navigate(
                if (model.sleepTimerMinutes > 0) sleepTimerLabel(model.sleepTimerMinutes)
                else stringResource(Res.string.player_sleep_off),
            ),
            onClick = { onNavigate(MobilePlayerSettingsPage.SleepTimer) },
        )
        MobilePlayerMenuRow(
            icon = Icons.Filled.AspectRatio,
            label = stringResource(Res.string.player_resize_title),
            trailing = MobilePlayerMenuRowTrailing.Navigate(),
            onClick = { onNavigate(MobilePlayerSettingsPage.Resize) },
        )
        MobilePlayerMenuRow(
            icon = Icons.Filled.AccessTime,
            label = stringResource(Res.string.player_time_display_title),
            trailing = MobilePlayerMenuRowTrailing.Navigate(),
            onClick = { onNavigate(MobilePlayerSettingsPage.TimeDisplay) },
        )
        MobilePlayerMenuRow(
            icon = Icons.Filled.BrightnessMedium,
            label = stringResource(Res.string.player_menu_display),
            trailing = MobilePlayerMenuRowTrailing.Navigate(),
            onClick = { onNavigate(MobilePlayerSettingsPage.Display) },
        )
        MobilePlayerMenuRow(
            icon = Icons.Filled.HighQuality,
            label = stringResource(Res.string.player_video_enhancement_title),
            trailing = MobilePlayerMenuRowTrailing.Navigate(model.videoEnhancementMode.label()),
            onClick = { onNavigate(MobilePlayerSettingsPage.VideoEnhancement) },
        )
        if (model.showPictureInPicture || model.showCast) {
            MobilePlayerMenuRow(
                icon = Icons.Filled.Cast,
                label = stringResource(Res.string.player_menu_cast_pip),
                trailing = MobilePlayerMenuRowTrailing.Navigate(),
                onClick = { onNavigate(MobilePlayerSettingsPage.CastAndPip) },
            )
        }
    }
}

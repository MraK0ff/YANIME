package su.afk.yummy.tv.feature.player.ui.tv.view.player

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import su.afk.yummy.tv.core.designsystem.utils.dubbingDisplayName
import su.afk.yummy.tv.core.designsystem.utils.dubbingLogoRes
import su.afk.yummy.tv.core.designsystem.utils.balancerLogoRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.core.designsystem.utils.balancerFallbackIcon
import su.afk.yummy.tv.core.model.settings.PlayerResizeMode
import su.afk.yummy.tv.core.model.settings.PlayerSubtitleStyleSettings
import su.afk.yummy.tv.core.model.settings.PlayerTimeDisplaySettings
import su.afk.yummy.tv.core.model.settings.PlayerZoomLevel
import su.afk.yummy.tv.core.model.settings.VideoEnhancementMode
import su.afk.yummy.tv.feature.player.model.OpenSubtitlesUiState
import su.afk.yummy.tv.feature.player.ui.tv.model.PanelReturnFocusTarget
import su.afk.yummy.tv.feature.player.model.PlayerPlaybackUiState
import su.afk.yummy.tv.feature.player.ui.tv.model.TvOpenSubtitlesActions
import su.afk.yummy.tv.feature.player.ui.tv.model.TvPlayerFocusRequesters
import su.afk.yummy.tv.feature.player.ui.tv.model.TvPlayerPanel
import su.afk.yummy.tv.feature.player.ui.tv.model.TvPlayerPanelsState
import su.afk.yummy.tv.feature.player.presentation.R
import su.afk.yummy.tv.feature.player.ui.common.android.utils.formatCompactCount
import su.afk.yummy.tv.feature.player.ui.tv.utils.speedLabel

/** Панели качества, озвучки, субтитров, балансера, Alloha и настроек плеера. */
@Composable
internal fun BoxScope.TvPlayerPanelsHost(
    panels: TvPlayerPanelsState,
    focus: TvPlayerFocusRequesters,
    playback: PlayerPlaybackUiState,
    servers: List<String>,
    selectedServer: String?,
    onServerSelected: (String) -> Unit,
    qualities: List<String>,
    activeQuality: String?,
    speeds: List<Float>,
    activeSpeed: Float,
    onSpeedSelected: (Float) -> Unit,
    resizeMode: PlayerResizeMode,
    zoomLevel: PlayerZoomLevel,
    timeDisplaySettings: PlayerTimeDisplaySettings,
    volumePercent: Int,
    showVolume: Boolean,
    subtitleStyle: PlayerSubtitleStyleSettings,
    subtitleSyncOffsetMs: Long,
    activeExternalSubtitleId: String?,
    openSubtitlesAvailable: Boolean,
    openSubtitles: OpenSubtitlesUiState,
    openSubtitlesActions: TvOpenSubtitlesActions,
    showStabilization: Boolean,
    stabilizationEnabled: Boolean,
    adaptiveQualityEnabled: Boolean,
    audioTrackNames: List<String>,
    selectedAudioTrackIndex: Int,
    subtitleTrackNames: List<String>,
    selectedSubtitleTrackIndex: Int,
    onQualitySelected: (index: Int) -> Unit,
    onDubbingSelected: (index: Int) -> Unit,
    onDubbingBalancerSelected: (dubbingIndex: Int, balancerGraphIndex: Int) -> Unit,
    onResizeModeSelected: (PlayerResizeMode) -> Unit,
    onZoomLevelSelected: (PlayerZoomLevel) -> Unit,
    onTimeDisplaySettingsChange: (PlayerTimeDisplaySettings) -> Unit,
    onVolumeChange: (Int) -> Unit,
    onSubtitleStyleChange: (PlayerSubtitleStyleSettings) -> Unit,
    onSubtitleSyncOffsetChange: (Long) -> Unit,
    onStabilizationChange: (Boolean) -> Unit,
    videoEnhancementMode: VideoEnhancementMode,
    onVideoEnhancementModeChange: (VideoEnhancementMode) -> Unit,
    onAdaptiveQualityChange: (Boolean) -> Unit,
    onAudioTrackSelected: (index: Int) -> Unit,
    onSubtitleTrackSelected: (index: Int) -> Unit,
    onExitPanelDown: (PanelReturnFocusTarget) -> Unit,
) {
    // Озвучка, для которой сейчас открыт выбор балансера (как диалог на Android).
    var pendingDubbingBalancerIndex by remember { mutableStateOf<Int?>(null) }
    val dubbingOrBalancerPanelOpen =
        panels.isOpen(TvPlayerPanel.Dubbing) || panels.isOpen(TvPlayerPanel.Balancer)

    TvPlayerSelectionPanel(
        visible = panels.isOpen(TvPlayerPanel.Speed),
        title = stringResource(R.string.player_speed_title),
        items = speeds.map { it.speedLabel() },
        selectedIndex = speeds.indexOf(activeSpeed).coerceAtLeast(0),
        selectedFocusRequester = focus.selectedSpeed,
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(end = 48.dp, bottom = 72.dp),
        itemMeta = { null },
        onItemSelected = { index ->
            speeds.getOrNull(index)?.let(onSpeedSelected)
        },
        onExitDown = { onExitPanelDown(PanelReturnFocusTarget.Speed) },
    )

    TvPlayerSelectionPanel(
        visible = panels.isOpen(TvPlayerPanel.Quality),
        title = stringResource(R.string.player_quality_title),
        items = qualities + servers,
        selectedIndex = qualities.indexOf(activeQuality),
        selectedFocusRequester = focus.selectedQuality,
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(end = 48.dp, bottom = 72.dp),
        headerContent = if (qualities.size > 1) {
            {
                TvPlayerSettingsMenuRow(
                    label = stringResource(R.string.player_adaptive_quality_title),
                    value = stringResource(if (adaptiveQualityEnabled) R.string.player_toggle_on else R.string.player_toggle_off),
                    toggleChecked = adaptiveQualityEnabled,
                    showChevron = false,
                    onClick = { onAdaptiveQualityChange(!adaptiveQualityEnabled) },
                )
            }
        } else {
            null
        },
        itemMeta = { index ->
            when {
                index < qualities.size -> stringResource(R.string.player_quality_meta)
                servers[index - qualities.size] == selectedServer -> stringResource(R.string.player_server_active)
                else -> stringResource(R.string.player_server_title)
            }
        },
        itemTag = { index -> servers.getOrNull(index - qualities.size)?.let { "player_server_$it" } },
        onItemSelected = { index ->
            if (index < qualities.size) onQualitySelected(index) else onServerSelected(servers[index - qualities.size])
        },
        onExitDown = { onExitPanelDown(PanelReturnFocusTarget.Quality) },
    )

    val dubbingPrefix = stringResource(R.string.player_dubbing_title)
    val balancerPrefix = stringResource(R.string.player_balancer_name_prefix)
    // Как на Android: балансеры показаны только для активной озвучки, а не единым общим списком.
    val activeDubbingPanelIndex = playback.currentDubbingIndex
        .coerceIn(0, playback.dubbingNames.lastIndex.coerceAtLeast(0))
    val activeDubbingBalancerNames =
        playback.dubbingBalancerNames.getOrNull(activeDubbingPanelIndex).orEmpty()
    val activeDubbingBalancerGraphIndices =
        playback.dubbingBalancerIndices.getOrNull(activeDubbingPanelIndex).orEmpty()
    val activeDubbingBalancerExternal =
        playback.dubbingBalancerExternal.getOrNull(activeDubbingPanelIndex).orEmpty()
    val combinedTrackItems = playback.dubbingNames.map { "$dubbingPrefix · ${it.dubbingDisplayName()}" } +
        activeDubbingBalancerNames.map { "$balancerPrefix · $it" }
    val dubbingCount = playback.dubbingNames.size
    val activeBalancerItemIndex =
        activeDubbingBalancerGraphIndices.indexOf(playback.selectedBalancerGraphIndex)
    val combinedTrackSelectedIndex = if (
        panels.isOpen(TvPlayerPanel.Balancer) && activeBalancerItemIndex >= 0
    ) {
        dubbingCount + activeBalancerItemIndex
    } else {
        playback.currentDubbingIndex.coerceIn(0, combinedTrackItems.lastIndex.coerceAtLeast(0))
    }
    TvPlayerSelectionPanel(
        visible = dubbingOrBalancerPanelOpen && pendingDubbingBalancerIndex == null,
        title = stringResource(R.string.player_dubbing_title) + " · " + balancerPrefix,
        items = combinedTrackItems,
        selectedIndex = combinedTrackSelectedIndex,
        selectedFocusRequester = if (panels.isOpen(TvPlayerPanel.Balancer)) focus.selectedBalancer else focus.selectedDubbing,
        enabledItems = playback.dubbingAvailability + List(activeDubbingBalancerNames.size) { true },
        accentLabel = true,
        logoFor = { label ->
            if (label.startsWith("$dubbingPrefix · ")) {
                dubbingLogoRes(label.removePrefix("$dubbingPrefix · "))
            } else {
                balancerLogoRes(label.removePrefix("$balancerPrefix · "))
            }
        },
        logoFallbackFor = { label ->
            if (label.startsWith("$dubbingPrefix · ")) Icons.Filled.Mic else balancerFallbackIcon(label.removePrefix("$balancerPrefix · "))
        },
        itemMetaContent = { index, contentColor ->
            if (index < dubbingCount) {
                TvDubbingMetaRow(
                    views = playback.dubbingViews.getOrElse(index) { 0 }.formatCompactCount(),
                    episodeCount = playback.dubbingEpisodeCounts.getOrElse(index) { 0 },
                    sourceNames = playback.dubbingSourceNames.getOrElse(index) { "" },
                    contentColor = contentColor,
                )
            } else {
                val balancerIndex = index - dubbingCount
                Text(
                    text = stringResource(
                        if (activeDubbingBalancerExternal.getOrElse(balancerIndex) { false }) {
                            R.string.player_balancer_external_meta
                        } else {
                            R.string.player_balancer_meta
                        },
                    ),
                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = 0.62f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(start = 48.dp, bottom = 72.dp),
        onItemSelected = { index ->
            if (index < dubbingCount) {
                if (index == playback.currentDubbingIndex) {
                    onDubbingSelected(index)
                } else {
                    val graphIndices = playback.dubbingBalancerIndices.getOrNull(index).orEmpty()
                    when (graphIndices.size) {
                        0 -> onDubbingSelected(index)
                        1 -> onDubbingBalancerSelected(index, graphIndices.single())
                        else -> pendingDubbingBalancerIndex = index
                    }
                }
            } else {
                activeDubbingBalancerGraphIndices.getOrNull(index - dubbingCount)
                    ?.let { onDubbingBalancerSelected(activeDubbingPanelIndex, it) }
            }
        },
        onExitDown = {
            onExitPanelDown(if (panels.isOpen(TvPlayerPanel.Balancer)) PanelReturnFocusTarget.Balancer else PanelReturnFocusTarget.Dubbing)
        },
    )

    // Выбор балансера для другой озвучки: при >1 доступном балансере открываем отдельную
    // панель, как диалог выбора балансера в Android-плеере.
    val pendingDubbingIndex = pendingDubbingBalancerIndex
    val pendingBalancerNames = pendingDubbingIndex
        ?.let { playback.dubbingBalancerNames.getOrNull(it).orEmpty() }
        .orEmpty()
    val pendingBalancerGraphIndices = pendingDubbingIndex
        ?.let { playback.dubbingBalancerIndices.getOrNull(it).orEmpty() }
        .orEmpty()
    val pendingDubbingName = pendingDubbingIndex
        ?.let { playback.dubbingNames.getOrNull(it)?.dubbingDisplayName() }
        .orEmpty()
    val pendingRecommendedGraphIndex = pendingDubbingIndex
        ?.let { playback.recommendedDubbingBalancerIndices.getOrNull(it) }
    TvPlayerSelectionPanel(
        visible = dubbingOrBalancerPanelOpen &&
            pendingDubbingIndex != null &&
            pendingBalancerNames.isNotEmpty(),
        title = pendingDubbingName,
        items = pendingBalancerNames,
        selectedIndex = pendingBalancerGraphIndices
            .indexOf(pendingRecommendedGraphIndex)
            .takeIf { it >= 0 }
            ?: 0,
        selectedFocusRequester = focus.selectedDubbingBalancer,
        modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(start = 48.dp, bottom = 72.dp),
        accentLabel = true,
        logoFor = { balancerLogoRes(it) },
        logoFallbackFor = { balancerFallbackIcon(it) },
        onItemSelected = { balancerItemIndex ->
            val dubbingIndex = pendingDubbingBalancerIndex ?: return@TvPlayerSelectionPanel
            pendingDubbingBalancerIndex = null
            pendingBalancerGraphIndices.getOrNull(balancerItemIndex)?.let { graphIndex ->
                onDubbingBalancerSelected(dubbingIndex, graphIndex)
            }
        },
        onExitDown = { pendingDubbingBalancerIndex = null },
    )

    TvPlayerSelectionPanel(
        visible = panels.isOpen(TvPlayerPanel.Subtitles),
        title = stringResource(R.string.player_subtitle_track_title),
        items = subtitleTrackNames,
        selectedIndex = selectedSubtitleTrackIndex,
        selectedFocusRequester = focus.selectedSubtitles,
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(end = 48.dp, bottom = 72.dp),
        onItemSelected = onSubtitleTrackSelected,
        onExitDown = { onExitPanelDown(PanelReturnFocusTarget.Subtitles) },
    )


    TvPlayerSettingsPanel(
        visible = panels.isOpen(TvPlayerPanel.PlayerSettings),
        entryFocusRequester = focus.selectedPlayerSettings,
        resizeMode = resizeMode,
        zoomLevel = zoomLevel,
        onResizeModeSelected = onResizeModeSelected,
        onZoomLevelSelected = onZoomLevelSelected,
        subtitleTrackNames = subtitleTrackNames,
        selectedSubtitleTrackIndex = selectedSubtitleTrackIndex,
        onSubtitleTrackSelected = onSubtitleTrackSelected,
        subtitleStyle = subtitleStyle,
        onSubtitleStyleChange = onSubtitleStyleChange,
        subtitleSyncOffsetMs = subtitleSyncOffsetMs,
        onSubtitleSyncOffsetChange = onSubtitleSyncOffsetChange,
        activeExternalSubtitleId = activeExternalSubtitleId,
        openSubtitlesAvailable = openSubtitlesAvailable,
        openSubtitles = openSubtitles,
        openSubtitlesActions = openSubtitlesActions,
        timeDisplaySettings = timeDisplaySettings,
        videoEnhancementMode = videoEnhancementMode,
        onVideoEnhancementModeChange = onVideoEnhancementModeChange,
        onTimeDisplaySettingsChange = onTimeDisplaySettingsChange,
        showVolume = showVolume,
        volumePercent = volumePercent,
        onVolumeChange = onVolumeChange,
        showStabilization = showStabilization,
        stabilizationEnabled = stabilizationEnabled,
        onStabilizationChange = onStabilizationChange,
        onClose = { onExitPanelDown(PanelReturnFocusTarget.PlayerSettings) },
        modifier = Modifier.align(Alignment.CenterEnd),
    )

    TvPlayerAllohaPanel(
        visible = panels.isOpen(TvPlayerPanel.Alloha),
        audioTrackNames = audioTrackNames,
        selectedAudioTrackIndex = selectedAudioTrackIndex,
        onAudioTrackSelected = onAudioTrackSelected,
        selectedFocusRequester = focus.selectedAlloha,
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(end = 48.dp, bottom = 72.dp),
        onExitDown = { onExitPanelDown(PanelReturnFocusTarget.Alloha) },
    )
}

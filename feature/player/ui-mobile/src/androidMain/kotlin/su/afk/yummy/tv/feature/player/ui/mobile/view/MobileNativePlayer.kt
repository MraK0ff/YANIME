package su.afk.yummy.tv.feature.player.ui.mobile.view

import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.compose.foundation.layout.width
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.compose.ContentFrame
import androidx.media3.ui.compose.SURFACE_TYPE_TEXTURE_VIEW
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import su.afk.yummy.tv.core.model.settings.VideoEnhancementMode
import su.afk.yummy.tv.core.utils.cast.CastSupport
import su.afk.yummy.tv.core.designsystem.utils.dubbingDisplayName
import su.afk.yummy.tv.core.model.settings.PlayerTimeDisplaySettings
import su.afk.yummy.tv.feature.player.PlayerState
import su.afk.yummy.tv.feature.player.common.service.yanime.setTimelineScrubbingMode
import su.afk.yummy.tv.feature.player.ui.common.android.PlayerBlackBackdrop
import su.afk.yummy.tv.feature.player.ui.common.android.PlayerBufferingIndicator
import su.afk.yummy.tv.feature.player.ui.common.android.PlayerDecoderCapabilityEffect
import su.afk.yummy.tv.feature.player.ui.common.android.PlayerDiagnosticsOverlay
import su.afk.yummy.tv.feature.player.ui.common.android.PlayerEpisodeEndController
import su.afk.yummy.tv.feature.player.ui.common.android.PlayerKeepScreenOnEffect
import su.afk.yummy.tv.feature.player.ui.common.android.PlayerLifecycleEffect
import su.afk.yummy.tv.feature.player.ui.common.android.PlayerListenerEffect
import su.afk.yummy.tv.feature.player.ui.common.android.PlayerMediaItemEffect
import su.afk.yummy.tv.feature.player.ui.common.android.PlayerProgressPollingEffect
import su.afk.yummy.tv.feature.player.ui.common.android.PlayerQualityAdaptationEffect
import su.afk.yummy.tv.feature.player.ui.common.android.PlayerSubtitleOverlay
import su.afk.yummy.tv.feature.player.ui.common.android.PlayerTrackOption
import su.afk.yummy.tv.feature.player.ui.common.android.PlayerVideoEnhancementOverloadEffect
import su.afk.yummy.tv.feature.player.ui.common.android.PlayerVolumeEffect
import su.afk.yummy.tv.feature.player.ui.common.android.model.StepSeekDirection
import su.afk.yummy.tv.feature.player.ui.common.android.model.rememberPlayerPlaybackProgressState
import su.afk.yummy.tv.feature.player.ui.common.android.rememberDelayedRecoveryIndicator
import su.afk.yummy.tv.feature.player.ui.common.android.rememberPlayerBufferingState
import su.afk.yummy.tv.feature.player.ui.common.android.rememberPlayerCompletionTracker
import su.afk.yummy.tv.feature.player.ui.common.android.rememberPlayerEndFlowState
import su.afk.yummy.tv.feature.player.ui.common.android.rememberPlayerMediaReadyState
import su.afk.yummy.tv.feature.player.ui.common.android.rememberPlayerPlaybackKey
import su.afk.yummy.tv.feature.player.ui.common.android.rememberPlayerProgressReporter
import su.afk.yummy.tv.feature.player.ui.common.android.rememberPlayerSeekController
import su.afk.yummy.tv.feature.player.ui.common.android.rememberPlayerSegmentSkipper
import su.afk.yummy.tv.feature.player.ui.common.android.rememberPlayerSkipUiState
import su.afk.yummy.tv.feature.player.ui.common.android.rememberPlayerSleepTimer
import su.afk.yummy.tv.feature.player.ui.common.android.rememberPlayerStepSeekToastState
import su.afk.yummy.tv.feature.player.ui.common.android.rememberPlayerSystemVolumeController
import su.afk.yummy.tv.feature.player.ui.common.android.rememberPlayerTrackMenu
import su.afk.yummy.tv.feature.player.ui.common.android.rememberPlayerVolumeController
import su.afk.yummy.tv.feature.player.ui.common.android.service.rememberPlayerMediaController
import su.afk.yummy.tv.feature.player.ui.common.android.utils.hasOtherSource
import su.afk.yummy.tv.feature.player.ui.common.android.utils.isVisible
import su.afk.yummy.tv.feature.player.ui.common.android.utils.playerContentScale
import su.afk.yummy.tv.feature.player.ui.common.android.utils.playerFinalEpisodePrimaryLabel
import su.afk.yummy.tv.feature.player.ui.common.android.utils.playerFinalEpisodePromptSubtitle
import su.afk.yummy.tv.feature.player.ui.common.android.utils.playerFinalEpisodePromptTitle
import su.afk.yummy.tv.feature.player.ui.common.android.utils.playerNextEpisodePromptTitle
import su.afk.yummy.tv.feature.player.ui.common.android.utils.playerNextEpisodeUnavailablePrimaryLabel
import su.afk.yummy.tv.feature.player.ui.common.android.utils.playerNextEpisodeUnavailableSecondaryLabel
import su.afk.yummy.tv.feature.player.ui.common.android.utils.playerNextEpisodeUnavailableSubtitle
import su.afk.yummy.tv.feature.player.ui.common.android.utils.playerNextEpisodeUnavailableTitle
import su.afk.yummy.tv.feature.player.ui.common.android.utils.toProgressSource
import su.afk.yummy.tv.feature.player.ui.common.android.view.PlayerAutoSkipEffect
import su.afk.yummy.tv.feature.player.ui.common.android.view.PlayerEndPromptCountdownEffect
import su.afk.yummy.tv.feature.player.ui.mobile.cast.MobileCastingIndicator
import su.afk.yummy.tv.feature.player.ui.mobile.cast.rememberMobileCastConnectionState
import su.afk.yummy.tv.feature.player.ui.mobile.cast.stopCasting
import su.afk.yummy.tv.feature.player.ui.mobile.model.MobilePlayerKeyAction
import su.afk.yummy.tv.feature.player.ui.mobile.model.MobilePlayerSettingsMenuActions
import su.afk.yummy.tv.feature.player.ui.mobile.model.MobilePlayerSettingsMenuModel
import su.afk.yummy.tv.feature.player.ui.mobile.model.MobilePlayerSettingsPage
import su.afk.yummy.tv.feature.player.ui.mobile.model.MobilePlayerTrackSettingsTab
import su.afk.yummy.tv.feature.player.ui.mobile.model.MobileVerticalGestureZone
import su.afk.yummy.tv.feature.player.ui.mobile.model.MobileVideoTransform
import su.afk.yummy.tv.feature.player.ui.mobile.model.rememberMobilePlayerGestureController
import su.afk.yummy.tv.feature.player.ui.mobile.model.rememberMobilePlayerOverlayController
import su.afk.yummy.tv.feature.player.ui.mobile.model.rememberMobilePlayerSettingsStore
import su.afk.yummy.tv.feature.player.ui.mobile.pip.MobilePlayerPipController
import su.afk.yummy.tv.feature.player.ui.mobile.utils.gestureIcon
import su.afk.yummy.tv.feature.player.ui.mobile.utils.toGesturePercentText
import su.afk.yummy.tv.feature.player.ui.mobile.utils.toMobilePlayerKeyAction
import su.afk.yummy.tv.feature.player.ui.mobile.view.tutorial.MobilePlayerGestureTutorial
import su.afk.yummy.tv.feature.player.model.PlayerFinalEpisodeAction
import su.afk.yummy.tv.feature.player.model.PlayerNextEpisodeSource
import su.afk.yummy.tv.feature.player.model.PlayerNextEpisodeUnavailable
import su.afk.yummy.tv.feature.player.model.PlayerPlaybackUiState
import su.afk.yummy.tv.feature.player.presentation.R
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.seconds
import su.afk.yummy.tv.feature.player.ui.common.android.rememberRenderedQuality
import su.afk.yummy.tv.feature.player.ui.mobile.view.yanime.MobilePlayerBackButton
import su.afk.yummy.tv.feature.player.ui.mobile.view.yanime.MobilePlayerLockButton
import su.afk.yummy.tv.feature.player.ui.mobile.view.MobilePlayerTimeOverlay
import su.afk.yummy.tv.feature.player.ui.mobile.view.mobilePlayerControlButtonSize
import su.afk.yummy.tv.feature.player.ui.mobile.view.yanime.playerQualityButtonLabel

/** Высота горизонтальной ленты серий: карточка 16:9 шириной 150dp, подпись и отступ. */
private val EPISODES_STRIP_HEIGHT = 128.dp

@OptIn(UnstableApi::class)
@Composable
internal fun MobileNativePlayerAndroid(
    state: PlayerState.State,
    ui: PlayerPlaybackUiState,
    streamUrl: String,
    videoTransform: MobileVideoTransform,
    onVideoTransformChanged: (MobileVideoTransform) -> Unit,
    onEvent: (PlayerState.Event) -> Unit,
    nextEpisodeUnavailable: PlayerNextEpisodeUnavailable? = null,
    onNextEpisodeUnavailableShown: () -> Unit = {},
    episodesExpanded: Boolean,
    onEpisodesExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val playerSettingsStore = rememberMobilePlayerSettingsStore()
    val timeDisplaySettings by playerSettingsStore.playerTimeDisplaySettings.collectAsStateWithLifecycle(
        initialValue = PlayerTimeDisplaySettings(),
    )
    val settingsScope = rememberCoroutineScope()
    val activity = remember(context) { MobilePlayerPipController.findActivity(context) }
    val supportsPictureInPicture = remember(context) { MobilePlayerPipController.canEnter(context) }
    val isInPictureInPictureMode = MobilePlayerPipController.isInPictureInPictureMode
    val tutorialBlocksPlayback = state.mobileTutorialBlocksPlayback
    // Кнопка «Серии» в ряду управления раскрывает горизонтальную ленту поверх видео в обоих режимах.
    val episodesHandleVisible = ui.episodes.isNotEmpty()
    val episodesStripVisible = episodesHandleVisible && episodesExpanded
    val overlayExtraBottom = if (episodesStripVisible) EPISODES_STRIP_HEIGHT else 0.dp
    val tutorialVisible =
        state.mobileGestureTutorialReady &&
            state.showMobileGestureTutorial &&
            !isInPictureInPictureMode
    val pipSession = remember { MobilePlayerPipController.createSession() }
    val selectedSpeed = state.selectedSpeed
    val playerNamePrefix = stringResource(R.string.player_name_prefix)
    // Новая серия/стрим начинают со значений из state (позиция возобновления).
    val progress = rememberPlayerPlaybackProgressState(
        ui.activeIframeUrl,
        streamUrl,
        initialPositionMs = state.playbackPositionMs.takeIf { it > 0L } ?: state.resumeFromMs,
        initialDurationMs = state.playbackDurationMs,
    )
    var settingsMenuOpen by remember { mutableStateOf(false) }
    var settingsMenuPage by remember { mutableStateOf(MobilePlayerSettingsPage.Root) }
    var showRemainingTime by rememberSaveable { mutableStateOf(false) }
    var wantsPlay by remember { mutableStateOf(true) }
    // Замок управления: гасит жесты и панели, чтобы свайп к статус-бару не перематывал видео.
    var locked by rememberSaveable { mutableStateOf(false) }
    var unlockTouchToken by remember { mutableIntStateOf(0) }
    var unlockVisible by remember { mutableStateOf(false) }
    LaunchedEffect(unlockVisible, unlockTouchToken) {
        if (unlockVisible) {
            delay(MOBILE_PLAYER_UNLOCK_VISIBLE_DURATION)
            unlockVisible = false
        }
    }
    LaunchedEffect(locked) {
        if (!locked) unlockVisible = false
    }
    val endFlow = rememberPlayerEndFlowState(ui.activeIframeUrl, streamUrl)
    LaunchedEffect(nextEpisodeUnavailable) {
        if (nextEpisodeUnavailable != null) {
            endFlow.nextEpisodeUnavailable = nextEpisodeUnavailable
            onNextEpisodeUnavailableShown()
        }
    }
    val skipUi = rememberPlayerSkipUiState(ui.activeIframeUrl)
    val currentUrl = ui.playbackUrl
    val playbackConfigKey = rememberPlayerPlaybackKey(state, currentUrl)
    val mediaController = rememberPlayerMediaController()
    val castSupported = remember(context) { CastSupport.isSupported(context) }
    val castConnection = rememberMobileCastConnectionState()
    // Пока идёт Cast-сессия, локальный экран остаётся как есть (таймлайн/контролы видны) - сворачивать
    // в PiP незачем: видео и так уходит на приёмник, а не рендерится в локальном окне.
    SideEffect {
        pipSession.setEnabled(
            state.pictureInPictureEnabled && !tutorialBlocksPlayback && !castConnection.isCasting,
        )
    }
    val systemVolume = rememberPlayerSystemVolumeController()
    val volumeController = rememberPlayerVolumeController()
    val advancedVolumeEnabled = state.advancedPlayerVolumeEnabled
    val playerVolumeLevel by volumeController.volume.collectAsStateWithLifecycle()
    val playerVolumePercent = (playerVolumeLevel * 100f).roundToInt()

    val stepSeekToast = rememberPlayerStepSeekToastState(
        streamUrl = streamUrl,
        toastDuration = MOBILE_PLAYER_SEEK_TOAST_DURATION,
    )
    // Пока виден хинт восстановления, оверлей не автоскрываем:
    // кнопки «Сменить плеер/озвучку» и контролы должны оставаться на экране
    val recoveryHintVisible = ui.showRecoveryHint && !isInPictureInPictureMode
    val overlay = rememberMobilePlayerOverlayController(
        hideDelay = state.controlsAutoHideSeconds.seconds,
        canHide = {
            wantsPlay &&
                !settingsMenuOpen &&
                !episodesExpanded &&
                !progress.isSeeking &&
                !recoveryHintVisible &&
                !tutorialBlocksPlayback &&
                !castConnection.isCasting
        },
        wantsPlay = { wantsPlay },
        isPromptVisible = { endFlow.anyVisible },
    )

    LaunchedEffect(recoveryHintVisible) {
        if (recoveryHintVisible) {
            overlay.cancelHide()
            overlay.visible = true
        }
    }

    // Перезапускаем авто-скрытие после любого изменения playback/видимости UI.
    // Если таймер завершился, пока была открыта панель, повторно планируем его при закрытии панели.
    // Пауза открывает контролы только при переходе в paused. Изменение overlay.visible
    // не должно повторно показывать панель после ручного скрытия тапом.
    LaunchedEffect(wantsPlay) {
        if (!wantsPlay) {
            overlay.cancelHide()
            overlay.visible = true
        }
    }

    LaunchedEffect(
        wantsPlay,
        overlay.visible,
        settingsMenuOpen,
        episodesExpanded,
        progress.isSeeking,
        recoveryHintVisible,
        tutorialBlocksPlayback,
        castConnection.isCasting,
    ) {
        if (wantsPlay && overlay.visible) overlay.scheduleHide() else overlay.cancelHide()
    }

    // Видео-области при касте всё равно нет (кадры уходят на приёмник) - таймлайн и контролы
    // не должны прятаться сами по себе, иначе экран останется пустым без единой подсказки.
    LaunchedEffect(castConnection.isCasting) {
        if (castConnection.isCasting) {
            overlay.cancelHide()
            overlay.visible = true
        }
    }
    val gestures = rememberMobilePlayerGestureController(
        activity = activity,
        initialTransform = videoTransform,
        volumeLevelProvider = {
            if (advancedVolumeEnabled) {
                volumeController.volume.value
            } else {
                systemVolume.currentFraction()
            }
        },
        onVolumeChanged = { level ->
            if (advancedVolumeEnabled) {
                volumeController.setPercent((level * 100f).roundToInt())
            } else {
                systemVolume.setFraction(level)
            }
        },
        onGestureStart = { overlay.cancelHide() },
        onVideoTransformChanged = onVideoTransformChanged,
    )
    val effectiveSpeed = if (gestures.isSpeedBoosted) MOBILE_PLAYER_SPEED_BOOST else selectedSpeed
    val playbackShouldPlay = wantsPlay && !tutorialBlocksPlayback
    val transformScopeKey = remember(state.animeId, state.animeTitle, ui.activeBalancerName) {
        "${state.animeId}|${state.animeTitle}|${ui.activeBalancerName}"
    }

    DisposableEffect(pipSession) {
        MobilePlayerPipController.registerSession(pipSession)
        onDispose {
            MobilePlayerPipController.unregisterSession(pipSession)
        }
    }

    val player = mediaController
    PlayerKeepScreenOnEffect(
        player = player,
        ended = endFlow.ended,
    )

    val isBuffering = rememberPlayerBufferingState(player)
    val showRecoveryIndicator = rememberDelayedRecoveryIndicator(state.isPlaybackRecovering)
    val isMediaReady = rememberPlayerMediaReadyState(player, playbackConfigKey)

    PlayerMediaItemEffect(
        player = player,
        playbackKey = playbackConfigKey,
        state = state,
        playback = ui,
        shouldPlay = { playbackShouldPlay },
    )

    if (player == null) {
        PlayerBlackBackdrop()
        return
    }

    var mediaSeekable by remember(player) { mutableStateOf(player.isCurrentMediaItemSeekable) }
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) {
                mediaSeekable = player.isCurrentMediaItemSeekable
            }
        }
        player.addListener(listener)
        mediaSeekable = player.isCurrentMediaItemSeekable
        onDispose { player.removeListener(listener) }
    }

    // A screen transition can dispose the timeline during an active drag. Always release
    // ExoPlayer's temporary scrubbing mode so playback cannot remain suppressed.
    DisposableEffect(player, progress) {
        onDispose { player.setTimelineScrubbingMode(false) }
    }

    val trackMenu = rememberPlayerTrackMenu(player, state)
    val sleepTimer = rememberPlayerSleepTimer(player = player, onElapsed = { overlay.show() })

    LaunchedEffect(tutorialBlocksPlayback, isInPictureInPictureMode, player) {
        if (tutorialBlocksPlayback) {
            player.pause()
            overlay.visible = false
            overlay.cancelHide()
            settingsMenuOpen = false
            endFlow.hideAll()
            gestures.resetForPictureInPicture()
        }
    }

    val progressSource = remember(player, ui) {
        ui.toProgressSource()
    }
    // Позицию в progress пишут общий поллинг и перемотка, репортер только отчитывается во VM.
    val reporter = rememberPlayerProgressReporter(
        source = { progressSource },
        onEvent = onEvent,
    )
    val completionTracker = rememberPlayerCompletionTracker(
        contentKey = ui.activeIframeUrl,
        streamUrl = streamUrl,
        reporter = reporter,
        onEvent = onEvent,
    )

    val episodeEnd = PlayerEpisodeEndController(
        endFlow = endFlow,
        completionTracker = completionTracker,
        reporter = reporter,
        progress = progress,
        playback = ui,
        autoPlayNextEpisode = state.autoPlayNextEpisode,
        nextEpisodeDelaySeconds = state.nextEpisodeSwitchDelaySeconds,
        onEvent = onEvent,
        isPromptSuppressed = { isInPictureInPictureMode },
        onPromptShown = {
            overlay.visible = false
            settingsMenuOpen = false
            overlay.cancelHide()
        },
    )

    val seekController = rememberPlayerSeekController(
        player = player,
        progress = progress,
        reporter = reporter,
        stepSeekToast = stepSeekToast,
        onEpisodeEnd = episodeEnd::onEpisodeEnd,
        onLeftEnd = endFlow::onLeftEnd,
    )

    fun watchAgain() {
        episodeEnd.watchAgain(seekController::restartFromBeginning)
        overlay.show()
    }

    fun exitPlayer() {
        endFlow.hideAll()
        onEvent(PlayerState.Event.Back)
    }

    // Объявлен раньше PlayerListenerEffect и MobilePlayerPipEffect, поэтому освобождается после них:
    // clearMediaItems()/stop() идут уже без слушателя, иначе пустой плейлист выглядит концом серии.
    PlayerLifecycleEffect(
        player = player,
        reporter = reporter,
        fallbackDurationMs = { progress.duration },
        wantsPlay = { playbackShouldPlay },
        // Каст продолжает играть на приёмнике независимо от PiP - фон телефона тут ни при чём.
        keepPlayingOnPause = {
            pipSession.shouldKeepPlayingOnPause() || castConnection.isCasting
        },
        keepPlayingOnLeave = pipSession::shouldKeepPlayingOnPause,
        releaseOnStop = false,
        onPaused = endFlow::onPaused,
        onRelease = {
            player.clearMediaItems()
            player.stop()
        },
    )

    val masterUrl = ui.playbackUrl.takeIf { ui.videoHeightCap != null }
    val renderedQuality = rememberRenderedQuality(player, masterUrl, ui.activeQuality)
    // На экране и в меню показываем реально рендеримое качество (с учётом master-потока), иначе выбранное.
    val selectedQuality = renderedQuality ?: ui.activeQuality
    PlayerDecoderCapabilityEffect(player = player, onEvent = onEvent)

    PlayerVideoEnhancementOverloadEffect(
        player = player,
        enabled = state.videoEnhancementMode != VideoEnhancementMode.OFF,
        onEvent = onEvent,
    )

    PlayerQualityAdaptationEffect(
        streamUrl = streamUrl,
        player = player,
        enabled = ui.adaptiveQuality && !state.isOfflinePlayback,
        qualities = ui.qualityLabels,
        activeQuality = ui.activeQuality,
        ceilingHeight = ui.adaptiveCeilingHeight,
        masterUrl = masterUrl,
        onEvent = onEvent,
    )

    PlayerListenerEffect(
        player = player,
        skipUi = skipUi,
        stepSeekToast = stepSeekToast,
        fallbackDurationMs = { progress.duration },
        wantsPlay = { playbackShouldPlay },
        onWantsPlayChanged = {
            if (!tutorialBlocksPlayback) {
                wantsPlay = it
                if (!it) {
                    // Системные кнопки, Bluetooth и гарнитуры тоже должны открывать контролы на паузе.
                    overlay.cancelHide()
                    overlay.visible = true
                }
            }
        },
        // schedule выполняем в LaunchedEffect(wantsPlay), уже после обновления state.
        autoHide = { schedule -> if (!schedule) overlay.cancelHide() },
        onEpisodeEnd = episodeEnd::onEpisodeEnd,
        onEvent = onEvent,
    )
    MobilePlayerPipEffect(
        player = player,
        activity = activity,
        pipSession = pipSession,
        seekController = seekController,
    )

    LaunchedEffect(isInPictureInPictureMode) {
        if (isInPictureInPictureMode) {
            overlay.visible = false
            progress.isSeeking = false
            player.setTimelineScrubbingMode(false)
            endFlow.hideAll()
            gestures.resetForPictureInPicture()
            settingsMenuOpen = false
            overlay.cancelHide()
            stepSeekToast.clear()
        }
    }

    LaunchedEffect(transformScopeKey) {
        gestures.endTransformGesture()
        gestures.liveVideoTransform = videoTransform
    }

    LaunchedEffect(ui.activeIframeUrl) {
        settingsMenuOpen = false
    }

    PlayerEndPromptCountdownEffect(
        promptState = endFlow.nextEpisodePrompt,
        contentKey = ui.activeIframeUrl,
        onPromptStateChange = { endFlow.nextEpisodePrompt = it },
        onFinished = episodeEnd::playNextEpisode,
    )

    LaunchedEffect(episodesHandleVisible, overlay.visible, isInPictureInPictureMode) {
        if (!episodesHandleVisible || !overlay.visible || isInPictureInPictureMode) onEpisodesExpandedChange(false)
    }

    BackHandler(enabled = episodesExpanded && !isInPictureInPictureMode) {
        onEpisodesExpandedChange(false)
        overlay.show()
    }

    BackHandler(enabled = endFlow.anyVisible && !isInPictureInPictureMode) {
        endFlow.dismissNextEpisode()
        endFlow.finalEpisodeActionPrompt = null
        endFlow.nextEpisodeUnavailable = null
        overlay.show()
    }

    LaunchedEffect(videoTransform) {
        if (!gestures.transformGestureActive) {
            gestures.liveVideoTransform = videoTransform
        }
    }

    LaunchedEffect(player, effectiveSpeed, playbackShouldPlay) {
        player.setPlaybackSpeed(effectiveSpeed)
        player.playWhenReady = playbackShouldPlay
        pipSession.setPlaying(playbackShouldPlay, activity)
    }

    PlayerVolumeEffect(
        player = player,
        advancedVolumeEnabled = advancedVolumeEnabled,
        volumeLevel = playerVolumeLevel,
    )

    PlayerProgressPollingEffect(
        player = player,
        progress = progress,
        reporter = reporter,
        episodeKey = ui.activeIframeUrl,
        onPositionAtEnd = episodeEnd::onEpisodeEnd,
    )

    val skipper = rememberPlayerSegmentSkipper(
        player = player,
        skipUi = skipUi,
        seekController = seekController,
        progress = progress,
        isMediaReady = isMediaReady,
        skips = ui.activeSkips,
        onEvent = onEvent,
    )
    val activeSkip = skipper.activeSkip

    PlayerAutoSkipEffect(
        activeSkip = activeSkip,
        autoSkipOpeningsEndings = state.autoSkipOpeningsEndings,
        delaySeconds = state.autoSkipDelaySeconds,
        isPlaying = playbackShouldPlay,
        skipUi = skipUi,
        onSkipActiveSegment = { skipper.skip(reportSelection = false) },
        onActivated = {
            // Кнопка пропуска живёт только с панелью: открываем её на время отсчёта.
            if (!isInPictureInPictureMode && !tutorialBlocksPlayback) {
                overlay.visible = true
                overlay.cancelHide()
            }
        },
        onManualWindow = { delay(5.seconds) },
        onCompleted = { overlay.scheduleHide() },
    )

    // Корень держит фокус, чтобы клавиатура управляла плеером без предварительного клика.
    val keyboardFocusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { keyboardFocusRequester.requestFocus() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("player_view")
            .background(Color.Black)
            .onSizeChanged { gestures.updatePlayerSize(it) }
            .focusRequester(keyboardFocusRequester)
            .focusable()
            .onKeyEvent { event ->
                if (isInPictureInPictureMode || tutorialBlocksPlayback) return@onKeyEvent false
                when (event.toMobilePlayerKeyAction()) {
                    MobilePlayerKeyAction.PlayPause -> {
                        if (wantsPlay) player.pause() else player.play()
                    }

                    MobilePlayerKeyAction.SeekBackward ->
                        seekController.stepSeek(StepSeekDirection.Backward)

                    MobilePlayerKeyAction.SeekForward ->
                        seekController.stepSeek(StepSeekDirection.Forward)

                    null -> return@onKeyEvent false
                }
                overlay.show()
                true
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds(),
        ) {
            ContentFrame(
                player = player,
                surfaceType = SURFACE_TYPE_TEXTURE_VIEW,
                contentScale = playerContentScale(state.resizeMode, state.zoomLevel),
                keepContentOnReset = state.isPlaybackRecovering,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        // В PiP кадр целиком: сдвиг зума посчитан в пикселях полноэкранного плеера
                        // и в маленьком окне увёл бы картинку за край.
                        if (isInPictureInPictureMode) return@graphicsLayer
                        scaleX = gestures.liveVideoTransform.scale
                        scaleY = gestures.liveVideoTransform.scale
                        translationX = gestures.liveVideoTransform.offset.x
                        translationY = gestures.liveVideoTransform.offset.y
                    },
                shutter = {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(Color.Black),
                    )
                },
            )
        }

        PlayerSubtitleOverlay(
            player = player,
            style = state.subtitleStyle,
            modifier = Modifier.fillMaxSize(),
        )

        // TextureView keeps the video in Compose's composition layer, so this scrim
        // covers the complete viewport (including the video at any scale and subtitles).
        if (overlay.visible && !locked) {
            // Draw above the TextureView even when its video content is transformed/zoomed.
            Box(
                Modifier
                    // This overlay is a direct child of the full-screen player root, not of
                    // ContentFrame's clipped video viewport. The offscreen layer makes the
                    // translucent Compose scrim participate in the same window composition
                    // above Media3's TextureView, including the fitted side regions.
                    .matchParentSize()
                    .zIndex(10f)
                    // Keep the scrim in the window's normal Compose draw pass. An offscreen
                    // layer can be composed underneath the TextureView on some Android GPUs,
                    // leaving the fitted side regions visibly undimmed.
                    .background(Color.Black.copy(alpha = 0.36f)),
            )
        }

        // Keep every interactive layer above the viewport scrim and the TextureView.
        Box(Modifier.fillMaxSize().zIndex(20f)) {
        if (state.showVideoDiagnostics) {
            PlayerDiagnosticsOverlay(
                player = player,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 8.dp, top = 96.dp, end = 8.dp),
            )
        }


        MobilePlayerGestureLayer(
            enabled = !isInPictureInPictureMode && !tutorialBlocksPlayback,
            locked = locked,
            onTap = {
                if (locked) {
                    // A touch on the locked player must return focus to the video surface,
                    // not leave keyboard/accessibility focus trapped on a hidden control.
                    focusManager.clearFocus(force = true)
                    // При активной блокировке касание не должно оставлять панель «наготове»:
                    // после разблокировки она останется скрытой до следующего обычного тапа.
                    overlay.visible = false
                    overlay.cancelHide()
                    unlockVisible = true
                    unlockTouchToken++
                } else if (!castConnection.isCasting) {
                    overlay.toggle()
                }
            },
            onDoubleTap = seekController::stepSeek,
            onTransformStart = gestures::startTransformGesture,
            onTransform = gestures::applyVideoTransform,
            onTransformEnd = gestures::endTransformGesture,
            onVerticalDragStart = gestures::startVerticalGesture,
            onVerticalDrag = gestures::applyVerticalGesture,
            onVerticalDragEnd = gestures::endVerticalGesture,
            controlsActive = overlay.visible,
            onLongPressSeek = { direction, offsetMs ->
                seekController.seekByWithToast(direction, offsetMs)
            },
            onLongPressStart = gestures::startSpeedBoost,
            onLongPressEnd = gestures::endSpeedBoost,
        )

        val rootSize = gestures.playerSize
        val density = LocalDensity.current
        // Все элементы интерфейса привязаны к постоянной рамке 16:9.
        // Реальный размер/режим масштабирования видеокадра не должен сдвигать кнопки и подписи.
        val videoAspectRatio = 16f / 9f
        val useFittedVideoBounds = rootSize.width > 0 && rootSize.height > 0
        val videoWidthPx = if (useFittedVideoBounds) minOf(rootSize.width, (rootSize.height * videoAspectRatio).roundToInt()) else rootSize.width
        val videoHeightPx = if (useFittedVideoBounds) minOf(rootSize.height, (rootSize.width / videoAspectRatio).roundToInt()) else rootSize.height
        val videoLeftDp = with(density) { ((rootSize.width - videoWidthPx) / 2).toDp() }
        val videoTopDp = with(density) { ((rootSize.height - videoHeightPx) / 2).toDp() }
        val videoWidthDp = with(density) { videoWidthPx.toDp() }
        val videoHeightDp = with(density) { videoHeightPx.toDp() }
        val videoBottomInsetDp = with(density) { ((rootSize.height - videoHeightPx) / 2).toDp() }
        val videoLeftInsetDp = with(density) { ((rootSize.width - videoWidthPx) / 2).toDp() }
        val videoWidthFraction = if (rootSize.width > 0) videoWidthPx.toFloat() / rootSize.width else 1f
        val controlSize = mobilePlayerControlButtonSize(with(density) { rootSize.width.toDp() })
        val hasSideLetterboxing = videoLeftInsetDp >= 28.dp
        // Замок расположен справа сверху за границей видеокадра.
        val unlockRightOffset = if (hasSideLetterboxing) {
            ((videoLeftInsetDp - controlSize) / 2).coerceAtLeast(0.dp)
        } else 8.dp

        MobilePlayerTopBar(
            title = state.animeTitle,
            episode = ui.activeEpisode,
            episodeTitle = ui.activeEpisodeTitle,
            offlinePlayback = state.isOfflinePlayback,
            episodeFlags = ui.activeEpisodeFlags,
            qualityLabel = if (state.isOfflinePlayback || ui.qualityLabels.isEmpty()) "" else playerQualityButtonLabel(
                activeQuality = selectedQuality,
                adaptiveQuality = ui.adaptiveQuality,
                adaptiveLimitQuality = ui.adaptiveLimitLabel,
                adaptiveLimitBest = ui.adaptiveLimitBest,
            ),
            qualityOptions = ui.qualityLabels,
            dubbingLabel = ui.activeDubbingLabel.dubbingDisplayName().removePrefix("Озвучка ").removePrefix("озвучка "),
            balancerLabel = ui.activeBalancerLabel,
            onTrackSettings = {
                endFlow.hideAll()
                settingsMenuPage = MobilePlayerSettingsPage.Sources
                settingsMenuOpen = true
                overlay.visible = true
                overlay.cancelHide()
            },
            onEpisodeClick = {
                onEpisodesExpandedChange(!episodesExpanded)
                if (!episodesExpanded) overlay.cancelHide() else overlay.show()
            },
            onMoreMenuItem = { page ->
                endFlow.hideAll()
                settingsMenuPage = page
                settingsMenuOpen = true
                overlay.visible = true
                overlay.cancelHide()
            },
            onQualityClick = {
                endFlow.hideAll()
                settingsMenuPage = MobilePlayerSettingsPage.Quality
                settingsMenuOpen = true
                overlay.visible = true
                overlay.cancelHide()
            },
            selectedSpeed = selectedSpeed,
            onSpeedClick = {
                endFlow.hideAll()
                settingsMenuPage = MobilePlayerSettingsPage.Speed
                settingsMenuOpen = true
                overlay.visible = true
                overlay.cancelHide()
            },
            visible = overlay.visible && !locked && !isInPictureInPictureMode && !tutorialBlocksPlayback,
            episodeExpanded = episodesExpanded,
            trackSettingsExpanded = settingsMenuOpen && settingsMenuPage == MobilePlayerSettingsPage.Sources,
            modifier = Modifier.offset(x = videoLeftDp, y = videoTopDp).width(videoWidthDp).height(videoHeightDp),
        )

        // Рисуем кнопку после градиентной верхней панели: фон видео не должен затемнять Back.
        MobilePlayerBackButton(
            visible = overlay.visible && !locked && !isInPictureInPictureMode && !tutorialBlocksPlayback,
            onBack = {
                if (activity == null || !MobilePlayerPipController.enterOnBack(activity)) {
                    onEvent(PlayerState.Event.Back)
                }
            },
            buttonSize = controlSize,
            modifier = Modifier.align(Alignment.TopStart)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Start + WindowInsetsSides.Top))
                .offset(x = unlockRightOffset, y = videoTopDp + 8.dp),
        )

        if (settingsMenuOpen && !isInPictureInPictureMode && !tutorialBlocksPlayback) {
            MobilePlayerSettingsMenuSheet(
                model = MobilePlayerSettingsMenuModel(
                    servers = state.servers?.streams?.keys?.toList().orEmpty(),
                    selectedServer = state.servers?.selected,
                    qualities = ui.qualityLabels,
                    selectedQuality = selectedQuality,
                    adaptiveQuality = ui.adaptiveQuality,
                    adaptiveLimitQuality = ui.adaptiveLimitLabel,
                    adaptiveLimitBest = ui.adaptiveLimitBest,
                    speed = selectedSpeed,
                    audioTrackNames = trackMenu.audioOptions.map(PlayerTrackOption::label),
                    selectedAudioTrackIndex = trackMenu.selectedAudioIndex,
                    showAudioTracks = trackMenu.showAudioChoice,
                    dubbingNames = ui.dubbingNames,
                    dubbingEpisodeCounts = ui.dubbingEpisodeCounts,
                    dubbingViews = ui.dubbingViews,
                    dubbingAvailability = ui.dubbingAvailability,
                    selectedDubbingIndex = ui.currentDubbingIndex,
                    dubbingBalancerNames = ui.dubbingBalancerNames,
                    dubbingBalancerIndices = ui.dubbingBalancerIndices,
                    recommendedDubbingBalancerIndices = ui.recommendedDubbingBalancerIndices,
                    selectedBalancerGraphIndex = ui.selectedBalancerGraphIndex,
                    balancerNames = ui.balancerNames,
                    balancerAvailability = ui.balancerAvailability,
                    balancerExternal = ui.balancerExternal,
                    selectedBalancerIndex = ui.currentBalancerIndex,
                    subtitleTrackNames = trackMenu.subtitleOptions.map(PlayerTrackOption::label),
                    selectedSubtitleTrackIndex = trackMenu.selectedSubtitleIndex,
                    showSubtitleTracks = trackMenu.showSubtitleChoice,
                    subtitleStyle = state.subtitleStyle,
                    subtitleSyncOffsetMs = state.subtitleSyncOffsetMs,
                    activeExternalSubtitleId = state.activeExternalSubtitle?.id,
                    openSubtitlesAvailable = state.openSubtitlesAvailable,
                    openSubtitles = state.openSubtitles,
                    resizeMode = state.resizeMode,
                    orientationMode = state.playerOrientationMode,
                    autoBrightness = gestures.autoBrightness,
                    showVolume = advancedVolumeEnabled,
                    volumePercent = playerVolumePercent,
                    showStabilization = state.volumeStabilizationSupported,
                    stabilizationEnabled = state.volumeStabilizationEnabled,
                    sleepTimerMinutes = sleepTimer.selectedMinutes,
                    showDetails = state.animeId > 0,
                    showPictureInPicture = supportsPictureInPicture && !castConnection.isCasting,
                    pictureInPictureEnabled = state.pictureInPictureEnabled,
                    timeDisplaySettings = timeDisplaySettings,
                    videoEnhancementMode = state.videoEnhancementMode,
                    showCast = castSupported,
                ),
                actions = MobilePlayerSettingsMenuActions(
                    onServerSelected = { server ->
                        val position = player.currentPosition.coerceAtLeast(0L)
                        reporter.saveProgress(position, progress.duration)
                        onEvent(PlayerState.Event.ServerSelected(server, position))
                    },
                    onQualitySelected = { quality ->
                        val position = player.currentPosition.coerceAtLeast(0)
                        reporter.saveProgress(position, progress.duration)
                        onEvent(PlayerState.Event.QualitySelected(quality, position))
                    },
                    onAdaptiveQualityChange = { onEvent(PlayerState.Event.AdaptiveQualityToggled(it)) },
                    onAdaptiveLimitSelected = { quality ->
                        onEvent(
                            PlayerState.Event.AdaptiveQualityLimitSelected(
                                quality,
                                player.currentPosition.coerceAtLeast(0),
                            ),
                        )
                    },
                    onAdaptiveLimitBestSelected = { onEvent(PlayerState.Event.AdaptiveQualityLimitBestSelected) },
                    onSpeedSelected = { onEvent(PlayerState.Event.SpeedSelected(it)) },
                    onAudioTrackSelected = { index ->
                        trackMenu.selectAudio(index, player.currentPosition.coerceAtLeast(0L), onEvent)
                    },
                    onDubbingBalancerSelected = { dubbingIndex, balancerGraphIndex ->
                        val position = player.currentPosition.coerceAtLeast(0L)
                        reporter.saveProgress(position, progress.duration)
                        onEvent(PlayerState.Event.DubbingBalancerSelected(dubbingIndex, balancerGraphIndex, position))
                    },
                    onBalancerSelected = { index ->
                        val selectedName = ui.balancerNames.getOrNull(index)
                        val graphIndex = state.sourceGraph.balancers.indexOfFirst {
                            it.name.removePrefix(playerNamePrefix) == selectedName
                        }
                        if (graphIndex >= 0) {
                            onEvent(PlayerState.Event.BalancerSelected(graphIndex, player.currentPosition))
                        }
                    },
                    onSubtitleTrackSelected = { index ->
                        trackMenu.selectSubtitle(index, player.currentPosition.coerceAtLeast(0L), onEvent)
                    },
                    onSubtitleStyleChange = { onEvent(PlayerState.Event.SubtitleStyleChanged(it)) },
                    onSubtitleSyncOffsetChange = { onEvent(PlayerState.Event.SubtitleSyncOffsetChanged(it)) },
                    onOpenSubtitlesOpened = { onEvent(PlayerState.Event.OpenSubtitlesSheetOpened) },
                    onOpenSubtitlesLanguageChange = { onEvent(PlayerState.Event.OpenSubtitlesLanguageChanged(it)) },
                    onOpenSubtitlesQueryChange = { onEvent(PlayerState.Event.OpenSubtitlesQueryChanged(it)) },
                    onOpenSubtitlesSeasonChange = { onEvent(PlayerState.Event.OpenSubtitlesSeasonChanged(it)) },
                    onOpenSubtitlesEpisodeChange = { onEvent(PlayerState.Event.OpenSubtitlesEpisodeChanged(it)) },
                    onOpenSubtitlesMediaTypeChange = { onEvent(PlayerState.Event.OpenSubtitlesMediaTypeChanged(it)) },
                    onOpenSubtitlesCandidateSelected = { onEvent(PlayerState.Event.OpenSubtitlesCandidateSelected(it)) },
                    onOpenSubtitlesSearchSubmit = { onEvent(PlayerState.Event.OpenSubtitlesSearchSubmitted) },
                    onOpenSubtitlesTrackSelected = { item ->
                        onEvent(
                            PlayerState.Event.OpenSubtitlesTrackSelected(
                                item = item,
                                currentPosMs = player.currentPosition.coerceAtLeast(0L),
                            ),
                        )
                    },
                    onResizeModeSelected = { onEvent(PlayerState.Event.ResizeModeSelected(it)) },
                    onOrientationModeSelected = { onEvent(PlayerState.Event.OrientationModeSelected(it)) },
                    onAutoBrightnessChange = { gestures.setAutoBrightness(it) },
                    onVolumeChange = { volumeController.setPercent(it) },
                    onStabilizationChange = { onEvent(PlayerState.Event.VolumeStabilizationToggled(it)) },
                    onSleepTimerSelected = { minutes ->
                        if (minutes > 0) sleepTimer.set(minutes) else sleepTimer.cancel()
                    },
                    onDetails = { onEvent(PlayerState.Event.OpenDetails) },
                    onPictureInPictureChange = { onEvent(PlayerState.Event.PictureInPictureToggled(it)) },
                    onTimeDisplaySettingsChange = { settings ->
                        settingsScope.launch { playerSettingsStore.setPlayerTimeDisplaySettings(settings) }
                    },
                    onVideoEnhancementModeChange = { onEvent(PlayerState.Event.VideoEnhancementModeSelected(it)) },
                ),
                onDismiss = {
                    settingsMenuOpen = false
                    overlay.show()
                },
                initialPage = settingsMenuPage,
            )
        }

        MobilePlayerOverlay(
            modifier = Modifier.align(Alignment.Center),
            visible = overlay.visible && !locked && !isInPictureInPictureMode &&
                !tutorialBlocksPlayback && !settingsMenuOpen,
            wantsPlay = wantsPlay,
            // PiP is a clean video-only surface: never draw Compose loading controls over it.
            // When the control panel is hidden, MobilePlayerOverlay renders a standalone spinner
            // without the Play button's glass surface.
            loading = (isBuffering || showRecoveryIndicator) &&
                !isInPictureInPictureMode && !settingsMenuOpen && !locked && !tutorialBlocksPlayback,
            isSeeking = progress.isSeeking,
            seekEnabled = mediaSeekable,
            progress = progress,
            hasPrevEpisode = ui.hasPrevEpisode,
            hasNextEpisode = ui.hasNextEpisode,
            holdToSwitchEpisode = state.holdToConfirmEnabled,
            onPlayPause = {
                if (wantsPlay) {
                    player.pause()
                    overlay.show()
                } else {
                    player.play()
                    overlay.visible = false
                    overlay.cancelHide()
                }
            },
            onSeekStarted = {
                if (!progress.isSeeking) {
                    progress.isSeeking = true
                    overlay.visible = true
                    overlay.cancelHide()
                    // MediaController cannot call ExoPlayer's unstable API directly. This
                    // session command enables native Media3 scrubbing mode in the playback service.
                    player.setTimelineScrubbingMode(true)
                }
            },
            onSeekChange = { value ->
                progress.seekProgress = value
                overlay.visible = true
                overlay.cancelHide()
                val duration = progress.duration
                // In scrubbing mode ExoPlayer coalesces rapid seeks and keeps rendering preview
                // frames instead of aborting each in-flight seek. Taps are committed on release.
                if (progress.isSeeking && duration > 0L) {
                    player.seekTo((value * duration).toLong().coerceIn(0L, duration))
                }
            },
            onSeekFinished = {
                val wasScrubbing = progress.isSeeking
                val duration = progress.duration
                if (duration > 0L) {
                    val newPosition = (progress.seekProgress * duration).toLong().coerceIn(0L, duration)
                    seekController.seekTo(newPosition)
                }
                progress.isSeeking = false
                if (wasScrubbing) player.setTimelineScrubbingMode(false)
                overlay.show()
            },
            onStepSeek = seekController::stepSeek,
            onLongPressSeek = { direction ->
                seekController.seekByWithToast(direction, MOBILE_PLAYER_LONG_HOLD_SEEK_MS)
            },
            onPrevEpisode = { onEvent(PlayerState.Event.PrevEpisode) },
            onNextEpisode = {
                endFlow.hideAll()
                onEvent(PlayerState.Event.NextEpisode(PlayerNextEpisodeSource.Controls))
            },
            onTrackSettings = {
                endFlow.hideAll()
                settingsMenuPage = MobilePlayerSettingsPage.Sources
                settingsMenuOpen = true
                overlay.visible = true
                overlay.cancelHide()
            },
            onMoreActions = {
                endFlow.hideAll()
                settingsMenuPage = MobilePlayerSettingsPage.Root
                settingsMenuOpen = true
                overlay.visible = true
                overlay.cancelHide()
            },
            episodesAvailable = episodesHandleVisible,
            episodesExpanded = episodesExpanded,
            episodesStripVisible = episodesStripVisible,
            onEpisodesExpandedChange = { expanded ->
                onEpisodesExpandedChange(expanded)
                if (expanded) overlay.cancelHide() else overlay.show()
            },
            episodesStrip = {
                MobilePlayerEpisodesStrip(
                    episodes = ui.episodes,
                    currentEpisodeIndex = ui.currentEpisodeIndex,
                    animeId = state.animeId,
                    posterUrl = state.posterUrl,
                    onEpisodeSelected = { number ->
                        onEpisodesExpandedChange(false)
                        onEvent(PlayerState.Event.EpisodeSelected(number))
                        overlay.show()
                    },
                )
            },
            videoWidthFraction = videoWidthFraction,
            videoBottomInset = videoBottomInsetDp,
            timeDisplaySettings = timeDisplaySettings,
            showRemainingTime = showRemainingTime,
            onTimeCodeClick = { showRemainingTime = !showRemainingTime },
            dubbingLabel = ui.activeDubbingLabel.dubbingDisplayName().removePrefix("Озвучка ").removePrefix("озвучка "),
            balancerLabel = ui.activeBalancerLabel,
            qualityLabel = if (state.isOfflinePlayback || ui.qualityLabels.isEmpty()) "" else playerQualityButtonLabel(
                activeQuality = selectedQuality,
                adaptiveQuality = ui.adaptiveQuality,
                adaptiveLimitQuality = ui.adaptiveLimitLabel,
                adaptiveLimitBest = ui.adaptiveLimitBest,
            ),
            selectedSpeed = effectiveSpeed,
            onQualityClick = {
                endFlow.hideAll()
                settingsMenuPage = MobilePlayerSettingsPage.Quality
                settingsMenuOpen = true
                overlay.visible = true
                overlay.cancelHide()
            },
            onSpeedClick = {
                endFlow.hideAll()
                settingsMenuPage = MobilePlayerSettingsPage.Speed
                settingsMenuOpen = true
                overlay.visible = true
                overlay.cancelHide()
            },
        )

        MobilePlayerTimeOverlay(
            settings = timeDisplaySettings,
            displayTimeMs = progress.displayTimeMs,
            durationMs = progress.duration,
            controlsActive = overlay.visible && !locked && !isInPictureInPictureMode,
            videoTopInset = videoTopDp,
            videoBottomInset = videoBottomInsetDp,
            showRemainingTime = showRemainingTime,
            onTimeCodeClick = { showRemainingTime = !showRemainingTime },
            modifier = Modifier.fillMaxSize(),
        )

        val skipButtonBottomPadding by animateDpAsState(
            targetValue = if (overlay.visible && !isInPictureInPictureMode) 132.dp + overlayExtraBottom else 36.dp,
            animationSpec = tween(durationMillis = 220),
            label = "skipButtonBottomPadding",
        )

        // TODO(Android TV): перенести ручные кнопки пропуска в Android TV-версию и только после этого удалять их из Android-кода.
        MobilePlayerSkipButton(
            skip = activeSkip,
            countdownSeconds = skipUi.autoSkipRemainingSeconds(activeSkip?.key),
            countdownProgress = skipUi.autoSkipProgress(activeSkip?.key),
            onStay = {
                activeSkip?.let { skipUi.cancelAutoSkip(it.key) }
                if (overlay.visible) overlay.show()
            },
            onClick = {
                skipper.skip(reportSelection = true)
                // Панель не открываем принудительно, но не даём ей скрыться по таймеру.
                if (overlay.visible) overlay.show()
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(end = 18.dp, bottom = skipButtonBottomPadding),
        )

        MobilePlayerSeekRipple(
            text = stepSeekToast.text.takeUnless {
                isInPictureInPictureMode || tutorialBlocksPlayback
            },
            direction = stepSeekToast.direction,
            modifier = Modifier
                .align(Alignment.Center)
                .windowInsetsPadding(WindowInsets.navigationBars),
        )

        MobilePlayerSkipToast(
            // Тосты делят одну позицию, поэтому перемотка имеет приоритет.
            text = skipUi.snackbarText?.takeIf {
                stepSeekToast.text == null &&
                    !isInPictureInPictureMode &&
                    !tutorialBlocksPlayback
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                // Совпадает с seek-toast и не скачет при показе/скрытии control panel.
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 112.dp),
        )

        MobilePlayerZoomIndicator(
            visible = gestures.transformGestureActive &&
                !isInPictureInPictureMode &&
                !tutorialBlocksPlayback,
            scale = gestures.liveVideoTransform.scale,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 28.dp),
        )

        MobilePlayerGestureIndicator(
            visible = gestures.brightnessGestureActive &&
                !isInPictureInPictureMode &&
                !tutorialBlocksPlayback,
            icon = MobileVerticalGestureZone.Brightness.gestureIcon,
            percentText = gestures.brightnessLevel.toGesturePercentText(),
            modifier = Modifier
                .align(Alignment.Center),
        )

        MobilePlayerGestureIndicator(
            visible = gestures.volumeGestureActive &&
                !isInPictureInPictureMode &&
                !tutorialBlocksPlayback,
            icon = MobileVerticalGestureZone.Volume.gestureIcon,
            percentText = gestures.volumeLevel.toGesturePercentText(),
            modifier = Modifier
                .align(Alignment.Center),
        )

        MobilePlayerSpeedBoostIndicator(
            visible = gestures.isSpeedBoosted &&
                !isInPictureInPictureMode &&
                !tutorialBlocksPlayback,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 28.dp),
        )

        if (recoveryHintVisible && !tutorialBlocksPlayback) {
            MobilePlayerRecoveryHint(
                onChangePlayer = if (ui.canChangePlayer) {
                    {
                        settingsMenuPage = MobilePlayerSettingsPage.Sources
                settingsMenuOpen = true
                overlay.visible = true
                        overlay.cancelHide()
                    }
                } else {
                    null
                },
                onChangeDubbing = if (ui.canChangeDubbing) {
                    {
                        settingsMenuPage = MobilePlayerSettingsPage.Sources
                settingsMenuOpen = true
                overlay.visible = true
                        overlay.cancelHide()
                    }
                } else {
                    null
                },
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = 80.dp),
            )
        }

        if (endFlow.nextEpisodePrompt.isVisible &&
            ui.hasNextEpisode &&
            !isInPictureInPictureMode &&
            !tutorialBlocksPlayback
        ) {
            MobilePlayerEndPrompt(
                title = playerNextEpisodePromptTitle(endFlow.nextEpisodePrompt),
                primaryLabel = stringResource(R.string.player_watch_next),
                secondaryLabel = stringResource(R.string.player_watch_again),
                onPrimary = episodeEnd::playNextEpisode,
                onSecondary = ::watchAgain,
                tertiaryLabel = stringResource(R.string.player_exit),
                onTertiary = ::exitPlayer,
                modifier = Modifier.align(Alignment.Center),
            )
        }

        val finalAction = endFlow.finalEpisodeActionPrompt
        if (finalAction != null && !isInPictureInPictureMode && !tutorialBlocksPlayback) {
            val managesSubscriptions = finalAction == PlayerFinalEpisodeAction.ManageSubscriptions
            MobilePlayerEndPrompt(
                title = playerFinalEpisodePromptTitle(finalAction, ui.activeEpisode),
                subtitle = playerFinalEpisodePromptSubtitle(finalAction),
                primaryLabel = playerFinalEpisodePrimaryLabel(finalAction),
                secondaryLabel = stringResource(R.string.player_watch_again),
                onPrimary = {
                    if (managesSubscriptions) {
                        episodeEnd.manageSubscriptions()
                    } else {
                        episodeEnd.rateTitle()
                    }
                },
                onSecondary = ::watchAgain,
                tertiaryLabel = stringResource(R.string.player_exit),
                onTertiary = ::exitPlayer,
                modifier = Modifier.align(Alignment.Center),
            )
        }

        val unavailable = endFlow.nextEpisodeUnavailable
        if (
            unavailable != null &&
            unavailable.hasOtherSource &&
            !isInPictureInPictureMode &&
            !tutorialBlocksPlayback
        ) {
            MobilePlayerNextEpisodeSourcesPrompt(
                title = playerNextEpisodeUnavailableTitle(unavailable),
                subtitle = playerNextEpisodeUnavailableSubtitle(unavailable),
                options = unavailable.options,
                onSelect = { option ->
                    endFlow.nextEpisodeUnavailable = null
                    onEvent(PlayerState.Event.NextEpisodeSourceSelected(option.selection))
                },
                onCancel = { endFlow.nextEpisodeUnavailable = null },
                modifier = Modifier.align(Alignment.Center),
            )
        } else if (unavailable != null && !isInPictureInPictureMode && !tutorialBlocksPlayback) {
            MobilePlayerEndPrompt(
                title = playerNextEpisodeUnavailableTitle(unavailable),
                subtitle = playerNextEpisodeUnavailableSubtitle(unavailable),
                primaryLabel = playerNextEpisodeUnavailablePrimaryLabel(unavailable),
                secondaryLabel = playerNextEpisodeUnavailableSecondaryLabel(unavailable),
                onPrimary = {
                    endFlow.nextEpisodeUnavailable = null
                    if (unavailable.canSubscribe) episodeEnd.manageSubscriptions()
                },
                onSecondary = { endFlow.nextEpisodeUnavailable = null },
                modifier = Modifier.align(Alignment.Center),
            )
        }

        if (tutorialVisible) {
            MobilePlayerGestureTutorial(
                onDismiss = {
                    onEvent(PlayerState.Event.MobileGestureTutorialDismissed)
                },
            )
        }

        MobilePlayerLockButton(
            visible = overlay.visible && !locked && !isInPictureInPictureMode && !tutorialBlocksPlayback,
            onLock = {
                locked = true
                overlay.cancelHide()
                overlay.visible = false
            },
            buttonSize = controlSize,
            modifier = Modifier.align(Alignment.TopEnd).offset(x = -unlockRightOffset, y = videoTopDp + 8.dp),
        )

        MobilePlayerUnlockButton(
            visible = locked && unlockVisible && !isInPictureInPictureMode && !tutorialBlocksPlayback,
            onUnlock = {
                locked = false
                overlay.visible = false
                overlay.cancelHide()
            },
            holdRequired = state.holdToConfirmEnabled,
            onTouched = { unlockTouchToken++ },
            buttonSize = controlSize,
            modifier = Modifier.align(Alignment.TopEnd).offset(x = -unlockRightOffset, y = videoTopDp + 8.dp),
        )

        // Последний ребёнок Box - только так кнопка отключения гарантированно получает тапы
        // (иначе их перехватывает MobilePlayerGestureLayer выше по дереву). Сам индикатор не
        // перехватывает тапы вне кнопки, поэтому жесты и таймлайн/контролы под ним не глушатся.
        if (castConnection.isCasting) {
            MobileCastingIndicator(
                deviceName = castConnection.deviceName,
                onStopCasting = { stopCasting(context) },
                modifier = Modifier.align(Alignment.Center),
            )
        }
        }
    }
}

private const val MOBILE_PLAYER_LONG_HOLD_SEEK_MS = 88_000L
private const val MOBILE_PLAYER_SPEED_BOOST = 2f
private val MOBILE_PLAYER_UNLOCK_VISIBLE_DURATION = 3.seconds

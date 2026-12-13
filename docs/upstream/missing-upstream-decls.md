# Upstream-декларации, отсутствующие в форке

Сгенерировано аудитом слияния upstream/main. Найденные имена — кандидаты
на потерянный upstream-код после merge-разрешений. Часть — намеренные
удаления форка (помечать при проверке). Локальные val/var внутри функций
дают ложные срабатывания — проверяйте контекст.

## `app/src/main/kotlin/su/afk/yummy/tv/android/InterfaceRouterActivity.kt`
`openSelectedInterface`, `selectAndOpenInterface`, `selectedMode`, `showInterfaceModeDialog`

## `app/src/main/kotlin/su/afk/yummy/tv/android/image/CoilImageLoaderInstaller.kt`
`DISK_CACHE_BYTES`

## `app/src/main/kotlin/su/afk/yummy/tv/android/seasonal/SeasonalAppIconSwitcher.kt`
`ALIASES`, `current`, `desiredTheme`, `wanted`

## `core/designsystem/src/main/kotlin/su/afk/yummy/tv/core/designsystem/baseScreen/BaseBottomSheet.kt`
`animatedDismiss`, `closer`

## `core/designsystem/src/main/kotlin/su/afk/yummy/tv/core/designsystem/components/OfflineBanner.kt`
`mirrorActive`

## `core/designsystem/src/main/kotlin/su/afk/yummy/tv/core/designsystem/components/YummyPlayerLoadingIndicator.kt`
`MaxSweepAngle`, `MinSweepAngle`, `RotationDurationMs`, `ShadowRingColor`, `SweepDurationMs`, `SweepEasing`, `fgInset`, `fgSize`, `fgStroke`, `fgStrokePx`, `fgTopLeft`, `rotation`, `shadowInset`, `shadowOffsetY`, `shadowSize`, `shadowStroke`, `shadowStrokePx`, `shadowTopLeft`, `startAngle`, `sweep`, `sweepAngle`, `transition`

## `core/designsystem/src/main/kotlin/su/afk/yummy/tv/core/designsystem/mobile/MobileAlertDialog.kt`
`dialogWindow`

## `core/designsystem/src/main/kotlin/su/afk/yummy/tv/core/designsystem/mobile/MobileReactionsCard.kt`
`toggleHaptic`

## `core/designsystem/src/main/kotlin/su/afk/yummy/tv/core/designsystem/mobile/bar/MobileBottomBarDefaults.kt`
`floatingBarExtraPadding`

## `core/designsystem/src/main/kotlin/su/afk/yummy/tv/core/designsystem/mobile/cards/MobileCollectionCard.kt`
`COLLECTION_ROW_COLLAGE_ASPECT_RATIO`, `interactionSource`

## `core/designsystem/src/main/kotlin/su/afk/yummy/tv/core/designsystem/mobile/cards/MobileNewsCard.kt`
`NewsCategoryBadge`, `interactionSource`

## `core/designsystem/src/main/kotlin/su/afk/yummy/tv/core/designsystem/mobile/cards/MobilePosterCard.kt`
`interactionSource`

## `core/designsystem/src/main/kotlin/su/afk/yummy/tv/core/designsystem/mobile/cards/MobileProgressMediaCard.kt`
`interactionSource`

## `core/designsystem/src/main/kotlin/su/afk/yummy/tv/core/designsystem/mobile/cards/MobileTitleListCard.kt`
`interactionSource`

## `core/designsystem/src/main/kotlin/su/afk/yummy/tv/core/designsystem/mobile/cards/MobileTitleRowCard.kt`
`interactionSource`

## `core/designsystem/src/main/kotlin/su/afk/yummy/tv/core/designsystem/mobile/tabs/MobileChipTabs.kt`
`CONTAINER_ALPHA`, `SELECTED_CHIP_ALPHA`

## `core/preferences/src/main/kotlin/su/afk/yummy/tv/core/preferences/interface_language/AppInterfaceLanguageContext.kt`
`tag`

## `core/preferences/src/main/kotlin/su/afk/yummy/tv/core/preferences/interface_mode/SharedPreferencesAppInterfaceModePreferences.kt`
`SELECTED_MODE_KEY`

## `core/preferences/src/main/kotlin/su/afk/yummy/tv/core/preferences/settings/AppearanceSettingsStore.kt`
`mobileNavigationBarStyle`, `setMobileNavigationBarStyle`

## `core/preferences/src/main/kotlin/su/afk/yummy/tv/core/preferences/settings/datastore/DataStoreAppearanceSettingsStore.kt`
`mobileNavigationBarStyle`, `setMobileNavigationBarStyle`

## `feature/catalog/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/catalog/mobile/view/FilterChip.kt`
`backgroundColor`, `contentColor`, `shape`

## `feature/community/presentation/src/main/kotlin/su/afk/yummy/tv/feature/community/CommunityViewModel.kt`
`cachedBloggerVideos`, `cachedPosts`

## `feature/details/data/src/main/kotlin/su/afk/yummy/tv/data/details/repository/YaniAnimeEpisodeMetadataRepository.kt`
`images`

## `feature/details/data/src/main/kotlin/su/afk/yummy/tv/data/details/thumbnail/TmdbEpisodePreviews.kt`
`interfaceModePreferences`

## `feature/details/presentation/src/main/kotlin/su/afk/yummy/tv/feature/details/details/DetailsState.kt`
`RefreshSelected`, `isRefreshing`

## `feature/details/presentation/src/main/kotlin/su/afk/yummy/tv/feature/details/utils/DetailsTitleScriptUtils.kt`
`latin`, `other`

## `feature/details/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/details/mobile/details/view/DetailsMetaChips.kt`
`ageRating`

## `feature/details/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/details/mobile/details/view/DetailsMobileHero.kt`
`heroTopScrim`, `lightBackground`, `posterShape`

## `feature/details/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/details/mobile/details/view/DetailsPrimaryActions.kt`
`toggleHaptic`

## `feature/details/ui-tv/src/main/kotlin/su/afk/yummy/tv/feature/details/details/view/HeroEpisodesRow.kt`
`primary`

## `feature/details/ui-tv/src/main/kotlin/su/afk/yummy/tv/feature/details/details/view/HeroMetaRow.kt`
`released`

## `feature/home/data/src/main/kotlin/su/afk/yummy/tv/data/home/storage/mapper/HomeStorageMapper.kt`
`item`

## `feature/home/domain/src/main/kotlin/su/afk/yummy/tv/domain/home/usecase/GetRecentlyAiredScheduleUseCase.kt`
`lastAired`

## `feature/home/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/home/mobile/view/HomeMobileSearchBar.kt`
`label`, `shape`

## `feature/home/ui-tv/src/main/kotlin/su/afk/yummy/tv/feature/home/view/ContinueWatchingSection.kt`
`itemsSizeBeforeLongClick`, `sizeBefore`

## `feature/main/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/main/mobile/MobileMainGraph.kt`
`tabRootReady`

## `feature/main/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/main/mobile/view/MobileMainNavigationIcon.kt`
`AvatarIconSize`

## `feature/main/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/main/mobile/view/MobileMainScaffold.kt`
`isImeVisible`, `suiteState`, `surface`

## `feature/player/presentation/src/main/kotlin/su/afk/yummy/tv/feature/player/PlayerState.kt`
`keepVideoEnhancementOnFrameDrops`

## `feature/player/presentation/src/main/kotlin/su/afk/yummy/tv/feature/player/PlayerViewModel.kt`
`decoderStruggleWarned`, `qualities`, `raiseMasterCeiling`

## `feature/player/presentation/src/main/kotlin/su/afk/yummy/tv/feature/player/handler/PlayerSettingsHandler.kt`
`keepVideoEnhancementOnFrameDrops`

## `feature/player/presentation/src/main/kotlin/su/afk/yummy/tv/feature/player/mapper/PlayerPlaybackUiStateMapper.kt`
`syntheticMaster`

## `feature/player/presentation/src/main/kotlin/su/afk/yummy/tv/feature/player/utils/QualityAdaptationPolicy.kt`
`evaluateDeviceOnly`

## `feature/player/presentation/src/test/kotlin/su/afk/yummy/tv/feature/player/utils/QualityAdaptationPolicyTest.kt`
`deviceOnly`

## `feature/player/ui-common/src/main/kotlin/su/afk/yummy/tv/feature/player/common/utils/StepSeekUtils.kt`
`prefix`

## `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/PlayerMobileScreen.kt`
`SOURCE_TOAST_LONG_DURATION_MS`, `sourceToastLong`

## `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/model/MobilePlayerGestureController.kt`
`finishTransformGesture`

## `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/model/MobilePlayerSettingsMenuModel.kt`
`onPictureInPicture`

## `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/view/MobileNativePlayer.kt`
`orientationSheetOpen`, `settingsTrackTab`, `trackSheetOpen`

## `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/view/MobilePlayerActionButton.kt`
`DEFAULT_ICON_SIZE`, `MEDIUM_SCREEN_DP`, `REFERENCE_BUTTON_DP`, `WIDE_SCREEN_DP`, `actionButtonSize`, `background`, `borderColor`, `iconSize`, `shape`, `widthDp`

## `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/view/MobilePlayerBalancerSheet.kt`
`MobilePlayerBalancerRow`, `background`, `enabled`, `listState`, `metaColor`, `shape`, `textColor`

## `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/view/MobilePlayerCenterControls.kt`
`CENTER_PLAY_ICON_SIZE`, `CENTER_PLAY_SIZE`

## `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/view/MobilePlayerDubbingSheet.kt`
`enabled`, `scrollState`

## `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/view/MobilePlayerOverlay.kt`
`BOTTOM_BUTTONS_GAP`, `BOTTOM_BUTTONS_MIN_GAP`, `BOTTOM_BUTTON_MAX_SIZE`, `BOTTOM_BUTTON_MIN_SIZE`, `BOTTOM_SLOTS`, `BottomAction`, `COMPACT_WIDTH_DP`, `OverlayGradientBrush`, `buttonSize`, `compactPortrait`, `configuration`, `description`, `dubbingAction`, `episodesAction`, `icon`, `lockAction`, `onClick`, `orientationAction`, `qualityAction`, `settingsAction`, `speedAction`

## `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/view/MobilePlayerProgressRow.kt`
`MobileBufferedSlider`, `activeProgress`, `buffered`, `colors`, `sliderState`

## `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/view/MobilePlayerQualitySheet.kt`
`selected`

## `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/view/MobilePlayerSeekRipple.kt`
`SeekDropShape`, `createOutline`, `h`, `path`, `w`

## `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/view/MobilePlayerSkipButton.kt`
`shape`

## `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/view/MobilePlayerSpeedPage.kt`
`MobilePlayerSpeedChip`

## `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/view/MobilePlayerSubtitleStyleSection.kt`
`MobilePlayerSidePanelLabel`

## `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/view/MobilePlayerTopBar.kt`
`badgeText`

## `feature/player/ui-tv/src/main/kotlin/su/afk/yummy/tv/feature/player/PlayerTvScreen.kt`
`sourceToastLong`

## `feature/player/ui-tv/src/main/kotlin/su/afk/yummy/tv/feature/player/view/player/TvPlayerAllohaPanel.kt`
`LazyListScope`, `PanelSectionHeader`, `listState`, `maxPanelHeight`, `scrollIndex`, `selected`

## `feature/player/ui-tv/src/main/kotlin/su/afk/yummy/tv/feature/player/view/player/TvPlayerEpisodeRow.kt`
`label`

## `feature/player/ui-tv/src/main/kotlin/su/afk/yummy/tv/feature/player/view/player/TvPlayerInfoBar.kt`
`TvFlagFillerColor`, `TvFlagRecapColor`, `badgeText`, `infoText`

## `feature/player/ui-tv/src/main/kotlin/su/afk/yummy/tv/feature/player/view/player/TvPlayerSettingsOptionsPage.kt`
`focusIndex`, `hint`, `icons`, `labels`, `onSelect`, `option`, `swatches`, `title`

## `feature/posts/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/posts/mobile/list/PostsMobileScreen.kt`
`category`, `pagePosts`

## `feature/reviews/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/reviews/mobile/list/ReviewsListMobileScreen.kt`
`sortFlow`

## `feature/schedule/presentation/src/main/kotlin/su/afk/yummy/tv/feature/schedule/ScheduleState.kt`
`InLibraryFilterToggled`, `onlyInLibrary`

## `feature/schedule/presentation/src/main/kotlin/su/afk/yummy/tv/feature/schedule/ScheduleViewModel.kt`
`List`, `enabled`, `libraryAnimeIds`, `observeLibraryAnimeIds`

## `feature/schedule/presentation/src/main/kotlin/su/afk/yummy/tv/feature/schedule/deeplink/ScheduleDeepLinkResolver.kt`
`interfaceModePreferences`

## `feature/schedule/presentation/src/test/kotlin/su/afk/yummy/tv/feature/schedule/ScheduleViewModelTest.kt`
`libraryFlow`, `libraryRepository`

## `feature/schedule/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/schedule/mobile/ScheduleMobileScreen.kt`
`currentDayGroups`, `currentSelectedEpochDay`, `epochDay`, `group`, `showFilterChip`

## `feature/schedule/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/schedule/mobile/view/ScheduleMobileDateChip.kt`
`ACTIVE_BADGE_ALPHA`, `BADGE_CORNER_RADIUS`, `CHIP_CORNER_RADIUS`, `INACTIVE_BADGE_ALPHA`, `INACTIVE_CONTAINER_ALPHA`, `activeBadge`, `alpha`, `colors`, `fraction`, `inactiveBadge`, `onSurface`, `selectedContent`, `unselectedContent`

## `feature/schedule/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/schedule/mobile/view/ScheduleMobileDateChips.kt`
`DATE_CHIPS_VERTICAL_PADDING`, `DATE_CHIP_CORNER_RADIUS`, `group`

## `feature/schedule/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/schedule/mobile/view/ScheduleMobileReleaseCard.kt`
`shape`

## `feature/schedule/ui-tv/src/main/kotlin/su/afk/yummy/tv/feature/schedule/view/ScheduleDateChip.kt`
`chipColors`

## `feature/schedule/ui-tv/src/main/kotlin/su/afk/yummy/tv/feature/schedule/view/ScheduleReleaseRow.kt`
`posterUrls`, `remainingText`, `timeLabel`

## `feature/settings/presentation/src/main/kotlin/su/afk/yummy/tv/feature/settings/SettingsAnalytics.kt`
`EVENT_INTERFACE_MODE_SELECTED`, `EVENT_MINIMAL_DETAILS_TOGGLED`, `eventInterfaceModeSelected`, `eventMinimalDetailsToggled`

## `feature/settings/presentation/src/main/kotlin/su/afk/yummy/tv/feature/settings/SettingsState.kt`
`KeepVideoEnhancementOnFrameDropsToggled`, `MinimalDetailsToggled`, `OnboardingReset`, `keepVideoEnhancementOnFrameDrops`, `minimalDetails`, `onboardingResetAvailable`

## `feature/settings/presentation/src/main/kotlin/su/afk/yummy/tv/feature/settings/mapper/ReleaseNotesMapper.kt`
`AppReleaseNotes`

## `feature/settings/ui-common/src/main/kotlin/su/afk/yummy/tv/feature/settings/common/utils/SettingsFormatters.kt`
`optionalStringResource`

## `feature/settings/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/settings/mobile/SettingsMobileScreen.kt`
`repositoryUrl`

## `feature/settings/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/settings/mobile/view/SettingsMobileDialogsHost.kt`
`pendingInterfaceMode`

## `feature/settings/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/settings/mobile/view/SettingsMobileOptionRow.kt`
`VALUE_MAX_WIDTH_FRACTION`, `valueMaxWidth`

## `feature/settings/ui-tv/src/main/kotlin/su/afk/yummy/tv/feature/settings/SettingsTvScreen.kt`
`pendingInterfaceMode`

## `feature/settings/ui-tv/src/main/kotlin/su/afk/yummy/tv/feature/settings/view/category/SettingsTvAboutContent.kt`
`repositoryUrl`

## `source/anistar/data/src/main/kotlin/su/afk/yummy/tv/source/anistar/data/source/AnistarExtraVideoRepository.kt`
`findAvailability`, `lookup`, `malId`

## `source/anistar/data/src/test/kotlin/su/afk/yummy/tv/source/anistar/data/source/AnistarExtraSourceTest.kt`
`anistar`, `answer`, `availability`

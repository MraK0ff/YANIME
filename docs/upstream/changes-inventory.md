# Инвентарь отличий YANIME от upstream YummyTV

Сгенерировано: 2026-12-13T15:54:23+00:00
Merge-base: `1eee02a15` · upstream HEAD: `1eee02a15` · fork HEAD: `7e22f5f8e`

Регенерация: `python3 scripts/upstream/inventory.py` (см. `docs/upstream-sync.md`).

## Сводка

- Всего изменённых файлов: **720**

| Класс | Описание | Кол-во |
|---|---|---:|
| B | modified upstream file | 617 |
| C | newly created custom file | 98 |
| D | deleted upstream file | 5 |

## Топ-30 файлов по риску конфликта

Риск = (коммиты upstream за 6 мес.) × (строки upstream, удалённые/изменённые форком).
Файлы, где форк только добавляет строки, сливаются автоматически и в топ не попадают.

| Файл | Upstream/6мес | Удалено форком | Риск |
|---|---:|---:|---:|
| `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/view/MobileNativePlayer.kt` | 77 | 229 | 17633 |
| `feature/player/presentation/src/main/kotlin/su/afk/yummy/tv/feature/player/PlayerViewModel.kt` | 114 | 56 | 6384 |
| `feature/details/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/details/mobile/details/DetailsMobileScreen.kt` | 32 | 194 | 6208 |
| `README.md` | 26 | 233 | 6058 |
| `feature/settings/presentation/src/main/kotlin/su/afk/yummy/tv/feature/settings/SettingsViewModel.kt` | 91 | 41 | 3731 |
| `feature/settings/presentation/src/main/kotlin/su/afk/yummy/tv/feature/settings/SettingsState.kt` | 87 | 26 | 2262 |
| `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/view/MobilePlayerOverlay.kt` | 13 | 172 | 2236 |
| `feature/settings/presentation/src/main/kotlin/su/afk/yummy/tv/feature/settings/SettingsAnalytics.kt` | 53 | 32 | 1696 |
| `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/view/MobilePlayerBalancerSheet.kt` | 13 | 127 | 1651 |
| `feature/player/presentation/src/main/kotlin/su/afk/yummy/tv/feature/player/PlayerState.kt` | 76 | 21 | 1596 |
| `feature/settings/presentation/src/test/kotlin/su/afk/yummy/tv/feature/settings/SettingsViewModelTest.kt` | 27 | 54 | 1458 |
| `core/preferences/src/main/kotlin/su/afk/yummy/tv/core/preferences/settings/datastore/DataStoreSettingsStore.kt` | 46 | 29 | 1334 |
| `feature/schedule/presentation/src/main/kotlin/su/afk/yummy/tv/feature/schedule/ScheduleViewModel.kt` | 18 | 74 | 1332 |
| `feature/player/ui-tv/src/main/kotlin/su/afk/yummy/tv/feature/player/view/player/TvExoPlayerView.kt` | 69 | 19 | 1311 |
| `feature/home/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/home/mobile/HomeMobileScreen.kt` | 36 | 34 | 1224 |
| `feature/main/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/main/mobile/MobileMainGraph.kt` | 33 | 37 | 1221 |
| `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/view/MobilePlayerTopBar.kt` | 13 | 88 | 1144 |
| `app/src/main/AndroidManifest.xml` | 32 | 35 | 1120 |
| `gradle.properties` | 135 | 8 | 1080 |
| `feature/details/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/details/mobile/details/view/DetailsMobileHero.kt` | 16 | 67 | 1072 |
| `AGENTS.md` | 12 | 87 | 1044 |
| `feature/player/ui-tv/src/main/kotlin/su/afk/yummy/tv/feature/player/view/player/TvPlayerPanelsHost.kt` | 20 | 49 | 980 |
| `feature/settings/ui-common/src/main/kotlin/su/afk/yummy/tv/feature/settings/common/utils/SettingsFormatters.kt` | 19 | 49 | 931 |
| `feature/settings/ui-tv/src/main/kotlin/su/afk/yummy/tv/feature/settings/SettingsTvScreen.kt` | 14 | 66 | 924 |
| `feature/schedule/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/schedule/mobile/ScheduleMobileScreen.kt` | 15 | 61 | 915 |
| `feature/main/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/main/mobile/view/MobileMainScaffold.kt` | 12 | 67 | 804 |
| `core/designsystem/src/main/kotlin/su/afk/yummy/tv/core/designsystem/theme/YummyTvTheme.kt` | 9 | 88 | 792 |
| `feature/schedule/presentation/src/test/kotlin/su/afk/yummy/tv/feature/schedule/ScheduleViewModelTest.kt` | 8 | 95 | 760 |
| `feature/settings/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/settings/mobile/view/SettingsMobileDialogsHost.kt` | 16 | 43 | 688 |
| `feature/player/ui-tv/src/main/kotlin/su/afk/yummy/tv/feature/player/view/player/TvPlayerSettingsOptionsPage.kt` | 5 | 134 | 670 |

## Топ-20 файлов по churn (число коммитов форка, затрагивающих файл)

| Файл | Класс | Коммитов | +/− |
|---|---|---:|---:|
| `feature/details/presentation/src/main/res/values-ru/strings.xml` | B | 17 | +10/−0 |
| `feature/details/presentation/src/main/res/values-uk/strings.xml` | B | 17 | +10/−0 |
| `feature/details/presentation/src/main/res/values/strings.xml` | B | 16 | +10/−0 |
| `.github/workflows/ci.yml` | C | 15 | +344/−0 |
| `app/src/main/AndroidManifest.xml` | B | 14 | +278/−35 |
| `source/anistar/data/src/main/kotlin/su/afk/yummy/tv/source/anistar/data/network/AnistarApi.kt` | B | 14 | +168/−11 |
| `feature/details/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/details/mobile/details/view/DetailsMobileHero.kt` | B | 13 | +95/−67 |
| `feature/details/ui-tv/src/main/kotlin/su/afk/yummy/tv/feature/details/details/view/DetailsHero.kt` | B | 13 | +10/−14 |
| `feature/main/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/main/mobile/view/MobileMainNavigationBar.kt` | B | 13 | +266/−31 |
| `feature/settings/presentation/src/main/res/values-ru/strings.xml` | B | 13 | +72/−0 |
| `feature/settings/presentation/src/main/res/values/strings.xml` | B | 13 | +72/−0 |
| `feature/main/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/main/mobile/MobileMainGraph.kt` | B | 11 | +113/−37 |
| `feature/home/ui-tv/src/main/kotlin/su/afk/yummy/tv/feature/home/view/HomeFeedCard.kt` | B | 10 | +15/−11 |
| `feature/settings/presentation/src/main/res/values-uk/strings.xml` | B | 10 | +72/−0 |
| `core/designsystem/src/main/kotlin/su/afk/yummy/tv/core/designsystem/mobile/cards/MobilePosterCard.kt` | B | 9 | +50/−33 |
| `core/preferences/src/main/kotlin/su/afk/yummy/tv/core/preferences/settings/AppearanceSettingsStore.kt` | B | 9 | +20/−3 |
| `core/preferences/src/main/kotlin/su/afk/yummy/tv/core/preferences/settings/datastore/DataStoreSettingsStore.kt` | B | 9 | +50/−29 |
| `feature/home/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/home/mobile/HomeMobileScreen.kt` | B | 9 | +41/−34 |
| `feature/settings/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/settings/mobile/view/category/SettingsMobileAppearanceContent.kt` | B | 9 | +183/−7 |
| `source/anistar/data/src/main/kotlin/su/afk/yummy/tv/source/anistar/data/repository/AnistarCatalogRepository.kt` | C | 9 | +258/−0 |

## Добавленные файлы (класс C)

- `.circleci/config.yml`
- `.github/scripts/update_release_history.py`
- `.github/workflows/ci.yml`
- `.github/workflows/upstream-sync.yml`
- `app/src/main/kotlin/su/afk/yummy/tv/android/AndroidTvKeyActivationDispatcher.kt`
- `app/src/main/kotlin/su/afk/yummy/tv/android/ExternalPlaybackIntentHandler.kt`
- `app/src/main/res/drawable-nodpi/app_banner_image.webp`
- `app/src/main/res/drawable/app_banner.xml`
- `app/src/main/res/drawable/app_banner_forest.xml`
- `app/src/main/res/drawable/app_banner_gold.xml`
- `app/src/main/res/drawable/app_banner_graphite.xml`
- `app/src/main/res/drawable/app_banner_lavender.xml`
- `app/src/main/res/drawable/app_banner_mint.xml`
- `app/src/main/res/drawable/app_banner_ocean.xml`
- `app/src/main/res/drawable/app_banner_ruby.xml`
- `app/src/main/res/drawable/app_banner_sakura.xml`
- `app/src/main/res/drawable/app_banner_sunset.xml`
- `app/src/main/res/drawable/app_banner_warm_amber.xml`
- `app/src/main/res/drawable/yanime_banner_fox.xml`
- `app/src/main/res/drawable/yanime_banner_mark.xml`
- `app/src/main/res/drawable/yanime_banner_tagline.xml`
- `app/src/main/res/drawable/yanime_banner_wordmark.xml`
- `app/src/main/res/mipmap-anydpi/ic_launcher.xml`
- `app/src/main/res/values-ru/yanime_library_strings.xml`
- `app/src/main/res/values-uk/yanime_library_strings.xml`
- `app/src/main/res/values/yanime_library_strings.xml`
- `core/designsystem/src/main/kotlin/su/afk/yummy/tv/core/designsystem/components/ExpressiveWavyTimelineTrack.kt`
- `core/designsystem/src/main/kotlin/su/afk/yummy/tv/core/designsystem/focus/TvKeyActivationDispatcher.kt`
- `core/designsystem/src/main/kotlin/su/afk/yummy/tv/core/designsystem/locals/LocalLibraryFavoriteAnimeIds.kt`
- `core/designsystem/src/main/kotlin/su/afk/yummy/tv/core/designsystem/mobile/settings/MobileSettingOptionRow.kt`
- `core/designsystem/src/main/kotlin/su/afk/yummy/tv/core/designsystem/mobile/settings/MobileSettingRowIcon.kt`
- `core/designsystem/src/main/kotlin/su/afk/yummy/tv/core/designsystem/mobile/settings/MobileSettingSection.kt`
- `core/designsystem/src/main/kotlin/su/afk/yummy/tv/core/designsystem/mobile/settings/MobileSettingToggleRow.kt`
- `core/designsystem/src/main/kotlin/su/afk/yummy/tv/core/designsystem/seasonal/SeasonalAvatarWreath.kt`
- `core/designsystem/src/main/kotlin/su/afk/yummy/tv/core/designsystem/theme/YummyMotion.kt`
- `core/designsystem/src/main/kotlin/su/afk/yummy/tv/core/designsystem/theme/YummySpacing.kt`
- `core/model/src/main/kotlin/su/afk/yummy/tv/core/model/settings/PlayerTimeDisplaySettings.kt`
- `core/preferences/src/main/kotlin/su/afk/yummy/tv/core/preferences/device/DeviceTypeDetector.kt`
- `core/preferences/src/main/kotlin/su/afk/yummy/tv/core/preferences/settings/CacheSettingsStore.kt`
- `core/preferences/src/main/kotlin/su/afk/yummy/tv/core/preferences/settings/datastore/DataStoreCacheSettingsStore.kt`
- `core/storage/schemas/su.afk.yummy.tv.core.storage.db.AppDatabase/73.json`
- `core/storage/src/main/kotlin/su/afk/yummy/tv/core/storage/home/HomeNewReleaseEntry.kt`
- `docs/changelog/README.md`
- `docs/changelog/yanime.json`
- `docs/images/RecordVoiceOver.svg`
- `docs/images/VolumeUp.svg`
- `docs/images/voice-player-icon-comparison.svg`
- `docs/images/yanime-app-icon.svg`
- `docs/material3-expressive.md`
- `docs/technical-audit-2026-11-15.md`
- `docs/upstream-sync.md`
- `docs/upstream/changes-inventory.json`
- `docs/upstream/changes-inventory.md`
- `docs/upstream/hotspots.md`
- `docs/upstream/missing-upstream-decls.md`
- `feature/details/presentation/src/main/kotlin/su/afk/yummy/tv/feature/details/model/AnimeTitleCategory.kt`
- `feature/details/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/details/mobile/details/view/DetailsInfoBlock.kt`
- `feature/details/ui-tv/src/main/kotlin/su/afk/yummy/tv/feature/details/episodes/view/EpisodeWatchFilterTvAction.kt`
- `feature/home/data/src/main/kotlin/su/afk/yummy/tv/data/home/mapper/YaniVideoReleaseMapper.kt`
- `feature/home/data/src/main/kotlin/su/afk/yummy/tv/data/home/release/ReleaseIntelligence.kt`
- `feature/home/data/src/main/kotlin/su/afk/yummy/tv/data/home/release/ReleasePeerSync.kt`
- `feature/home/data/src/main/kotlin/su/afk/yummy/tv/data/home/utils/YaniNewReleaseTracker.kt`
- `feature/home/data/src/test/kotlin/su/afk/yummy/tv/data/home/mapper/YaniVideoReleaseMapperTest.kt`
- `feature/home/data/src/test/kotlin/su/afk/yummy/tv/data/home/release/ReleasePeerSyncTest.kt`
- `feature/home/data/src/test/kotlin/su/afk/yummy/tv/data/home/utils/YaniNewReleaseTrackerTest.kt`
- `feature/home/presentation/src/main/kotlin/su/afk/yummy/tv/feature/home/model/HomeEpisodeList.kt`
- `feature/home/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/home/mobile/view/HomeNewEpisodeActionsSheet.kt`
- `feature/home/ui-tv/src/main/kotlin/su/afk/yummy/tv/feature/home/view/TvNewEpisodeActionsDialog.kt`
- `feature/library/domain/src/main/kotlin/su/afk/yummy/tv/domain/library/usecase/ObserveLibraryFavoriteAnimeIdsUseCase.kt`
- `feature/main/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/main/mobile/view/MobileMainHeader.kt`
- `feature/player/ui-common/src/test/kotlin/su/afk/yummy/tv/feature/player/common/PlayerOriginRefererTest.kt`
- `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/model/MobilePlayerSettingsStoreAccess.kt`
- `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/view/MobilePlayerGlassStyle.kt`
- `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/view/MobilePlayerOrientationPage.kt`
- `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/view/MobilePlayerSeekToast.kt`
- `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/view/MobilePlayerSourcesPage.kt`
- `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/view/MobilePlayerTimeDisplayPage.kt`
- `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/view/MobilePlayerTimeOverlay.kt`
- `feature/player/ui-tv/src/main/kotlin/su/afk/yummy/tv/feature/player/view/player/TvPlayerTimeOverlay.kt`
- `feature/schedule/domain/src/main/kotlin/su/afk/yummy/tv/domain/schedule/model/AnimeEpisodeRelease.kt`
- `feature/schedule/presentation/src/test/kotlin/su/afk/yummy/tv/feature/schedule/mapper/ScheduleTimelineMapperTest.kt`
- `feature/schedule/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/schedule/mobile/view/ScheduleMobileFilterActions.kt`
- `scripts/upstream/check.sh`
- `scripts/upstream/extract_string_overrides.py`
- `scripts/upstream/fetch.sh`
- `scripts/upstream/inventory.py`
- `scripts/upstream/lib.sh`
- `scripts/upstream/report.sh`
- `scripts/upstream/sync.sh`
- `scripts/upstream/validate.sh`
- `site/assets/brand/app-icon.svg`
- `source/anistar/data/src/main/kotlin/su/afk/yummy/tv/source/anistar/data/repository/AnistarCatalogRepository.kt`
- `source/anistar/data/src/main/kotlin/su/afk/yummy/tv/source/anistar/data/source/AnistarTorrentSearchProvider.kt`
- `source/anistar/data/src/main/kotlin/su/afk/yummy/tv/source/anistar/data/utils/AnistarCatalogParser.kt`
- `source/anistar/data/src/main/kotlin/su/afk/yummy/tv/source/anistar/data/utils/AnistarDiagnosticTrace.kt`
- `source/anistar/data/src/test/kotlin/su/afk/yummy/tv/source/anistar/data/source/AnistarTorrentParserTest.kt`
- `source/anistar/data/src/test/kotlin/su/afk/yummy/tv/source/anistar/data/utils/AnistarCatalogParserTest.kt`
- `source/torrent/domain/src/main/kotlin/su/afk/yummy/tv/source/torrent/domain/repository/TorrentSearchProvider.kt`

## Удалённые файлы upstream (класс D)

- `.github/workflows/android-build.yml`
- `.github/workflows/unit-tests.yml`
- `app/src/main/res/drawable-xhdpi/app_banner.png`
- `source/anistar/data/src/main/kotlin/su/afk/yummy/tv/source/anistar/data/mapper/AnistarMapper.kt`
- `source/anistar/data/src/test/kotlin/su/afk/yummy/tv/source/anistar/data/mapper/AnistarMapperTest.kt`

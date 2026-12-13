# Инвентарь отличий YANIME от upstream YummyTV

Сгенерировано: 2026-12-13T06:26:18+00:00
Merge-base: `1eee02a15` · upstream HEAD: `1eee02a15` · fork HEAD: `5f9811497`

Регенерация: `python3 scripts/upstream/inventory.py` (см. `docs/upstream-sync.md`).

## Сводка

- Всего изменённых файлов: **716**

| Класс | Описание | Кол-во |
|---|---|---:|
| B | modified upstream file | 620 |
| C | newly created custom file | 91 |
| D | deleted upstream file | 5 |

## Топ-30 файлов по риску конфликта

Риск = (коммиты upstream за 6 мес.) × (строки upstream, удалённые/изменённые форком).
Файлы, где форк только добавляет строки, сливаются автоматически и в топ не попадают.

| Файл | Upstream/6мес | Удалено форком | Риск |
|---|---:|---:|---:|
| `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/view/MobileNativePlayer.kt` | 77 | 229 | 17633 |
| `feature/player/presentation/src/main/kotlin/su/afk/yummy/tv/feature/player/PlayerViewModel.kt` | 117 | 85 | 9945 |
| `feature/details/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/details/mobile/details/DetailsMobileScreen.kt` | 32 | 194 | 6208 |
| `README.md` | 26 | 233 | 6058 |
| `feature/settings/presentation/src/main/kotlin/su/afk/yummy/tv/feature/settings/SettingsViewModel.kt` | 93 | 41 | 3813 |
| `gradle.properties` | 136 | 25 | 3400 |
| `feature/settings/presentation/src/main/res/values-ru/strings.xml` | 67 | 43 | 2881 |
| `feature/settings/presentation/src/main/res/values/strings.xml` | 64 | 44 | 2816 |
| `feature/settings/presentation/src/main/res/values-uk/strings.xml` | 65 | 38 | 2470 |
| `feature/settings/presentation/src/main/kotlin/su/afk/yummy/tv/feature/settings/SettingsState.kt` | 88 | 26 | 2288 |
| `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/view/MobilePlayerOverlay.kt` | 13 | 172 | 2236 |
| `feature/settings/presentation/src/main/kotlin/su/afk/yummy/tv/feature/settings/SettingsAnalytics.kt` | 53 | 32 | 1696 |
| `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/view/MobilePlayerBalancerSheet.kt` | 13 | 127 | 1651 |
| `feature/player/presentation/src/main/kotlin/su/afk/yummy/tv/feature/player/PlayerState.kt` | 77 | 21 | 1617 |
| `feature/player/presentation/src/main/res/values-ru/strings.xml` | 61 | 25 | 1525 |
| `feature/settings/presentation/src/test/kotlin/su/afk/yummy/tv/feature/settings/SettingsViewModelTest.kt` | 27 | 55 | 1485 |
| `feature/player/presentation/src/main/res/values/strings.xml` | 60 | 24 | 1440 |
| `core/preferences/src/main/kotlin/su/afk/yummy/tv/core/preferences/settings/datastore/DataStoreSettingsStore.kt` | 46 | 29 | 1334 |
| `feature/schedule/presentation/src/main/kotlin/su/afk/yummy/tv/feature/schedule/ScheduleViewModel.kt` | 18 | 74 | 1332 |
| `feature/player/ui-tv/src/main/kotlin/su/afk/yummy/tv/feature/player/view/player/TvExoPlayerView.kt` | 69 | 19 | 1311 |
| `feature/home/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/home/mobile/HomeMobileScreen.kt` | 36 | 34 | 1224 |
| `feature/main/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/main/mobile/MobileMainGraph.kt` | 33 | 37 | 1221 |
| `app/src/main/AndroidManifest.xml` | 33 | 35 | 1155 |
| `feature/player/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/player/mobile/view/MobilePlayerTopBar.kt` | 13 | 88 | 1144 |
| `AGENTS.md` | 13 | 87 | 1131 |
| `feature/player/presentation/src/main/res/values-uk/strings.xml` | 47 | 24 | 1128 |
| `feature/details/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/details/mobile/details/view/DetailsMobileHero.kt` | 16 | 67 | 1072 |
| `feature/player/ui-tv/src/main/kotlin/su/afk/yummy/tv/feature/player/view/player/TvPlayerPanelsHost.kt` | 20 | 49 | 980 |
| `feature/settings/ui-common/src/main/kotlin/su/afk/yummy/tv/feature/settings/common/utils/SettingsFormatters.kt` | 19 | 49 | 931 |
| `feature/settings/ui-tv/src/main/kotlin/su/afk/yummy/tv/feature/settings/SettingsTvScreen.kt` | 14 | 66 | 924 |

## Топ-20 файлов по churn (число коммитов форка, затрагивающих файл)

| Файл | Класс | Коммитов | +/− |
|---|---|---:|---:|
| `.github/workflows/ci.yml` | C | 15 | +344/−0 |
| `app/src/main/AndroidManifest.xml` | B | 14 | +278/−35 |
| `feature/details/presentation/src/main/res/values-ru/strings.xml` | B | 14 | +14/−14 |
| `feature/details/presentation/src/main/res/values-uk/strings.xml` | B | 14 | +13/−13 |
| `source/anistar/data/src/main/kotlin/su/afk/yummy/tv/source/anistar/data/network/AnistarApi.kt` | B | 14 | +168/−11 |
| `feature/details/presentation/src/main/res/values/strings.xml` | B | 13 | +13/−13 |
| `feature/details/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/details/mobile/details/view/DetailsMobileHero.kt` | B | 13 | +95/−67 |
| `feature/main/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/main/mobile/view/MobileMainNavigationBar.kt` | B | 13 | +266/−31 |
| `feature/details/ui-tv/src/main/kotlin/su/afk/yummy/tv/feature/details/details/view/DetailsHero.kt` | B | 12 | +9/−16 |
| `feature/main/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/main/mobile/MobileMainGraph.kt` | B | 11 | +113/−37 |
| `feature/settings/presentation/src/main/res/values-ru/strings.xml` | B | 11 | +114/−43 |
| `feature/settings/presentation/src/main/res/values/strings.xml` | B | 11 | +115/−44 |
| `feature/home/ui-tv/src/main/kotlin/su/afk/yummy/tv/feature/home/view/HomeFeedCard.kt` | B | 10 | +15/−11 |
| `core/designsystem/src/main/kotlin/su/afk/yummy/tv/core/designsystem/mobile/cards/MobilePosterCard.kt` | B | 9 | +50/−33 |
| `core/preferences/src/main/kotlin/su/afk/yummy/tv/core/preferences/settings/AppearanceSettingsStore.kt` | B | 9 | +20/−3 |
| `core/preferences/src/main/kotlin/su/afk/yummy/tv/core/preferences/settings/datastore/DataStoreSettingsStore.kt` | B | 9 | +50/−29 |
| `feature/home/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/home/mobile/HomeMobileScreen.kt` | B | 9 | +41/−34 |
| `feature/settings/ui-mobile/src/main/kotlin/su/afk/yummy/tv/feature/settings/mobile/view/category/SettingsMobileAppearanceContent.kt` | B | 9 | +183/−7 |
| `source/anistar/data/src/main/kotlin/su/afk/yummy/tv/source/anistar/data/repository/AnistarCatalogRepository.kt` | C | 9 | +258/−0 |
| `app/src/main/kotlin/su/afk/yummy/tv/android/MobileActivity.kt` | B | 8 | +25/−1 |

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

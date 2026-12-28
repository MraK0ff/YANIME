# Desktop fork parity audit

Baseline: `upstream-sync/2026-12-28-4511cc258`.

Desktop includes shared data and presentation modules plus dedicated UI modules for account, home, catalog, library, schedule, details, player, settings, community, downloads and watch-later. Module inclusion alone does not prove functional parity.

## Verified entry-point changes

- Window, tray and episode notifications use YANIME consistently.
- Native package name uses YANIME. Bundle ID, upgrade UUID, preferences node and URI scheme remain unchanged for compatibility.

## Remaining verification

Compare Android mobile, TV and Desktop behavior at the same revision. Verify navigation, persistence, errors, retries, offline handling and actual user actions, not only module wiring.

| Area | Verify |
| --- | --- |
| Home, catalog, library | Search, filters, pagination, favorites, progress and retry |
| Details, schedule | Episode state, schedule filters and watch-later |
| Player | Source, voice, quality, progress, fullscreen, keyboard and recovery |
| Account, community | Authentication, profiles, comments, reviews, posts and messages |
| Downloads | Queue, cancellation, restart recovery, offline playback and storage errors |
| Settings | Language, theme, persisted preferences and platform limitations |
| Window | Resize, focus, keyboard shortcuts, tray, accessibility and HiDPI |

Implement confirmed gaps using existing shared contracts and dedicated desktop UI. Do not claim parity without runtime validation.

## Validation

Desktop JVM validation is allowed by repository agent rules:

```sh
./gradlew :desktopApp:test :desktopApp:packageDistributionForCurrentOS
```

Android checks must be run by the user or CI:

```sh
./gradlew :app:lintDebug testDebugUnitTest
```

Verify native packaging and tray behavior on each supported desktop OS before release.

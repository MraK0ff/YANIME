# YANIME Desktop

Native Windows and Linux desktop target built with Compose Desktop/JVM. It talks directly to the public Yani API and does not require a user-operated server.

## Build

Requirements: JDK 21 and the repository Gradle wrapper.

- Windows development: `gradlew.bat :desktop:run`
- Linux development: `./gradlew :desktop:run`
- Windows installers: `gradlew.bat :desktop:packageExe :desktop:packageMsi`
- Debian package: `./gradlew :desktop:packageDeb`
- Linux application image: `./gradlew :desktop:createDistributable`

The `.github/workflows/desktop.yml` workflow builds Windows EXE/MSI and Linux DEB/AppImage artifacts.

## Implemented

- Native Compose Desktop application with adaptive catalog grid.
- Yani catalog search, random title selection, pagination, posters, anime details and episode/source listing.
- Catalog filters: genre, type, status, season, age rating, year range and sorting.
- Yani release schedule with episode count and next release time.
- Local library (saved anime), library search and watch history with source-open timestamps.
- Local persistent data in the platform user-data directory; no account or external sync is needed for these features.
- Portable JSON backup/restore containing the library, history, theme and UI scale. Import merges saved titles and history rather than silently discarding existing local entries.
- Dark/light theme and UI scale.
- External opening of validated HTTP(S) episode source URLs.
- Windows and Linux packaging workflow.

## Not yet feature-equivalent to Android / Android TV

This is a separate JVM application, not an Android runtime wrapper. The Android Hilt/AndroidX dependency graph cannot be loaded unchanged in a desktop JVM. The following functionality still requires a proper platform port and must not be considered implemented:

- Embedded player, playback session management, quality/audio/subtitle selection, playback progress and resume.
- Existing source extraction pipeline and provider-specific playback sessions (including AniStar, Kodik, CVH and other extractors).
- Torrent search/streaming and torrent session lifecycle.
- Yani account sign-in, profile, server-side collections, ratings and account-backed history.
- Download manager and background download lifecycle.
- Schedule, release tracking, notifications, comments, reviews, community and other Android feature modules.
- Full settings parity and cross-device synchronization.

The current episode action opens the provider URL in the operating system browser. It does not resolve or play the stream inside YANIME.

## Data and privacy

Library and history data are stored locally under the user's application data directory. A JSON backup is created only when the user explicitly exports it. No YANIME-owned server or background telemetry service is introduced by this desktop module.

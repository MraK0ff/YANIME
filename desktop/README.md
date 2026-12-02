# YANIME Desktop

The Desktop client is a native Compose Multiplatform/JVM application for Windows and Linux. It uses the public Yani API directly; it does not require a user-operated server.

## Build

Requirements: JDK 21 and the repository Gradle wrapper.

- Windows: `gradlew.bat :desktop:run`
- Linux: `./gradlew :desktop:run`
- Windows installers: `gradlew.bat :desktop:packageExe :desktop:packageMsi`
- Debian package: `./gradlew :desktop:packageDeb`
- Linux application image: `./gradlew :desktop:createDistributable`

GitHub Actions in `.github/workflows/desktop.yml` packages Windows EXE/MSI and Linux DEB/AppImage artifacts.

## Implemented in the Desktop target

- Native Compose Desktop window and responsive catalog layout.
- Direct Yani API catalog search, random title selection and pagination.
- Anime detail metadata and available video/source listing from Yani.
- Poster loading with network timeouts and HTTPS-only URL normalization.
- Local theme and UI-scale preferences.
- Import/export of the Desktop preferences file.
- Windows and Linux packaging workflow.

## Not yet ported

The Desktop target is not yet feature-equivalent to Android/Android TV. In particular, the Android source/DI stack is not wired into this JVM application; native in-app playback, source-specific stream extraction (including AniStar), torrent integration, account/profile, synchronized library/history, downloads and full settings migration remain separate porting work. Episode source links currently open in the system browser rather than an embedded player.

Do not treat the Desktop target as a finished replacement for the Android application until these items are implemented and the Windows/Linux builds and runtime flows have been verified.

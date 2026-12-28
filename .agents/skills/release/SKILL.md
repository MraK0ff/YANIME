---
name: release
description: Prepare a YANIME version, beta or stable release candidate by checking versionName/versionCode, build variants, changelog, release notes, CI and attribution. Use when preparing a release but not for publishing without authorization.
---

# YANIME release preparation

## Read first
- `docs/release-and-ci.md`
- `docs/beta-updates.md`
- `docs/changelog/README.md`
- `CODING_GUIDELINES.md` release, Git and attribution sections

## Preflight
1. Confirm whether the target is stable or pre-release.
2. Inspect current `yummytv.versionName` and `yummytv.versionCode` in `gradle.properties`.
3. Keep versionCode strictly increasing. Follow the documented beta numbering and GitHub prerelease flag semantics.
4. Verify tag/version convention, release assets and expected APK name from current release docs/workflow.
5. Review `README.md`, `README.en.md`, `docs/changelog/yanime.json` and release notes for accuracy.
6. Confirm no secrets or signing credentials are committed.

## Validation
Агентам ЗАПРЕЩЕНО запускать Gradle (правило AGENTS.md §5): проверки выполняет пользователь/CI, агент фиксирует их статус по факту, не запуская сборку сам.
- `./gradlew :app:lintDebug --stacktrace`.
- Relevant unit tests.
- `./gradlew :app:assembleReleaseDebug --stacktrace` for the CI optimized-build check when available.
- Check the actual GitHub Actions result; a started workflow is not a pass.
- Understand that releaseDebug is debug-signed and is not a production-signed release artifact.

## Authorization boundary
Preparing a release candidate and publishing a release are different actions. Do not create/publish a GitHub Release, tag, upload APK, change latest/prerelease status, or deploy unless the user explicitly authorizes publication.

## Completion
Report proposed versionName/versionCode, checks and results, changed release notes, CI status and any signing/device verification still required.

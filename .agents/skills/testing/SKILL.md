---
name: testing
description: Choose, write, run, and diagnose the appropriate YANIME unit, module, lint, compile, or Compose UI tests after changing Kotlin, domain logic, persistence, networking, navigation, or UI behavior.
---

# YANIME testing workflow

## Select the correct layer
1. Read `docs/unit.md` for JVM/unit tests and `docs/ui-tests.md` for Compose instrumentation tests.
2. Use unit tests for pure logic, use cases, ViewModels, handlers, mappers and source parsing.
3. Use instrumented Compose tests only for observable UI behavior that needs semantics, interaction or focus verification; follow the repository's documented policy for adding UI tests.
4. Do not write flaky tests against live providers, real CDN, iframe players or external services. Prefer deterministic fakes and sanitized fixtures.

## Unit-test conventions
- Follow `:core:testing` and `BaseUnitTest` where documented.
- Use JUnit4 and the project's MockK conventions.
- Keep test data deterministic and local to the module.
- Cover success, failure, retry, boundary, cancellation and state-transition behavior as relevant.
- Add regression coverage for a fixed bug when the behavior is testable.

## Commands

Агентам ЗАПРЕЩЕНО запускать Gradle (правило AGENTS.md §5): команды ниже — справка для пользователя/CI. Агент пишет тесты и статически проверяет их, а в отчёте перечисляет, что должен прогнать пользователь.

```bash
# Common unit-test task for Android modules
./gradlew testDebugUnitTest

# Specific Android module (confirm the task exists)
./gradlew :feature:<name>:presentation:testDebugUnitTest

# JVM-only module (confirm the task exists)
./gradlew :feature:<name>:domain:test

# Lint
./gradlew :app:lintDebug --stacktrace

# CI-equivalent optimized compile/build
./gradlew :app:assembleReleaseDebug --stacktrace

# Specific instrumented Compose UI module (device/emulator required)
./gradlew :feature:<name>:ui-mobile:connectedDebugAndroidTest
```

Use `./gradlew tasks` or `./gradlew :<module>:tasks` to confirm available tasks; module names and variants differ.

## Diagnose failures
1. Find the first meaningful failure, not merely the final BUILD FAILED line.
2. Distinguish product regression, flaky test, missing Android SDK/device, unavailable dependency/network and environment misconfiguration.
3. Never delete, skip, weaken or rewrite assertions only to obtain a green run.
4. Re-run the narrowest failing test after a fix, then broader relevant checks.

## Report
List exact commands, exit/result status, test counts if available, and checks not run. Distinguish local execution from GitHub Actions.

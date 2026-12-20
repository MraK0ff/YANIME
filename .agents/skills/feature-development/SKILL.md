---
name: feature-development
description: Implement a new YANIME feature or a substantial behavior change. Use when adding user-facing functionality, changing feature contracts, or extending an existing Android/mobile/TV feature.
---

# Feature development

## 1. Establish context
1. Read root `AGENTS.md` and `CODING_GUIDELINES.md`.
2. Read `docs/architecture.md` and the feature's relevant documentation.
3. Inspect the feature's existing modules, neighboring implementations, API contracts, tests and Gradle dependencies.
4. Confirm whether the change affects mobile, Android TV, both, offline behavior, navigation, notifications or player playback.

## 2. Plan
1. Restate expected behavior and acceptance criteria.
2. Identify the smallest layer(s) that should change.
3. Identify public contracts, persistence, migration, permissions, compatibility and upstream-conflict risks.
4. Prefer extending existing interfaces and patterns over creating parallel abstractions.
5. Ask only when a product decision or destructive action is genuinely ambiguous; do not ask for facts already present in the repository.

## 3. Implement
1. Keep domain logic in the domain layer; keep Android/network/storage details in data; keep UI state and event handling in presentation.
2. Keep mobile and TV UI separate when interaction models differ.
3. Reuse `core:designsystem`, existing navigation contracts and shared models.
4. Add dependencies only after checking existing APIs and Version Catalog.
5. Keep the diff focused. Do not perform opportunistic broad refactoring.

## 4. Verify
1. Add tests for changed business rules and regression-prone behavior.
2. Run focused module tests, then relevant lint/compile/build checks.
3. Review the complete diff and inspect all affected call sites.
4. Update relevant docs, README and changelog when user-visible behavior changes.

## Completion
Report behavior delivered, modules/files changed, commands executed and actual results, plus any unverified device/network scenarios.

---
name: compose-ui
description: Implement or review Jetpack Compose UI in YANIME, including Material 3 Expressive, shared presentation state, mobile and Android TV layouts, focus navigation, accessibility, animations, lazy lists, sheets, and design-system components.
---

# Compose UI workflow

## Read first
- `CODING_GUIDELINES.md` sections on Compose, Material 3 and glass UI.
- `docs/material3-expressive.md`
- `docs/mobile-tv-ui-sharing.md`
- `docs/tv-focus.md` for TV
- `docs/insets-and-sheets.md` for system bars and sheets
- `docs/image-loading-and-memory.md` for images and lazy lists
- `docs/mvi-presentation.md` and `docs/ui-tests.md` as applicable

## Design and architecture
1. Inspect existing components in `:core:designsystem` before creating a new component or token.
2. Keep screen composables as composition/wiring boundaries; reusable/private view components belong in the established `.view` package.
3. Keep business logic in ViewModel/handlers/use cases. UI renders state and emits events.
4. Keep mobile and TV layout/input behavior separate when their interaction patterns differ; share only genuinely common elements.
5. Use stable domain keys in lazy layouts. Use contentType only for genuinely different item structures.
6. Use Compose effects for side effects with correct keys; never trigger network, navigation or mutable work directly during composition.
7. Preserve accessibility semantics, meaningful labels, focus order, D-pad navigation, keyboard behavior and adequate touch targets.
8. Respect system animation settings. Ensure the UI remains legible and functional without blur or motion.
9. For translucent surfaces, do not claim backdrop blur unless the actual window/surface implementation supports it; keep a predictable contrast-safe fallback.

## Verify
- Inspect all callers and preview/test coverage.
- Consider light/dark and dynamic color, mobile/TV, loading/empty/error, rotation/recreation and state restoration.
- Run relevant module compile/lint and tests available in the environment.
- Do not claim TV focus or device rendering verified from source inspection alone.

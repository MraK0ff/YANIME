---
name: player-extractor
description: Change YANIME video playback, Media3 integration, stream resolution, iframe extractors, provider sessions, source recovery, playback progress, buffering, PiP, or Cast. Use for any task touching feature/player or source video-provider modules.
---

# Player and extractor engineering

## Read first
1. `feature/player/AGENTS.md`
2. `docs/player-architecture.md`
3. `docs/other-extractors.md`
4. `docs/player-buffering.md`
5. The provider-specific document: `docs/alloha-player.md`, `docs/cvh-player.md`, or relevant `docs/*-source.md`.
6. `docs/offline.md` and `docs/video-download.md` if local/offline playback is affected.

## Preserve architecture
- ExoPlayer is owned by `PlayerMediaSessionService`; UI attaches through `MediaController`.
- ViewModel manages `PlayerState`, orchestration and user intent, not the player instance.
- Keep stream resolution in domain/data/extractor contracts; provider details stay in `source/<provider>`.
- Preserve the order and semantics of `PlayerSourceBehavior` implementations.
- Reuse shared `PlayerHttpClient` and extractor helpers rather than implementing parallel HTTP/session infrastructure.
- Treat source modules as optional and verify `settings.gradle.kts` and `gradle.properties`.

## Safe implementation sequence
1. Trace the flow from destination to source graph, resolver, stream result, media item and player event.
2. Identify the owner of state, session and lifecycle.
3. Inspect provider docs, fixtures, call sites and existing retry/session behavior.
4. Make a focused change behind the existing contract where possible.
5. Add deterministic parser/mapper/handler tests where applicable.
6. Update provider docs when behavior or protocol knowledge changes.

## Required edge cases
Cancellation; rapid source/episode/dubbing switches; expired URLs; malformed responses; HTTP failures; empty streams; timeouts; retries; session close/refresh; playback stalled; audio/subtitle track restore; progress updates; offline/local download; Activity recreation; background/foreground; PiP; Cast.

## Boundaries
Do not claim a live provider or CDN works based on a parser test. Do not log cookies, tokens, signed URLs or session IDs. Do not alter lifecycle, surface type, audio focus or Cast behavior as collateral to visual work.

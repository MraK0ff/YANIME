# Player module instructions

These rules apply to `feature/player/**`. Root [AGENTS.md](../../AGENTS.md) and [CODING_GUIDELINES.md](../../CODING_GUIDELINES.md) remain mandatory.

## Read before editing
- [Player architecture](../../docs/player-architecture.md)
- [Other extractors](../../docs/other-extractors.md)
- [Player buffering](../../docs/player-buffering.md)
- [Mobile/TV UI sharing](../../docs/mobile-tv-ui-sharing.md)
- [TV focus](../../docs/tv-focus.md) for TV controls
- Provider-specific docs such as [Alloha](../../docs/alloha-player.md) or [CVH](../../docs/cvh-player.md)

## Invariants
- ExoPlayer is owned by `PlayerMediaSessionService`; UI communicates through `MediaController`.
- `PlayerViewModel` owns app-level `PlayerState` and orchestration, not the ExoPlayer instance.
- Keep source resolution, source-specific recovery, playback progress, UI state mapping and platform controls in their existing layers.
- Preserve the ordering and semantics of `PlayerSourceBehavior` handlers; first matching behavior may own recovery.
- Keep mobile and TV controls separate where interaction/focus models differ; share only presentation contracts and genuinely common UI.
- Do not change service lifecycle, surface type, PiP, Cast, audio focus, track selection or episode navigation as collateral to a visual-only task.
- Do not discard the last valid stream while resolving a replacement unless the product behavior explicitly requires it.

## Required analysis for behavior changes
Inspect call sites and state transitions for:
- source / dubbing / episode switching;
- fast repeated selections and cancellation;
- resolver errors, retries, timeouts and stalled playback;
- Activity recreation, orientation, process/lifecycle changes;
- background/foreground, PiP and Cast;
- local downloads and offline playback;
- audio/subtitle track restoration.

## Verification
Run focused player presentation/data tests where available, then the relevant broader checks. Do not claim real CDN, iframe, DRM, device, PiP or Cast behavior was verified by JVM tests. Use manual/device verification only when available and report limitations explicitly.

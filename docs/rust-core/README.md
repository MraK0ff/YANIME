# Rust Core

The repository contains an initial platform-independent Rust crate at the repository root.

## Implemented

- Canonical anime/episode identity independent of dubbing and video-source variants.
- UTC release timestamps and watch progress keyed by anime+dubbing.
- Deterministic detection of genuinely new episode identities.
- Deterministic last-write-wins merge for portable watch-progress snapshots.
- AniStar catalog-page parsing: anime-category filtering, title/alternative-title extraction, supported mirror allowlist, HTTPS-only links, and detail-page ID/year extraction.
- AniStar playlist parsing: episode numbering, quality extraction, HLS preference across files/files_as, primary-file fallback, and skipping entries without streams.
- Schedule last-aired rule ported from HomeScheduleUtils, including the stale next-date fallback and rejection of future/zero dates.
- Unit tests, including the real upstream AniStar playlist fixture.

## Architecture boundary

This crate intentionally does not depend on Android, Kotlin, Compose, Media3, a database,
or a concrete HTTP client. Platform code remains responsible for UI, lifecycle, notifications,
media playback, storage drivers, and transport.

## Migration status

This is a real Rust implementation of pure domain/parser logic, but the application has not
switched to it yet. The current Kotlin implementations remain authoritative and unchanged.
AniStar HTTP fetching, DI, stream resolution, torrent integration, Room persistence, and
the schedule repositories still run through existing Kotlin modules.

The next integration milestone is a stable UniFFI API plus generated Kotlin bindings and
an Android adapter. Do not remove the Kotlin implementations until parity tests run against
the same fixtures and the adapter is exercised by the app.

## Local checks

Install a stable Rust toolchain and run:

```sh
cargo fmt --all -- --check
cargo check --all-targets --all-features
cargo test --all-targets --all-features
cargo clippy --all-targets --all-features -- -D warnings
```

The crate is configured as both `rlib` and `cdylib` to keep future FFI options open;
this alone does not claim UniFFI/JNI/WASM integration.

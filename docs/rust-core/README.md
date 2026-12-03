# Rust Core

The repository contains an initial platform-independent Rust crate at the repository root.

## Implemented

- Canonical anime/episode identity independent of dubbing and video-source variants.
- UTC release timestamps and watch progress keyed by anime+dubbing.
- Deterministic detection of genuinely new episode identities.
- Deterministic last-write-wins merge for portable watch-progress snapshots.
- Versioned offline sync snapshots with validation, normalization, import/export, and conflict resolution; no server is required for file-based transfer.
- Versioned offline sync snapshots with validation, normalization, import/export, and deterministic conflict resolution; no server is required for file-based transfer.
- AniStar catalog-page parsing: anime-category filtering, title/alternative-title extraction, supported mirror allowlist, HTTPS-only links, and detail-page ID/year extraction.
- AniStar playlist parsing: episode numbering, quality extraction, HLS preference across files/files_as, primary-file fallback, and skipping entries without streams.
- Schedule last-aired rule ported from HomeScheduleUtils, including the stale next-date fallback and rejection of future/zero dates.
- UniFFI boundary exports for core version, AniStar parsing, schedule calculations, and sync snapshot import/export/merge.
- WASM exports for the same pure parsing, schedule, and sync operations.
- Unit tests, including the real upstream AniStar playlist fixture.

## Architecture boundary

This crate intentionally does not depend on Android, Kotlin, Compose, Media3, a database,
or a concrete HTTP client. Platform code remains responsible for UI, lifecycle, notifications,
media playback, storage drivers, and transport.

## Migration status

This is a real Rust implementation of pure domain/parser logic, but the application has not
switched to it yet. The existing Kotlin schedule implementation remains the fallback and parity reference. When the Android native library is packaged, `HomeScheduleUtils.lastAiredSeconds` delegates this calculation to Rust.
AniStar HTTP fetching, DI, stream resolution, torrent integration, Room persistence, and
the schedule repositories still run through existing Kotlin modules.

UniFFI and WASM expose the same sync snapshot import/export/merge operations as JSON envelopes, in addition to AniStar and schedule APIs. A first UniFFI API is now exposed from Rust. It deliberately uses JSON at the FFI boundary with camelCase field names so Kotlin does not depend on internal Rust data structures. The `:core:rust` Kotlin/JVM bridge and opt-in Gradle packaging task are now present. Native Android libraries are built with `cargo-ndk` for arm64-v8a, armeabi-v7a, and x86_64 when `-Pyanime.rust.build=true` is supplied. The default build remains Kotlin-only and falls back safely when the `.so` is absent. The native packaging path still needs an end-to-end NDK/APK build before it can be considered production-ready. WASM entrypoints are implemented and CI checks the wasm32 target, but a packaged browser bundle and JS/TS integration are not yet included. Do not remove the Kotlin implementations until parity tests run against
the same fixtures and the adapter is exercised by the app.

## Local checks

Install a stable Rust toolchain and run:

```sh
cargo fmt --all -- --check
cargo check --all-targets --all-features
cargo test --all-targets --all-features
cargo clippy --all-targets --all-features -- -D warnings
rustup target add wasm32-unknown-unknown
cargo check --target wasm32-unknown-unknown
cargo check --target aarch64-linux-android
cargo check --target armv7-linux-androideabi
cargo check --target x86_64-linux-android
```

The crate is configured as `rlib` and `cdylib`. UniFFI, JNI, and WASM entrypoints exist. Android Gradle packaging is opt-in; a browser bundle is not yet delivered.

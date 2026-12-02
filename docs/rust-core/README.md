# Rust Core

The repository now contains an initial platform-independent Rust domain crate at the repository root.

## Scope

`yanime-core` currently provides:

- canonical anime/episode identity independent of dubbing and video-source variants;
- UTC release timestamps (timezone presentation remains platform-owned);
- watch progress keyed by anime and dubbing;
- deterministic detection of genuinely new episode identities;
- deterministic last-write-wins merging for progress snapshots;
- validation and unit tests for these domain rules.

## Architecture boundary

This crate intentionally does not depend on Android, Kotlin, Compose, Media3, a database,
or a concrete HTTP client. Platform code remains responsible for UI, lifecycle, notifications,
media playback, storage drivers, and transport. Those integrations should be added only behind
stable interfaces after their current implementations and data contracts have been audited.

## Current migration status

This is the foundation, not a completed port of the existing application. The existing Kotlin
implementations remain authoritative and unchanged. In particular, AniStar BSON parsing,
schedule repositories, Room persistence, and Android integration have **not** been migrated
or switched to Rust yet. Do not remove or bypass those implementations until parity fixtures
and platform integration tests exist.

## Local checks

Install a stable Rust toolchain and run:

```sh
cargo fmt --check
cargo check
cargo test
cargo clippy --all-targets --all-features -- -D warnings
```

The crate is configured as both `rlib` and `cdylib` to keep future FFI options open;
this alone does not claim UniFFI/JNI/WASM integration.

# Source integration instructions

These rules apply to `source/**`. Root [AGENTS.md](../AGENTS.md) and [CODING_GUIDELINES.md](../CODING_GUIDELINES.md) remain mandatory.

## Read before editing
- [Player architecture](../docs/player-architecture.md)
- [Extractor contracts and flow](../docs/other-extractors.md)
- [Upstream synchronization](../docs/upstream-sync.md)
- The provider-specific document in `docs/*-source.md`, `docs/alloha-player.md`, or `docs/cvh-player.md`, when present.

## Module and contract rules
- Source modules are conditionally included by `settings.gradle.kts` and `gradle.properties`. Verify that the module exists and is enabled before assuming it is part of the current build.
- Respect the distinction between catalog sources and iframe/player stream extractors. Use the existing `feature:player:extractor` contracts and shared HTTP helpers where applicable.
- Keep provider parsing and protocol details inside the provider module. Do not leak provider DTOs or implementation classes into UI or unrelated features.
- Preserve module dependency direction and Version Catalog aliases.
- Avoid adding provider-specific branching to generic player orchestration when a `PlayerStreamExtractor` or `PlayerSourceBehavior` extension point already exists.

## Reliability and security
- Handle cancellation, timeouts, redirects, malformed HTML/JSON, missing fields, empty streams, expired URLs, HTTP errors and partial responses.
- Treat remote HTML, scripts, JSON, URLs and headers as untrusted input. Validate hosts/schemes before handing URLs to WebView or Media3.
- Do not log tokens, cookies, signed URLs, session identifiers or full sensitive headers.
- Respect existing session creation, refresh, close and retry lifecycle; do not create unbounded polling or retry loops.
- Do not assume a provider's undocumented behavior is stable. Record observed behavior and evidence in its provider document.

## Verification
- Add/update parser and mapping tests using sanitized fixtures where practical.
- Test malformed and incomplete responses, not only the happy path.
- Never claim that a live provider, iframe, CDN or playback session was verified unless it was actually exercised in an authorized environment.
- Update provider docs when endpoints, session lifecycle, headers, parsing or fallback behavior changes.

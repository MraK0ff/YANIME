//! The Rust port of `src/main/kotlin/su/afk/yummy/tv/core/utils/kodik/ResolveKodikThumbnailUrlUseCase.kt`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

/// Port of `normalizeIframeUrl` (`src/main/kotlin/su/afk/yummy/tv/core/utils/kodik/ResolveKodikThumbnailUrlUseCase.kt:95`).
/// Kotlin `startsWith` is case-sensitive and matches on UTF-16 units; the ASCII prefixes
/// here behave identically on the UTF-8 bytes.
pub fn normalize_iframe_url(url: String) -> Result<String, String> {
    Ok(if url.starts_with("//") {
        format!("https:{url}")
    } else if url.starts_with("http") {
        url
    } else {
        format!("https://{url}")
    })
}

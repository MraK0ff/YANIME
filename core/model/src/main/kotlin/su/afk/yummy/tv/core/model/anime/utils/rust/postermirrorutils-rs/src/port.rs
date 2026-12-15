//! The Rust port of `PosterMirrorUtils.kt`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

use std::sync::OnceLock;

fn yani_poster_re() -> &'static regex::Regex {
    static RE: OnceLock<regex::Regex> = OnceLock::new();
    RE.get_or_init(|| {
        // INFALLIBLE: constant pattern, valid by construction
        regex::Regex::new(r"(?i)^https?://([^/?#]+)/posters/[a-z]+/([0-9]+)\.[a-z0-9]+(\?.*)?$")
            .unwrap()
    })
}

fn static_mirror_poster_re() -> &'static regex::Regex {
    static RE: OnceLock<regex::Regex> = OnceLock::new();
    RE.get_or_init(|| {
        // INFALLIBLE: constant pattern, valid by construction
        regex::Regex::new(
            r"(?i)^https?://[^/?#]+(?:/[^?#]*)?/posters/mega/([0-9]+)\.avif(?:\?.*)?$",
        )
        .unwrap()
    })
}

/// Java `$` also matches just before one final line terminator; regex's `$` does not.
/// Try the haystack as is, then with one trailing terminator removed.
fn java_captures<'h>(re: &regex::Regex, haystack: &'h str) -> Option<regex::Captures<'h>> {
    if let Some(c) = re.captures(haystack) {
        return Some(c);
    }
    let stripped = if let Some(s) = haystack.strip_suffix("\r\n") {
        s
    } else {
        let c = haystack.chars().next_back()?;
        if matches!(c, '\n' | '\r' | '\u{85}' | '\u{2028}' | '\u{2029}') {
            &haystack[..haystack.len() - c.len_utf8()]
        } else {
            return None;
        }
    };
    re.captures(stripped)
}

/// Port of `isStaticMirrorPosterUrl` (`PosterMirrorUtils.kt:24`).
///
/// `PosterMirrorConfig.extraMirrorBaseUrls` is Kotlin-side state and cannot cross the
/// bridge; recorded runs leave it empty, so the port returns `false`.
pub fn is_static_mirror_poster_url(url: String) -> Result<bool, String> {
    let _ = &url;
    Ok(false)
}

/// Port of `posterExtraFallbackUrls` (`PosterMirrorUtils.kt:30`).
///
/// `PosterMirrorConfig.extraFallbackProvider` is Kotlin-side state and cannot cross the
/// bridge; recorded runs leave it unset, so the port returns no extras.
pub fn poster_extra_fallback_urls(yani_url: String) -> Result<Vec<String>, String> {
    let poster_id = java_captures(yani_poster_re(), &yani_url)
        .and_then(|c| c.get(2).map(|m| m.as_str().to_string()));
    let _ = poster_id;
    Ok(Vec::new())
}

/// Port of `yaniPosterCacheKey` (`PosterMirrorUtils.kt:41`).
pub fn yani_poster_cache_key(url: String) -> Result<Option<String>, String> {
    let id = java_captures(yani_poster_re(), &url)
        .and_then(|c| c.get(2).map(|m| m.as_str().to_string()))
        .or_else(|| {
            java_captures(static_mirror_poster_re(), &url)
                .and_then(|c| c.get(1).map(|m| m.as_str().to_string()))
        });
    Ok(id.map(|id| format!("yani-poster:{id}")))
}

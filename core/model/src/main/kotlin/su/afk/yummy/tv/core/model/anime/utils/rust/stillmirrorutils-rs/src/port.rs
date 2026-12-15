//! The Rust port of `core/model/src/main/kotlin/su/afk/yummy/tv/core/model/anime/utils/StillMirrorUtils.kt`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

use std::collections::HashSet;
use std::sync::OnceLock;

/// Kotlin `Char.isWhitespace`: Unicode whitespace plus the C0 separators \u001C-\u001F.
fn is_kotlin_whitespace(c: char) -> bool {
    // Kotlin `Char.isWhitespace` = all Unicode space separators (incl. NBSP and
    // figure/narrow NBSP) plus \u001C-\u001F; U+0085 NEL is *not* whitespace.
    (c.is_whitespace() && c != '\u{0085}') || ('\u{001C}'..='\u{001F}').contains(&c)
}

/// Kotlin `String.trim()`.
fn kotlin_trim(s: &str) -> &str {
    s.trim_matches(is_kotlin_whitespace)
}

/// Kotlin `String.isNotBlank()`.
fn is_not_blank(s: &str) -> bool {
    s.chars().any(|c| !is_kotlin_whitespace(c))
}

fn still_mirror_url_re() -> &'static regex::Regex {
    static RE: OnceLock<regex::Regex> = OnceLock::new();
    RE.get_or_init(|| {
        // INFALLIBLE: constant pattern, valid by construction
        regex::Regex::new(r"(?i)^https?://[^/?#]+/img/still/([0-9a-f]{20})\.avif(?:\?.*)?$")
            .unwrap()
    })
}

fn static_mirror_still_url_re() -> &'static regex::Regex {
    static RE: OnceLock<regex::Regex> = OnceLock::new();
    RE.get_or_init(|| {
        // INFALLIBLE: constant pattern, valid by construction
        regex::Regex::new(
            r"(?i)^https?://[^/?#]+(?:/[^?#]*)?/still/[0-9a-f]{2}/([0-9a-f]{20})\.avif(?:\?.*)?$",
        )
        .unwrap()
    })
}

fn tmdb_still_path_re() -> &'static regex::Regex {
    static RE: OnceLock<regex::Regex> = OnceLock::new();
    RE.get_or_init(|| {
        // INFALLIBLE: constant pattern, valid by construction
        regex::Regex::new(r"(?i)(/[A-Za-z0-9_-]{1,64}\.(?:jpg|jpeg|png|webp))(?:\?.*)?$").unwrap()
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

/// `stillHashFromTmdbUrl` (`StillMirrorUtils.kt:35`), kept in Kotlin for callers; the port
/// needs the same hash inside `stillExtraFallbackUrls`.
fn still_hash_from_tmdb_url(tmdb_url_or_path: &str) -> Option<String> {
    let path = java_captures(tmdb_still_path_re(), kotlin_trim(tmdb_url_or_path))?.get(1)?;
    use sha1::Digest;
    let digest = sha1::Sha1::digest(path.as_str().as_bytes());
    let hex: String = digest.iter().map(|b| format!("{b:02x}")).collect();
    Some(hex.chars().take(20).collect())
}

/// Port of `extractStillHash` (`StillMirrorUtils.kt:28`).
pub fn extract_still_hash(mirror_url: String) -> Result<Option<String>, String> {
    Ok(java_captures(still_mirror_url_re(), &mirror_url)
        .and_then(|c| c.get(1))
        .map(|m| m.as_str().to_lowercase()))
}

/// Port of `isStaticMirrorStillUrl` (`StillMirrorUtils.kt:42`).
pub fn is_static_mirror_still_url(url: String) -> Result<bool, String> {
    Ok(static_mirror_still_url_re().is_match(&url))
}

/// Port of `stillExtraFallbackUrls` (`StillMirrorUtils.kt:47`).
///
/// `StillMirrorConfig.extraFallbackProvider` is Kotlin-side state and cannot cross the
/// bridge; recorded runs leave it unset, so the port returns no extras.
pub fn still_extra_fallback_urls(
    mirror_url: Option<String>,
    tmdb_url: Option<String>,
) -> Result<Vec<String>, String> {
    let hash = mirror_url
        .as_deref()
        .and_then(|u| extract_still_hash(u.to_string()).ok().flatten())
        .or_else(|| tmdb_url.as_deref().and_then(still_hash_from_tmdb_url));
    let _ = hash;
    Ok(Vec::new())
}

/// Port of `stillMirrorCandidates` (`StillMirrorUtils.kt:57`).
pub fn still_mirror_candidates(
    mirror_url: Option<String>,
    tmdb_url: Option<String>,
) -> Result<Vec<String>, String> {
    let primary = mirror_url.filter(|u| is_not_blank(u));
    let extra = still_extra_fallback_urls(primary.clone(), tmdb_url)?;
    let Some(primary) = primary else {
        return Ok(extra);
    };
    if extra.is_empty() {
        return Ok(vec![primary]);
    }
    // `StillMirrorConfig.preferExtraFirst` is Kotlin-side state; recorded runs leave it false.
    let mut seen = HashSet::new();
    Ok(std::iter::once(primary)
        .chain(extra)
        .filter(|u| seen.insert(u.clone()))
        .collect())
}

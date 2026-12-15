//! The Rust port of `YaniStaticHostUtils.kt`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

use std::sync::OnceLock;

const YANI_STATIC_HOST: &str = "static.yani.tv";

/// `^(https?://)static[^./]+\.yani\.tv` — the source's `(?=[/:?#]|$)` lookahead is checked
/// by hand after the match, since the `regex` crate has no look-around.
fn alias_re() -> &'static regex::Regex {
    static RE: OnceLock<regex::Regex> = OnceLock::new();
    RE.get_or_init(|| {
        // INFALLIBLE: constant pattern, valid by construction
        regex::Regex::new(r"(?i)^(https?://)static[^./]+\.yani\.tv").unwrap()
    })
}

fn poster_subdomain_re() -> &'static regex::Regex {
    static RE: OnceLock<regex::Regex> = OnceLock::new();
    RE.get_or_init(|| {
        // INFALLIBLE: constant pattern, valid by construction
        regex::Regex::new(r"(?i)^https?://([a-z0-9-]+)\.yani\.tv(/posters/[^?#]+(?:\?.*)?)$")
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

/// Java `$` inside the source's lookahead: end of input or just before one final
/// line terminator (\n, \r, \r\n, \u0085, \u2028, \u2029).
fn java_dollar_here(s: &str, pos: usize) -> bool {
    let rest = &s[pos..];
    rest.is_empty()
        || rest == "\r\n"
        || rest
            .chars()
            .next()
            .is_some_and(|c| matches!(c, '\n' | '\r' | '\u{85}' | '\u{2028}' | '\u{2029}'))
            && rest.chars().count() == 1
}

/// Kotlin `String.equals(other, ignoreCase = true)`.
fn eq_ignore_case(a: &str, b: &str) -> bool {
    a.chars().count() == b.chars().count()
        && a.chars()
            .zip(b.chars())
            .all(|(x, y)| x.to_lowercase().eq(y.to_lowercase()))
}

/// Port of `normalizeYaniStaticUrl` (`YaniStaticHostUtils.kt:14`).
pub fn normalize_yani_static_url(url: String) -> Result<String, String> {
    if let Some(c) = alias_re().captures(&url) {
        // `^` anchors the match at byte 0.
        let end = c.get(0).map(|m| m.end()).unwrap_or(0);
        let scheme_end = c.get(1).map(|m| m.end()).unwrap_or(0);
        let boundary = url[end..].chars().next();
        let ok = boundary.is_some_and(|c| matches!(c, '/' | ':' | '?' | '#'))
            || java_dollar_here(&url, end);
        if ok {
            return Ok(format!(
                "{}{}{}",
                &url[..scheme_end],
                YANI_STATIC_HOST,
                &url[end..]
            ));
        }
    }
    Ok(url)
}

/// Port of `yaniStaticPosterFallback` (`YaniStaticHostUtils.kt:33`).
pub fn yani_static_poster_fallback(url: String) -> Result<Option<String>, String> {
    let Some(c) = java_captures(poster_subdomain_re(), &url) else {
        return Ok(None);
    };
    let subdomain = c.get(1).map(|m| m.as_str()).unwrap_or("");
    if eq_ignore_case(subdomain, "api") || eq_ignore_case(subdomain, "static") {
        return Ok(None);
    }
    let path = c.get(2).map(|m| m.as_str()).unwrap_or("");
    Ok(Some(format!("https://{YANI_STATIC_HOST}{path}")))
}

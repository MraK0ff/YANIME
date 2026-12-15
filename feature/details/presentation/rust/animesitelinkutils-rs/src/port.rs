//! The Rust port of `src/main/kotlin/su/afk/yummy/tv/feature/details/utils/AnimeSiteLinkUtils.kt`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

/// Kotlin `Char.isWhitespace`: all Unicode space separators plus \u001C-\u001F;
/// U+0085 NEL is *not* whitespace.
fn is_kotlin_whitespace(c: char) -> bool {
    (c.is_whitespace() && c != '\u{0085}') || ('\u{001C}'..='\u{001F}').contains(&c)
}

fn kotlin_trim(s: &str) -> &str {
    s.trim_matches(is_kotlin_whitespace)
}

/// Port of `animeSiteUrl` (`src/main/kotlin/su/afk/yummy/tv/feature/details/utils/AnimeSiteLinkUtils.kt:13`).
pub fn anime_site_url(anime_url: String) -> Result<Option<String>, String> {
    // `trim().takeIf { it.isNotEmpty() }`: only an all-whitespace slug is null.
    let slug = kotlin_trim(&anime_url);
    Ok((!slug.is_empty()).then(|| format!("https://ru.yummyani.me/catalog/item/{slug}")))
}

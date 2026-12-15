//! The Rust port of `src/main/kotlin/su/afk/yummy/tv/core/utils/episode/EpisodeThumbnail.kt`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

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

/// Kotlin/JVM `String.lowercase()` (`toLowerCase(Locale.ROOT)`): full case mappings and
/// the context-sensitive Greek final sigma (U+03A3 Σ -> ς at a word end).
fn cased_re() -> &'static regex::Regex {
    static RE: OnceLock<regex::Regex> = OnceLock::new();
    RE.get_or_init(|| {
        // INFALLIBLE: constant pattern, valid by construction
        regex::Regex::new(r"^\p{Cased}$").unwrap()
    })
}

fn ignorable_re() -> &'static regex::Regex {
    static RE: OnceLock<regex::Regex> = OnceLock::new();
    RE.get_or_init(|| {
        // INFALLIBLE: constant pattern, valid by construction
        regex::Regex::new(r"^\p{Case_Ignorable}$").unwrap()
    })
}

fn char_re(re: &regex::Regex, c: char) -> bool {
    re.is_match(c.encode_utf8(&mut [0u8; 4]))
}

fn is_case_ignorable(c: char) -> bool {
    char_re(ignorable_re(), c)
}

fn is_cased(c: char) -> bool {
    char_re(cased_re(), c)
}

/// Unicode Final_Sigma context for U+03A3 Σ.
fn is_final_sigma(chars: &[char], i: usize) -> bool {
    let before = chars[..i]
        .iter()
        .rev()
        .find(|&&c| !is_case_ignorable(c))
        .is_some_and(|&c| is_cased(c));
    if !before {
        return false;
    }
    !chars[i + 1..]
        .iter()
        .find(|&&c| !is_case_ignorable(c))
        .is_some_and(|&c| is_cased(c))
}

fn kotlin_lowercase(s: &str) -> String {
    let chars: Vec<char> = s.chars().collect();
    let mut out = String::with_capacity(s.len());
    for (i, &c) in chars.iter().enumerate() {
        if c == '\u{03A3}' {
            out.push(if is_final_sigma(&chars, i) {
                '\u{03C2}'
            } else {
                '\u{03C3}'
            });
        } else {
            out.extend(c.to_lowercase());
        }
    }
    out
}

/// Kotlin `String.trimStart('0')`: drops every leading `'0'` char.
fn trim_start_zero(s: &str) -> &str {
    s.trim_start_matches('0')
}

/// Port of `episodeThumbnailCacheKey` (`src/main/kotlin/su/afk/yummy/tv/core/utils/episode/EpisodeThumbnail.kt:46`).
/// The key embeds `episodeGroupKey()` from core/common EpisodeUtils.kt:
/// `trim().trimStart('0').ifEmpty { trim() }.lowercase()`.
pub fn episode_thumbnail_cache_key(anime_id: i64, episode: String) -> Result<String, String> {
    let trimmed = kotlin_trim(&episode);
    let stripped = trim_start_zero(trimmed);
    // `ifEmpty { trim() }` — the fallback `trim()` runs on the *original* string,
    // and `.lowercase()` applies to whichever branch wins.
    let group = if stripped.is_empty() {
        kotlin_lowercase(kotlin_trim(&episode))
    } else {
        kotlin_lowercase(stripped)
    };
    Ok(format!("episode_thumb_v3:{anime_id}:{group}"))
}

//! The Rust port of `AnimeTitleUtils.kt`.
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

/// Unicode binary/general properties as one-char regexes: letter-or-decimal-digit
/// (Kotlin `isLetterOrDigit`), `Cased` and `Case_Ignorable` (for the sigma rule).
fn letter_digit_re() -> &'static regex::Regex {
    static RE: OnceLock<regex::Regex> = OnceLock::new();
    RE.get_or_init(|| {
        // INFALLIBLE: constant pattern, valid by construction
        regex::Regex::new(r"^[\p{L}\p{Nd}]$").unwrap()
    })
}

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

/// `Character.isLetterOrDigit(char)` on a UTF-16 code unit: surrogate halves are neither.
fn is_letter_or_digit_u16(u: u16) -> bool {
    !matches!(u, 0xD800..=0xDFFF)
        && char::from_u32(u32::from(u)).is_some_and(|c| char_re(letter_digit_re(), c))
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

/// Kotlin/JVM `String.lowercase()`: `toLowerCase(Locale.ROOT)` — context-sensitive
/// final sigma, full case mappings, supplementary characters handled.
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

fn latin_re() -> &'static regex::Regex {
    static RE: OnceLock<regex::Regex> = OnceLock::new();
    RE.get_or_init(|| {
        // INFALLIBLE: constant pattern, valid by construction
        regex::Regex::new(r"\p{Latin}").unwrap()
    })
}

fn cyrillic_re() -> &'static regex::Regex {
    static RE: OnceLock<regex::Regex> = OnceLock::new();
    RE.get_or_init(|| {
        // INFALLIBLE: constant pattern, valid by construction
        regex::Regex::new(r"\p{Cyrillic}").unwrap()
    })
}

/// Java `\s` is ASCII-only: space, \t, \n, \x0B, \f, \r.
const S: &str = r"[ \t\n\x0B\f\r]";
const PREFIX: &str = r"[ \t\n\x0B\f\r:,\-–—]*";
const WORD_START: &str = r"(?<![\p{L}\p{N}_])";
const WORD_END: &str = r"(?![\p{L}\p{N}_])";
const NUMBER: &str = r"\p{Nd}+";

fn season_suffixes() -> &'static [fancy_regex::Regex] {
    static RES: OnceLock<Vec<fancy_regex::Regex>> = OnceLock::new();
    RES.get_or_init(|| {
        [
            format!(
                r"(?i){PREFIX}{WORD_START}(?:{NUMBER}(?:st|nd|rd|th)|first|second|third|fourth|final){S}+season{WORD_END}.*$"
            ),
            format!(r"(?i){PREFIX}{WORD_START}season{S}+{NUMBER}{WORD_END}.*$"),
            format!(r"(?i){PREFIX}{WORD_START}(?:part|cour){S}+{NUMBER}{WORD_END}.*$"),
            format!(r"(?i){PREFIX}{WORD_START}{NUMBER}{S}*(?:сезон|часть){WORD_END}.*$"),
            format!(r"(?i){PREFIX}{WORD_START}(?:сезон|часть){S}+{NUMBER}{WORD_END}.*$"),
        ]
        .iter()
        .map(|p| {
            // INFALLIBLE: patterns are built from the source's constants and compile
            fancy_regex::Regex::new(p).unwrap()
        })
        .collect()
    })
}

/// Port of `animeTitleKey` (`AnimeTitleUtils.kt:21`).
pub fn anime_title_key(title: String) -> Result<String, String> {
    // Kotlin iterates UTF-16 code units of `title.lowercase()`, so supplementary
    // characters are dropped as unpaired surrogates.
    let lowered = kotlin_lowercase(&title);
    let mut out = String::new();
    for u in lowered.encode_utf16() {
        if is_letter_or_digit_u16(u) {
            let c =
                // INFALLIBLE: surrogates already filtered by is_letter_or_digit_u16
                char::from_u32(u32::from(u)).unwrap();
            out.push(if c == 'ё' { 'е' } else { c });
        }
    }
    Ok(out)
}

/// Port of `isLatinTitle` (`AnimeTitleUtils.kt:29`).
pub fn is_latin_title(title: String) -> Result<bool, String> {
    Ok(latin_re().is_match(&title) && !cyrillic_re().is_match(&title))
}

fn title_group(title: &str) -> i64 {
    if latin_re().is_match(title) && !cyrillic_re().is_match(title) {
        0
    } else if cyrillic_re().is_match(title) {
        1
    } else {
        2
    }
}

/// Port of `prioritizeAnimeTitles` (`AnimeTitleUtils.kt:36`).
pub fn prioritize_anime_titles(
    title: String,
    other_titles: Vec<String>,
    limit: i64,
) -> Result<Vec<String>, String> {
    // Sequence.take(count) requires count >= 0 eagerly.
    if limit < 0 {
        return Err(format!(
            "IllegalArgumentException: Requested element count {limit} is less than zero."
        ));
    }
    let mut seen = HashSet::new();
    seen.insert(anime_title_key(title)?);
    let mut items: Vec<String> = Vec::new();
    for raw in &other_titles {
        let t = kotlin_trim(raw).to_string();
        if !t.is_empty() && seen.insert(anime_title_key(t.clone())?) {
            items.push(t);
        }
    }
    // sortedBy is a stable sort.
    items.sort_by_key(|t| title_group(t));
    items.truncate(limit.min(items.len() as i64) as usize);
    Ok(items)
}

/// Port of `originalAnimeTitle` (`AnimeTitleUtils.kt:55`).
pub fn original_anime_title(other_titles: Vec<String>) -> Result<Option<String>, String> {
    for raw in &other_titles {
        let t = kotlin_trim(raw);
        if !t.is_empty() && is_latin_title(t.to_string())? {
            return Ok(Some(t.to_string()));
        }
    }
    Ok(None)
}

/// Kotlin `String.length`: UTF-16 code units.
fn utf16_len(s: &str) -> usize {
    s.encode_utf16().count()
}

/// Port of `stripSeasonSuffix` (`AnimeTitleUtils.kt:59`).
pub fn strip_season_suffix(title: String) -> Result<String, String> {
    let trimmed_title = kotlin_trim(&title).to_string();
    for re in season_suffixes() {
        let replaced = re.replace_all(&title, "");
        let stripped = kotlin_trim(replaced.as_ref()).to_string();
        if utf16_len(&stripped) >= 2 && stripped != trimmed_title {
            return Ok(stripped);
        }
    }
    Ok(trimmed_title)
}

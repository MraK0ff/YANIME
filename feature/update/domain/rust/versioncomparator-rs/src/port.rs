//! The Rust port of `feature/update/domain/src/main/kotlin/su/afk/yummy/tv/domain/update/utils/VersionComparator.kt`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

/// Kotlin `Char.isWhitespace`: Unicode whitespace plus the C0 separators \u001C-\u001F.
fn is_kotlin_whitespace(c: char) -> bool {
    // Kotlin `Char.isWhitespace` = all Unicode space separators (incl. NBSP and
    // figure/narrow NBSP) plus \u001C-\u001F; U+0085 NEL is *not* whitespace.
    (c.is_whitespace() && c != '\u{0085}') || ('\u{001C}'..='\u{001F}').contains(&c)
}

/// Kotlin `String.trim()`: drops leading/trailing whitespace.
fn kotlin_trim(s: &str) -> &str {
    s.trim_matches(is_kotlin_whitespace)
}

/// Kotlin `String.toIntOrNull()`: optional sign then ASCII digits, `i32` range only.
fn to_int_or_null(s: &str) -> Option<i64> {
    s.parse::<i32>().ok().map(i64::from)
}

/// Kotlin `split(".")`: keeps every piece, including empty and trailing ones.
fn split_dots(s: &str) -> Vec<&str> {
    let mut parts = Vec::new();
    let mut start = 0;
    for (i, _) in s.match_indices('.') {
        parts.push(&s[start..i]);
        start = i + 1;
    }
    parts.push(&s[start..]);
    parts
}

struct ParsedVersion {
    parts: Vec<i64>,
    is_prerelease: bool,
}

/// Port of `ParsedVersion.parse`.
fn parse(version: &str) -> ParsedVersion {
    let trimmed = kotlin_trim(version);
    // substringBefore('-'): everything up to the first '-', or the whole string.
    let numeric = match trimmed.find('-') {
        Some(i) => &trimmed[..i],
        None => trimmed,
    };
    ParsedVersion {
        parts: split_dots(numeric)
            .iter()
            .map(|p| to_int_or_null(p).unwrap_or(0))
            .collect(),
        // numeric.length != trimmed.length in UTF-16 units iff a '-' was found.
        is_prerelease: trimmed.contains('-'),
    }
}

/// Port of `compareVersions` (`feature/update/domain/src/main/kotlin/su/afk/yummy/tv/domain/update/utils/VersionComparator.kt:11`).
pub fn compare_versions(a: String, b: String) -> Result<i64, String> {
    let left = parse(&a);
    let right = parse(&b);
    let len = left.parts.len().max(right.parts.len());
    for i in 0..len {
        let diff = left
            .parts
            .get(i)
            .copied()
            .unwrap_or(0)
            .cmp(&right.parts.get(i).copied().unwrap_or(0));
        if diff != std::cmp::Ordering::Equal {
            return Ok(match diff {
                std::cmp::Ordering::Less => -1,
                std::cmp::Ordering::Greater => 1,
                std::cmp::Ordering::Equal => 0,
            });
        }
    }
    // right.isPrerelease.compareTo(left.isPrerelease): false < true.
    Ok((right.is_prerelease as i64) - (left.is_prerelease as i64))
}

/// Port of `isVersionNewer` (`feature/update/domain/src/main/kotlin/su/afk/yummy/tv/domain/update/utils/VersionComparator.kt:22`).
pub fn is_version_newer(current: String, remote: String) -> Result<bool, String> {
    Ok(compare_versions(remote, current)? > 0)
}

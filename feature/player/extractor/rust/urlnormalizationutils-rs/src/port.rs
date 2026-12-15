//! The Rust port of `src/main/kotlin/su/afk/yummy/tv/feature/player/extractor/common/UrlNormalization.kt`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

/// Port of `normalizeUrlScheme` (`src/main/kotlin/su/afk/yummy/tv/feature/player/extractor/common/UrlNormalization.kt:11`).
pub fn normalize_url_scheme(url: String) -> Result<String, String> {
    Ok(if url.starts_with("//") {
        format!("https:{url}")
    } else if url.starts_with("http://") {
        // `replaceFirst("http://", "https://")` hits the prefix at index 0.
        format!("https://{}", url.strip_prefix("http://").unwrap_or(&url))
    } else if url.starts_with("https://") {
        url
    } else {
        format!("https://{url}")
    })
}

/// `java.lang.Integer.parseInt(s, 16)`: optional `+`/`-` sign, ASCII hex digits only,
/// no whitespace. The input is always exactly 4 UTF-16 units, so no overflow is possible.
fn parse_hex4(units: &[u16]) -> Option<i32> {
    let first = units.first().copied().unwrap_or(0);
    let (neg, digits) = if first == u16::from(b'-') {
        (true, &units[1..])
    } else if first == u16::from(b'+') {
        (false, &units[1..])
    } else {
        (false, units)
    };
    if digits.is_empty() {
        return None;
    }
    let mut value: i32 = 0;
    for &u in digits {
        let b = u8::try_from(u).ok()?;
        let d = match b {
            b'0'..=b'9' => i32::from(b - b'0'),
            b'a'..=b'f' => i32::from(b - b'a') + 10,
            b'A'..=b'F' => i32::from(b - b'A') + 10,
            _ => return None,
        };
        value = value * 16 + d;
    }
    Some(if neg { -value } else { value })
}

/// Kotlin `String.replace(oldValue, newValue)` on UTF-16 units: literal, all
/// non-overlapping occurrences, left to right.
fn replace_units(haystack: &[u16], needle: &[u16], replacement: &[u16]) -> Vec<u16> {
    let mut out = Vec::with_capacity(haystack.len());
    let mut i = 0;
    while i < haystack.len() {
        if i + needle.len() <= haystack.len() && &haystack[i..i + needle.len()] == needle {
            out.extend_from_slice(replacement);
            i += needle.len();
        } else {
            out.push(haystack[i]);
            i += 1;
        }
    }
    out
}

fn ascii_units(s: &str) -> Vec<u16> {
    s.encode_utf16().collect()
}

/// Port of `decodeUnicodeEscapes` (`src/main/kotlin/su/afk/yummy/tv/feature/player/extractor/common/UrlNormalization.kt:33`).
/// Kotlin strings are UTF-16; the port works on code units so lone surrogates and
/// split pairs behave exactly like the JVM original.
pub fn decode_unicode_escapes(text: String) -> Result<String, String> {
    let units: Vec<u16> = text.encode_utf16().collect();
    let needle = ascii_units("\\u");
    if !units.windows(needle.len()).any(|w| w == needle.as_slice()) {
        return Ok(text);
    }

    let mut output: Vec<u16> = Vec::with_capacity(units.len());
    let mut i = 0;
    while i < units.len() {
        let c = units[i];
        // `i + 5 < text.length` keeps indices i+2..i+6 inside the string.
        if c == b'\\' as u16
            && i + 5 < units.len()
            && units[i + 1] == b'u' as u16
            && let Some(value) = parse_hex4(&units[i + 2..i + 6])
        {
            // `Int.toChar()` truncates to the low 16 bits, like a JVM char cast.
            output.push(value as u16);
            i += 6;
            continue;
        }
        output.push(c);
        i += 1;
    }

    // The literal `replace` chain of the original, in the same order.
    let mut out = output;
    for (old, new) in [
        ("\\u0026", "&"),
        ("\\u002D", "-"),
        ("\\u002d", "-"),
        ("\\n", "\n"),
        ("\\\"", "\""),
        ("\\'", "'"),
        ("\\\\", "\\"),
    ] {
        out = replace_units(&out, &ascii_units(old), &ascii_units(new));
    }
    Ok(String::from_utf16_lossy(&out))
}

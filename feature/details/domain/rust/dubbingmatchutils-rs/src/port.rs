//! The Rust port of `DubbingMatchUtils.kt`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

use std::collections::BTreeSet;
use std::sync::OnceLock;

// ---------- Kotlin/JVM string primitives ----------

/// `Character.isWhitespace`: ASCII whitespace, \u001C-\u001F, Unicode space
/// separators except the non-breaking ones, plus line/paragraph separators.
fn is_java_whitespace(c: char) -> bool {
    if matches!(
        c,
        '\u{0009}'..='\u{000D}' | '\u{001C}'..='\u{001F}' | '\u{0020}' | '\u{2028}' | '\u{2029}'
    ) {
        return true;
    }
    // \p{Zs} minus U+00A0, U+2007, U+202F (Java excludes the non-breaking spaces).
    zs_re().is_match(c.encode_utf8(&mut [0u8; 4]))
        && !matches!(c, '\u{00A0}' | '\u{2007}' | '\u{202F}')
}

fn zs_re() -> &'static regex::Regex {
    static RE: OnceLock<regex::Regex> = OnceLock::new();
    RE.get_or_init(|| {
        // INFALLIBLE: constant pattern, valid by construction
        regex::Regex::new(r"^\p{Zs}$").unwrap()
    })
}

/// Kotlin `String.trim()`.
fn kotlin_trim(s: &str) -> &str {
    s.trim_matches(is_java_whitespace)
}

/// Java regex `\s`: ASCII only — space, \t, \n, \x0B, \f, \r.
fn is_java_regex_space(c: char) -> bool {
    matches!(c, ' ' | '\t' | '\n' | '\u{000B}' | '\u{000C}' | '\r')
}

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

/// Kotlin `Char.equals(other, ignoreCase = true)` approximation: simple (1:1) case
/// mappings compared through uppercase then lowercase, as the JVM does.
fn fold_eq(a: u16, b: u16) -> bool {
    if a == b {
        return true;
    }
    let (Some(ca), Some(cb)) = (char::from_u32(u32::from(a)), char::from_u32(u32::from(b))) else {
        return false;
    };
    let uc = |c: char| c.to_uppercase().next();
    let lc = |c: char| c.to_lowercase().next();
    uc(ca) == uc(cb) || lc(ca) == lc(cb)
}

/// Kotlin `String.equals(other, ignoreCase = true)`: UTF-16 length and per-unit fold.
fn kotlin_equals_icase(s: &str, other: &str) -> bool {
    let a: Vec<u16> = s.encode_utf16().collect();
    let b: Vec<u16> = other.encode_utf16().collect();
    a.len() == b.len() && a.iter().zip(&b).all(|(&x, &y)| fold_eq(x, y))
}

/// `String.length`: UTF-16 code units.
fn utf16_len(s: &str) -> usize {
    s.encode_utf16().count()
}

// ---------- Source constants ----------

const TYPE_PREFIXES: [&str; 5] = ["озвучка", "субтитры", "дубляж", "dub", "sub"];
const PIPE_TYPES: [&str; 2] = ["субтитры", "озвучка"];
const NOISE_WORDS: [&str; 6] = ["project", "studio", "team", "online", "dub", "dubbing"];
const GLUED_NOISE_SUFFIXES: [&str; 4] = ["studio", "project", "team", "online"];
const DOMAIN_SUFFIXES: [&str; 9] = ["tv", "ru", "org", "com", "net", "me", "su", "io", "cc"];
const ADJECTIVE_ENDINGS: [&str; 6] = ["ый", "ий", "ой", "ая", "ое", "ые"];

// ---------- Regexes (Java semantics) ----------

/// `QUALITY_TAG`: `(?:\s+в)?\s*\[?(?<![\p{L}\d])4[kк](?![\p{L}\d])\]?` with
/// CASE_INSENSITIVE — ASCII-only folding, so `k`→{k,K}, `к`→{к}, `в`→{в}.
fn quality_tag_re() -> &'static fancy_regex::Regex {
    static RE: OnceLock<fancy_regex::Regex> = OnceLock::new();
    RE.get_or_init(|| {
        // INFALLIBLE: constant pattern, valid by construction
        fancy_regex::Regex::new(
            r"(?:[ \t\n\x0B\f\r]+в)?[ \t\n\x0B\f\r]*\[?(?<![\p{L}0-9])4[kKк](?![\p{L}0-9])\]?",
        )
        .unwrap()
    })
}

/// `SUBTITLES_SUFFIX`: `[.\s]*subtitles?$` IGNORE_CASE (ASCII folding). Java `$`
/// also matches before one final line terminator — spelled out with `\z` lookaheads.
fn subtitles_re() -> &'static fancy_regex::Regex {
    static RE: OnceLock<fancy_regex::Regex> = OnceLock::new();
    RE.get_or_init(|| {
        // INFALLIBLE: constant pattern, valid by construction
        fancy_regex::Regex::new(
            r"[.\t\n\x0B\f\r ]*[sS][uU][bB][tT][iI][tT][lL][eE][sS]?(?=\z|\r\n\z|[\n\r\u0085\u2028\u2029]\z)",
        )
        .unwrap()
    })
}

fn word_split_re() -> &'static regex::Regex {
    static RE: OnceLock<regex::Regex> = OnceLock::new();
    RE.get_or_init(|| {
        // INFALLIBLE: constant pattern, valid by construction
        regex::Regex::new(r"[ \t\n\x0B\f\r_-]+").unwrap()
    })
}

fn separators_re() -> &'static regex::Regex {
    static RE: OnceLock<regex::Regex> = OnceLock::new();
    RE.get_or_init(|| {
        // INFALLIBLE: constant pattern, valid by construction
        regex::Regex::new(r"[ \t\n\x0B\f\r]*[&+/,][ \t\n\x0B\f\r]*").unwrap()
    })
}

// ---------- Source helpers ----------

/// `LANGUAGE_TAG` = `^\s*[(\[][^)\]]{1,12}[)\]]\s*`: anchored at the start, counts
/// UTF-16 units inside the tag. Removes the match (at most one, `^` without MULTILINE).
fn strip_language_tag(s: &str) -> String {
    let chars: Vec<char> = s.chars().collect();
    let mut i = 0;
    while i < chars.len() && is_java_regex_space(chars[i]) {
        i += 1;
    }
    if i >= chars.len() || !matches!(chars[i], '(' | '[') {
        return s.to_string();
    }
    i += 1;
    let mut units = 0usize;
    while i < chars.len() && !matches!(chars[i], ')' | ']') {
        units += chars[i].len_utf16();
        i += 1;
    }
    // `[^)\]]{1,12}` must be followed by `)` or `]`; the run length in UTF-16 units
    // decides — a shorter prefix always lands on a non-closer, so only the full run works.
    if units == 0 || units > 12 || i >= chars.len() {
        return s.to_string();
    }
    i += 1; // the closing bracket
    while i < chars.len() && is_java_regex_space(chars[i]) {
        i += 1;
    }
    chars[i..].iter().collect()
}

/// `String.stripTypePrefixOnce`.
fn strip_type_prefix_once(s: &str) -> String {
    let lower = kotlin_lowercase(s);
    for prefix in TYPE_PREFIXES {
        if lower.starts_with(&format!("{prefix} ")) {
            let skip = prefix.chars().count();
            let rest: String = s.chars().skip(skip).collect();
            return kotlin_trim(&rest).to_string();
        }
    }
    s.to_string()
}

/// `String.stripTypePrefixes`.
fn strip_type_prefixes(s: &str) -> String {
    let mut current = s.to_string();
    loop {
        let next = strip_type_prefix_once(&current);
        if next == current {
            return current;
        }
        current = next;
    }
}

/// `ParsedDubbing`.
#[derive(Clone, Copy, PartialEq, Eq)]
enum DubbingKind {
    Voice,
    Subtitles,
}

#[derive(Clone)]
struct ParsedDubbing {
    kind: DubbingKind,
    text: String,
    explicit_kind: bool,
}

/// `String.parseDubbing`.
fn parse_dubbing(text: &str) -> ParsedDubbing {
    let mut text = text.replace('\u{FEFF}', "");
    text = strip_language_tag(&text);
    text = quality_tag_re().replace_all(&text, "").into_owned();
    text = kotlin_trim(&text).to_string();
    let mut kind = DubbingKind::Voice;
    let mut explicit = false;
    let pipe_type = match text.rfind('|') {
        Some(i) => kotlin_lowercase(kotlin_trim(&text[i + 1..])),
        None => String::new(),
    };
    if text.contains('|') && PIPE_TYPES.contains(&pipe_type.as_str()) {
        kind = if pipe_type == "субтитры" {
            DubbingKind::Subtitles
        } else {
            DubbingKind::Voice
        };
        explicit = true;
        text = kotlin_trim(&text[..text.rfind('|').unwrap_or(0)]).to_string();
    } else if subtitles_re().is_match(&text).unwrap_or(false)
        && !kotlin_equals_icase(&text, "subtitles")
    {
        kind = DubbingKind::Subtitles;
        explicit = true;
        text = kotlin_trim(&subtitles_re().replace_all(&text, "")).to_string();
    } else {
        let lower = kotlin_lowercase(&text);
        if lower.starts_with("субтитры") || lower == "sub" || lower.starts_with("sub ") {
            kind = DubbingKind::Subtitles;
            explicit = true;
        } else if TYPE_PREFIXES
            .iter()
            .any(|p| lower.starts_with(&format!("{p} ")))
        {
            explicit = true;
        }
    }
    ParsedDubbing {
        kind,
        text: strip_type_prefix_once(&text),
        explicit_kind: explicit,
    }
}

/// `String.compact`: lowercase, ё→е, keep letter-or-digit UTF-16 units.
fn compact(s: &str) -> String {
    let lowered = kotlin_lowercase(s);
    let mut out = String::new();
    for u in lowered.encode_utf16() {
        if is_letter_or_digit_u16(u) {
            let c =
                // INFALLIBLE: surrogates already filtered by is_letter_or_digit_u16
                char::from_u32(u32::from(u)).unwrap();
            out.push(if c == 'ё' { 'е' } else { c });
        }
    }
    out
}

/// `DOMAIN_SUFFIX` = `\.(tv|ru|org|com|net|me|su|io|cc)\b` IGNORE_CASE (ASCII folding).
/// `\b` after a suffix letter is equivalent to "next char is not ASCII \\w".
fn without_domain(s: &str) -> String {
    let bytes = s.as_bytes();
    let mut out = String::with_capacity(s.len());
    let mut last = 0usize;
    let mut i = 0usize;
    while i < bytes.len() {
        if bytes[i] != b'.' {
            i += 1;
            continue;
        }
        let mut matched_end = None;
        for suf in DOMAIN_SUFFIXES {
            let sb = suf.as_bytes();
            let end = i + 1 + sb.len();
            if end <= bytes.len()
                && bytes[i + 1..end].eq_ignore_ascii_case(sb)
                && (end == bytes.len()
                    || !s[end..]
                        .chars()
                        .next()
                        .is_some_and(|c| c.is_ascii_alphanumeric() || c == '_'))
            {
                matched_end = Some(end);
                break;
            }
        }
        match matched_end {
            Some(end) => {
                out.push_str(&s[last..i]);
                last = end;
                i = end;
            }
            None => i += 1,
        }
    }
    out.push_str(&s[last..]);
    out
}

/// `ALIASES` map.
fn aliased(s: &str) -> &str {
    match s {
        "анилибрия" | "aniliberty" | "anilibertyanilibria" => "anilibria",
        "анидаб" | "анидуб" => "anidub",
        "ort" => "орт",
        "shizaproject" => "shiza",
        "дубляжная" => "тодубляжная",
        "amedia" | "амедиа" | "анимедиа" => "animedia",
        "анистар" => "anistar",
        "jam" => "jamclub",
        "студийнаябанда" => "studioband",
        _ => s,
    }
}

fn exact_key(p: &ParsedDubbing) -> String {
    aliased(&compact(&without_domain(&p.text))).to_string()
}

fn base_key(p: &ParsedDubbing) -> String {
    aliased(&compact(&without_domain(&strip_type_prefixes(&p.text)))).to_string()
}

fn loose_key(p: &ParsedDubbing) -> String {
    let base = without_domain(&strip_type_prefixes(&p.text));
    let joined: String = java_split(&base, word_split_re())
        .iter()
        .filter(|w| !NOISE_WORDS.contains(&kotlin_lowercase(w).as_str()))
        .map(String::as_str)
        .collect();
    let mut key = aliased(&compact(&joined)).to_string();
    for suf in GLUED_NOISE_SUFFIXES {
        if key.ends_with(suf) && utf16_len(&key) - suf.encode_utf16().count() >= 4 {
            let new_len = key.len() - suf.len();
            key.truncate(new_len);
            break;
        }
    }
    if utf16_len(&key) > 5 {
        for suf in ADJECTIVE_ENDINGS {
            if key.ends_with(suf) {
                key.truncate(key.len() - suf.len());
                break;
            }
        }
    }
    key
}

fn component_keys(p: &ParsedDubbing) -> BTreeSet<String> {
    java_split(&p.text, separators_re())
        .iter()
        .map(|part| aliased(&compact(&without_domain(&strip_type_prefixes(part)))).to_string())
        .filter(|k| !k.is_empty())
        .collect()
}

/// `String.split(regex)`: Java semantics — trailing empty strings dropped.
fn java_split(s: &str, re: &regex::Regex) -> Vec<String> {
    if s.is_empty() {
        return vec![String::new()];
    }
    let mut parts = Vec::new();
    let mut last = 0usize;
    for m in re.find_iter(s) {
        parts.push(s[last..m.start()].to_string());
        last = m.end();
    }
    parts.push(s[last..].to_string());
    while parts.last().is_some_and(|p| p.is_empty()) {
        parts.pop();
    }
    parts
}

// ---------- Exports ----------

/// Port of `matchDubbingName` (`DubbingMatchUtils.kt:123`).
pub fn match_dubbing_name(name: String, candidates: Vec<String>) -> Result<Option<String>, String> {
    Ok(match_dubbing_names(name, candidates)?.into_iter().next())
}

/// Port of `matchDubbingNames` (`DubbingMatchUtils.kt:130`).
pub fn match_dubbing_names(name: String, candidates: Vec<String>) -> Result<Vec<String>, String> {
    // Полное имя совпало буква в букву.
    if let Some(c) = candidates.iter().find(|c| **c == name) {
        return Ok(vec![c.clone()]);
    }
    let target = parse_dubbing(&name);
    if exact_key(&target).is_empty() {
        return Ok(Vec::new());
    }
    // candidates.distinct(): first occurrence order preserved.
    let mut seen = std::collections::HashSet::new();
    let parsed: Vec<(String, ParsedDubbing)> = candidates
        .into_iter()
        .filter(|c| seen.insert(c.clone()))
        .map(|c| {
            let p = parse_dubbing(&c);
            (c, p)
        })
        .collect();

    fn twins(
        pool: &[(String, ParsedDubbing)],
        pred: impl Fn(&ParsedDubbing) -> bool,
    ) -> Vec<String> {
        let matches: Vec<&(String, ParsedDubbing)> = pool.iter().filter(|(_, p)| pred(p)).collect();
        let mut keys = std::collections::HashSet::new();
        for (_, p) in &matches {
            keys.insert(exact_key(p));
        }
        if keys.len() != 1 {
            return Vec::new();
        }
        matches.iter().map(|(n, _)| n.clone()).collect()
    }

    fn unique(
        pool: &[(String, ParsedDubbing)],
        pred: impl Fn(&ParsedDubbing) -> bool,
    ) -> Vec<String> {
        let names: Vec<String> = pool
            .iter()
            .filter(|(_, p)| pred(p))
            .map(|(n, _)| n.clone())
            .collect();
        if names.len() == 1 { names } else { Vec::new() }
    }

    fn find(
        pool: &[(String, ParsedDubbing)],
        target: &ParsedDubbing,
        exact_only: bool,
    ) -> Vec<String> {
        let target_text = kotlin_trim(&target.text).to_string();
        let target_exact = exact_key(target);
        let target_base = base_key(target);
        let target_loose = loose_key(target);
        let target_components = component_keys(target);

        let r = twins(pool, |p| kotlin_trim(&p.text) == target_text);
        if !r.is_empty() {
            return r;
        }
        let r = twins(pool, |p| exact_key(p) == target_exact);
        if !r.is_empty() {
            return r;
        }
        if exact_only {
            return Vec::new();
        }
        let r = unique(pool, |p| base_key(p) == target_base);
        if !r.is_empty() {
            return r;
        }
        if !target_loose.is_empty() {
            let loose = target_loose.clone();
            let r = unique(pool, |p| loose_key(p) == loose);
            if !r.is_empty() {
                return r;
            }
            let loosely: Vec<&(String, ParsedDubbing)> =
                pool.iter().filter(|(_, p)| loose_key(p) == loose).collect();
            if loosely.len() > 1 {
                let mut bases = std::collections::HashSet::new();
                for (_, p) in &loosely {
                    bases.insert(base_key(p));
                }
                if bases.len() == 1 {
                    return loosely.iter().map(|(n, _)| n.clone()).collect();
                }
            }
        }
        if target_components.len() > 1 {
            let r = unique(pool, |p| component_keys(p) == target_components);
            if !r.is_empty() {
                return r;
            }
        }
        Vec::new()
    }

    let voice_pool: Vec<(String, ParsedDubbing)> = parsed
        .iter()
        .filter(|(_, p)| p.kind == DubbingKind::Voice)
        .cloned()
        .collect();
    let r = find(&voice_pool, &target, false);
    if !r.is_empty() {
        return Ok(r);
    }
    // «Wakanim», «SubVost»: источник не назвал тип, а у Yummy такая команда есть только как субтитры.
    if !target.explicit_kind && target.kind == DubbingKind::Voice {
        let sub_pool: Vec<(String, ParsedDubbing)> = parsed
            .iter()
            .filter(|(_, p)| p.kind == DubbingKind::Subtitles)
            .cloned()
            .collect();
        return Ok(find(&sub_pool, &target, true));
    }
    Ok(Vec::new())
}

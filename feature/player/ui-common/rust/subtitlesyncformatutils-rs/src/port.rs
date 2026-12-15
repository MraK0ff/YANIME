//! The Rust port of `src/main/kotlin/su/afk/yummy/tv/feature/player/common/utils/SubtitleSyncFormatUtils.kt`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

/// `java.util.Formatter` `%.1f` with `Locale.US`: the double is converted to its exact
/// decimal expansion and rounded half-up at one fractional digit. Rust's `{:.1}` rounds
/// half-to-even, so the rounding is done on the exact digits instead.
fn format_fixed1_half_up(value: f64) -> String {
    debug_assert!(value.is_finite() && value >= 0.0);
    // 100 fraction digits cover the exact decimal expansion of every double this
    // function can produce (|seconds| >= 0.001 -> at most ~62 fraction digits).
    let exact = format!("{value:.100}");
    let (int_part, frac_part) = exact.split_once('.').unwrap_or((&exact, ""));
    let frac = frac_part.as_bytes();
    // Kept digit is frac[0]; the dropped tail 0.frac[1..] rounds up iff its first
    // digit is >= '5' (half-up: an exact .5 tie rounds up too).
    let mut digits = String::with_capacity(int_part.len() + 1);
    digits.push_str(int_part);
    digits.push(frac.first().copied().unwrap_or(b'0') as char);
    let mut n: u128 = digits.parse().unwrap_or(0);
    if frac.get(1).is_some_and(|&d| d >= b'5') {
        n += 1;
    }
    format!("{}.{}", n / 10, n % 10)
}

/// Port of `formatSubtitleSyncOffsetSeconds` (`src/main/kotlin/su/afk/yummy/tv/feature/player/common/utils/SubtitleSyncFormatUtils.kt:14`).
pub fn format_subtitle_sync_offset_seconds(
    offset_ms: i64,
    seconds_suffix: String,
) -> Result<String, String> {
    // Kotlin `offsetMs / 1000.0`: Long.div(Double) -> IEEE double division.
    let seconds = offset_ms as f64 / 1000.0;
    let formatted = format_fixed1_half_up(seconds.abs());
    let sign = if offset_ms > 0 {
        "+"
    } else if offset_ms < 0 {
        "-"
    } else {
        ""
    };
    Ok(format!("{sign}{formatted} {seconds_suffix}"))
}

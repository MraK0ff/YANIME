//! The Rust port of `ExtraSourceProgressUtils.kt`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

const MIRROR_POSITION_TOLERANCE_MS: i64 = 10_000;

/// `Char.equals(other, ignoreCase = true)`: simple (1:1) case mappings via
/// uppercase then lowercase, as the JVM does.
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

/// `String.startsWith(prefix, ignoreCase = true)` for the ASCII prefix `source://`:
/// compares UTF-16 units with Unicode case folding.
fn starts_with_source_scheme(s: &str) -> bool {
    let prefix: Vec<u16> = "source://".encode_utf16().collect();
    let mut units = s.encode_utf16();
    prefix
        .iter()
        .all(|&p| units.next().is_some_and(|u| fold_eq(u, p)))
}

/// Port of `isServerMirrorOfExtraSource` (`ExtraSourceProgressUtils.kt:14`).
pub fn is_server_mirror_of_extra_source(
    local_episode_url: String,
    local_position_ms: i64,
    server_episode_url: String,
    server_position_ms: i64,
) -> Result<bool, String> {
    // Kotlin `Long` addition wraps on overflow; `isExtraSourceUrl` = startsWith("source://", ignoreCase).
    Ok(starts_with_source_scheme(&local_episode_url)
        && !starts_with_source_scheme(&server_episode_url)
        && server_position_ms <= local_position_ms.wrapping_add(MIRROR_POSITION_TOLERANCE_MS))
}

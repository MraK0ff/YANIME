//! The Rust port of `src/main/kotlin/su/afk/yummy/tv/feature/player/common/PlayerMediaItemConfigDefaults.kt`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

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

/// Kotlin `String.contains("alloha", ignoreCase = true)` (`isAllohaPlayerUrl` from
/// core/common PlayerUrlUtils.kt): UTF-16 units, Unicode case folding per position.
fn alloha_match(s: &str) -> bool {
    let needle: Vec<u16> = "alloha".encode_utf16().collect();
    let units: Vec<u16> = s.encode_utf16().collect();
    if units.len() < needle.len() {
        return false;
    }
    units
        .windows(needle.len())
        .any(|w| w.iter().zip(&needle).all(|(&a, &b)| fold_eq(a, b)))
}

/// Port of `playerUseRotatingHlsCacheKeys` (`src/main/kotlin/su/afk/yummy/tv/feature/player/common/PlayerMediaItemConfigDefaults.kt:13`).
pub fn player_use_rotating_hls_cache_keys(
    is_offline_playback: bool,
    episode_url: String,
) -> Result<bool, String> {
    Ok(is_offline_playback && alloha_match(&episode_url))
}

/// Port of `playerSilentReconnectEnabled` (`src/main/kotlin/su/afk/yummy/tv/feature/player/common/PlayerMediaItemConfigDefaults.kt:21`).
pub fn player_silent_reconnect_enabled(
    episode_url: String,
    is_offline_playback: bool,
    is_local_file: bool,
) -> Result<bool, String> {
    Ok(!is_offline_playback && !is_local_file && !alloha_match(&episode_url))
}

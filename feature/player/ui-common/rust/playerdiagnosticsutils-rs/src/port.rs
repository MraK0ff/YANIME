//! The Rust port of `src/main/kotlin/su/afk/yummy/tv/feature/player/common/utils/PlayerDiagnosticsUtils.kt`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

/// Port of `playbackStateName` (`src/main/kotlin/su/afk/yummy/tv/feature/player/common/utils/PlayerDiagnosticsUtils.kt:54`).
/// `androidx.media3.common.Player` state constants are inlined at compile time:
/// STATE_IDLE=1, STATE_BUFFERING=2, STATE_READY=3, STATE_ENDED=4.
pub fn playback_state_name(state: i64) -> Result<String, String> {
    Ok(match state {
        1 => "IDLE",
        2 => "BUFFERING",
        3 => "READY",
        4 => "ENDED",
        _ => "?",
    }
    .to_string())
}

//! The Rust port of `feature/player/ui-common/src/main/kotlin/su/afk/yummy/tv/feature/player/common/utils/PlayerPlaybackUtils.kt`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

/// Port of `calculateBufferedProgress` (`feature/player/ui-common/src/main/kotlin/su/afk/yummy/tv/feature/player/common/utils/PlayerPlaybackUtils.kt:112`).
pub fn calculate_buffered_progress(
    buffered_position: i64,
    current_position: i64,
    duration: i64,
) -> Result<f64, String> {
    if duration <= 0 {
        return Ok(0.0);
    }
    let duration = duration as f32;
    let played_progress = (current_position as f32) / duration;
    let loaded_progress = (buffered_position.max(0) as f32) / duration;
    let min = played_progress.clamp(0.0, 1.0);
    Ok(loaded_progress.clamp(min, 1.0) as f64)
}

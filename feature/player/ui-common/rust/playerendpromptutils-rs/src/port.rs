//! The Rust port of `src/main/kotlin/su/afk/yummy/tv/feature/player/common/utils/PlayerEndPromptUtils.kt`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

const PLAYER_END_POSITION_TOLERANCE_MS: i64 = 500;
const PLAYER_END_ERROR_TOLERANCE_MS: i64 = 5_000;

const END_OF_STREAM_ERROR_CODES: [&str; 3] = [
    "ERROR_CODE_PARSING_CONTAINER_MALFORMED",
    "ERROR_CODE_IO_BAD_HTTP_STATUS",
    "ERROR_CODE_IO_READ_POSITION_OUT_OF_RANGE",
];

/// Port of `isAtPlayerEnd` (`src/main/kotlin/su/afk/yummy/tv/feature/player/common/utils/PlayerEndPromptUtils.kt:27`).
/// Kotlin `Long` arithmetic wraps on overflow, so `wrapping_sub` is required.
pub fn is_at_player_end(position_ms: i64, duration_ms: i64) -> Result<bool, String> {
    Ok(
        duration_ms > 0
            && duration_ms.wrapping_sub(position_ms) <= PLAYER_END_POSITION_TOLERANCE_MS,
    )
}

/// Port of `isEndOfStreamError` (`src/main/kotlin/su/afk/yummy/tv/feature/player/common/utils/PlayerEndPromptUtils.kt:50`).
pub fn is_end_of_stream_error(
    error_code: Option<String>,
    position_ms: i64,
    duration_ms: i64,
) -> Result<bool, String> {
    Ok(error_code
        .as_deref()
        .is_some_and(|c| END_OF_STREAM_ERROR_CODES.contains(&c))
        && duration_ms > 0
        && duration_ms.wrapping_sub(position_ms) <= PLAYER_END_ERROR_TOLERANCE_MS)
}

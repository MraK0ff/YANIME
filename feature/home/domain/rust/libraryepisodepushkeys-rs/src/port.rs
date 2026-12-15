//! The Rust port of `LibraryEpisodePushKeys.kt`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

/// Port of `libraryEpisodeKey` (`LibraryEpisodePushKeys.kt:4`).
pub fn library_episode_key(anime_id: i64, episode_number: i64) -> Result<String, String> {
    Ok(format!("{anime_id}:{episode_number}"))
}

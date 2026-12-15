//! The Rust port of `src/main/kotlin/su/afk/yummy/tv/core/storage/account/AccountStorageModels.kt`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

/// Port of `accountProfileUserKey` (`src/main/kotlin/su/afk/yummy/tv/core/storage/account/AccountStorageModels.kt:10`).
pub fn account_profile_user_key(user_id: i64) -> Result<String, String> {
    Ok(format!("user:{user_id}"))
}

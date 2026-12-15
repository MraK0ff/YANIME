//! The Rust port of `feature/home/presentation/src/main/kotlin/su/afk/yummy/tv/feature/home/utils/HomeViewModelUtils.kt`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

/// Port of `shouldOfferPreviewChannel` (`feature/home/presentation/src/main/kotlin/su/afk/yummy/tv/feature/home/utils/HomeViewModelUtils.kt:97`).
pub fn should_offer_preview_channel(
    is_supported: bool,
    answered: bool,
    browsable: bool,
    has_continue_watching: bool,
    other_dialog_visible: bool,
) -> Result<bool, String> {
    Ok(is_supported && !answered && !browsable && has_continue_watching && !other_dialog_visible)
}

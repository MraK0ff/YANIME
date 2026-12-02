//! Browser-facing bindings for the platform-independent core.

use wasm_bindgen::prelude::*;

#[wasm_bindgen]
pub fn yanime_core_version() -> String {
    env!("CARGO_PKG_VERSION").to_owned()
}

#[wasm_bindgen]
pub fn anistar_parse_search_page_json(html: String, base_url: String) -> String {
    serde_json::to_string(&crate::anistar::parse_search_page(&html, &base_url))
        .unwrap_or_else(|_| "[]".to_owned())
}

#[wasm_bindgen]
pub fn anistar_parse_detail_page_json(html: String, page_url: String) -> Option<String> {
    crate::anistar::parse_anime_page(&html, &page_url)
        .and_then(|page| serde_json::to_string(&page).ok())
}

#[wasm_bindgen]
pub fn anistar_parse_playlist_json(html: String) -> String {
    serde_json::to_string(&crate::anistar::parse_playlist(&html))
        .unwrap_or_else(|_| "[]".to_owned())
}

#[wasm_bindgen]
pub fn schedule_last_aired_seconds(
    previous_date_epoch_seconds: Option<i64>,
    next_date_epoch_seconds: Option<i64>,
    aired_episodes: Option<i32>,
    now_seconds: i64,
) -> Option<i64> {
    crate::schedule::last_aired_seconds(
        crate::schedule::ScheduleDates {
            previous_date_epoch_seconds,
            next_date_epoch_seconds,
            aired_episodes,
        },
        now_seconds,
    )
}

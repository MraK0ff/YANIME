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
    previous_date_epoch_seconds: i64,
    next_date_epoch_seconds: i64,
    aired_episodes: i32,
    now_seconds: i64,
) -> i64 {
    crate::schedule::last_aired_seconds(
        crate::schedule::ScheduleDates {
            previous_date_epoch_seconds: (previous_date_epoch_seconds > 0)
                .then_some(previous_date_epoch_seconds),
            next_date_epoch_seconds: (next_date_epoch_seconds > 0)
                .then_some(next_date_epoch_seconds),
            aired_episodes: (aired_episodes >= 0).then_some(aired_episodes),
        },
        now_seconds,
    )
    .unwrap_or(0)
}

#[wasm_bindgen]
pub fn sync_export_snapshot_json(progress_json: String) -> String {
    let result = serde_json::from_str::<Vec<crate::WatchProgress>>(&progress_json)
        .map_err(|error| error.to_string())
        .and_then(|entries| {
            crate::sync::export_snapshot(&entries).map_err(|error| error.to_string())
        });
    match result {
        Ok(snapshot_json) => {
            let snapshot = serde_json::from_str::<serde_json::Value>(&snapshot_json)
                .unwrap_or(serde_json::Value::Null);
            serde_json::json!({"ok": true, "snapshot": snapshot}).to_string()
        }
        Err(error) => serde_json::json!({"ok": false, "error": error}).to_string(),
    }
}

#[wasm_bindgen]
pub fn sync_import_snapshot_json(snapshot_json: String) -> String {
    match crate::sync::import_snapshot(&snapshot_json) {
        Ok(snapshot) => serde_json::json!({"ok": true, "snapshot": snapshot}).to_string(),
        Err(error) => serde_json::json!({"ok": false, "error": error.to_string()}).to_string(),
    }
}

#[wasm_bindgen]
pub fn sync_merge_snapshots_json(left_json: String, right_json: String) -> String {
    let result = crate::sync::import_snapshot(&left_json).and_then(|left| {
        crate::sync::import_snapshot(&right_json)
            .and_then(|right| crate::sync::merge_snapshots(&left, &right))
    });
    match result {
        Ok(snapshot) => serde_json::json!({"ok": true, "snapshot": snapshot}).to_string(),
        Err(error) => serde_json::json!({"ok": false, "error": error.to_string()}).to_string(),
    }
}

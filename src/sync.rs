//! Versioned, transport-independent export/import for user watch state.
//! This module does not assume a cloud account or a YANIME-owned server.

use crate::{WatchProgress, merge_progress};
use serde::{Deserialize, Serialize};
use std::collections::BTreeMap;
use thiserror::Error;

pub const CURRENT_SYNC_SCHEMA_VERSION: u32 = 1;

#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "camelCase")]
pub struct SyncSnapshot {
    pub schema_version: u32,
    /// Sorted and unique by (anime_id, dubbing_id).
    pub watch_progress: Vec<WatchProgress>,
}

#[derive(Debug, Error)]
pub enum SyncError {
    #[error("invalid sync snapshot: {0}")]
    InvalidJson(#[from] serde_json::Error),
    #[error("unsupported sync schema version {0}")]
    UnsupportedVersion(u32),
    #[error("invalid watch progress entry: {0}")]
    InvalidProgress(String),
}

fn progress_map(
    entries: &[WatchProgress],
) -> Result<BTreeMap<(String, String), WatchProgress>, SyncError> {
    let mut result = BTreeMap::new();
    for entry in entries {
        entry
            .validate()
            .map_err(|error| SyncError::InvalidProgress(error.to_string()))?;
        let key = (entry.anime_id.clone(), entry.dubbing_id.clone());
        result = merge_progress(&result, &BTreeMap::from([(key, entry.clone())]));
    }
    Ok(result)
}

/// Normalize and serialize a portable snapshot. Repeated exports of the same
/// logical state produce byte-identical JSON.
pub fn export_snapshot(entries: &[WatchProgress]) -> Result<String, SyncError> {
    let normalized = progress_map(entries)?;
    let snapshot = SyncSnapshot {
        schema_version: CURRENT_SYNC_SCHEMA_VERSION,
        watch_progress: normalized.into_values().collect(),
    };
    Ok(serde_json::to_string(&snapshot)?)
}

/// Parse, validate, and normalize a snapshot before applying it to local state.
pub fn import_snapshot(json: &str) -> Result<SyncSnapshot, SyncError> {
    let snapshot: SyncSnapshot = serde_json::from_str(json)?;
    if snapshot.schema_version != CURRENT_SYNC_SCHEMA_VERSION {
        return Err(SyncError::UnsupportedVersion(snapshot.schema_version));
    }
    let normalized = progress_map(&snapshot.watch_progress)?;
    Ok(SyncSnapshot {
        schema_version: CURRENT_SYNC_SCHEMA_VERSION,
        watch_progress: normalized.into_values().collect(),
    })
}

/// Merge two compatible snapshots deterministically. The same input states
/// produce the same result regardless of merge order.
pub fn merge_snapshots(
    left: &SyncSnapshot,
    right: &SyncSnapshot,
) -> Result<SyncSnapshot, SyncError> {
    if left.schema_version != CURRENT_SYNC_SCHEMA_VERSION {
        return Err(SyncError::UnsupportedVersion(left.schema_version));
    }
    if right.schema_version != CURRENT_SYNC_SCHEMA_VERSION {
        return Err(SyncError::UnsupportedVersion(right.schema_version));
    }
    let left_map = progress_map(&left.watch_progress)?;
    let right_map = progress_map(&right.watch_progress)?;
    let merged = merge_progress(&left_map, &right_map);
    Ok(SyncSnapshot {
        schema_version: CURRENT_SYNC_SCHEMA_VERSION,
        watch_progress: merged.into_values().collect(),
    })
}

#[cfg(test)]
mod tests {
    use super::*;
    use chrono::{TimeZone, Utc};

    fn progress(dubbing: &str, position: u64, timestamp: i64) -> WatchProgress {
        WatchProgress {
            anime_id: "anime-1".into(),
            dubbing_id: dubbing.into(),
            episode_number: 2,
            position_ms: position,
            duration_ms: Some(10_000),
            updated_at: Utc.timestamp_opt(timestamp, 0).single().unwrap(),
        }
    }

    #[test]
    fn export_and_import_are_normalized_and_idempotent() {
        let entries = vec![
            progress("dub-a", 100, 1),
            progress("dub-a", 500, 2),
            progress("dub-b", 200, 1),
        ];
        let exported = export_snapshot(&entries).unwrap();
        let imported = import_snapshot(&exported).unwrap();
        assert_eq!(imported.watch_progress.len(), 2);
        assert_eq!(imported.watch_progress[0].position_ms, 500);
        assert_eq!(export_snapshot(&imported.watch_progress).unwrap(), exported);
    }

    #[test]
    fn merge_is_order_independent() {
        let left = SyncSnapshot {
            schema_version: 1,
            watch_progress: vec![progress("dub-a", 100, 1)],
        };
        let right = SyncSnapshot {
            schema_version: 1,
            watch_progress: vec![progress("dub-a", 800, 2)],
        };
        assert_eq!(
            merge_snapshots(&left, &right).unwrap(),
            merge_snapshots(&right, &left).unwrap()
        );
    }

    #[test]
    fn import_rejects_unknown_schema_versions() {
        let json = r#"{"schemaVersion":99,"watchProgress":[]}"#;
        assert!(matches!(
            import_snapshot(json),
            Err(SyncError::UnsupportedVersion(99))
        ));
    }

    #[test]
    fn export_rejects_invalid_progress() {
        let invalid = WatchProgress {
            position_ms: 11_000,
            ..progress("dub-a", 100, 1)
        };
        assert!(matches!(
            export_snapshot(&[invalid]),
            Err(SyncError::InvalidProgress(_))
        ));
    }
}

//! Platform-independent domain primitives for YANIME.
//!
//! This crate deliberately contains no Android, UI, HTTP-client, database, or
//! media-player dependencies. Platform adapters own those integrations.

use chrono::{DateTime, Utc};
use serde::{Deserialize, Serialize};
use std::collections::BTreeMap;
use thiserror::Error;

pub mod anistar;
pub mod schedule;
pub mod sync;

#[cfg(not(target_arch = "wasm32"))]
pub mod ffi;
#[cfg(not(target_arch = "wasm32"))]
pub mod jni;
#[cfg(target_arch = "wasm32")]
pub mod wasm;

#[cfg(not(target_arch = "wasm32"))]
uniffi::setup_scaffolding!();

/// Stable identifier shared by platform adapters.
pub type AnimeId = String;
pub type DubbingId = String;

/// A canonical episode identity. Dubbing and video-source variants are
/// intentionally excluded: they must not create duplicate episode cards.
#[derive(Debug, Clone, PartialEq, Eq, PartialOrd, Ord, Hash, Serialize, Deserialize)]
#[serde(rename_all = "camelCase")]
pub struct EpisodeKey {
    pub anime_id: AnimeId,
    pub episode_number: u32,
}

impl EpisodeKey {
    pub fn new(anime_id: impl Into<AnimeId>, episode_number: u32) -> Result<Self, CoreError> {
        let anime_id = anime_id.into();
        if anime_id.trim().is_empty() {
            return Err(CoreError::EmptyIdentifier("anime_id"));
        }
        if episode_number == 0 {
            return Err(CoreError::InvalidEpisodeNumber);
        }
        Ok(Self {
            anime_id,
            episode_number,
        })
    }
}

/// Release time is stored as an absolute UTC instant. Local timezone conversion
/// belongs to the platform presentation layer.
#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "camelCase")]
pub struct EpisodeRelease {
    pub key: EpisodeKey,
    pub published_at: DateTime<Utc>,
    pub source_id: String,
    pub title: Option<String>,
}

#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "camelCase")]
pub struct WatchProgress {
    pub anime_id: AnimeId,
    pub dubbing_id: DubbingId,
    pub episode_number: u32,
    pub position_ms: u64,
    pub duration_ms: Option<u64>,
    pub updated_at: DateTime<Utc>,
}

impl WatchProgress {
    pub fn validate(&self) -> Result<(), CoreError> {
        if self.anime_id.trim().is_empty() {
            return Err(CoreError::EmptyIdentifier("anime_id"));
        }
        if self.dubbing_id.trim().is_empty() {
            return Err(CoreError::EmptyIdentifier("dubbing_id"));
        }
        if self.episode_number == 0 {
            return Err(CoreError::InvalidEpisodeNumber);
        }
        if self
            .duration_ms
            .is_some_and(|duration| self.position_ms > duration)
        {
            return Err(CoreError::PositionExceedsDuration);
        }
        Ok(())
    }
}

/// One stable record per anime+dubbing. Episode identity remains independent
/// of dubbing so a newly published alternate voice track is not a new episode.
#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "camelCase")]
pub struct AnimeDubbingState {
    pub anime_id: AnimeId,
    pub dubbing_id: DubbingId,
    pub last_watched_episode: u32,
    pub updated_at: DateTime<Utc>,
}

/// Detect genuinely new episodes without treating alternate dubbings or video
/// encodes of an already-known episode as separate releases.
pub fn genuinely_new_releases(
    releases: &[EpisodeRelease],
    known: &std::collections::BTreeSet<EpisodeKey>,
) -> Vec<EpisodeRelease> {
    let mut seen = known.clone();
    let mut result = Vec::new();
    for release in releases {
        if seen.insert(release.key.clone()) {
            result.push(release.clone());
        }
    }
    result
}

/// Deterministic last-write-wins merge for portable user-state snapshots.
/// Equal timestamps are resolved by serialized value to make merge order
/// independent. A future protocol can replace this policy without changing
/// platform-facing model ownership.
pub fn merge_progress(
    left: &BTreeMap<(AnimeId, DubbingId), WatchProgress>,
    right: &BTreeMap<(AnimeId, DubbingId), WatchProgress>,
) -> BTreeMap<(AnimeId, DubbingId), WatchProgress> {
    let mut merged = left.clone();
    for (key, incoming) in right {
        match merged.get(key) {
            None => {
                merged.insert(key.clone(), incoming.clone());
            }
            Some(current) if incoming.updated_at > current.updated_at => {
                merged.insert(key.clone(), incoming.clone());
            }
            Some(current) if incoming.updated_at == current.updated_at => {
                let old = serde_json::to_string(current).unwrap_or_default();
                let new = serde_json::to_string(incoming).unwrap_or_default();
                if new > old {
                    merged.insert(key.clone(), incoming.clone());
                }
            }
            _ => {}
        }
    }
    merged
}

#[derive(Debug, Error, PartialEq, Eq)]
pub enum CoreError {
    #[error("{0} must not be empty")]
    EmptyIdentifier(&'static str),
    #[error("episode number must be greater than zero")]
    InvalidEpisodeNumber,
    #[error("playback position exceeds known duration")]
    PositionExceedsDuration,
}

#[cfg(test)]
mod tests {
    use super::*;
    use chrono::TimeZone;
    use std::collections::{BTreeMap, BTreeSet};

    fn time(seconds: i64) -> DateTime<Utc> {
        Utc.timestamp_opt(seconds, 0)
            .single()
            .expect("valid test timestamp")
    }

    #[test]
    fn episode_key_rejects_invalid_values() {
        assert_eq!(
            EpisodeKey::new("anime", 0),
            Err(CoreError::InvalidEpisodeNumber)
        );
        assert_eq!(
            EpisodeKey::new(" ", 1),
            Err(CoreError::EmptyIdentifier("anime_id"))
        );
    }

    #[test]
    fn new_episode_detection_deduplicates_alternate_sources() {
        let key = EpisodeKey::new("anime-1", 4).unwrap();
        let releases = vec![
            EpisodeRelease {
                key: key.clone(),
                published_at: time(10),
                source_id: "dub-a".into(),
                title: None,
            },
            EpisodeRelease {
                key: key.clone(),
                published_at: time(11),
                source_id: "dub-b".into(),
                title: None,
            },
        ];
        let result = genuinely_new_releases(&releases, &BTreeSet::new());
        assert_eq!(result.len(), 1);
    }

    #[test]
    fn watch_progress_keeps_dubbing_identity() {
        let first = WatchProgress {
            anime_id: "anime".into(),
            dubbing_id: "dub-a".into(),
            episode_number: 2,
            position_ms: 100,
            duration_ms: Some(1000),
            updated_at: time(1),
        };
        let second = WatchProgress {
            dubbing_id: "dub-b".into(),
            ..first.clone()
        };
        let mut map = BTreeMap::new();
        map.insert((first.anime_id.clone(), first.dubbing_id.clone()), first);
        map.insert((second.anime_id.clone(), second.dubbing_id.clone()), second);
        assert_eq!(map.len(), 2);
    }

    #[test]
    fn sync_merge_prefers_newer_update_and_is_order_independent() {
        let old = WatchProgress {
            anime_id: "anime".into(),
            dubbing_id: "dub".into(),
            episode_number: 1,
            position_ms: 100,
            duration_ms: None,
            updated_at: time(1),
        };
        let new = WatchProgress {
            position_ms: 500,
            updated_at: time(2),
            ..old.clone()
        };
        let key = ("anime".into(), "dub".into());
        let left = BTreeMap::from([(key.clone(), old)]);
        let right = BTreeMap::from([(key.clone(), new.clone())]);
        assert_eq!(merge_progress(&left, &right).get(&key), Some(&new));
        assert_eq!(merge_progress(&right, &left).get(&key), Some(&new));
    }

    #[test]
    fn public_json_models_use_kotlin_friendly_camel_case() {
        let progress = WatchProgress {
            anime_id: "anime".into(),
            dubbing_id: "dub".into(),
            episode_number: 1,
            position_ms: 10,
            duration_ms: Some(100),
            updated_at: time(1),
        };
        let json = serde_json::to_value(progress).unwrap();
        assert_eq!(json["animeId"], "anime");
        assert_eq!(json["dubbingId"], "dub");
        assert_eq!(json["episodeNumber"], 1);
        assert!(json.get("anime_id").is_none());
    }

    #[test]
    fn progress_validation_rejects_position_beyond_duration() {
        let progress = WatchProgress {
            anime_id: "anime".into(),
            dubbing_id: "dub".into(),
            episode_number: 1,
            position_ms: 1200,
            duration_ms: Some(1000),
            updated_at: time(1),
        };
        assert_eq!(progress.validate(), Err(CoreError::PositionExceedsDuration));
    }
}

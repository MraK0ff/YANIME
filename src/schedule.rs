//! Shared schedule domain rules ported from YANIME's Kotlin domain layer.

use serde::{Deserialize, Serialize};

/// An observed video publication from the YummyAnime feed.
/// The timestamp is not necessarily the original broadcast premiere.
#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "camelCase")]
pub struct EpisodeReleaseObservation {
    pub anime_id: i32,
    pub episode_number: i32,
    pub first_video_at_seconds: i64,
    pub first_video_id: i32,
    pub title: String,
    pub poster_url: Option<String>,
}

/// Fields required by the existing last-aired fallback rule.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub struct ScheduleDates {
    pub previous_date_epoch_seconds: Option<i64>,
    pub next_date_epoch_seconds: Option<i64>,
    pub aired_episodes: Option<i32>,
}

/// Returns the latest known aired date in the past.
///
/// Mirrors HomeScheduleUtils.lastAiredSeconds:
/// - no airedEpisodes information means no known aired episode;
/// - previousDate and nextDate are both considered;
/// - zero, negative, and future timestamps are ignored;
/// - when nextDate is stale but in the past, it is a valid fallback.
pub fn last_aired_seconds(schedule: ScheduleDates, now_seconds: i64) -> Option<i64> {
    schedule.aired_episodes?;
    [
        schedule.previous_date_epoch_seconds,
        schedule.next_date_epoch_seconds,
    ]
    .into_iter()
    .flatten()
    .filter(|timestamp| (1..=now_seconds).contains(timestamp))
    .max()
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn uses_past_next_date_when_previous_is_missing() {
        let schedule = ScheduleDates {
            previous_date_epoch_seconds: None,
            next_date_epoch_seconds: Some(1_800),
            aired_episodes: Some(3),
        };
        assert_eq!(last_aired_seconds(schedule, 2_000), Some(1_800));
    }

    #[test]
    fn chooses_latest_valid_past_date_and_ignores_future() {
        let schedule = ScheduleDates {
            previous_date_epoch_seconds: Some(1_500),
            next_date_epoch_seconds: Some(2_500),
            aired_episodes: Some(4),
        };
        assert_eq!(last_aired_seconds(schedule, 2_000), Some(1_500));
    }

    #[test]
    fn announcement_without_aired_episode_has_no_last_aired_date() {
        let schedule = ScheduleDates {
            previous_date_epoch_seconds: Some(1_000),
            next_date_epoch_seconds: Some(1_500),
            aired_episodes: None,
        };
        assert_eq!(last_aired_seconds(schedule, 2_000), None);
    }

    #[test]
    fn ignores_zero_and_negative_timestamps() {
        let schedule = ScheduleDates {
            previous_date_epoch_seconds: Some(0),
            next_date_epoch_seconds: Some(-10),
            aired_episodes: Some(0),
        };
        assert_eq!(last_aired_seconds(schedule, 2_000), None);
    }
}

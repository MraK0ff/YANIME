//! JNI entrypoints used by the Android/JVM adapter.
//!
//! The API uses primitive values only. Long.MIN_VALUE represents a missing
//! timestamp/result and -1 represents a missing aired-episode count.

use jni::JNIEnv;
use jni::objects::JClass;
use jni::sys::{jint, jlong};

pub fn schedule_last_aired_seconds_from_jni(
    previous_date_epoch_seconds: jlong,
    next_date_epoch_seconds: jlong,
    aired_episodes: jint,
    now_seconds: jlong,
) -> jlong {
    let optional_timestamp = |value: jlong| (value != jlong::MIN).then_some(value);
    let schedule = crate::schedule::ScheduleDates {
        previous_date_epoch_seconds: optional_timestamp(previous_date_epoch_seconds),
        next_date_epoch_seconds: optional_timestamp(next_date_epoch_seconds),
        aired_episodes: (aired_episodes >= 0).then_some(aired_episodes),
    };

    crate::schedule::last_aired_seconds(schedule, now_seconds).unwrap_or(jlong::MIN)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_su_afk_yummy_tv_core_rust_RustCoreNative_nativeScheduleLastAiredSeconds(
    _env: JNIEnv,
    _class: JClass,
    previous_date_epoch_seconds: jlong,
    next_date_epoch_seconds: jlong,
    aired_episodes: jint,
    now_seconds: jlong,
) -> jlong {
    schedule_last_aired_seconds_from_jni(
        previous_date_epoch_seconds,
        next_date_epoch_seconds,
        aired_episodes,
        now_seconds,
    )
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn jni_sentinels_preserve_nullable_schedule_fields() {
        let optional_timestamp = |value: jlong| (value != jlong::MIN).then_some(value as i64);
        assert_eq!(optional_timestamp(jlong::MIN), None);
        assert_eq!(optional_timestamp(42), Some(42));
    }
}

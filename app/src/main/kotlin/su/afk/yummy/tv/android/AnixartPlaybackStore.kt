package su.afk.yummy.tv.android

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

/**
 * Locally retained snapshot of playback information explicitly exposed by Anixart notifications
 * or their attached Android MediaSession. No other application's private data is accessed.
 */
data class AnixartPlaybackSnapshot(
    val sourcePackage: String = ANIXART_PACKAGE,
    val animeTitle: String? = null,
    val episodeTitle: String? = null,
    val episodeNumber: Int? = null,
    val dubbing: String? = null,
    val positionMs: Long? = null,
    val durationMs: Long? = null,
    val isPlaying: Boolean? = null,
    val updatedAtMs: Long = System.currentTimeMillis(),
    val detectionMethod: DetectionMethod = DetectionMethod.NOTIFICATION,
    val confidence: Float = 0f,
) {
    enum class DetectionMethod {
        NOTIFICATION,
        MEDIA_SESSION,
        ACCESSIBILITY,
    }

    companion object {
        const val ANIXART_PACKAGE = "com.swiftsoft.anixartd"
    }
}

/**
 * Process-wide observable state. Persistence is deliberately limited to the latest Anixart
 * playback snapshot and is never uploaded or shared with another application.
 */
object AnixartPlaybackStore {
    private const val PREFS_NAME = "anixart_playback"
    private const val SNAPSHOT_KEY = "latest_snapshot"

    private val mutableSnapshot = MutableStateFlow<AnixartPlaybackSnapshot?>(null)
    val snapshot: StateFlow<AnixartPlaybackSnapshot?> = mutableSnapshot.asStateFlow()

    fun publish(context: Context, value: AnixartPlaybackSnapshot) {
        mutableSnapshot.value = value
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(SNAPSHOT_KEY, value.toJson().toString())
            .apply()
    }

    fun clear(context: Context) {
        mutableSnapshot.value = null
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(SNAPSHOT_KEY)
            .apply()
    }

    fun read(context: Context): AnixartPlaybackSnapshot? {
        mutableSnapshot.value?.let { return it }
        val raw = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(SNAPSHOT_KEY, null) ?: return null
        return runCatching { JSONObject(raw).toSnapshot() }
            .getOrNull()
            ?.also { mutableSnapshot.value = it }
    }

    private fun AnixartPlaybackSnapshot.toJson(): JSONObject = JSONObject()
        .put("sourcePackage", sourcePackage)
        .put("animeTitle", animeTitle)
        .put("episodeTitle", episodeTitle)
        .put("episodeNumber", episodeNumber)
        .put("dubbing", dubbing)
        .put("positionMs", positionMs)
        .put("durationMs", durationMs)
        .put("isPlaying", isPlaying)
        .put("updatedAtMs", updatedAtMs)
        .put("detectionMethod", detectionMethod.name)
        .put("confidence", confidence.toDouble())

    private fun JSONObject.toSnapshot(): AnixartPlaybackSnapshot =
        AnixartPlaybackSnapshot(
            sourcePackage = optString("sourcePackage", AnixartPlaybackSnapshot.ANIXART_PACKAGE),
            animeTitle = optNullableString("animeTitle"),
            episodeTitle = optNullableString("episodeTitle"),
            episodeNumber = optInt("episodeNumber").takeIf { has("episodeNumber") && !isNull("episodeNumber") },
            dubbing = optNullableString("dubbing"),
            positionMs = optLong("positionMs").takeIf { has("positionMs") && !isNull("positionMs") },
            durationMs = optLong("durationMs").takeIf { has("durationMs") && !isNull("durationMs") },
            isPlaying = if (has("isPlaying") && !isNull("isPlaying")) optBoolean("isPlaying") else null,
            updatedAtMs = optLong("updatedAtMs", System.currentTimeMillis()),
            detectionMethod = runCatching {
                AnixartPlaybackSnapshot.DetectionMethod.valueOf(optString("detectionMethod"))
            }.getOrDefault(AnixartPlaybackSnapshot.DetectionMethod.NOTIFICATION),
            confidence = optDouble("confidence", 0.0).toFloat().coerceIn(0f, 1f),
        )

    private fun JSONObject.optNullableString(key: String): String? =
        if (has(key) && !isNull(key)) optString(key).takeIf(String::isNotBlank) else null
}

/** User-consent entry points for Android's built-in notification-listener access screen. */
object AnixartPlaybackAccess {
    fun isNotificationAccessEnabled(context: Context): Boolean {
        val expected = ComponentName(context, AnixartNotificationListenerService::class.java)
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners",
        ).orEmpty()
        return enabled.split(':')
            .mapNotNull(ComponentName::unflattenFromString)
            .any { it == expected }
    }

    fun isAccessibilityEnabled(context: Context): Boolean {
        val expected = ComponentName(context, AnixartAccessibilityService::class.java)
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        ).orEmpty()
        return enabled.split(':')
            .mapNotNull(ComponentName::unflattenFromString)
            .any { it == expected }
    }

    fun openNotificationAccessSettings(context: Context) {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun openAccessibilitySettings(context: Context) {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}

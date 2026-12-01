package su.afk.yummy.tv.android

import android.app.Notification
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Build
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

/**
 * Reads only notifications posted by Anixart. When Anixart attaches a standard Android
 * MediaSession token to its notification, the service also reads that public session metadata.
 *
 * Android requires the user to explicitly enable notification access in system settings.
 * This service cannot inspect Anixart's private process, files, databases, or network traffic.
 */
class AnixartNotificationListenerService : NotificationListenerService() {

    private var controller: MediaController? = null
    private var lastNotification: StatusBarNotification? = null

    private val controllerCallback = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) {
            lastNotification?.let(::updateFromNotification)
        }

        override fun onPlaybackStateChanged(state: PlaybackState?) {
            lastNotification?.let(::updateFromNotification)
        }

        override fun onSessionDestroyed() {
            bindController(null)
            lastNotification?.let(::updateFromNotification)
        }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        activeNotifications
            ?.firstOrNull { it.packageName == AnixartPlaybackSnapshot.ANIXART_PACKAGE }
            ?.let(::updateFromNotification)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != AnixartPlaybackSnapshot.ANIXART_PACKAGE) return
        updateFromNotification(sbn)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        if (sbn.packageName != AnixartPlaybackSnapshot.ANIXART_PACKAGE) return
        if (lastNotification?.key == sbn.key) {
            lastNotification = null
            bindController(null)
            AnixartPlaybackStore.clear(this)
        }
    }

    override fun onDestroy() {
        bindController(null)
        super.onDestroy()
    }

    private fun updateFromNotification(sbn: StatusBarNotification) {
        lastNotification = sbn
        val notification = sbn.notification ?: return
        val extras = notification.extras ?: Bundle.EMPTY
        val token = extras.mediaSessionToken()
        val nextController = token?.let {
            runCatching { MediaController(this, it) }.getOrNull()
        }
        if (nextController?.sessionToken != controller?.sessionToken) {
            bindController(nextController)
        }

        val metadata = controller?.metadata
        val playback = controller?.playbackState
        val notificationTitle = extras.charSequence(Notification.EXTRA_TITLE).clean()
        val notificationText = extras.charSequence(Notification.EXTRA_TEXT).clean()
        val notificationBigText = extras.charSequence(Notification.EXTRA_BIG_TEXT).clean()
        val notificationSubText = extras.charSequence(Notification.EXTRA_SUB_TEXT).clean()

        val mediaTitle = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE).clean()
        val displayTitle = metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE).clean()
        val album = metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM).clean()
        val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST).clean()

        val titleCandidates = listOfNotNull(
            displayTitle,
            mediaTitle,
            notificationTitle,
            notificationText,
            notificationBigText,
        ).distinct()
        val combined = titleCandidates.joinToString(" · ")
        val parsed = AnixartPlaybackTextParser.parse(combined)

        val animeTitle = album
            ?: parsed.animeTitle
            ?: titleCandidates.firstOrNull { !AnixartPlaybackTextParser.containsEpisodeMarker(it) }
        val episodeTitle = parsed.episodeTitle
            ?: titleCandidates.firstOrNull { AnixartPlaybackTextParser.containsEpisodeMarker(it) }
        val dubbing = artist?.takeIf { it != animeTitle && it != mediaTitle }

        val hasSessionData = metadata != null || playback != null
        val isPlaying = playback?.state?.let {
            it == PlaybackState.STATE_PLAYING || it == PlaybackState.STATE_BUFFERING
        } ?: notification.flags.let { flags -> flags and Notification.FLAG_ONGOING_EVENT != 0 }

        val confidence = buildConfidence(
            animeTitle = animeTitle,
            episodeTitle = episodeTitle,
            episodeNumber = parsed.episodeNumber,
            hasSessionData = hasSessionData,
        )

        AnixartPlaybackStore.publish(
            this,
            AnixartPlaybackSnapshot(
                animeTitle = animeTitle,
                episodeTitle = episodeTitle,
                episodeNumber = parsed.episodeNumber,
                dubbing = dubbing ?: notificationSubText,
                positionMs = playback?.position?.takeIf { it >= 0 },
                durationMs = metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION)
                    ?.takeIf { it > 0 },
                isPlaying = isPlaying,
                detectionMethod = if (hasSessionData) {
                    AnixartPlaybackSnapshot.DetectionMethod.MEDIA_SESSION
                } else {
                    AnixartPlaybackSnapshot.DetectionMethod.NOTIFICATION
                },
                confidence = confidence,
            ),
        )
    }

    private fun buildConfidence(
        animeTitle: String?,
        episodeTitle: String?,
        episodeNumber: Int?,
        hasSessionData: Boolean,
    ): Float {
        var score = 0.15f
        if (!animeTitle.isNullOrBlank()) score += 0.35f
        if (!episodeTitle.isNullOrBlank()) score += 0.2f
        if (episodeNumber != null) score += 0.2f
        if (hasSessionData) score += 0.1f
        return score.coerceAtMost(1f)
    }

    private fun bindController(next: MediaController?) {
        if (controller === next || controller?.sessionToken == next?.sessionToken) return
        controller?.unregisterCallback(controllerCallback)
        controller = next
        controller?.registerCallback(controllerCallback)
    }

    private fun Bundle.mediaSessionToken(): MediaSession.Token? {
        @Suppress("DEPRECATION")
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getParcelable(Notification.EXTRA_MEDIA_SESSION, MediaSession.Token::class.java)
        } else {
            getParcelable(Notification.EXTRA_MEDIA_SESSION) as? MediaSession.Token
        }
    }

    private fun Bundle.charSequence(key: String): String? =
        getCharSequence(key).clean()

    private fun CharSequence?.clean(): String? =
        this?.toString()?.trim()?.takeIf(String::isNotEmpty)

    private companion object {
        const val TAG = "AnixartPlayback"
    }
}

/** Conservative parser: it extracts episode numbers only from explicit episode markers. */
internal object AnixartPlaybackTextParser {
    data class Parsed(
        val animeTitle: String?,
        val episodeTitle: String?,
        val episodeNumber: Int?,
    )

    private val labelledEpisode = Regex(
        """(?i)(?:сер(?:ия|ии|.?)|эпизод|episode|ep.?)\s*#?\s*(\d{1,4})""",
    )
    private val seasonEpisode = Regex("""(?i)\bS(\d{1,2})\s*E(\d{1,3})\b""")

    fun containsEpisodeMarker(value: String): Boolean =
        labelledEpisode.containsMatchIn(value) || seasonEpisode.containsMatchIn(value)

    fun parse(value: String): Parsed {
        val normalized = value.replace('\n', ' ').replace(Regex("\\s+"), " ").trim()
        val seasonMatch = seasonEpisode.find(normalized)
        val episodeMatch = labelledEpisode.find(normalized)
        val number = seasonMatch?.groupValues?.getOrNull(2)?.toIntOrNull()
            ?: episodeMatch?.groupValues?.getOrNull(1)?.toIntOrNull()
        if (number == null) return Parsed(
            animeTitle = normalized.takeIf(String::isNotBlank),
            episodeTitle = null,
            episodeNumber = null,
        )

        val marker = seasonMatch ?: episodeMatch!!
        val before = normalized.substring(0, marker.range.first).trim(' ', '-', '—', '·', ':', '|')
        val after = normalized.substring(marker.range.last + 1).trim(' ', '-', '—', '·', ':', '|')
        val animeTitle = before.takeIf(String::isNotBlank)
        val episodeTitle = buildString {
            if (animeTitle != null) append(animeTitle)
            if (after.isNotBlank()) {
                if (isNotEmpty()) append(" — ")
                append(after)
            }
        }.takeIf(String::isNotBlank)
        return Parsed(animeTitle, episodeTitle, number)
    }
}

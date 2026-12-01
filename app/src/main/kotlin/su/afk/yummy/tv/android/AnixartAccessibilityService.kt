package su.afk.yummy.tv.android

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/**
 * Optional, user-enabled fallback for Anixart builds that expose playback details in their
 * visible UI but publish no media notification or MediaSession.
 *
 * The service is restricted to Anixart's package in both the manifest configuration and runtime
 * checks. It extracts only a visible episode label and a nearby title; it never stores screen
 * dumps, clicks controls, or observes other applications.
 */
class AnixartAccessibilityService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.packageName?.toString() != AnixartPlaybackSnapshot.ANIXART_PACKAGE) return
        val root = rootInActiveWindow ?: return
        if (root.packageName?.toString() != AnixartPlaybackSnapshot.ANIXART_PACKAGE) return

        val visibleText = collectVisibleText(root)
        val episodeLine = visibleText.firstOrNull(AnixartPlaybackTextParser::containsEpisodeMarker)
            ?: return
        val parsed = AnixartPlaybackTextParser.parse(episodeLine)
        val animeTitle = parsed.animeTitle
            ?: visibleText.firstOrNull { candidate ->
                candidate != episodeLine &&
                    !AnixartPlaybackTextParser.containsEpisodeMarker(candidate) &&
                    candidate.length in 2..120 &&
                    candidate.any(Char::isLetter)
            }

        val isPlaying = when {
            visibleText.any { it.containsAny("pause", "пауза") } -> true
            visibleText.any { it.containsAny("play", "воспроизвести") } -> false
            else -> null
        }

        AnixartPlaybackStore.publish(
            this,
            AnixartPlaybackSnapshot(
                animeTitle = animeTitle,
                episodeTitle = episodeLine,
                episodeNumber = parsed.episodeNumber,
                isPlaying = isPlaying,
                detectionMethod = AnixartPlaybackSnapshot.DetectionMethod.ACCESSIBILITY,
                confidence = when {
                    !animeTitle.isNullOrBlank() && parsed.episodeNumber != null -> 0.75f
                    parsed.episodeNumber != null -> 0.55f
                    else -> 0.35f
                },
            ),
        )
    }

    override fun onInterrupt() = Unit

    private fun collectVisibleText(root: AccessibilityNodeInfo): List<String> {
        val result = ArrayList<String>(32)
        val pending = ArrayDeque<AccessibilityNodeInfo>()
        pending.add(root)
        var visited = 0

        while (pending.isNotEmpty() && visited < MAX_NODES) {
            val node = pending.removeFirst()
            visited++

            node.text?.toString()?.trim()?.takeIf(String::isNotBlank)?.let(result::add)
            node.contentDescription?.toString()?.trim()?.takeIf(String::isNotBlank)?.let(result::add)

            for (index in 0 until node.childCount) {
                node.getChild(index)?.let(pending::addLast)
            }
        }

        return result.distinct().take(MAX_TEXT_ITEMS)
    }

    private fun String.containsAny(vararg values: String): Boolean =
        values.any { contains(it, ignoreCase = true) }

    private companion object {
        const val MAX_NODES = 180
        const val MAX_TEXT_ITEMS = 80
    }
}

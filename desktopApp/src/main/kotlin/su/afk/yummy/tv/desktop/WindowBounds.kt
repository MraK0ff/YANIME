package su.afk.yummy.tv.desktop

import java.awt.Rectangle

internal const val DEFAULT_WINDOW_WIDTH = 1160
internal const val DEFAULT_WINDOW_HEIGHT = 780
private const val MIN_WINDOW_WIDTH = 540
private const val MIN_WINDOW_HEIGHT = 460
private const val MIN_VISIBLE_SIZE = 64

/** Returns null when saved geometry is absent, invalid, or no longer reachable on any monitor. */
internal fun restoreWindowBounds(
    bounds: Rectangle,
    screens: List<Rectangle>,
    hasSavedPosition: Boolean,
): Rectangle? {
    if (!hasSavedPosition || bounds.width < MIN_WINDOW_WIDTH || bounds.height < MIN_WINDOW_HEIGHT) return null
    val visible = screens.any { screen ->
        val overlap = bounds.intersection(screen)
        overlap.width >= MIN_VISIBLE_SIZE && overlap.height >= MIN_VISIBLE_SIZE
    }
    return bounds.takeIf { visible }?.let(::Rectangle)
}

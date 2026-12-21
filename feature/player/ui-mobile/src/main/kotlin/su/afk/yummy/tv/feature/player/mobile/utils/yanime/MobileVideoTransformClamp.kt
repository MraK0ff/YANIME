package su.afk.yummy.tv.feature.player.mobile.utils.yanime

import androidx.compose.ui.unit.IntSize
import su.afk.yummy.tv.feature.player.mobile.model.MobileVideoTransform
import su.afk.yummy.tv.feature.player.mobile.utils.MOBILE_PLAYER_MAX_VIDEO_SCALE
import su.afk.yummy.tv.feature.player.mobile.utils.MOBILE_PLAYER_MIN_VIDEO_SCALE
import su.afk.yummy.tv.feature.player.mobile.utils.clampedForMobileVideoScale

internal fun MobileVideoTransform.clampedForPlayerSize(size: IntSize): MobileVideoTransform {
    // Stored offsets are in pixels and may outlive an orientation/window-size change.
    // Keep valid user zoom, but never let stale coordinates move the frame outside the viewport.
    val safeScale = scale.takeIf { it.isFinite() && it in MOBILE_PLAYER_MIN_VIDEO_SCALE..MOBILE_PLAYER_MAX_VIDEO_SCALE }
        ?: MOBILE_PLAYER_MIN_VIDEO_SCALE
    return copy(
        scale = safeScale,
        offset = offset.clampedForMobileVideoScale(safeScale, size),
    )
}

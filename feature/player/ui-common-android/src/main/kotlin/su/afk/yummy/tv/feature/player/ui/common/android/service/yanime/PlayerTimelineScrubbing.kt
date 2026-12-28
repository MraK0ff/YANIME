package su.afk.yummy.tv.feature.player.common.service.yanime

import android.os.Bundle
import androidx.media3.session.MediaController
import su.afk.yummy.tv.feature.player.ui.common.android.service.PlayerSessionCommands

/** Requests ExoPlayer's optimized frame-preview mode for the duration of a timeline drag. */
fun MediaController.setTimelineScrubbingMode(enabled: Boolean) {
    runCatching {
        sendCustomCommand(
            PlayerSessionCommands.SET_SCRUBBING_MODE,
            Bundle().apply { putBoolean(PlayerSessionCommands.KEY_SCRUBBING_ENABLED, enabled) },
        )
    }
}

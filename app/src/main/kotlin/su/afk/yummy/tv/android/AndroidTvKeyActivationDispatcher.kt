package su.afk.yummy.tv.android

import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.ViewConfiguration
import su.afk.yummy.tv.core.designsystem.focus.TvKeyActivationDispatcher

/**
 * Handles the native confirmation-key stream before it reaches Compose.
 * A timer is used instead of repeatCount because some remotes send only one ACTION_DOWN.
 */
internal class AndroidTvKeyActivationDispatcher : TvKeyActivationDispatcher {

    private data class Target(
        val owner: Any,
        val onClick: () -> Unit,
        val onLongClick: () -> Unit,
    )

    private class Press(val keyCode: Int, val target: Target) {
        var longPressTriggered = false
        lateinit var longPressRunnable: Runnable
    }

    private val handler = Handler(Looper.getMainLooper())
    private var focusedTarget: Target? = null
    private var activePress: Press? = null
    private val suppressedReleases = mutableSetOf<Int>()
    private val releaseWatchdogs = mutableMapOf<Int, Runnable>()

    private val longPressTimeoutMs: Long
        get() = ViewConfiguration.getLongPressTimeout().toLong()

    override fun setFocusedTarget(owner: Any, onClick: () -> Unit, onLongClick: () -> Unit) {
        if (focusedTarget?.owner !== owner) cancelActivePress(suppressRelease = true)
        focusedTarget = Target(owner, onClick, onLongClick)
    }

    override fun clearFocusedTarget(owner: Any) {
        if (focusedTarget?.owner !== owner) return
        focusedTarget = null
        cancelActivePress(suppressRelease = true)
    }

    override fun dispatch(event: KeyEvent): Boolean {
        if (!event.isConfirmationKey()) return false
        val keyCode = event.keyCode
        if (keyCode in suppressedReleases) {
            if (event.action == KeyEvent.ACTION_UP) clearSuppressedRelease(keyCode)
            return true
        }
        return when (event.action) {
            KeyEvent.ACTION_DOWN -> onKeyDown(keyCode)
            KeyEvent.ACTION_UP -> onKeyUp(keyCode, event)
            else -> false
        }
    }

    private fun onKeyDown(keyCode: Int): Boolean {
        if (activePress != null) return true
        val target = focusedTarget ?: return false
        val press = Press(keyCode, target)
        press.longPressRunnable = Runnable {
            if (activePress === press && focusedTarget?.owner === target.owner) {
                press.longPressTriggered = true
                target.onLongClick()
            }
        }
        activePress = press
        handler.postDelayed(press.longPressRunnable, longPressTimeoutMs)
        return true
    }

    private fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
        val press = activePress ?: return false
        if (press.keyCode != keyCode) return true
        handler.removeCallbacks(press.longPressRunnable)
        activePress = null
        if (!press.longPressTriggered && !event.isCanceled &&
            focusedTarget?.owner === press.target.owner
        ) {
            press.target.onClick()
        }
        return true
    }

    private fun cancelActivePress(suppressRelease: Boolean) {
        val press = activePress ?: return
        handler.removeCallbacks(press.longPressRunnable)
        activePress = null
        if (suppressRelease) suppressUntilRelease(press.keyCode)
    }

    private fun suppressUntilRelease(keyCode: Int) {
        suppressedReleases += keyCode
        releaseWatchdogs.remove(keyCode)?.let(handler::removeCallbacks)
        val watchdog = Runnable {
            suppressedReleases.remove(keyCode)
            releaseWatchdogs.remove(keyCode)
        }
        releaseWatchdogs[keyCode] = watchdog
        handler.postDelayed(watchdog, MAX_SUPPRESSED_RELEASE_MS)
    }

    private fun clearSuppressedRelease(keyCode: Int) {
        suppressedReleases.remove(keyCode)
        releaseWatchdogs.remove(keyCode)?.let(handler::removeCallbacks)
    }

    override fun cancel() = cancelActivePress(suppressRelease = true)

    private fun KeyEvent.isConfirmationKey(): Boolean = when (keyCode) {
        KeyEvent.KEYCODE_DPAD_CENTER,
        KeyEvent.KEYCODE_ENTER,
        KeyEvent.KEYCODE_NUMPAD_ENTER,
        KeyEvent.KEYCODE_BUTTON_A,
        KeyEvent.KEYCODE_BUTTON_SELECT -> true
        else -> false
    }

    private companion object {
        const val MAX_SUPPRESSED_RELEASE_MS = 5_000L
    }
}

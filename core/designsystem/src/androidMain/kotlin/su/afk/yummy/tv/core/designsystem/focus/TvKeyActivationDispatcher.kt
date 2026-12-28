package su.afk.yummy.tv.core.designsystem.focus

import android.view.KeyEvent
import androidx.compose.runtime.staticCompositionLocalOf

/** Routes physical TV confirmation-key presses for the currently focused long-press action. */
interface TvKeyActivationDispatcher {
    fun setFocusedTarget(owner: Any, onClick: () -> Unit, onLongClick: () -> Unit)
    fun clearFocusedTarget(owner: Any)
    fun dispatch(event: KeyEvent): Boolean
    fun cancel()
}

val LocalTvKeyActivationDispatcher = staticCompositionLocalOf<TvKeyActivationDispatcher?> { null }

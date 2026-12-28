package su.afk.yummy.tv.feature.player.ui.mobile.view.yanime

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.launch
import su.afk.yummy.tv.feature.player.ui.mobile.view.HOLD_TO_CONFIRM_MS

internal fun Modifier.holdToConfirm(
    enabled: Boolean,
    progress: Animatable<Float, AnimationVector1D>,
    contentDescription: String,
    onHold: () -> Unit,
    onHoldHint: () -> Unit,
): Modifier = composed {
    val scope = rememberCoroutineScope()
    val currentOnHold by rememberUpdatedState(onHold)
    val currentOnHoldHint by rememberUpdatedState(onHoldHint)
    this
        .semantics {
            role = Role.Button
            this.contentDescription = contentDescription
            // TalkBack не умеет удерживать: двойной тап выполняет действие сразу.
            if (enabled) {
                onClick {
                    currentOnHold()
                    true
                }
            }
        }
        .pointerInput(enabled) {
            if (!enabled) return@pointerInput
            detectTapGestures(
                onPress = {
                    val hold = scope.launch {
                        progress.snapTo(0f)
                        progress.animateTo(1f, tween(HOLD_TO_CONFIRM_MS, easing = LinearEasing))
                        currentOnHold()
                        progress.snapTo(0f)
                    }
                    val released = tryAwaitRelease()
                    if (hold.isActive) {
                        hold.cancel()
                        scope.launch { progress.snapTo(0f) }
                        if (released) currentOnHoldHint()
                    }
                },
            )
        }
}

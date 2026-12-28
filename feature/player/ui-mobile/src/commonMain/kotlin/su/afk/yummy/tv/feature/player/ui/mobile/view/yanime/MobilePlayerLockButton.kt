package su.afk.yummy.tv.feature.player.ui.mobile.view.yanime

import su.afk.yummy.tv.feature.player.resources.Res
import su.afk.yummy.tv.feature.player.resources.player_mobile_lock

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.feature.player.ui.mobile.view.mobilePlayerControlButtonSize

/** Кнопка блокировки расположена в той же точке, что и кнопка разблокировки. */
@Composable
internal fun MobilePlayerLockButton(
    visible: Boolean,
    onLock: () -> Unit,
    buttonSize: androidx.compose.ui.unit.Dp = mobilePlayerControlButtonSize(),
    modifier: Modifier = Modifier,
) {
    val lockLabel = stringResource(Res.string.player_mobile_lock)
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(buttonSize)
                .clickable(role = Role.Button, onClickLabel = lockLabel, onClick = onLock)
                .semantics {
                    role = Role.Button
                    contentDescription = lockLabel
                },
        ) {
            Icon(
                imageVector = Icons.Filled.LockOpen,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(minOf(24.dp, buttonSize * 0.56f)),
            )
        }
    }
}

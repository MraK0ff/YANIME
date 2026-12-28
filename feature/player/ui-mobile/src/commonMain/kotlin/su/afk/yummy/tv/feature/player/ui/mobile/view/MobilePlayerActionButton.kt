package su.afk.yummy.tv.feature.player.ui.mobile.view

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.ViewConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.core.designsystem.components.YummyPlayerLoadingIndicator
import su.afk.yummy.tv.feature.player.ui.mobile.view.yanime.holdToConfirm
import su.afk.yummy.tv.feature.player.ui.mobile.view.MobilePlayerGlassBorder
import su.afk.yummy.tv.feature.player.ui.mobile.view.mobilePlayerControlButtonSize
import su.afk.yummy.tv.feature.player.ui.mobile.view.mobilePlayerGlassSurface
import su.afk.yummy.tv.feature.player.ui.mobile.view.mobilePlayerTimelinePlayedColor

@Composable
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Suppress("UNUSED_PARAMETER")
internal fun MobilePlayerActionButton(
    icon: ImageVector,
    /** Подпись для TalkBack: у кнопки нет текста, иначе она объявляется просто «кнопкой». */
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    primary: Boolean = false,
    pauseButton: Boolean = false,
    /**
     * Режим удержания, как у разблокировки: действие срабатывает только после [HOLD_TO_CONFIRM_MS]
     * с кольцом прогресса, короткий тап лишь вызывает [onHoldHint]. [onClick] в этом режиме не используется.
     */
    onHold: (() -> Unit)? = null,
    onHoldHint: () -> Unit = {},
    onLongPress: (() -> Unit)? = null,
    sizeMultiplier: Float = 1f,
    iconScale: Float = 0.55f,
    surface: Boolean = false,
    loading: Boolean = false,
) {
    val contentColor = when {
        !enabled -> Color.White.copy(alpha = 0.26f)
        primary -> if (mobilePlayerTimelinePlayedColor(MaterialTheme.colorScheme.primary).luminance() > 0.45f) Color(0xFF17191D) else Color.White
        else -> Color.White
    }
    val holdProgress = remember { Animatable(0f) }
    val buttonSize = mobilePlayerControlButtonSize(primary) * sizeMultiplier

    val baseViewConfiguration = LocalViewConfiguration.current
    val quickLongPressConfiguration = remember(baseViewConfiguration) {
        object : ViewConfiguration by baseViewConfiguration {
            override val longPressTimeoutMillis: Long = 320L
        }
    }
    CompositionLocalProvider(LocalViewConfiguration provides quickLongPressConfiguration) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(buttonSize)
            .then(if (surface && primary) Modifier.mobilePlayerGlassSurface(shape = CircleShape, fill = mobilePlayerTimelinePlayedColor(MaterialTheme.colorScheme.primary), borderColor = MobilePlayerGlassBorder, elevation = 0.dp) else Modifier)
            .then(
                if (onHold == null && onLongPress != null) {
                    Modifier.pointerInput(enabled, onLongPress, onClick) {
                        detectTapGestures(
                            onTap = { if (enabled) onClick() },
                            onLongPress = { if (enabled) onLongPress() },
                        )
                    }
                } else if (onHold == null) {
                    Modifier.clickable(
                        enabled = enabled,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Button,
                        onClickLabel = contentDescription,
                        onClick = onClick,
                    )
                } else {
                    Modifier.holdToConfirm(
                        enabled = enabled,
                        progress = holdProgress,
                        contentDescription = contentDescription,
                        onHold = onHold,
                        onHoldHint = onHoldHint,
                    )
                },
            ),
    ) {
        if (loading) {
            YummyPlayerLoadingIndicator(
                size = buttonSize * 0.62f,
                color = if (primary) contentColor else MaterialTheme.colorScheme.primary,
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = contentColor,
                modifier = Modifier.size(buttonSize * iconScale.coerceIn(0.1f, 1f)),
            )
        }
        if (onHold != null) {
            CircularProgressIndicator(
                progress = { holdProgress.value },
                color = MaterialTheme.colorScheme.primary,
                trackColor = Color.Transparent,
                strokeWidth = 3.dp,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
    }
}

/** Общая длительность удержания для подтверждения действия (разблокировка, смена серии). */
internal const val HOLD_TO_CONFIRM_MS = 350

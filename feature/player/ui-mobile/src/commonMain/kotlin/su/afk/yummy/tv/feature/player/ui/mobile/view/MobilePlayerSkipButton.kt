package su.afk.yummy.tv.feature.player.ui.mobile.view

import su.afk.yummy.tv.feature.player.resources.Res
import su.afk.yummy.tv.feature.player.resources.player_mobile_skip_ending
import su.afk.yummy.tv.feature.player.resources.player_mobile_skip_ending_countdown
import su.afk.yummy.tv.feature.player.resources.player_mobile_skip_opening
import su.afk.yummy.tv.feature.player.resources.player_mobile_skip_opening_countdown
import su.afk.yummy.tv.feature.player.resources.player_stay

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.feature.player.ui.mobile.view.MobilePlayerMinimumTouchTarget
import su.afk.yummy.tv.feature.player.ui.common.android.model.PlayerActiveSkip
import su.afk.yummy.tv.feature.player.model.PlayerSkipType

@Composable
@Suppress("UNUSED_PARAMETER")
internal fun MobilePlayerSkipButton(
    skip: PlayerActiveSkip?,
    onClick: () -> Unit,
    onStay: () -> Unit,
    modifier: Modifier = Modifier,
    countdownSeconds: Int? = null,
    countdownProgress: Float? = null,
) {
    var lastType by remember { mutableStateOf(PlayerSkipType.Opening) }
    skip?.type?.let { lastType = it }
    val displayedCountdown by animateIntAsState(
        targetValue = countdownSeconds ?: 0,
        animationSpec = tween(durationMillis = 180),
        label = "skipCountdown",
    )
    val textColor = Color.White

    AnimatedVisibility(
        visible = skip != null || countdownSeconds != null,
        modifier = modifier,
        enter = fadeIn(animationSpec = tween(220)) + slideInHorizontally(animationSpec = tween(220)) { it / 3 },
        exit = fadeOut(animationSpec = tween(180)) + slideOutHorizontally(animationSpec = tween(180)) { it / 3 },
    ) {
        Row(
            modifier = Modifier.animateContentSize(animationSpec = tween(180)),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (countdownSeconds != null) {
                Text(
                    text = stringResource(Res.string.player_stay),
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    modifier = Modifier
                    .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onStay,
                        )
                        .heightIn(min = MobilePlayerMinimumTouchTarget)
                        .padding(horizontal = 16.dp, vertical = 11.dp),
                )
            }
            Row(
                modifier = Modifier
                        .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClick,
                    )
                    .padding(horizontal = 16.dp, vertical = 11.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.FastForward, contentDescription = null,
                    tint = textColor, modifier = Modifier.size(19.dp))
                Text(
                    text = if (countdownSeconds != null) {
                        stringResource(
                            when (lastType) {
                                PlayerSkipType.Opening -> Res.string.player_mobile_skip_opening_countdown
                                PlayerSkipType.Ending -> Res.string.player_mobile_skip_ending_countdown
                            },
                            displayedCountdown,
                        )
                    } else {
                        stringResource(
                            when (lastType) {
                                PlayerSkipType.Opening -> Res.string.player_mobile_skip_opening
                                PlayerSkipType.Ending -> Res.string.player_mobile_skip_ending
                            }
                        )
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = textColor,
                )
            }
        }
    }
}

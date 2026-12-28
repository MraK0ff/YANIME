package su.afk.yummy.tv.feature.details.ui.mobile.details.view

import su.afk.yummy.tv.core.designsystem.ui.resources.Res as DesignSystemRes
import su.afk.yummy.tv.core.designsystem.ui.resources.common_close

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.core.designsystem.mobile.MobileAlertDialog
import su.afk.yummy.tv.core.designsystem.utils.dubbingDisplayName
import su.afk.yummy.tv.feature.details.details.DetailsState
import su.afk.yummy.tv.feature.details.resources.Res
import su.afk.yummy.tv.feature.details.resources.details_mobile_subscription_meta
import su.afk.yummy.tv.feature.details.resources.details_subscription_subscribe
import su.afk.yummy.tv.feature.details.resources.details_subscription_unsubscribe
import su.afk.yummy.tv.feature.details.resources.details_subscriptions
import su.afk.yummy.tv.feature.details.resources.details_subscriptions_empty
import su.afk.yummy.tv.feature.details.resources.details_subscriptions_group_progress
import su.afk.yummy.tv.feature.details.resources.details_subscriptions_loading
import su.afk.yummy.tv.feature.details.resources.details_subscriptions_selected_count
import su.afk.yummy.tv.feature.details.utils.groupSubscriptionsByPlayer
@Composable
internal fun SubscriptionsDialog(
    state: DetailsState.State,
    onToggle: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    MobileAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.details_subscriptions)) },
        confirmText = stringResource(DesignSystemRes.string.common_close),
        onConfirm = onDismiss,
        content = {
            val groups = remember(state.subscriptions) { groupSubscriptionsByPlayer(state.subscriptions) }
            val subscribedTotal = remember(state.subscriptions) {
                state.subscriptions.count { it.isSubscribed }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.details_subscriptions),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = stringResource(
                            Res.string.details_subscriptions_selected_count,
                            subscribedTotal,
                            state.subscriptions.size,
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                when {
                    state.isSubscriptionsLoading && state.subscriptions.isEmpty() -> {
                        Text(stringResource(Res.string.details_subscriptions_loading))
                    }

                    state.subscriptions.isEmpty() -> {
                        Text(stringResource(Res.string.details_subscriptions_empty))
                    }

                    else -> groups.forEach { group ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = group.player.ifBlank { "—" },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = stringResource(
                                    Res.string.details_subscriptions_group_progress,
                                    group.subscribedCount,
                                    group.options.size,
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        group.options.forEach { option ->
                        FilledTonalButton(
                            onClick = { onToggle(option.key) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = option.dubbing.dubbingDisplayName(),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = stringResource(
                                        Res.string.details_mobile_subscription_meta,
                                        option.player,
                                        option.episodesCount,
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = stringResource(
                                    if (option.isSubscribed) {
                                        Res.string.details_subscription_unsubscribe
                                    } else {
                                        Res.string.details_subscription_subscribe
                                    },
                                ),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                        }
                    }
                }
            }
        },
    )
}

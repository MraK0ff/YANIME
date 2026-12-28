package su.afk.yummy.tv.feature.account.ui.mobile.notifications.view

import su.afk.yummy.tv.core.designsystem.ui.resources.Res as CoreRes
import su.afk.yummy.tv.core.designsystem.ui.resources.common_delete

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.domain.account.model.ProfileNotification
import su.afk.yummy.tv.domain.account.model.commentSubjectTitle
import su.afk.yummy.tv.domain.account.model.hasOpenAction
import su.afk.yummy.tv.domain.account.model.isExpandable
import su.afk.yummy.tv.feature.account.ui.mobile.account.utils.buildNotificationText
import su.afk.yummy.tv.feature.account.ui.mobile.account.utils.notificationTypeIcon
import su.afk.yummy.tv.feature.account.resources.Res
import su.afk.yummy.tv.feature.account.resources.account_mark_read
import su.afk.yummy.tv.feature.account.resources.account_notification_collapse
import su.afk.yummy.tv.feature.account.resources.account_notification_expand
import su.afk.yummy.tv.feature.account.resources.account_open
import su.afk.yummy.tv.feature.account.ui.common.android.utils.formatDate
import su.afk.yummy.tv.core.designsystem.theme.YummySpacing
import su.afk.yummy.tv.feature.account.ui.mobile.account.utils.yanime.notificationBodyWithoutRepeatedTitle

@Composable
internal fun AccountMobileNotificationRow(
    notification: ProfileNotification,
    onClick: () -> Unit,
    onRead: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    expanded: Boolean = false,
    onToggleExpand: () -> Unit = {},
    onLinkClick: (slug: String) -> Unit = {},
) {
    val isOpenable = notification.hasOpenAction
    val isExpandable = notification.isExpandable
    val openLabel = stringResource(Res.string.account_open)
    val displayBody = remember(notification.title, notification.text) {
        notificationBodyWithoutRepeatedTitle(notification.title, notification.text)
    }
    val linkStyle = SpanStyle(
        color = MaterialTheme.colorScheme.primary,
        textDecoration = TextDecoration.Underline,
    )
    val bodyText = remember(displayBody, notification.links, expanded, linkStyle) {
        if (expanded) {
            buildNotificationText(displayBody, notification.links, linkStyle, onLinkClick)
        } else {
            AnnotatedString(displayBody)
        }
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isExpandable) {
                    Modifier.clickable(onClick = onToggleExpand)
                } else if (isOpenable) {
                    Modifier
                        .clickable(onClick = onClick)
                        .semantics { contentDescription = openLabel }
                } else {
                    Modifier
                }
            ),
        shape = MaterialTheme.shapes.large,
        color = if (notification.viewed) {
            MaterialTheme.colorScheme.surfaceContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(YummySpacing.Medium + 2.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(YummySpacing.Medium),
        ) {
            Box(
                modifier = Modifier
                    .size(YummySpacing.TouchTarget - YummySpacing.Small)
                    .background(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = notificationTypeIcon(notification.type),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(YummySpacing.Large + YummySpacing.XSmall),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(YummySpacing.XSmall),
            ) {
                Text(
                    text = notification.title.ifBlank { notification.type },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (notification.viewed) FontWeight.Medium else FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = if (expanded) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis,
                )
                notification.commentSubjectTitle?.let { subjectTitle ->
                    Text(
                        text = subjectTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = if (expanded) Int.MAX_VALUE else 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = bodyText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = if (expanded) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = notification.dateSeconds.formatDate(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                )
                if (expanded && isOpenable) {
                    TextButton(onClick = onClick) { Text(openLabel) }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (isExpandable) {
                    Icon(
                        imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = stringResource(
                            if (expanded) {
                                Res.string.account_notification_collapse
                            } else {
                                Res.string.account_notification_expand
                            },
                        ),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                        modifier = Modifier
                            .padding(vertical = YummySpacing.Small - 2.dp)
                            .size(YummySpacing.XXLarge),
                    )
                }
                if (!notification.viewed) {
                    IconButton(
                        onClick = onRead,
                        modifier = Modifier.size(YummySpacing.TouchTarget - YummySpacing.Medium),
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Done,
                            contentDescription = stringResource(Res.string.account_mark_read),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp),
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(CoreRes.string.common_delete),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

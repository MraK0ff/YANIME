package su.afk.yummy.tv.feature.bloggers.ui.mobile.view

import su.afk.yummy.tv.feature.bloggers.resources.Res
import su.afk.yummy.tv.feature.bloggers.resources.blogger_video_spoiler_short
import su.afk.yummy.tv.feature.bloggers.resources.blogger_video_watch
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import su.afk.yummy.tv.core.designsystem.theme.YummySemanticColors
import su.afk.yummy.tv.core.designsystem.theme.YummyShapeTokens
import su.afk.yummy.tv.core.designsystem.theme.YummySpacing
import su.afk.yummy.tv.core.utils.formatting.formatFeedDateTime
import su.afk.yummy.tv.core.utils.formatting.toCompactCount
import su.afk.yummy.tv.domain.bloggers.model.BloggerVideo

@Composable
fun BloggerVideoMobileCard(
    video: BloggerVideo,
    onClick: () -> Unit,
    onBloggerClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    ElevatedCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = YummyShapeTokens.Card,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            AsyncImage(
                model = video.previewUrl,
                contentDescription = video.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Surface(
                modifier = Modifier.align(Alignment.Center),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.86f),
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape,
                shadowElevation = 6.dp,
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = stringResource(Res.string.blogger_video_watch),
                    modifier = Modifier
                        .padding(10.dp)
                        .size(24.dp),
                )
            }
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(YummySpacing.Medium),
                horizontalArrangement = Arrangement.spacedBy(YummySpacing.XSmall),
            ) {
                VideoBadge(video.category.title, MaterialTheme.colorScheme.primary)
                if (video.hasSpoiler) {
                    VideoBadge(
                        stringResource(Res.string.blogger_video_spoiler_short),
                        MaterialTheme.colorScheme.error,
                    )
                }
            }
        }

        Column(
            modifier = Modifier.padding(YummySpacing.Medium),
            verticalArrangement = Arrangement.spacedBy(YummySpacing.Small),
        ) {
            Text(
                text = video.title,
                style = MaterialTheme.typography.titleLargeEmphasized,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(YummySpacing.Small),
            ) {
                AsyncImage(
                    model = video.creator.avatarUrl,
                    contentDescription = video.creator.nickname,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(YummySpacing.TouchTarget)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable(role = Role.Button, onClick = onBloggerClick),
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = YummySpacing.TouchTarget)
                        .clickable(role = Role.Button, onClick = onBloggerClick),
                ) {
                    Text(
                        text = video.creator.nickname,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = video.publishedAt.formatFeedDateTime(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                VideoMetric(Icons.Filled.Visibility, video.views.toCompactCount())
                VideoMetric(
                    Icons.Filled.ThumbUp,
                    video.reaction.likes.toCompactCount(),
                    YummySemanticColors.Like,
                )
            }
        }
    }
}

@Composable
private fun VideoBadge(label: String, color: androidx.compose.ui.graphics.Color) {
    Surface(
        color = color.copy(alpha = 0.92f),
        contentColor = if (color == MaterialTheme.colorScheme.primary) {
            MaterialTheme.colorScheme.onPrimary
        } else MaterialTheme.colorScheme.onError,
        shape = YummyShapeTokens.Pill,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = YummySpacing.Medium, vertical = YummySpacing.XSmall),
        )
    }
}

@Composable
private fun VideoMetric(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(YummySpacing.XSmall),
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        Text(value, style = MaterialTheme.typography.labelMedium, color = color)
    }
}

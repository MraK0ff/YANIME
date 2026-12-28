package su.afk.yummy.tv.feature.schedule.ui.mobile.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import su.afk.yummy.tv.core.designsystem.components.FallbackAsyncImage
import su.afk.yummy.tv.core.designsystem.components.ListStatusBadge
import su.afk.yummy.tv.core.designsystem.locals.LocalLibraryListStatuses
import su.afk.yummy.tv.core.designsystem.theme.YummySemanticColors
import su.afk.yummy.tv.core.designsystem.theme.YummyShapeTokens
import su.afk.yummy.tv.core.model.anime.posterUrls
import su.afk.yummy.tv.feature.schedule.model.ScheduleReleaseUi
import su.afk.yummy.tv.feature.schedule.resources.Res
import su.afk.yummy.tv.feature.schedule.resources.schedule_episode_aired
import su.afk.yummy.tv.feature.schedule.resources.schedule_episode_future
import su.afk.yummy.tv.feature.schedule.resources.schedule_favorite
import su.afk.yummy.tv.feature.schedule.ui.mobile.utils.formatScheduleRemaining
import su.afk.yummy.tv.feature.schedule.ui.mobile.utils.formatScheduleTime

@Composable
internal fun ScheduleMobileReleaseCard(
    release: ScheduleReleaseUi,
    nowMillis: Long,
    zoneId: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val item = release.item
    val aired = release.epochSeconds * 1000L <= nowMillis
    val remainingLabels = scheduleMobileRemainingLabels()
    val listStatus = LocalLibraryListStatuses.current[item.animeId]
    val accentColor = if (aired && listStatus == null) MobileScheduleAiredColor else MaterialTheme.colorScheme.onSurfaceVariant
    val rowBackground = MaterialTheme.colorScheme.surfaceContainerLow

    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(144.dp),
        shape = YummyShapeTokens.Card,
        colors = CardDefaults.cardColors(containerColor = rowBackground),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
            ) {
                FallbackAsyncImage(
                    models = item.poster.posterUrls(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .padding(start = 12.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                if (listStatus != null || release.isFavorite) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listStatus?.let { status ->
                            ListStatusBadge(status = status, compact = true)
                        }
                        if (release.isFavorite) {
                            ScheduleFavoriteBadge()
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (aired) {
                        stringResource(Res.string.schedule_episode_aired, release.episode)
                    } else {
                        stringResource(
                            Res.string.schedule_episode_future,
                            release.episode,
                            formatScheduleRemaining(release.epochSeconds, nowMillis, remainingLabels),
                        )
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = accentColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Text(
                text = formatScheduleTime(release.epochSeconds, zoneId),
                modifier = Modifier
                    .padding(end = 12.dp)
                    .widthIn(min = 58.dp),
                style = MaterialTheme.typography.titleLarge,
                color = accentColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ScheduleFavoriteBadge() {
    Icon(
        imageVector = Icons.Filled.Favorite,
        contentDescription = stringResource(Res.string.schedule_favorite),
        tint = YummySemanticColors.StatusFavorite,
        modifier = Modifier.size(16.dp),
    )
}

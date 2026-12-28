package su.afk.yummy.tv.feature.home.ui.mobile.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import su.afk.yummy.tv.core.designsystem.baseScreen.BaseBottomSheet
import su.afk.yummy.tv.core.designsystem.locals.LocalLibraryFavoriteAnimeIds
import su.afk.yummy.tv.core.designsystem.locals.LocalLibraryListStatuses
import su.afk.yummy.tv.core.designsystem.ui.resources.Res as CoreRes
import su.afk.yummy.tv.core.designsystem.ui.resources.common_back
import su.afk.yummy.tv.core.designsystem.ui.resources.common_cancel
import su.afk.yummy.tv.feature.home.model.HomeEpisodeList
import su.afk.yummy.tv.feature.home.resources.Res
import su.afk.yummy.tv.feature.home.resources.home_episode_action_add_favorite
import su.afk.yummy.tv.feature.home.resources.home_episode_action_add_to_list
import su.afk.yummy.tv.feature.home.resources.home_episode_action_episode
import su.afk.yummy.tv.feature.home.resources.home_episode_action_in_list
import su.afk.yummy.tv.feature.home.resources.home_episode_action_mark_unwatched
import su.afk.yummy.tv.feature.home.resources.home_episode_action_mark_watched
import su.afk.yummy.tv.feature.home.resources.home_episode_action_remove_favorite
import su.afk.yummy.tv.feature.home.resources.home_episode_list_current
import su.afk.yummy.tv.feature.home.resources.home_episode_list_title
import su.afk.yummy.tv.feature.home.resources.home_episode_status_favorite
import su.afk.yummy.tv.feature.home.resources.home_episode_status_watched

/** Context actions for one exact episode card on the home feed. */
@Composable
@OptIn(ExperimentalMaterial3Api::class)
internal fun HomeNewEpisodeActionsSheet(
    title: String,
    episodeNumber: Int,
    animeId: Int?,
    episodeWatched: Boolean,
    onAddToList: (HomeEpisodeList) -> Unit,
    onFavorite: () -> Unit,
    onMarkWatched: () -> Unit,
    onDismiss: () -> Unit,
) {
    var choosingList by remember { mutableStateOf(false) }
    val isFavorite = animeId != null && animeId in LocalLibraryFavoriteAnimeIds.current
    val currentList = animeId?.let { id ->
        LocalLibraryListStatuses.current[id]?.let { status ->
            HomeEpisodeList.entries.firstOrNull { it.name.equals(status.name, ignoreCase = true) }
        }
    }
    val statusParts = buildList {
        currentList?.let { add(stringResource(it.labelRes)) }
        if (isFavorite) add(stringResource(Res.string.home_episode_status_favorite))
        if (episodeWatched) add(stringResource(Res.string.home_episode_status_watched))
    }
    BaseBottomSheet(
        onDismissRequest = onDismiss,
        title = if (choosingList) stringResource(Res.string.home_episode_list_title) else title,
        titleMaxLines = 2,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        scrollableContent = true,
    ) {
        if (choosingList) {
            HomeEpisodeList.entries.forEach { list ->
                EpisodeActionButton(
                    text = stringResource(list.labelRes) +
                        if (list == currentList) {
                            " · " + stringResource(Res.string.home_episode_list_current)
                        } else {
                            ""
                        },
                    icon = Icons.Filled.List,
                    onClick = { onAddToList(list) },
                )
            }
            EpisodeActionButton(
                text = stringResource(CoreRes.string.common_back),
                icon = Icons.Filled.Close,
                onClick = { choosingList = false },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Text(
                text = stringResource(Res.string.home_episode_action_episode, episodeNumber),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (statusParts.isNotEmpty()) {
                Text(
                    text = statusParts.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            EpisodeActionButton(
                text = currentList?.let {
                    stringResource(Res.string.home_episode_action_in_list, stringResource(it.labelRes))
                } ?: stringResource(Res.string.home_episode_action_add_to_list),
                icon = Icons.Filled.List,
                onClick = { choosingList = true },
            )
            EpisodeActionButton(
                text = stringResource(
                    if (isFavorite) {
                        Res.string.home_episode_action_remove_favorite
                    } else {
                        Res.string.home_episode_action_add_favorite
                    },
                ),
                icon = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                onClick = onFavorite,
            )
            EpisodeActionButton(
                text = stringResource(
                    if (episodeWatched) {
                        Res.string.home_episode_action_mark_unwatched
                    } else {
                        Res.string.home_episode_action_mark_watched
                    },
                ),
                icon = Icons.Filled.CheckCircle,
                onClick = onMarkWatched,
            )
            EpisodeActionButton(
                text = stringResource(CoreRes.string.common_cancel),
                icon = Icons.Filled.Close,
                onClick = onDismiss,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun EpisodeActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    color: Color = MaterialTheme.colorScheme.onSurface,
) {
    TextButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = color)
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = color,
            )
        }
    }
}

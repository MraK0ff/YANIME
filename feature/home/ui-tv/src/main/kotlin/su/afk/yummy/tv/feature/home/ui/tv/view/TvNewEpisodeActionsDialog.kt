package su.afk.yummy.tv.feature.home.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import org.jetbrains.compose.resources.stringResource
import su.afk.yummy.tv.core.designsystem.focus.TvRetryButton
import su.afk.yummy.tv.core.designsystem.focus.consumeLongPressRelease
import su.afk.yummy.tv.core.designsystem.focus.tvBackKeyForwarding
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

/** D-pad context actions for a single new-episode card. */
@Composable
internal fun TvNewEpisodeActionsDialog(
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
    val firstActionFocus = remember { FocusRequester() }
    LaunchedEffect(choosingList) {
        runCatching { firstActionFocus.requestFocus() }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier
                .tvBackKeyForwarding()
                .widthIn(max = 620.dp)
                .consumeLongPressRelease(),
        ) {
            Column(
                modifier = Modifier.widthIn(min = 420.dp).padding(28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = if (choosingList) stringResource(Res.string.home_episode_list_title) else title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (choosingList) {
                    HomeEpisodeList.entries.forEachIndexed { index, list ->
                        TvRetryButton(
                            text = stringResource(list.labelRes) +
                                if (list == currentList) {
                                    " · " + stringResource(Res.string.home_episode_list_current)
                                } else {
                                    ""
                                },
                            onClick = { onAddToList(list) },
                            modifier = if (index == 0) Modifier.focusRequester(firstActionFocus) else Modifier,
                        )
                    }
                    TvRetryButton(
                        text = stringResource(CoreRes.string.common_back),
                        onClick = { choosingList = false },
                    )
                } else {
                    Text(
                        text = stringResource(Res.string.home_episode_action_episode, episodeNumber),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (statusParts.isNotEmpty()) {
                        Text(
                            text = statusParts.joinToString(" · "),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    TvRetryButton(
                        text = currentList?.let {
                            stringResource(Res.string.home_episode_action_in_list, stringResource(it.labelRes))
                        } ?: stringResource(Res.string.home_episode_action_add_to_list),
                        onClick = { choosingList = true },
                        modifier = Modifier.focusRequester(firstActionFocus),
                    )
                    TvRetryButton(
                        text = stringResource(
                            if (isFavorite) {
                                Res.string.home_episode_action_remove_favorite
                            } else {
                                Res.string.home_episode_action_add_favorite
                            },
                        ),
                        onClick = onFavorite,
                    )
                    TvRetryButton(
                        text = stringResource(
                            if (episodeWatched) {
                                Res.string.home_episode_action_mark_unwatched
                            } else {
                                Res.string.home_episode_action_mark_watched
                            },
                        ),
                        onClick = onMarkWatched,
                    )
                    TvRetryButton(
                        text = stringResource(CoreRes.string.common_cancel),
                        onClick = onDismiss,
                    )
                }
            }
        }
    }
}

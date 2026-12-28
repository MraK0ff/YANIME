package su.afk.yummy.tv.feature.details.episodes.view

import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import su.afk.yummy.tv.feature.details.episodes.model.EpisodeWatchFilter
import su.afk.yummy.tv.feature.details.resources.Res
import su.afk.yummy.tv.feature.details.resources.details_episodes_filter_all
import su.afk.yummy.tv.feature.details.resources.details_episodes_filter_unwatched
import su.afk.yummy.tv.feature.details.resources.details_episodes_filter_watched

@Composable
internal fun EpisodeWatchFilterTvAction(
    selected: EpisodeWatchFilter,
    onSelected: (EpisodeWatchFilter) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Row {
        TextButton(onClick = { expanded = true }) {
            Icon(Icons.Filled.FilterList, contentDescription = null)
            Text(stringResource(selected.labelRes()))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            EpisodeWatchFilter.entries.forEach { filter ->
                DropdownMenuItem(
                    text = { Text(stringResource(filter.labelRes())) },
                    onClick = {
                        expanded = false
                        onSelected(filter)
                    },
                )
            }
        }
    }
}

private fun EpisodeWatchFilter.labelRes(): StringResource = when (this) {
    EpisodeWatchFilter.All -> Res.string.details_episodes_filter_all
    EpisodeWatchFilter.Unwatched -> Res.string.details_episodes_filter_unwatched
    EpisodeWatchFilter.Watched -> Res.string.details_episodes_filter_watched
}

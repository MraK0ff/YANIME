package su.afk.yummy.tv.feature.schedule.mobile.view

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import su.afk.yummy.tv.feature.schedule.ScheduleState
import su.afk.yummy.tv.feature.schedule.presentation.R

@Composable
internal fun ScheduleLibraryFilterAction(
    selected: ScheduleState.LibraryFilter,
    onSelected: (ScheduleState.LibraryFilter) -> Unit,
) {
    val inLibrary = selected == ScheduleState.LibraryFilter.LIBRARY
    IconButton(
        onClick = {
            onSelected(
                if (inLibrary) ScheduleState.LibraryFilter.ALL
                else ScheduleState.LibraryFilter.LIBRARY,
            )
        },
    ) {
        Icon(
            imageVector = if (inLibrary) Icons.Filled.VideoLibrary else Icons.Filled.Apps,
            contentDescription = stringResource(
                if (inLibrary) R.string.schedule_filter_library else R.string.schedule_filter_all,
            ),
            tint = if (inLibrary) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}



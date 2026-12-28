package su.afk.yummy.tv.feature.schedule.ui.mobile.view

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import su.afk.yummy.tv.feature.schedule.ScheduleState
import su.afk.yummy.tv.feature.schedule.resources.Res
import su.afk.yummy.tv.feature.schedule.resources.schedule_filter_all
import su.afk.yummy.tv.feature.schedule.resources.schedule_filter_library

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
                if (inLibrary) Res.string.schedule_filter_library else Res.string.schedule_filter_all,
            ),
            tint = if (inLibrary) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}



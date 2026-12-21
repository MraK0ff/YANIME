package su.afk.yummy.tv.feature.schedule.mobile.yanime

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.ZoneId
import java.time.ZonedDateTime
import su.afk.yummy.tv.core.designsystem.mobile.bar.MobileBottomBarDefaults
import su.afk.yummy.tv.core.designsystem.mobile.layout.mobileContentMaxWidth
import su.afk.yummy.tv.core.designsystem.theme.YummySpacing
import su.afk.yummy.tv.feature.schedule.model.ScheduleDayUi
import su.afk.yummy.tv.feature.schedule.mobile.view.ScheduleMobileReleaseCard

@Composable
internal fun ScheduleDayReleases(
    group: ScheduleDayUi,
    now: ZonedDateTime,
    zone: ZoneId,
    onAnimeSelected: (Int) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .mobileContentMaxWidth()
            .fillMaxSize(),
        contentPadding = PaddingValues(
            start = YummySpacing.Medium,
            top = YummySpacing.Small,
            end = YummySpacing.Medium,
            bottom = MobileBottomBarDefaults.contentBottomPadding,
        ),
        verticalArrangement = Arrangement.spacedBy(YummySpacing.Small + 2.dp),
    ) {
        items(
            items = group.items,
            key = { it.focusKey },
            contentType = { "schedule_release" },
        ) { release ->
            ScheduleMobileReleaseCard(
                release = release,
                now = now,
                zone = zone,
                onClick = { onAnimeSelected(release.item.animeId) },
            )
        }
    }
}

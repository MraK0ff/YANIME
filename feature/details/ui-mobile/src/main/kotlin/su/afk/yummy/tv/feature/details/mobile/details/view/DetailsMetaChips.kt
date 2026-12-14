package su.afk.yummy.tv.feature.details.mobile.details.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import su.afk.yummy.tv.core.designsystem.theme.YummySpacing
import su.afk.yummy.tv.core.model.anime.AnimeDetails
import su.afk.yummy.tv.feature.details.mobile.details.utils.formatViews
import su.afk.yummy.tv.feature.details.mobile.details.utils.formatAiredCount
import su.afk.yummy.tv.feature.details.presentation.R as DetailsR

@OptIn(ExperimentalLayoutApi::class)
private fun String.isOngoingAnimeStatus(): Boolean =
    contains("ongoing", ignoreCase = true) || contains("онгоинг", ignoreCase = true) ||
        contains("airing", ignoreCase = true) || contains("виход", ignoreCase = true)

@Composable
internal fun DetailsMetaChips(\n    details: AnimeDetails,\n    averageEpisodeDurationMinutes: Int? = null,\n    alignmentStyle: Int = 0,\n    chipStyle: Int = 0,\n) {
    val episodeCount = details.episodes?.formatAiredCount(details.status)
    val chips = buildList {
        details.year?.let { add(it.toString()) }
        details.type?.takeIf { it.isNotBlank() }?.let { add(it) }
        episodeCount?.let(::add)
        averageEpisodeDurationMinutes?.let { minutes ->
            add(stringResource(DetailsR.string.details_episode_average_duration, minutes))
        }
    }
    val status = details.status?.takeIf { it.isNotBlank() }
    if (chips.isEmpty() && episodeCount == null && averageEpisodeDurationMinutes == null &&
        details.views == null && status == null
    ) return

    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = when (alignmentStyle) {
            1 -> Arrangement.spacedBy(YummySpacing.Small, Alignment.Start)
            2 -> Arrangement.SpaceBetween
            else -> Arrangement.spacedBy(YummySpacing.Small, Alignment.CenterHorizontally)
        },
        verticalArrangement = Arrangement.spacedBy(YummySpacing.Small),
    ) {
        chips.forEach { chip ->
            DetailsChip(label = chip, style = chipStyle)
        }
        status?.let {
            DetailsChip(
                label = it.replaceFirstChar { first -> first.uppercase() },
                textColor = if (it.isOngoingAnimeStatus()) MaterialTheme.colorScheme.primary else null,\n                style = chipStyle,\n            )
        }
        details.views?.let { views ->
            DetailsChip(
                label = views.formatViews(),
                icon = Icons.Filled.Visibility,\n                style = chipStyle,\n            )
        }
    }
}

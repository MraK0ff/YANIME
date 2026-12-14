package su.afk.yummy.tv.feature.details.mobile.details.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import su.afk.yummy.tv.core.designsystem.theme.YummySpacing
import su.afk.yummy.tv.core.model.anime.AnimeDetails
import su.afk.yummy.tv.feature.details.mobile.details.utils.formatAiredCount
import su.afk.yummy.tv.feature.details.presentation.R as DetailsR

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DetailsMetaChips(
    details: AnimeDetails,
    averageEpisodeDurationMinutes: Int? = null,
    alignmentStyle: Int = 0,
    chipStyle: Int = 0,
) {
    val identityChips = buildList {
        details.year?.let { add(it.toString()) }
        details.type?.takeIf { it.isNotBlank() }?.let(::add)
    }
    val episodeChips = buildList {
        details.episodes?.formatAiredCount(details.status)?.let(::add)
        averageEpisodeDurationMinutes?.let { minutes ->
            add(stringResource(DetailsR.string.details_episode_average_duration, minutes))
        }
        details.status?.takeIf { it.isNotBlank() }?.let {
            add(it.replaceFirstChar(Char::uppercase))
        }
    }
    if (identityChips.isEmpty() && episodeChips.isEmpty()) return

    val horizontalArrangement = when (alignmentStyle) {
        1 -> Arrangement.spacedBy(YummySpacing.Small, Alignment.Start)
        2 -> Arrangement.SpaceBetween
        else -> Arrangement.spacedBy(YummySpacing.Small, Alignment.CenterHorizontally)
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(YummySpacing.XSmall),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (identityChips.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = horizontalArrangement,
                verticalArrangement = Arrangement.spacedBy(YummySpacing.XSmall),
            ) {
                identityChips.forEach { DetailsChip(label = it, style = chipStyle) }
            }
        }
        if (episodeChips.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = horizontalArrangement,
                verticalArrangement = Arrangement.spacedBy(YummySpacing.XSmall),
            ) {
                episodeChips.forEach { DetailsChip(label = it, style = chipStyle) }
            }
        }
    }
}

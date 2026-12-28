package su.afk.yummy.tv.feature.details.ui.mobile.details.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.core.designsystem.seasonal.rememberSeasonalAccent
import su.afk.yummy.tv.core.designsystem.seasonal.textColorForSurface
import su.afk.yummy.tv.core.model.anime.AnimeDetails
import su.afk.yummy.tv.feature.details.ui.mobile.details.utils.formatViews
import su.afk.yummy.tv.feature.details.ui.mobile.details.utils.yanime.formatAiredCount
import su.afk.yummy.tv.feature.details.resources.Res
import su.afk.yummy.tv.feature.details.resources.details_episode_average_duration

/**
 * Метаданные тайтла одной строкой чипов: год, тип, статус, число серий и средняя длительность.
 * Отдельные чипы вместо двух сложенных «пилюль» — меньше визуального шума в шапке.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DetailsMetaChips(
    details: AnimeDetails,
    averageEpisodeDurationMinutes: Int? = null,
    availableEpisodeLabels: List<String> = emptyList(),
    alignmentStyle: Int = 0,
    chipStyle: Int = 0,
) {
    val chips = buildList {
        details.year?.let { add(it.toString()) }
        details.type?.takeIf { it.isNotBlank() }?.let(::add)
        details.status?.takeIf { it.isNotBlank() }?.let { add(it.replaceFirstChar(Char::uppercase)) }
        details.episodes?.formatAiredCount(details.status, availableEpisodeLabels)?.let(::add)
        averageEpisodeDurationMinutes?.let { minutes ->
            add(stringResource(Res.string.details_episode_average_duration, minutes))
        }
    }
    if (chips.isEmpty()) return

    val seasonalAccent = rememberSeasonalAccent()
    val horizontalAlignment = when (alignmentStyle) {
        1 -> Alignment.Start
        else -> Alignment.CenterHorizontally
    }
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp, horizontalAlignment),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        chips.forEach { label ->
            DetailsChip(
                label = label,
                style = chipStyle,
                textColor = seasonalAccent?.textColorForSurface(),
                backgroundColor = seasonalAccent?.container?.copy(alpha = 0.18f),
            )
        }
    }
}

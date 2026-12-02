package su.afk.yummy.tv.feature.details.mobile.details.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import su.afk.yummy.tv.core.designsystem.theme.YummySpacing
import su.afk.yummy.tv.core.common.anime.isReleasedAnimeStatus
import su.afk.yummy.tv.core.model.anime.AnimeDetails
import su.afk.yummy.tv.feature.details.mobile.details.utils.formatViews
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DetailsMetaChips(details: AnimeDetails) {
    val seasonLabel = when (details.season) {
        1 -> stringResource(su.afk.yummy.tv.feature.details.presentation.R.string.details_season_winter)
        2 -> stringResource(su.afk.yummy.tv.feature.details.presentation.R.string.details_season_spring)
        3 -> stringResource(su.afk.yummy.tv.feature.details.presentation.R.string.details_season_summer)
        4 -> stringResource(su.afk.yummy.tv.feature.details.presentation.R.string.details_season_autumn)
        else -> null
    }
    val status = details.status?.takeIf { it.isNotBlank() }
    val metadata = buildList {
        if (seasonLabel != null && details.year != null) add(seasonLabel + " " + details.year)
        else details.year?.let { add(it.toString()) }
        details.type?.takeIf { it.isNotBlank() }?.lowercase(Locale.getDefault())?.let(::add)
    }.joinToString(" · ")
    if (metadata.isBlank() && status == null && details.views == null) return

    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(YummySpacing.Small, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(YummySpacing.Small),
    ) {
        if (metadata.isNotBlank()) {
            DetailsChip(label = metadata)
        }
        status?.let { value ->
            DetailsChip(
                label = value.lowercase(Locale.getDefault()),
                textColor = if (!value.isReleasedAnimeStatus()) MaterialTheme.colorScheme.primary else null,
                backgroundColor = if (!value.isReleasedAnimeStatus()) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else null,
            )
        }
        details.views?.takeIf { it > 0 }?.let { views ->
            DetailsChip(
                label = views.formatViews(),
                icon = Icons.Filled.Visibility,
            )
        }
    }
}

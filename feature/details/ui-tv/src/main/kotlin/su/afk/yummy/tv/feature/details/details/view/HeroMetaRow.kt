package su.afk.yummy.tv.feature.details.details.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import java.util.Locale
import su.afk.yummy.tv.core.common.anime.isReleasedAnimeStatus
import su.afk.yummy.tv.core.model.anime.AnimeDetails
import su.afk.yummy.tv.feature.details.utils.formatViews

/** Единая компактная плашка: сезон/год · тип · статус. */
@Composable
internal fun HeroMetaRow(details: AnimeDetails) {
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
    val viewsLabel = details.views?.takeIf { it > 0 }?.formatViews()
    if (metadata.isBlank() && status == null && viewsLabel == null) return

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        if (metadata.isNotBlank()) {
            Text(
                text = metadata,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, androidx.compose.foundation.shape.RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
        status?.let { value ->
            Text(
                text = value.lowercase(Locale.getDefault()),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (!value.isReleasedAnimeStatus()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .background(
                        if (!value.isReleasedAnimeStatus()) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        else MaterialTheme.colorScheme.surfaceContainerHigh,
                        androidx.compose.foundation.shape.RoundedCornerShape(50),
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
        viewsLabel?.let { views ->
            Row(
                modifier = Modifier
                    .background(
                        MaterialTheme.colorScheme.surfaceContainerHigh,
                        androidx.compose.foundation.shape.RoundedCornerShape(50),
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Visibility,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = views,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

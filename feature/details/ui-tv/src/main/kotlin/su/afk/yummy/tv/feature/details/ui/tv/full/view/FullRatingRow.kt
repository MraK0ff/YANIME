package su.afk.yummy.tv.feature.details.ui.tv.full.view

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.core.model.anime.AnimeDetails
import su.afk.yummy.tv.core.utils.formatting.formatRating
import su.afk.yummy.tv.core.utils.formatting.toGroupedCount
import su.afk.yummy.tv.feature.details.resources.Res
import su.afk.yummy.tv.feature.details.resources.details_full_rating_votes
import su.afk.yummy.tv.feature.details.resources.details_full_views
import su.afk.yummy.tv.feature.details.resources.details_kinopoisk_rating
import su.afk.yummy.tv.feature.details.resources.details_mal_rating
import su.afk.yummy.tv.feature.details.resources.details_shikimori_rating
import su.afk.yummy.tv.feature.details.ui.tv.utils.formatViews
import androidx.compose.ui.Modifier

@Composable
internal fun FullRatingRow(details: AnimeDetails) {
    val ratings = buildList {
        details.views?.let { add(stringResource(Res.string.details_full_views, it.formatViews())) }
        details.rating.myAnimeList?.let {
            add(
                stringResource(
                    Res.string.details_mal_rating,
                    it.formatRating()
                )
            )
        }
        details.rating.kinopoisk?.let { add(stringResource(Res.string.details_kinopoisk_rating, it.formatRating())) }
        details.rating.shikimori?.let {
            add(
                stringResource(
                    Res.string.details_shikimori_rating,
                    it.formatRating()
                )
            )
        }
    }
    if (details.rating.average == null && details.rating.counters == null && details.ageRating.isNullOrBlank() && ratings.isEmpty()) return

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        details.rating.average?.let { rating ->
            FullYaniRatingLabel(rating)
        }
        details.rating.counters?.let { votes ->
            Text(
                text = stringResource(Res.string.details_full_rating_votes, votes.toGroupedCount()),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.70f),
            )
        }
        details.ageRating?.takeIf { it.isNotBlank() }?.let { age ->
            Text(
                text = age,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.58f), RoundedCornerShape(5.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
        ratings.forEach { rating ->
            Text(
                text = rating,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.70f),
            )
        }
    }
}

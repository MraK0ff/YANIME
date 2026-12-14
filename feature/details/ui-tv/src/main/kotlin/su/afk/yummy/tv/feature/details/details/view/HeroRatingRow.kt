package su.afk.yummy.tv.feature.details.details.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import su.afk.yummy.tv.feature.details.utils.formatViews
import su.afk.yummy.tv.core.model.anime.AnimeDetails
import su.afk.yummy.tv.core.utils.formatting.formatRating
import su.afk.yummy.tv.feature.details.details.model.ExternalRatingLabel
import su.afk.yummy.tv.feature.details.presentation.R
import su.afk.yummy.tv.feature.details.utils.yanime.toAgeRatingLabel

/** Рейтинг yani крупной звездой, внешние — следом; без разделителей, чтобы перенос строки не оставлял висящих точек. */
@Composable
internal fun HeroRatingRow(details: AnimeDetails) {
    val yaniRating = details.rating.average
    val voteCount = details.rating.counters
        ?.takeIf { it > 0 }
        ?.let { stringResource(R.string.details_rating_votes_short, it.formatViews()) }
    val ratings = buildList {
        details.rating.kinopoisk?.let {
            add(ExternalRatingLabel(stringResource(R.string.details_kinopoisk_rating, it.formatRating()), it))
        }
        details.rating.shikimori?.let {
            add(ExternalRatingLabel(stringResource(R.string.details_shikimori_rating_short, it.formatRating()), it))
        }
        details.rating.myAnimeList?.let {
            add(ExternalRatingLabel(stringResource(R.string.details_mal_rating, it.formatRating()), it))
        }
    }
    val ageRating = details.ageRating?.takeIf { it.isNotBlank() }?.toAgeRatingLabel()
    if (yaniRating == null && ratings.isEmpty() && voteCount == null && ageRating == null) return
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        yaniRating?.let { rating -> YaniRatingLabel(rating, voteCount) }
        if (yaniRating == null) {
            voteCount?.let { count ->
                androidx.compose.material3.Text(
                    text = count,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        ratings.forEach { rating -> RatingLabel(rating) }
        ageRating?.let { age ->
            androidx.compose.material3.Text(
                text = age,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

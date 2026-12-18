package su.afk.yummy.tv.feature.details.details.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import su.afk.yummy.tv.feature.details.utils.formatViews
import su.afk.yummy.tv.core.model.anime.AnimeDetails
import su.afk.yummy.tv.core.utils.formatting.formatRating
import su.afk.yummy.tv.feature.details.details.model.ExternalRatingLabel
import su.afk.yummy.tv.feature.details.presentation.R

/** Keep every rating on one centered line; scale the row as a whole when the poster is narrow. */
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
    if (yaniRating == null && ratings.isEmpty() && voteCount == null) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .layout { measurable, constraints ->
                val row = measurable.measure(Constraints())
                val width = constraints.maxWidth
                val scale = (width.toFloat() / row.width.coerceAtLeast(1)).coerceAtMost(1f)
                val height = constraints.constrainHeight((row.height * scale).roundToInt())
                layout(width, height) {
                    row.placeWithLayer((width - row.width) / 2, (height - row.height) / 2) {
                        scaleX = scale
                        scaleY = scale
                    }
                }
            },
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        yaniRating?.let { rating -> YaniRatingLabel(rating, voteCount) }
        if (yaniRating == null) {
            voteCount?.let { count ->
                androidx.compose.material3.Text(
                    text = count,
                    style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
        ratings.forEach { rating -> RatingLabel(rating) }
    }
}

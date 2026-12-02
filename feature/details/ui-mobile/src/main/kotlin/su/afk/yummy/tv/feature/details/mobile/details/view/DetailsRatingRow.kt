package su.afk.yummy.tv.feature.details.mobile.details.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import su.afk.yummy.tv.core.designsystem.components.toRatingColor
import su.afk.yummy.tv.core.designsystem.components.toRatingTextColor
import su.afk.yummy.tv.core.model.anime.AnimeDetails
import su.afk.yummy.tv.core.utils.formatting.formatRating
import su.afk.yummy.tv.feature.details.mobile.details.utils.formatViews
import su.afk.yummy.tv.feature.details.mobile.details.model.RatingLabel
import su.afk.yummy.tv.feature.details.presentation.R

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DetailsRatingRow(
    details: AnimeDetails,
    ageRating: String? = null,
    modifier: Modifier = Modifier,
) {
    val average = details.rating.average
    val ratingCount = details.rating.counters?.takeIf { it > 0 }
    val externalLabels = buildList {
        details.rating.kinopoisk?.let {
            add(
                RatingLabel(
                    label = stringResource(
                        R.string.details_kinopoisk_rating,
                        it.formatRating(),
                    ),
                    isPrimary = false,
                    rating = it,
                ),
            )
        }
        details.rating.shikimori?.let {
            add(
                RatingLabel(
                    stringResource(
                        R.string.details_shikimori_rating,
                        it.formatRating(),
                    ),
                    false,
                    it,
                ),
            )
        }
        details.rating.myAnimeList?.let {
            add(
                RatingLabel(
                    stringResource(
                        R.string.details_mal_rating,
                        it.formatRating(),
                    ),
                    false,
                    it,
                ),
            )
        }
    }
    if (average == null && externalLabels.isEmpty() && ratingCount == null && ageRating == null) return

    var showExternalRatings by remember(externalLabels) { mutableStateOf(false) }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (average != null || ratingCount != null) {
                DetailsAverageRating(
                    rating = average,
                    expandable = externalLabels.isNotEmpty(),
                    ratingCountLabel = ratingCount
                        ?.let { stringResource(R.string.details_rating_votes_short, it.formatViews()) },
                    onClick = { showExternalRatings = !showExternalRatings },
                )
            }
            ageRating?.let { age ->
                Text(
                    text = age,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    maxLines = 1,
                )
            }
        }
        // Отступ над чипами живёт внутри анимируемого контента: spacedBy у Column добавлял его
        // скачком в начале раскрытия и убирал скачком в конце сворачивания.
        AnimatedVisibility(
            visible = showExternalRatings && externalLabels.isNotEmpty(),
            enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
            exit = fadeOut(tween(180)) + shrinkVertically(tween(260, delayMillis = 120), shrinkTowards = Alignment.Top),
        ) {
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                externalLabels.forEach { item ->
                    DetailsRatingChip(item)
                }
            }
        }
    }
}

@Composable
private fun DetailsAverageRating(
    rating: Double?,
    expandable: Boolean,
    ratingCountLabel: String?,
    onClick: () -> Unit,
) {
    val color = rating?.toRatingTextColor()
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .clickable(enabled = expandable, onClick = onClick)
                .padding(horizontal = 4.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = color ?: Color(0xFFFF8A00),
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = rating?.formatRating() ?: stringResource(R.string.details_rating_button),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            ratingCountLabel?.let { label ->
                Spacer(Modifier.width(4.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun DetailsRatingChip(item: RatingLabel) {
    val color = item.rating?.toRatingColor() ?: Color.White
    Row(
        modifier = Modifier
            .background(
                color = Color.Black.copy(alpha = 0.46f),
                shape = RoundedCornerShape(6.dp),
            )
            .padding(horizontal = 8.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(13.dp),
        )
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelMedium,
            color = color,
            maxLines = 1,
        )
    }
}

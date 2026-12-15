package su.afk.yummy.tv.core.designsystem.mobile.cards

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.core.designsystem.components.FallbackAsyncImage
import su.afk.yummy.tv.core.designsystem.components.ListStatusBadge
import su.afk.yummy.tv.core.designsystem.components.ListStatusBadgeHeight
import su.afk.yummy.tv.core.designsystem.dimensions.TITLE_POSTER_ASPECT_RATIO
import su.afk.yummy.tv.core.designsystem.dimensions.currentMobilePosterBadgeScale
import su.afk.yummy.tv.core.designsystem.dimensions.currentMobilePosterTextPadding
import su.afk.yummy.tv.core.designsystem.dimensions.currentMobilePosterTitleStyle
import su.afk.yummy.tv.core.designsystem.dimensions.currentMobilePosterTitleWeight
import su.afk.yummy.tv.core.designsystem.dimensions.currentMobilePosterWidth
import su.afk.yummy.tv.core.designsystem.locals.LocalLibraryListStatuses
import su.afk.yummy.tv.core.designsystem.locals.LocalLibraryFavoriteAnimeIds
import su.afk.yummy.tv.core.designsystem.mobile.input.clickablePointer
import su.afk.yummy.tv.core.designsystem.mobile.input.onSecondaryClick
import su.afk.yummy.tv.core.designsystem.seasonal.rememberSeasonalAccent
import su.afk.yummy.tv.core.designsystem.seasonal.textColorForSurface
import su.afk.yummy.tv.core.designsystem.seasonal.rememberSeasonalTheme
import su.afk.yummy.tv.core.designsystem.seasonal.drawSnowCap
import su.afk.yummy.tv.core.designsystem.seasonal.seasonalCardDecor
import su.afk.yummy.tv.core.designsystem.seasonal.seasonalCardDecorBadge
import su.afk.yummy.tv.core.model.seasonal.SeasonalTheme
import kotlin.math.abs
import su.afk.yummy.tv.core.designsystem.theme.YummySemanticColors
import su.afk.yummy.tv.core.designsystem.theme.YummyShapeTokens
import su.afk.yummy.tv.core.designsystem.theme.YummySpacing

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MobilePosterCard(
    title: String,
    posterUrls: List<String>,
    modifier: Modifier = Modifier.width(currentMobilePosterWidth()),
    subtitle: String? = null,
    caption: String? = null,
    captionMinLines: Int = 1,
    badge: String? = null,
    rating: Double? = null,
    /** Kept for source compatibility; list membership is shown with status metadata, not an outline. */
    highlightSelectedList: Boolean = false,
    titleMinLines: Int = 2,
    titleMaxLines: Int = 2,
    animeId: Int? = null,
    posterOverlay: @Composable BoxScope.() -> Unit = {},
    footer: @Composable ColumnScope.() -> Unit = {},
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit,
) {
    val seasonalAccent = rememberSeasonalAccent()
    val seasonalTheme = rememberSeasonalTheme()
    val seasonalSnowCap = (seasonalTheme == SeasonalTheme.CHRISTMAS || seasonalTheme == SeasonalTheme.NEW_YEAR) &&
        abs((animeId ?: posterUrls.firstOrNull().hashCode()) % 10) in 4..7
    Card(
        modifier = modifier,
        shape = YummyShapeTokens.Card,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            Modifier
                .clickablePointer()
                .onSecondaryClick(onLongClick)
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongClick,
                    role = Role.Button,
                ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(TITLE_POSTER_ASPECT_RATIO),
            ) {
                FallbackAsyncImage(
                    models = posterUrls,
                    contentDescription = null,
                    // Декор на изображении, а не на контейнере: бейджи и плашки поверх постера
                    // (номер серии, рейтинг, статус списка) остаются читаемыми.
                    modifier = Modifier
                        .matchParentSize()
                        .seasonalCardDecor(animeId ?: posterUrls.firstOrNull().hashCode())
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                    contentScale = ContentScale.Crop,
                )
                if (seasonalSnowCap) {
                    // Единая снежная кромка проходит через весь постер; бейдж ниже прозрачен,
                    // поэтому покрытие не выглядит двумя независимо нарисованными кусками.
                    Canvas(Modifier.matchParentSize()) {
                        drawSnowCap(capHeight = 8.dp.toPx())
                    }
                }
                if (!badge.isNullOrBlank()) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = seasonalAccent?.content ?: MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .background(
                                seasonalAccent?.container ?: MaterialTheme.colorScheme.primary,
                                RoundedCornerShape(topStart = 12.dp, bottomEnd = 12.dp),
                            )
                            // Снег/паутина ложатся на капсулу под текстом: плашка остаётся
                            // в оформлении, но номер серии читается.
                            .seasonalCardDecorBadge(animeId ?: posterUrls.firstOrNull().hashCode())
                            .padding(horizontal = YummySpacing.Small - 2.dp, vertical = 2.dp),
                    )
                }
                rating?.takeIf { it > 0.0 }?.let { value ->
                    MobileRatingBadge(
                        rating = value,
                        scale = currentMobilePosterBadgeScale(),
                        modifier = Modifier
                            .align(Alignment.TopEnd),
                        shape = RoundedCornerShape(topEnd = 18.dp, bottomStart = 5.dp),
                    )
                }
                if (animeId?.let { it in LocalLibraryFavoriteAnimeIds.current } == true) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(YummySpacing.Small)
                            .size(28.dp)
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = YummySemanticColors.StatusFavorite,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                val listStatus = animeId?.let { LocalLibraryListStatuses.current[it] }
                Box(
                    Modifier
                        .matchParentSize()
                        .padding(bottom = if (listStatus != null) ListStatusBadgeHeight else 0.dp),
                ) {
                    posterOverlay()
                }
                listStatus?.let { status ->
                    ListStatusBadge(
                        status = status,
                        modifier = Modifier.align(Alignment.BottomStart),
                    )
                }
            }
            Column(Modifier.padding(horizontal = currentMobilePosterTextPadding(), vertical = YummySpacing.Small)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = title,
                        modifier = Modifier.weight(1f),
                        minLines = titleMinLines,
                        maxLines = titleMaxLines,
                        overflow = TextOverflow.Ellipsis,
                        style = currentMobilePosterTitleStyle(),
                        fontWeight = currentMobilePosterTitleWeight(),
                    )
                }
                if (!subtitle.isNullOrBlank()) {
                    Spacer(Modifier.height(YummySpacing.XSmall))
                    Text(
                        text = subtitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (!caption.isNullOrBlank() || captionMinLines > 1) {
                    Spacer(Modifier.height(YummySpacing.XSmall))
                    Text(
                        text = caption.orEmpty(),
                        minLines = captionMinLines,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = seasonalAccent?.textColorForSurface() ?: MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
        footer()
    }
}
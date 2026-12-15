package su.afk.yummy.tv.feature.details.mobile.details.view

import android.graphics.Color as AndroidColor
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import kotlin.math.roundToInt
import su.afk.yummy.tv.feature.details.details.model.VideosUiState
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.core.designsystem.seasonal.rememberSeasonalAccent
import su.afk.yummy.tv.core.designsystem.seasonal.textColorForSurface
import su.afk.yummy.tv.core.designsystem.theme.YummyShapeTokens
import su.afk.yummy.tv.core.designsystem.theme.YummySpacing
import su.afk.yummy.tv.core.designsystem.R
import su.afk.yummy.tv.core.common.episode.episodeGroupKey
import su.afk.yummy.tv.core.designsystem.components.FallbackAsyncImage
import su.afk.yummy.tv.core.designsystem.components.UserRatingChip
import su.afk.yummy.tv.core.model.anime.AnimeDetails
import su.afk.yummy.tv.core.model.anime.posterUrls
import su.afk.yummy.tv.feature.details.details.DetailsState
import su.afk.yummy.tv.feature.details.mobile.details.utils.formatNextEpisodeRelease
import su.afk.yummy.tv.feature.details.model.TitleScript
import su.afk.yummy.tv.feature.details.utils.groupTitlesByScript
import su.afk.yummy.tv.feature.details.mobile.details.view.yanime.findActivity
import su.afk.yummy.tv.feature.details.mobile.details.view.yanime.toAgeRatingLabel
import su.afk.yummy.tv.feature.details.presentation.R as DetailsR

@Composable
internal fun DetailsMobileHero(
    state: DetailsState.State,
    details: AnimeDetails,
    onBack: () -> Unit,
    onShare: () -> Unit,
    onNewSearch: () -> Unit,
    onPosterClick: () -> Unit,
    onInfoClick: () -> Unit,
    onWatchSelected: () -> Unit,
    onLibraryToggle: () -> Unit,
    onFavoriteToggle: () -> Unit,
    onSubscriptionsSelected: () -> Unit,
    onSubscriptionsLockedSelected: () -> Unit,
    /** Высота плашки поверх шапки: контент сдвигается вниз, фон остаётся под статус-баром. */
    topExtra: Dp = 0.dp,
) {
    val configuration = LocalConfiguration.current

    val view = LocalView.current
    val window = remember(view) { view.context.findActivity()?.window }
    val backgroundArgb = MaterialTheme.colorScheme.background.toArgb()
    SideEffect {
        window?.let { target ->
            when (0) {
                0 -> {
                    WindowCompat.setDecorFitsSystemWindows(target, false)
                    target.statusBarColor = AndroidColor.TRANSPARENT
                    WindowInsetsControllerCompat(target, view).isAppearanceLightStatusBars = false
                }
                1 -> {
                    WindowCompat.setDecorFitsSystemWindows(target, false)
                    target.statusBarColor = backgroundArgb
                    WindowInsetsControllerCompat(target, view).isAppearanceLightStatusBars = false
                }
                2 -> {
                    WindowCompat.setDecorFitsSystemWindows(target, false)
                    target.statusBarColor = AndroidColor.TRANSPARENT
                    WindowInsetsControllerCompat(target, view).isAppearanceLightStatusBars = true
                }
                else -> {
                    WindowCompat.setDecorFitsSystemWindows(target, true)
                    target.statusBarColor = backgroundArgb
                    WindowInsetsControllerCompat(target, view).isAppearanceLightStatusBars = false
                }
            }
        }
    }
    DisposableEffect(window) {
        onDispose {
            window?.let { target ->
                WindowCompat.setDecorFitsSystemWindows(target, false)
                target.statusBarColor = AndroidColor.TRANSPARENT
                WindowInsetsControllerCompat(target, view).isAppearanceLightStatusBars = false
            }
        }
    }

    // Базовый макет остаётся классическим; экспериментируются только стиль и порядок модулей.
    val posterWidth = (configuration.screenWidthDp.dp * 0.42f).coerceIn(142.dp, 190.dp)
    val posterUrls = details.poster.posterUrls()
    val seasonalAccent = rememberSeasonalAccent()
    val availableEpisodeLabels = remember(state.videosState) {
        (state.videosState as? VideosUiState.Content)?.videos?.map { it.episode }.orEmpty()
    }
    // Длительность берём из уже загруженного списка Yani-видео, не запускаем отдельный запрос.
    // remember не даёт повторно группировать тысячи озвучек при каждом изменении состояния экрана.
    val averageEpisodeDurationMinutes = remember(state.videosState) {
        val videos = (state.videosState as? VideosUiState.Content)?.videos.orEmpty()
        if (videos.isEmpty()) {
            null
        } else {
            val durationByEpisode = HashMap<String, Int>()
            videos.forEach { video ->
                val duration = video.durationSeconds?.takeIf { it > 0 } ?: return@forEach
                durationByEpisode.putIfAbsent(video.episode.episodeGroupKey(), duration)
            }
            durationByEpisode.values.takeIf { it.isNotEmpty() }
                ?.average()
                ?.div(60.0)
                ?.roundToInt()
        }
    }

    val ratingContent: @Composable () -> Unit = {
        DetailsRatingRow(
            details = details,
            ageRating = details.ageRating?.takeIf { it.isNotBlank() }?.toAgeRatingLabel(),
            modifier = Modifier.padding(bottom = 2.dp),
            style = 2,
        )
    }
    val metadataContent: @Composable () -> Unit = {
        DetailsMetaChips(
            details = details,
            averageEpisodeDurationMinutes = averageEpisodeDurationMinutes,
            availableEpisodeLabels = availableEpisodeLabels,
            alignmentStyle = 0,
            chipStyle = 1,
        )
    }
    val actionsContent: @Composable () -> Unit = {
        DetailsPrimaryActions(
            state = state,
            details = details,
            onWatchSelected = onWatchSelected,
            onLibraryToggle = onLibraryToggle,
            onFavoriteToggle = onFavoriteToggle,
            onSubscriptionsSelected = onSubscriptionsSelected,
            onSubscriptionsLockedSelected = onSubscriptionsLockedSelected,
            isSignedIn = state.isSignedIn,
            style = 1,
            watchOnBottom = false,
            modifier = Modifier.padding(top = YummySpacing.Small - 2.dp, bottom = YummySpacing.Medium),
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        FallbackAsyncImage(
            models = posterUrls,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
                .blur(22.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0f to (seasonalAccent?.container ?: Color.Black).copy(alpha = if (seasonalAccent != null) 0.18f else 0.24f),
                            0.36f to (seasonalAccent?.container ?: Color.Black).copy(alpha = if (seasonalAccent != null) 0.08f else 0.12f),
                            0.54f to MaterialTheme.colorScheme.surface.copy(alpha = 0.32f),
                            0.76f to MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
                            1f to MaterialTheme.colorScheme.background,
                        ),
                    ),
                ),
        )
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = topExtra)
                .padding(end = YummySpacing.XSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val canShare = details.animeUrl.isNotBlank()
            state.userRating?.let { userRating ->
                UserRatingChip(
                    rating = userRating,
                    textStyle = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(end = YummySpacing.XSmall),
                )
            }
            IconButton(
                onClick = onNewSearch,
                modifier = Modifier.size(YummySpacing.TouchTarget + YummySpacing.XSmall),
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = stringResource(DetailsR.string.details_new_search),
                    )
            }
            if (canShare) {
                IconButton(
                    onClick = onShare,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = stringResource(DetailsR.string.details_share),
                    )
                }
            }
        }
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(top = topExtra)
                .padding(start = YummySpacing.Medium)
                .size(52.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.common_back),
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = topExtra)
                .padding(horizontal = YummySpacing.Large)
                .padding(top = YummySpacing.Medium),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FallbackAsyncImage(
                models = posterUrls,
                contentDescription = details.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(posterWidth)
                    .aspectRatio(2f / 3f)
                    .clip(YummyShapeTokens.ProminentCard)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable(onClick = onPosterClick),
            )
            ratingContent()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = details.title,
                    modifier = Modifier.weight(1f, fill = false),
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            val otherTitles = details.otherTitles
                .filter { it.isNotBlank() && !it.trim().equals(details.title.trim(), ignoreCase = true) }
                .distinctBy { it.trim().lowercase() }
            val groupedTitles = otherTitles.groupTitlesByScript()
            val originalTitle = groupedTitles.firstOrNull { it.first == TitleScript.Romaji }?.second?.firstOrNull()
                ?: groupedTitles.firstOrNull { it.first == TitleScript.English }?.second?.firstOrNull()
            originalTitle?.let { title ->
                var visibleOriginalTitle by remember(title) { mutableStateOf(title) }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
                ) {
                    Text(
                        text = visibleOriginalTitle,
                        modifier = Modifier.weight(1f, fill = false).clickable(onClick = onInfoClick),
                        onTextLayout = { layout ->
                            if (layout.hasVisualOverflow) {
                                val visibleEnd = layout.getLineEnd(layout.lineCount - 1, visibleEnd = true)
                                val candidate = title.take(visibleEnd).trimEnd { it in ".,:;!?—–-…" }
                                if (candidate.isNotBlank() && candidate.length < visibleOriginalTitle.length) {
                                    visibleOriginalTitle = candidate
                                }
                            }
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = stringResource(DetailsR.string.details_full_details),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp).clickable(onClick = onInfoClick),
                    )
                }
            }
            metadataContent()
            details.episodes?.formatNextEpisodeRelease()?.let { nextEpisode ->
                Text(
                    text = nextEpisode,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = seasonalAccent?.textColorForSurface() ?: MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                )
            }
            actionsContent()
        }
    }

}

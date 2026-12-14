package su.afk.yummy.tv.feature.details.mobile.details.view

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Color as AndroidColor
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.TextButton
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ChevronRight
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
import su.afk.yummy.tv.core.designsystem.theme.YummyShapeTokens
import su.afk.yummy.tv.core.designsystem.theme.YummySpacing
import su.afk.yummy.tv.core.designsystem.R
import su.afk.yummy.tv.core.common.episode.episodeGroupKey
import su.afk.yummy.tv.core.designsystem.components.FallbackAsyncImage
import su.afk.yummy.tv.core.designsystem.components.UserRatingChip
import su.afk.yummy.tv.core.model.anime.AnimeDetails
import su.afk.yummy.tv.core.model.anime.posterUrls
import su.afk.yummy.tv.feature.details.details.DetailsState
import su.afk.yummy.tv.feature.details.mobile.details.utils.formatAiredCount
import su.afk.yummy.tv.feature.details.mobile.details.utils.formatNextEpisodeRelease
import su.afk.yummy.tv.feature.details.model.TitleScript
import su.afk.yummy.tv.feature.details.utils.groupTitlesByScript
import su.afk.yummy.tv.feature.details.presentation.R as DetailsR

/** Converts source age classifications into the compact label used by the app. */
private fun String.toAgeRatingLabel(): String = when (trim().uppercase()) {
    "G", "ALL", "TV-Y", "TV-G" -> "0+"
    "PG", "TV-PG" -> "6+"
    "PG-13" -> "13+"
    "TV-14" -> "14+"
    "R", "R+" -> "17+"
    "RX", "NC-17", "TV-MA" -> "18+"
    else -> Regex("\\d+").find(this)?.value?.let { "$it+" } ?: trim()
}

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
    /** Высота плашки поверх шапки: контент сдвигается вниз, фон остаётся под статус-баром. */
    topExtra: Dp = 0.dp,
) {
    val configuration = LocalConfiguration.current
    var showExperiments by rememberSaveable { mutableStateOf(false) }
    var statusBarFix by rememberSaveable { mutableIntStateOf(0) }
    var ratingStyle by rememberSaveable { mutableIntStateOf(0) }
    var actionStyle by rememberSaveable { mutableIntStateOf(0) }
    var watchOnBottom by rememberSaveable { mutableStateOf(false) }
    var chipStyle by rememberSaveable { mutableIntStateOf(0) }
    var metadataAlignmentStyle by rememberSaveable { mutableIntStateOf(0) }
    var contentOrderStyle by rememberSaveable { mutableIntStateOf(0) }

    val view = LocalView.current
    val window = remember(view) { view.context.findActivity()?.window }
    val backgroundArgb = MaterialTheme.colorScheme.background.toArgb()
    SideEffect {
        window?.let { target ->
            when (statusBarFix) {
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
            style = ratingStyle,
        )
    }
    val metadataContent: @Composable () -> Unit = {
        DetailsMetaChips(
            details = details,
            averageEpisodeDurationMinutes = averageEpisodeDurationMinutes,
            alignmentStyle = metadataAlignmentStyle,
            chipStyle = chipStyle,
        )
    }
    val actionsContent: @Composable () -> Unit = {
        DetailsPrimaryActions(
            state = state,
            details = details,
            onWatchSelected = onWatchSelected,
            onLibraryToggle = onLibraryToggle,
            onFavoriteToggle = onFavoriteToggle,
            style = actionStyle,
            watchOnBottom = watchOnBottom,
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
                            0f to Color.Black.copy(alpha = 0.24f),
                            0.36f to Color.Black.copy(alpha = 0.12f),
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
                onClick = { showExperiments = true },
                modifier = Modifier.size(44.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Tune,
                    contentDescription = "Настроить вид страницы",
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
                .padding(top = YummySpacing.Section + YummySpacing.Large + 2.dp),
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
            if (contentOrderStyle == 1) metadataContent()
            if (contentOrderStyle != 2) ratingContent()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = details.title,
                    modifier = Modifier.weight(1f, fill = false),
                    style = MaterialTheme.typography.headlineMediumEmphasized,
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(
                        YummySpacing.XSmall,
                        Alignment.CenterHorizontally,
                    ),
                ) {
                    Text(
                        text = title,
                        modifier = Modifier.weight(1f, fill = false).clickable(onClick = onInfoClick),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    IconButton(
                        onClick = onInfoClick,
                        modifier = Modifier.size(28.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = stringResource(DetailsR.string.details_full_details),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            if (contentOrderStyle == 2) ratingContent()
            details.episodes?.formatNextEpisodeRelease()?.let { nextEpisode ->
                Text(
                    text = nextEpisode,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                )
            }
            if (contentOrderStyle == 3) actionsContent()
            if (contentOrderStyle != 1) metadataContent()
            if (contentOrderStyle != 3) actionsContent()
        }
    }

    if (showExperiments) {
        AlertDialog(
            onDismissRequest = { showExperiments = false },
            title = { Text("Эксперименты страницы") },
            text = {
                Column(
                    modifier = Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text("Исправление статус-бара", style = MaterialTheme.typography.titleSmall)
                    listOf("Прозрачный edge-to-edge", "Сплошной фон edge-to-edge", "Прозрачный со светлыми иконками", "Legacy system fitting").forEachIndexed { index, label ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { statusBarFix = index },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = statusBarFix == index, onClick = { statusBarFix = index })
                            Text(label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Text("Рейтинг и возраст", style = MaterialTheme.typography.titleSmall)
                    listOf("По центру", "Слева", "Компактная плашка").forEachIndexed { index, label ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { ratingStyle = index },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = ratingStyle == index, onClick = { ratingStyle = index })
                            Text(label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Text("Кнопки просмотра, библиотеки и избранного", style = MaterialTheme.typography.titleSmall)
                    listOf("Стандартные", "Компактные", "Увеличенные").forEachIndexed { index, label ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { actionStyle = index },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = actionStyle == index, onClick = { actionStyle = index })
                            Text(label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Text("Расположение кнопки просмотра", style = MaterialTheme.typography.titleSmall)
                    listOf("Просмотр сверху", "Просмотр снизу").forEachIndexed { index, label ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { watchOnBottom = index == 1 },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = watchOnBottom == (index == 1), onClick = { watchOnBottom = index == 1 })
                            Text(label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Text("Стиль плашек", style = MaterialTheme.typography.titleSmall)
                    listOf("Стандартные", "Капсулы", "Минималистичные").forEachIndexed { index, label ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { chipStyle = index },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = chipStyle == index, onClick = { chipStyle = index })
                            Text(label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Text("Расположение плашек и длительности", style = MaterialTheme.typography.titleSmall)
                    listOf("По центру", "Слева", "Равномерно").forEachIndexed { index, label ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { metadataAlignmentStyle = index },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = metadataAlignmentStyle == index, onClick = { metadataAlignmentStyle = index })
                            Text(label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Text("Порядок основных блоков", style = MaterialTheme.typography.titleSmall)
                    listOf(
                        "Классический: рейтинг → плашки → кнопки",
                        "Плашки выше рейтинга",
                        "Рейтинг под названием",
                        "Кнопки выше плашек",
                    ).forEachIndexed { index, label ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { contentOrderStyle = index },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = contentOrderStyle == index, onClick = { contentOrderStyle = index })
                            Text(label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showExperiments = false }) { Text("Готово") }
            },
        )
    }

}



private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

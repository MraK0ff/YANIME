package su.afk.yummy.tv.feature.details.mobile.details.view

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Color as AndroidColor
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.graphics.toArgb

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
    var layoutPreset by rememberSaveable { mutableIntStateOf(0) }
    var statusBarFix by rememberSaveable { mutableIntStateOf(0) }
    var showPoster by rememberSaveable { mutableStateOf(true) }
    var showRating by rememberSaveable { mutableStateOf(true) }
    var showTitle by rememberSaveable { mutableStateOf(true) }
    var showOriginalTitle by rememberSaveable { mutableStateOf(true) }
    var showReleaseInfo by rememberSaveable { mutableStateOf(true) }
    var showMetadata by rememberSaveable { mutableStateOf(true) }
    var showPrimaryActions by rememberSaveable { mutableStateOf(true) }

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

    val posterScale = when (layoutPreset) {
        1 -> 0.34f
        2 -> 0.50f
        3 -> 0.38f
        4 -> 0.32f
        else -> 0.42f
    }
    val editorialAlignment = layoutPreset >= 3
    val heroTextAlignment = if (editorialAlignment) TextAlign.Start else TextAlign.Center
    val posterWidth = (configuration.screenWidthDp.dp * posterScale).coerceIn(124.dp, 210.dp)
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
            horizontalAlignment = if (editorialAlignment) Alignment.Start else Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (layoutPreset == 1) 5.dp else 8.dp),
        ) {
            if (showPoster) FallbackAsyncImage(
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
            if (showRating) DetailsRatingRow(
                details = details,
                ageRating = details.ageRating?.takeIf { it.isNotBlank() }?.toAgeRatingLabel(),
                modifier = Modifier.padding(bottom = 2.dp),
            )
            if (showTitle) Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = details.title,
                    modifier = Modifier.weight(1f, fill = false),
                    style = MaterialTheme.typography.headlineMediumEmphasized,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = heroTextAlignment,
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
            if (showOriginalTitle) originalTitle?.let { title ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(
                        YummySpacing.XSmall,
                        if (editorialAlignment) Alignment.Start else Alignment.CenterHorizontally,
                    ),
                ) {
                    Text(
                        text = title,
                        modifier = Modifier.weight(1f, fill = false).clickable(onClick = onInfoClick),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = heroTextAlignment,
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
            if (showReleaseInfo) details.episodes?.formatNextEpisodeRelease()?.let { nextEpisode ->
                Text(
                    text = nextEpisode,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = heroTextAlignment,
                )
            }
            if (showMetadata) DetailsMetaChips(details, averageEpisodeDurationMinutes)
            if (showPrimaryActions) DetailsPrimaryActions(
                state = state,
                details = details,
                onWatchSelected = onWatchSelected,
                onLibraryToggle = onLibraryToggle,
                onFavoriteToggle = onFavoriteToggle,
                modifier = Modifier.padding(top = YummySpacing.Small - 2.dp, bottom = YummySpacing.Medium),
            )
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
                    Text("Макет страницы", style = MaterialTheme.typography.titleSmall)
                    listOf("Классический", "Компактный", "Крупный постер", "Редакционный", "Минималистичный").forEachIndexed { index, label ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { layoutPreset = index },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = layoutPreset == index, onClick = { layoutPreset = index })
                            Text(label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Text("Модули", style = MaterialTheme.typography.titleSmall)
                    ExperimentToggle("Постер", showPoster) { showPoster = it }
                    ExperimentToggle("Рейтинг и возраст", showRating) { showRating = it }
                    ExperimentToggle("Название", showTitle) { showTitle = it }
                    ExperimentToggle("Оригинальное название", showOriginalTitle) { showOriginalTitle = it }
                    ExperimentToggle("Информация о выходе", showReleaseInfo) { showReleaseInfo = it }
                    ExperimentToggle("Плашки и длительность", showMetadata) { showMetadata = it }
                    ExperimentToggle("Кнопка просмотра", showPrimaryActions) { showPrimaryActions = it }
                }
            },
            confirmButton = {
                TextButton(onClick = { showExperiments = false }) { Text("Готово") }
            },
        )
    }

}


@Composable
private fun ExperimentToggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

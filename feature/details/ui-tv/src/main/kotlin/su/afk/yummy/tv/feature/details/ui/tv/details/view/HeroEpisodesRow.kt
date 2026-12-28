package su.afk.yummy.tv.feature.details.ui.tv.details.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextOverflow
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt
import su.afk.yummy.tv.feature.details.details.model.VideosUiState
import su.afk.yummy.tv.core.common.episode.episodeGroupKey
import su.afk.yummy.tv.core.model.anime.AnimeDetails
import su.afk.yummy.tv.feature.details.ui.tv.utils.formatAiredProgress
import su.afk.yummy.tv.feature.details.ui.tv.utils.formatNextEpisodeRelease
import su.afk.yummy.tv.core.common.anime.isReleasedAnimeStatus
import su.afk.yummy.tv.feature.details.resources.Res
import su.afk.yummy.tv.feature.details.resources.details_aired_progress
import su.afk.yummy.tv.feature.details.resources.details_episode_average_duration
import su.afk.yummy.tv.feature.details.resources.details_unknown_count

/** Прогресс выхода серий и бейдж следующей серии в одну строку. */
@Composable
internal fun HeroEpisodesRow(details: AnimeDetails, videosState: VideosUiState) {
    val episodes = details.episodes ?: return
    val airedCount = episodes.aired ?: if (details.status.isReleasedAnimeStatus()) episodes.count else null
    val totalCount = episodes.count?.toString()
        ?: stringResource(Res.string.details_unknown_count)
    val progress = airedCount?.let { count ->
        stringResource(Res.string.details_aired_progress, count, totalCount)
    }
    val nextEpisode = episodes.formatNextEpisodeRelease()
    val averageDurationMinutes = (videosState as? VideosUiState.Content)
        ?.videos
        ?.groupBy { it.episode.episodeGroupKey() }
        ?.values
        ?.mapNotNull { group ->
            group.firstNotNullOfOrNull { it.durationSeconds?.takeIf { duration -> duration > 0 } }
        }
        ?.takeIf { it.isNotEmpty() }
        ?.average()
        ?.div(60.0)
        ?.roundToInt()
    val episodeMeta = buildList {
        progress?.let(::add)
        averageDurationMinutes?.let { add(stringResource(Res.string.details_episode_average_duration, it)) }
    }.joinToString(" · ")
    if (episodeMeta.isBlank() && nextEpisode == null) return
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        if (episodeMeta.isNotBlank()) {
            Text(
                text = episodeMeta,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
        nextEpisode?.let { next ->
            Text(
                text = next,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

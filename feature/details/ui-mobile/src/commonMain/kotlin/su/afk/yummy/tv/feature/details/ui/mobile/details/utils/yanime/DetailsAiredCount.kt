package su.afk.yummy.tv.feature.details.ui.mobile.details.utils.yanime

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import su.afk.yummy.tv.core.common.episode.episodeNumberOrNull
import su.afk.yummy.tv.core.common.anime.isReleasedAnimeStatus
import su.afk.yummy.tv.core.model.anime.AnimeEpisodes
import su.afk.yummy.tv.feature.details.resources.Res
import su.afk.yummy.tv.feature.details.resources.details_aired_progress
import su.afk.yummy.tv.feature.details.resources.details_unknown_count

/** Число уже вышедших серий без обратного отсчёта до следующей. */
@Composable
internal fun AnimeEpisodes.formatAiredCount(
    status: String? = null,
    availableEpisodeLabels: List<String> = emptyList(),
): String? {
    val availableCount = availableEpisodeLabels.mapNotNull(String::episodeNumberOrNull)
        .filter { it > 0.0 }
        .maxOrNull()
        ?.toInt()
    val sourceCount = aired ?: (if (status.isReleasedAnimeStatus()) count else null)
    val airedCount = listOfNotNull(sourceCount, availableCount).maxOrNull() ?: return null
    val totalCount = count?.toString() ?: stringResource(Res.string.details_unknown_count)
    return stringResource(Res.string.details_aired_progress, airedCount, totalCount)
}

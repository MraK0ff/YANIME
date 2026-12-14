package su.afk.yummy.tv.feature.details.mobile.details.utils.yanime

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import su.afk.yummy.tv.core.common.anime.isReleasedAnimeStatus
import su.afk.yummy.tv.core.model.anime.AnimeEpisodes
import su.afk.yummy.tv.feature.details.presentation.R

/** Число уже вышедших серий без обратного отсчёта до следующей. */
@Composable
internal fun AnimeEpisodes.formatAiredCount(status: String? = null): String? {
    val airedCount = aired ?: (if (status.isReleasedAnimeStatus()) count else null) ?: return null
    val totalCount = count?.toString() ?: stringResource(R.string.details_unknown_count)
    return stringResource(R.string.details_aired_progress, airedCount, totalCount)
}

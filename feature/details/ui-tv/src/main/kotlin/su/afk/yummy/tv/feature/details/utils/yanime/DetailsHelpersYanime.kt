package su.afk.yummy.tv.feature.details.utils.yanime

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import su.afk.yummy.tv.core.common.anime.isReleasedAnimeStatus
import su.afk.yummy.tv.core.model.anime.AnimeEpisodes
import su.afk.yummy.tv.feature.details.resources.Res
import su.afk.yummy.tv.feature.details.resources.details_aired_progress
import su.afk.yummy.tv.feature.details.resources.details_unknown_count

/** Число уже вышедших серий без смешивания с обратным отсчётом. */
@Composable
internal fun AnimeEpisodes.formatAiredCount(status: String? = null): String? {
    val airedCount = aired ?: (if (status.isReleasedAnimeStatus()) count else null) ?: return null
    val totalCount = count?.toString() ?: stringResource(Res.string.details_unknown_count)
    return stringResource(Res.string.details_aired_progress, airedCount, totalCount)
}

/** Нормализует рейтинги источников в компактный возрастной формат. */
internal fun String.toAgeRatingLabel(): String = when (trim().uppercase()) {
    "G", "ALL", "TV-Y", "TV-G" -> "0+"
    "PG", "TV-PG" -> "6+"
    "PG-13" -> "13+"
    "TV-14" -> "14+"
    "R", "R+" -> "17+"
    "RX", "NC-17", "TV-MA" -> "18+"
    else -> Regex("\\d+").find(this)?.value?.let { "$it+" } ?: trim()
}

package su.afk.yummy.tv.feature.settings.common.utils.yanime

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import su.afk.yummy.tv.core.model.settings.PosterCardSize
import su.afk.yummy.tv.feature.settings.presentation.R

@Composable
fun PosterCardSize.hint(): String = stringResource(
    when (this) {
        PosterCardSize.COMPACT -> R.string.settings_poster_card_size_compact_hint
        PosterCardSize.STANDARD -> R.string.settings_poster_card_size_standard_hint
        PosterCardSize.LARGE -> R.string.settings_poster_card_size_large_hint
    },
)

@Composable
fun Int.toPreviewCacheSizeText(): String =
    stringResource(R.string.settings_cache_size_mb, this)

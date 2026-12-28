package su.afk.yummy.tv.feature.schedule.ui.mobile.view.yanime

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.core.designsystem.theme.YummySemanticColors
import su.afk.yummy.tv.feature.schedule.resources.Res
import su.afk.yummy.tv.feature.schedule.resources.schedule_favorite

@Composable
internal fun FavoriteScheduleBadge() {
    Icon(
        imageVector = Icons.Filled.Favorite,
        contentDescription = stringResource(Res.string.schedule_favorite),
        tint = YummySemanticColors.StatusFavorite,
        modifier = Modifier.size(16.dp),
    )
}

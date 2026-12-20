package su.afk.yummy.tv.feature.details.mobile.details.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import su.afk.yummy.tv.core.designsystem.theme.YummySpacing
import su.afk.yummy.tv.feature.details.details.DetailsState

@Composable
internal fun DetailsSecondaryActions(
    state: DetailsState.State,
    onEpisodesSelected: () -> Unit,
    onReleaseHistorySelected: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val actions = buildMobileActions(
        state = state,
        onEpisodesSelected = onEpisodesSelected,
        onReleaseHistorySelected = onReleaseHistorySelected,
    )
    if (actions.isEmpty()) return

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(YummySpacing.Small),
    ) {
        actions.forEach { action ->
            DetailsActionCard(
                action = action,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

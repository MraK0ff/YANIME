package su.afk.yummy.tv.feature.details.ui.tv.episodes.view

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.core.designsystem.focus.tvFocusableClick
import su.afk.yummy.tv.core.designsystem.skeleton.rememberAnimationsEnabled
import su.afk.yummy.tv.feature.details.episodes.model.EpisodeWatchFilter
import su.afk.yummy.tv.feature.details.ui.tv.episodes.utils.tvChipLabelRes

/** Компактный сегментированный фильтр: не конкурирует с заголовком и диапазонами серий. */
@Composable
internal fun EpisodeWatchFilterChips(
    selected: EpisodeWatchFilter,
    onSelected: (EpisodeWatchFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    val animationsEnabled = rememberAnimationsEnabled()
    Row(
        modifier = modifier.focusGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EpisodeWatchFilter.entries.forEach { filter ->
            val interaction = remember(filter) { MutableInteractionSource() }
            val focused by interaction.collectIsFocusedAsState()
            val container by animateColorAsState(
                targetValue = when {
                    filter == selected -> MaterialTheme.colorScheme.primary
                    focused -> MaterialTheme.colorScheme.surfaceContainerHighest
                    else -> MaterialTheme.colorScheme.surfaceContainerLow
                },
                animationSpec = if (animationsEnabled) tween(150) else androidx.compose.animation.core.snap(),
                label = "episodeWatchFilter",
            )
            val shape = RoundedCornerShape(50)
            Box(
                modifier = Modifier
                    .heightIn(min = 36.dp)
                    .background(container, shape)
                    .tvFocusableClick(
                        onClick = { onSelected(filter) },
                        shape = shape,
                        interactionSource = interaction,
                        focusedScale = 1.035f,
                        selectedState = filter == selected,
                    )
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(filter.tvChipLabelRes()),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (filter == selected) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    color = if (filter == selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
            }
        }
    }
}

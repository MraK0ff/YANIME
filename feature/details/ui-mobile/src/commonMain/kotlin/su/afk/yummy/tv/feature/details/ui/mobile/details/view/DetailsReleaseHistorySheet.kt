package su.afk.yummy.tv.feature.details.ui.mobile.details.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.core.designsystem.baseScreen.BaseBottomSheet
import su.afk.yummy.tv.core.designsystem.theme.YummySpacing
import su.afk.yummy.tv.core.utils.formatting.formatLocalizedDateTimeSeconds
import su.afk.yummy.tv.feature.details.details.model.ReleaseHistoryEntry
import su.afk.yummy.tv.feature.details.resources.Res
import su.afk.yummy.tv.feature.details.resources.details_release_history
import su.afk.yummy.tv.feature.details.resources.details_release_history_empty
import su.afk.yummy.tv.feature.details.resources.details_release_history_episode

/** Шторка «История выхода»: каждая серия в каждой озвучке и на каждом балансере. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DetailsReleaseHistorySheet(
    entries: List<ReleaseHistoryEntry>,
    isLoading: Boolean,
    onDismiss: () -> Unit,
) {
    BaseBottomSheet(
        onDismissRequest = onDismiss,
        titleContent = {
            Text(
                text = stringResource(Res.string.details_release_history),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Start,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
            )
        },
        verticalArrangement = Arrangement.spacedBy(YummySpacing.Medium),
        scrollableContent = true,
    ) {
        when {
            isLoading -> CircularProgressIndicator(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(YummySpacing.Large),
            )

            entries.isEmpty() -> Text(
                text = stringResource(Res.string.details_release_history_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            else -> entries.forEach { entry -> ReleaseHistoryRow(entry) }
        }
    }
}

@Composable
private fun ReleaseHistoryRow(entry: ReleaseHistoryEntry) {
    val episodeLabel = stringResource(Res.string.details_release_history_episode, entry.episodeNumber)
    val sources = listOf(entry.dubbing, entry.playerName).filter { it.isNotBlank() }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = episodeLabel,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (sources.isNotEmpty()) {
                Text(
                    text = sources.joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Text(
            text = entry.releasedAtEpochSeconds.formatLocalizedDateTimeSeconds(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

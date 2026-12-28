package su.afk.yummy.tv.feature.player.ui.mobile.view

import su.afk.yummy.tv.core.designsystem.ui.resources.Res as CoreRes
import su.afk.yummy.tv.core.designsystem.ui.resources.common_cancel
import su.afk.yummy.tv.feature.player.resources.Res
import su.afk.yummy.tv.feature.player.resources.player_balancer_name_prefix
import su.afk.yummy.tv.feature.player.resources.player_balancer_recommended
import su.afk.yummy.tv.feature.player.resources.player_episode_unavailable
import su.afk.yummy.tv.feature.player.resources.player_mobile_track_settings_title

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.core.designsystem.utils.dubbingDisplayName
import su.afk.yummy.tv.core.designsystem.utils.dubbingLogoRes
import su.afk.yummy.tv.feature.player.ui.mobile.view.MobilePlayerDubbingMeta
import su.afk.yummy.tv.feature.player.ui.mobile.view.MobilePlayerMenuPageHeader
import su.afk.yummy.tv.feature.player.ui.mobile.view.MobilePlayerSelectionRow

/**
 * У каждой озвучки своя карточка. Балансеры активной озвучки сразу показаны в сгруппированной
 * адаптивной панели; при выборе другой озвучки сначала открывается подтверждение балансера.
 */
@Composable
internal fun MobilePlayerSourcesPage(
    dubbingNames: List<String>,
    dubbingEpisodeCounts: List<Int>,
    dubbingViews: List<Int>,
    dubbingAvailability: List<Boolean>,
    selectedDubbingIndex: Int,
    dubbingBalancerNames: List<List<String>>,
    dubbingBalancerIndices: List<List<Int>>,
    recommendedDubbingBalancerIndices: List<Int?>,
    selectedBalancerGraphIndex: Int,
    onDubbingBalancerSelected: (dubbingIndex: Int, balancerGraphIndex: Int) -> Unit,
    onBack: () -> Unit,
) {
    var pendingDubbingIndex by remember { mutableIntStateOf(-1) }
    val pendingNames = dubbingBalancerNames.getOrNull(pendingDubbingIndex).orEmpty()
    val pendingIndices = dubbingBalancerIndices.getOrNull(pendingDubbingIndex).orEmpty()
    val pendingRecommendedIndex = recommendedDubbingBalancerIndices.getOrNull(pendingDubbingIndex)
    val pendingRecommendedOptionIndex = pendingRecommendedIndex?.let(pendingIndices::indexOf)?.takeIf { it >= 0 }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        MobilePlayerMenuPageHeader(
            title = stringResource(Res.string.player_mobile_track_settings_title),
            onBack = onBack,
        )
        dubbingNames.forEachIndexed { index, rawName ->
            val enabled = dubbingAvailability.getOrElse(index) { true }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MobilePlayerSelectionRow(
                    label = rawName.dubbingDisplayName(),
                    selected = index == selectedDubbingIndex,
                    enabled = enabled,
                    accentLabel = true,
                    logoRes = dubbingLogoRes(rawName),
                    logoFallbackIcon = Icons.Filled.Mic,
                    metaContent = { contentColor ->
                        if (enabled) {
                            MobilePlayerDubbingMeta(
                                views = dubbingViews.getOrElse(index) { 0 },
                                episodeCount = dubbingEpisodeCounts.getOrElse(index) { 0 },
                                sourceNames = "",
                                contentColor = contentColor,
                            )
                        } else {
                            Text(
                                text = stringResource(Res.string.player_episode_unavailable),
                                style = MaterialTheme.typography.labelSmall,
                                color = contentColor.copy(alpha = 0.68f),
                            )
                        }
                    },
                    onClick = {
                        if (enabled && index != selectedDubbingIndex) {
                            val availableIndices = dubbingBalancerIndices.getOrNull(index).orEmpty()
                            when (availableIndices.size) {
                                1 -> onDubbingBalancerSelected(index, availableIndices.single())
                                else -> pendingDubbingIndex = index
                            }
                        }
                    },
                )
                if (index == selectedDubbingIndex) {
                    val names = dubbingBalancerNames.getOrNull(index).orEmpty()
                    val indices = dubbingBalancerIndices.getOrNull(index).orEmpty()
                    if (names.isNotEmpty()) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            names.forEachIndexed { optionIndex, name ->
                                ToggleButton(
                                    checked = indices.getOrNull(optionIndex) == selectedBalancerGraphIndex,
                                    onCheckedChange = { checked ->
                                        if (checked) indices.getOrNull(optionIndex)?.let {
                                            onDubbingBalancerSelected(index, it)
                                        }
                                    },
                                    shapes = when (optionIndex) {
                                        0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                        names.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                        else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                    },
                                ) {
                                    Text(name, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (pendingDubbingIndex >= 0) {
        AlertDialog(
            onDismissRequest = { pendingDubbingIndex = -1 },
            title = {
                Text(dubbingNames.getOrNull(pendingDubbingIndex).orEmpty().dubbingDisplayName())
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(Res.string.player_balancer_name_prefix))
                    pendingRecommendedOptionIndex?.let { optionIndex ->
                        val recommendedName = pendingNames.getOrNull(optionIndex).orEmpty()
                        val recommendedGraphIndex = pendingIndices.getOrNull(optionIndex)
                        if (recommendedName.isNotBlank() && recommendedGraphIndex != null) {
                            Button(
                                onClick = {
                                    onDubbingBalancerSelected(pendingDubbingIndex, recommendedGraphIndex)
                                    pendingDubbingIndex = -1
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                            ) {
                                Text(
                                    text = stringResource(
                                        Res.string.player_balancer_recommended,
                                        recommendedName,
                                    ),
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                    val remainingOptions = pendingNames.indices.filter { it != pendingRecommendedOptionIndex }
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        remainingOptions.forEachIndexed { visibleIndex, optionIndex ->
                            val name = pendingNames[optionIndex]
                            val graphIndex = pendingIndices.getOrNull(optionIndex)
                            ToggleButton(
                                checked = false,
                                onCheckedChange = { checked ->
                                    if (checked && graphIndex != null) {
                                        onDubbingBalancerSelected(pendingDubbingIndex, graphIndex)
                                        pendingDubbingIndex = -1
                                    }
                                },
                                shapes = when (visibleIndex) {
                                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                    remainingOptions.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                },
                            ) {
                                Text(name, maxLines = 1)
                            }
                        }
                    }
                    if (pendingNames.isEmpty()) {
                        Text(stringResource(Res.string.player_episode_unavailable))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pendingDubbingIndex = -1 }) {
                    Text(stringResource(CoreRes.string.common_cancel))
                }
            },
        )
    }
}

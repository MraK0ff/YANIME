package su.afk.yummy.tv.feature.details.ui.mobile.details.view

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.core.designsystem.mobile.input.popOnSelect
import su.afk.yummy.tv.core.designsystem.mobile.input.rememberToggleHaptic
import su.afk.yummy.tv.core.designsystem.onboarding.onboardingTarget
import su.afk.yummy.tv.core.designsystem.seasonal.rememberSeasonalAccent
import su.afk.yummy.tv.core.designsystem.seasonal.seasonalButtonDecor
import su.afk.yummy.tv.core.designsystem.theme.YummySemanticColors
import su.afk.yummy.tv.core.designsystem.theme.YummySpacing
import su.afk.yummy.tv.core.model.anime.AnimeDetails
import su.afk.yummy.tv.domain.account.model.UserAnimeList
import su.afk.yummy.tv.feature.details.details.DetailsState
import su.afk.yummy.tv.feature.details.resources.Res
import su.afk.yummy.tv.feature.details.resources.details_add_favorite
import su.afk.yummy.tv.feature.details.resources.details_continue_dubbing_hint
import su.afk.yummy.tv.feature.details.resources.details_subscriptions
import su.afk.yummy.tv.feature.details.ui.mobile.details.utils.MOBILE_DETAILS_WATCH_TARGET
import su.afk.yummy.tv.feature.details.ui.mobile.details.utils.libraryLabel
import su.afk.yummy.tv.feature.details.ui.mobile.details.utils.watchAction
import su.afk.yummy.tv.feature.details.utils.statusColor
import su.afk.yummy.tv.feature.details.utils.statusIcon

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun DetailsPrimaryActions(
    state: DetailsState.State,
    details: AnimeDetails,
    onWatchSelected: () -> Unit,
    onWatchLongClick: (String) -> Unit,
    onLibraryToggle: () -> Unit,
    onFavoriteToggle: () -> Unit,
    onSubscriptionsSelected: () -> Unit,
    onSubscriptionsLockedSelected: () -> Unit,
    isSignedIn: Boolean,
    modifier: Modifier = Modifier,
    style: Int = 0,
    watchOnBottom: Boolean = false,
) {
    val (watchLabel, episode) = state.watchAction(details)
    val showHint = episode != null && state.showContinueDubbingHint
    val seasonalAccent = rememberSeasonalAccent()
    val enabled = !state.isWatchDataLoading
    val watchButton: @Composable () -> Unit = {
        val defaultColors = ButtonDefaults.buttonColors()
        Surface(
            shape = ButtonDefaults.shape,
            color = if (enabled) {
                seasonalAccent?.container ?: MaterialTheme.colorScheme.primary
            } else {
                defaultColors.disabledContainerColor
            },
            contentColor = if (enabled) {
                seasonalAccent?.content ?: MaterialTheme.colorScheme.onPrimary
            } else {
                defaultColors.disabledContentColor
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(
                    if (showHint) 60.dp
                    else if (style == 1) 44.dp
                    else if (style == 2) 56.dp
                    else 50.dp,
                )
                .seasonalButtonDecor()
                .onboardingTarget(MOBILE_DETAILS_WATCH_TARGET),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("watch_button")
                    .combinedClickable(
                        enabled = enabled,
                        role = Role.Button,
                        onClick = onWatchSelected,
                        onLongClick = episode?.let { { onWatchLongClick(it) } },
                    ),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(YummySpacing.Small))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = watchLabel,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (showHint) {
                        Text(
                            text = stringResource(Res.string.details_continue_dubbing_hint),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
        }
    }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (style == 1) 4.dp else YummySpacing.Small),
    ) {
        if (!watchOnBottom) watchButton()
        val libraryStatusColor = state.libraryList?.takeIf { state.isInLibrary }?.statusColor()
        ButtonGroup(
            overflowIndicator = {},
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            customItem(
                buttonGroupContent = {
                    val interactionSource = remember { MutableInteractionSource() }
                    FilledTonalButton(
                        onClick = onLibraryToggle,
                        interactionSource = interactionSource,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        colors = if (libraryStatusColor != null) {
                            ButtonDefaults.filledTonalButtonColors(
                                containerColor = libraryStatusColor.copy(alpha = 0.18f),
                                contentColor = libraryStatusColor,
                            )
                        } else {
                            ButtonDefaults.filledTonalButtonColors(
                                containerColor = seasonalAccent?.container?.copy(alpha = 0.16f)
                                    ?: MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = seasonalAccent?.content
                                    ?: MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .animateWidth(interactionSource)
                            .heightIn(min = if (style == 1) 44.dp else if (style == 2) 60.dp else YummySpacing.TouchTarget),
                    ) {
                        Icon(
                            modifier = Modifier.width(18.dp),
                            imageVector = if (state.isInLibrary) {
                                (state.libraryList ?: UserAnimeList.WATCHING).statusIcon()
                            } else {
                                Icons.AutoMirrored.Filled.PlaylistAdd
                            },
                            contentDescription = null,
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = state.libraryLabel(),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Clip,
                        )
                    }
                },
                menuContent = {},
            )
            customItem(
                buttonGroupContent = {
                    val interactionSource = remember { MutableInteractionSource() }
                    val toggleHaptic = rememberToggleHaptic()
                    FilledTonalButton(
                        onClick = {
                            toggleHaptic(state.isFavorite)
                            onFavoriteToggle()
                        },
                        interactionSource = interactionSource,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        colors = if (state.isFavorite) {
                            ButtonDefaults.filledTonalButtonColors(
                                containerColor = YummySemanticColors.StatusFavorite.copy(alpha = 0.18f),
                                contentColor = YummySemanticColors.StatusFavorite,
                            )
                        } else {
                            ButtonDefaults.filledTonalButtonColors()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .animateWidth(interactionSource)
                            .heightIn(min = if (style == 1) 44.dp else if (style == 2) 60.dp else YummySpacing.TouchTarget),
                    ) {
                        Icon(
                            modifier = Modifier
                                .width(18.dp)
                                .popOnSelect(state.isFavorite),
                            imageVector = if (state.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = null,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(Res.string.details_add_favorite),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Clip,
                        )
                    }
                },
                menuContent = {},
            )
            customItem(
                buttonGroupContent = {
                    FilledTonalButton(
                        onClick = if (isSignedIn) onSubscriptionsSelected else onSubscriptionsLockedSelected,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = seasonalAccent?.container?.copy(alpha = 0.16f)
                                ?: MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = seasonalAccent?.content
                                ?: MaterialTheme.colorScheme.onSecondaryContainer,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = if (style == 1) 44.dp else YummySpacing.TouchTarget),
                    ) {
                        Icon(
                            modifier = Modifier.width(18.dp),
                            imageVector = if (isSignedIn) Icons.Filled.Notifications else Icons.Filled.Lock,
                            contentDescription = null,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(Res.string.details_subscriptions),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Clip,
                        )
                    }
                },
                menuContent = {},
            )
        }
        if (watchOnBottom) watchButton()
    }
}

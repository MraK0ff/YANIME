package su.afk.yummy.tv.feature.main.mobile.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.SolidColor
import coil3.ImageLoader
import coil3.compose.AsyncImage
import coil3.svg.SvgDecoder
import su.afk.yummy.tv.core.designsystem.seasonal.SeasonalAvatarFrame
import su.afk.yummy.tv.feature.main.presentation.R

@Composable
internal fun MobileMainHeader(
    modifier: Modifier = Modifier,
    containerColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.background,
    avatarUrl: String,
    unreadNotificationsCount: Int,
    showSearchBar: Boolean = true,
    searchQuery: String = "",
    isCatalogSelected: Boolean = false,
    isSearchFocusRequested: Boolean = false,
    onSearchQueryChange: (String) -> Unit = {},
    onSearchSubmitted: () -> Unit = {},
    onSearchFiltersSelected: () -> Unit = {},
    onSearchFocusHandled: () -> Unit = {},
    onSearchSelected: () -> Unit,
    onNotificationsSelected: () -> Unit,
    onSettingsSelected: () -> Unit,
    onProfileSelected: () -> Unit,
) {
    val searchFocusRequester = remember { FocusRequester() }
    val context = LocalContext.current
    val svgImageLoader = remember(context) {
        ImageLoader.Builder(context)
            .components { add(SvgDecoder.Factory()) }
            .build()
    }
    val keyboardController = LocalSoftwareKeyboardController.current
    LaunchedEffect(isCatalogSelected, isSearchFocusRequested) {
        if (isCatalogSelected && isSearchFocusRequested) {
            val focusRequested = runCatching { searchFocusRequester.requestFocus() }.getOrDefault(false)
            if (focusRequested) keyboardController?.show()
            onSearchFocusHandled()
        } else if (!isCatalogSelected) {
            keyboardController?.hide()
        }
    }
    Surface(
        modifier = modifier,
        color = containerColor,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(48.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = su.afk.yummy.tv.feature.main.mobile.R.raw.yanime_app_icon,
                imageLoader = svgImageLoader,
                contentDescription = "YANIME",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp)),
            )
            Spacer(Modifier.width(12.dp))
            if (!showSearchBar) {
                // Сохраняем неизменное положение системных действий при скрытом поиске.
                Spacer(Modifier.weight(1f))
            } else {
                if (isCatalogSelected) {
                    Row(
                        modifier = Modifier
                             .weight(1f)
                            .widthIn(min = 120.dp)
                            .height(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .padding(start = 11.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(searchFocusRequester)
                                .padding(start = 8.dp),
                            singleLine = true,
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = {
                                keyboardController?.hide()
                                onSearchSubmitted()
                            }),
                            decorationBox = { innerTextField ->
                                Box {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            stringResource(R.string.main_header_search_hint),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                        )
                                    }
                                    innerTextField()
                                }
                            },
                        )
                        IconButton(
                            onClick = {
                                keyboardController?.hide()
                                onSearchFiltersSelected()
                            },
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                Icons.Default.Tune,
                                contentDescription = stringResource(R.string.main_header_search_filters),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    onSearchQueryChange("")
                                    searchFocusRequester.requestFocus()
                                    keyboardController?.show()
                                },
                                modifier = Modifier.size(32.dp),
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = stringResource(R.string.main_header_clear_search),
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                } else {
                    Surface(
                        modifier = Modifier
                             .weight(1f)
                            .widthIn(min = 120.dp)
                            .height(38.dp)
                            .clickable(role = Role.Button, onClick = onSearchSelected),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(
                                text = stringResource(R.string.main_header_search_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(start = 8.dp),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
            Box(
                modifier = Modifier.size(40.dp),
                contentAlignment = Alignment.Center,
            ) {
                IconButton(onClick = onNotificationsSelected, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Default.Notifications, contentDescription = stringResource(R.string.main_header_notifications))
                }
                if (unreadNotificationsCount > 0) {
                    Badge(modifier = Modifier.align(Alignment.TopEnd).padding(top = 3.dp, end = 2.dp)) {
                        Text(if (unreadNotificationsCount > 99) "99+" else unreadNotificationsCount.toString())
                    }
                }
            }
            IconButton(onClick = onSettingsSelected, modifier = Modifier.size(40.dp)) {
                Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.main_header_settings))
            }
            IconButton(onClick = onProfileSelected, modifier = Modifier.size(40.dp)) {
                if (avatarUrl.isNotBlank()) {
                    SeasonalAvatarFrame(avatarSize = 32.dp) {
                        AsyncImage(
                            model = avatarUrl,
                            contentDescription = stringResource(R.string.main_header_profile),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                        )
                    }
                } else {
                    Icon(Icons.Default.AccountCircle, contentDescription = stringResource(R.string.main_header_profile), modifier = Modifier.size(30.dp))
                }
            }
        }
    }
}

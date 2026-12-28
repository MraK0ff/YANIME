package su.afk.yummy.tv.feature.main.ui.mobile.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import su.afk.yummy.tv.core.navigation.root.RootTab
import su.afk.yummy.tv.feature.main.resources.Res
import su.afk.yummy.tv.feature.main.resources.main_mobile_tab_profile
import su.afk.yummy.tv.feature.main.resources.main_tab_catalog
import su.afk.yummy.tv.feature.main.resources.main_tab_collections
import su.afk.yummy.tv.feature.main.resources.main_tab_community
import su.afk.yummy.tv.feature.main.resources.main_tab_downloads
import su.afk.yummy.tv.feature.main.resources.main_tab_home
import su.afk.yummy.tv.feature.main.resources.main_tab_library
import su.afk.yummy.tv.feature.main.resources.main_tab_news
import su.afk.yummy.tv.feature.main.resources.main_tab_schedule

/** Основные мобильные разделы. Новости остаются в «Ещё» на главной, Расписание вынесено в меню. */
@Composable
internal fun mobileMenuItems(
    showDownloads: Boolean,
    order: List<String>,
    enabled: Set<String>,
    selectedDestination: RootTab,
    unreadNotificationsCount: Int = 0,
    avatarUrl: String = "",
): List<MobileMenuItem<RootTab>> {
    val available = listOf(
        "SCHEDULE" to MobileMenuItem(stringResource(Res.string.main_tab_schedule), RootTab.SCHEDULE, Icons.Default.CalendarMonth),
        "HOME" to MobileMenuItem(stringResource(Res.string.main_tab_home), RootTab.HOME, Icons.Default.Home, hasSeasonalDecor = true),
        "CATALOG" to MobileMenuItem(stringResource(Res.string.main_tab_catalog), RootTab.CATALOG, Icons.Default.GridView),
        "COMMUNITY" to MobileMenuItem(stringResource(Res.string.main_tab_community), RootTab.COMMUNITY, Icons.Default.Groups),
        "LIBRARY" to MobileMenuItem(stringResource(Res.string.main_tab_library), RootTab.LIBRARY, Icons.AutoMirrored.Filled.List),
        "POSTS" to MobileMenuItem(stringResource(Res.string.main_tab_news), RootTab.POSTS, Icons.Default.Article),
        "COLLECTIONS" to MobileMenuItem(stringResource(Res.string.main_tab_collections), RootTab.COLLECTIONS, Icons.Default.CollectionsBookmark),
        "ACCOUNT" to MobileMenuItem(
            stringResource(Res.string.main_mobile_tab_profile),
            RootTab.ACCOUNT,
            Icons.Default.AccountCircle,
            badgeCount = unreadNotificationsCount,
            avatarUrl = avatarUrl,
        ),
    ).toMap() + if (showDownloads) {
        mapOf("DOWNLOADS" to MobileMenuItem(stringResource(Res.string.main_tab_downloads), RootTab.DOWNLOADS, Icons.Default.Download))
    } else emptyMap()
    val ordered = order.asSequence()
        .filter { it in enabled }
        .mapNotNull(available::get)
        .toMutableList()
    // A destination that was just hidden must remain reachable until the user leaves it.
    if (ordered.none { it.destination == selectedDestination }) {
        available.values.firstOrNull { it.destination == selectedDestination }?.let(ordered::add)
    }
    if (ordered.isEmpty()) available["HOME"]?.let(ordered::add)
    return ordered
}

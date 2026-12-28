package su.afk.yummy.tv.feature.home.model

import org.jetbrains.compose.resources.StringResource
import su.afk.yummy.tv.feature.home.resources.Res
import su.afk.yummy.tv.feature.home.resources.home_episode_list_completed
import su.afk.yummy.tv.feature.home.resources.home_episode_list_dropped
import su.afk.yummy.tv.feature.home.resources.home_episode_list_planned
import su.afk.yummy.tv.feature.home.resources.home_episode_list_postponed
import su.afk.yummy.tv.feature.home.resources.home_episode_list_watching

/** The user's standard library lists, with IDs matching the account API. */
enum class HomeEpisodeList(val id: Int, val labelRes: StringResource) {
    Watching(0, Res.string.home_episode_list_watching),
    Planned(1, Res.string.home_episode_list_planned),
    Completed(2, Res.string.home_episode_list_completed),
    Postponed(5, Res.string.home_episode_list_postponed),
    Dropped(3, Res.string.home_episode_list_dropped),
}

package su.afk.yummy.tv.feature.home.model

import androidx.annotation.StringRes
import su.afk.yummy.tv.feature.home.presentation.R

/** The user's standard library lists, with IDs matching the account API. */
enum class HomeEpisodeList(val id: Int, @StringRes val labelRes: Int) {
    Watching(0, R.string.home_episode_list_watching),
    Planned(1, R.string.home_episode_list_planned),
    Completed(2, R.string.home_episode_list_completed),
    Postponed(5, R.string.home_episode_list_postponed),
    Dropped(3, R.string.home_episode_list_dropped),
}

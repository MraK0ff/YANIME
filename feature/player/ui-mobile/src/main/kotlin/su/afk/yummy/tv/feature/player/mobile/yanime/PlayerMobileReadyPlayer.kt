package su.afk.yummy.tv.feature.player.mobile.yanime

import su.afk.yummy.tv.feature.player.PlayerState
import su.afk.yummy.tv.feature.player.model.PlayerPlaybackUiState

internal data class ReadyPlayer(
    val state: PlayerState.State,
    val ui: PlayerPlaybackUiState,
    val streamUrl: String,
)

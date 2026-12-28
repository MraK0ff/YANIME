package su.afk.yummy.tv.feature.player.ui.mobile.model

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import org.koin.mp.KoinPlatform
import su.afk.yummy.tv.core.di.LocalAppKoin
import su.afk.yummy.tv.core.preferences.settings.PlayerSettingsStore

@Composable
internal fun rememberMobilePlayerSettingsStore(): PlayerSettingsStore {
    val koin = LocalAppKoin.current ?: KoinPlatform.getKoin()
    return remember(koin) { koin.get() }
}

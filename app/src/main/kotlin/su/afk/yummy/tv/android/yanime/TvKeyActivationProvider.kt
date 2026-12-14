package su.afk.yummy.tv.android.yanime

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import su.afk.yummy.tv.android.AndroidTvKeyActivationDispatcher
import su.afk.yummy.tv.core.designsystem.focus.LocalTvKeyActivationDispatcher

/**
 * YANIME: провайдер [LocalTvKeyActivationDispatcher] для [su.afk.yummy.tv.android.TvActivity].
 * Диспетчер живёт в Activity (dispatchKeyEvent), а до Compose доходит через CompositionLocal.
 */
@Composable
internal fun TvKeyActivationDispatcherProvider(
    dispatcher: AndroidTvKeyActivationDispatcher,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalTvKeyActivationDispatcher provides dispatcher,
        content = content,
    )
}

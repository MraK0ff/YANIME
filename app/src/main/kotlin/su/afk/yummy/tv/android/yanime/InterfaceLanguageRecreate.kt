package su.afk.yummy.tv.android.yanime

import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import su.afk.yummy.tv.core.preferences.interface_language.AppInterfaceLanguageContext

/**
 * YANIME: пересоздание Activity при смене языка интерфейса.
 *
 * Общая реализация для MobileActivity/TvActivity/InterfaceRouterActivity —
 * в upstream-файлах остаётся только вызов (docs/upstream/overlay-strategy.md).
 */
fun ComponentActivity.observeInterfaceLanguageChangesRecreate() {
    lifecycleScope.launch {
        repeatOnLifecycle(Lifecycle.State.STARTED) {
            AppInterfaceLanguageContext.languageChanges.collect {
                // Обновляется только Activity: процесс и состояние навигации сохраняются.
                recreate()
            }
        }
    }
}

package su.afk.yummy.tv.android

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import su.afk.yummy.tv.core.preferences.device.DeviceTypeDetector
import su.afk.yummy.tv.core.preferences.interface_language.AppInterfaceLanguageContext
import su.afk.yummy.tv.core.preferences.interface_mode.AppInterfaceMode
import su.afk.yummy.tv.core.preferences.interface_mode.AppInterfaceModePreferences

/**
 * Единая точка входа для обычного launcher, Android TV launcher и диплинков.
 *
 * При первом запуске предлагает выбрать интерфейс. После выбора всегда направляет исходный
 * Intent в [MobileActivity] или [TvActivity], не полагаясь на тип устройства из Configuration.
 */

class InterfaceRouterActivity : ComponentActivity() {

    private val deviceTypeDetector: DeviceTypeDetector by lazy { org.koin.core.context.GlobalContext.get().get() }
    private val interfaceModePreferences: AppInterfaceModePreferences by lazy { org.koin.core.context.GlobalContext.get().get() }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppInterfaceLanguageContext.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        observeInterfaceLanguageChanges()

        openDetectedInterface()
    }

    private fun openDetectedInterface() {
        val useTvInterface = when (interfaceModePreferences.selectedMode ?: AppInterfaceMode.AUTO) {
            AppInterfaceMode.AUTO -> deviceTypeDetector.isTv
            AppInterfaceMode.MOBILE -> false
            AppInterfaceMode.TV -> true
        }
        val target = if (useTvInterface) TvActivity::class.java else MobileActivity::class.java
        val sourceIntent = intent
        val targetIntent = Intent(this, target).apply {
            action = sourceIntent.action
            data = sourceIntent.data
            putExtras(sourceIntent)
            clipData = sourceIntent.clipData
            flags = (sourceIntent.flags and FORWARDED_URI_PERMISSION_FLAGS) or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        startActivity(targetIntent)
        finish()
    }

    private companion object {
        const val FORWARDED_URI_PERMISSION_FLAGS =
            Intent.FLAG_GRANT_READ_URI_PERMISSION or
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or
                Intent.FLAG_GRANT_PREFIX_URI_PERMISSION
    }

    private fun observeInterfaceLanguageChanges() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                AppInterfaceLanguageContext.languageChanges.collect {
                    // Обновляется только Activity: процесс и состояние навигации сохраняются.
                    recreate()
                }
            }
        }
    }


}

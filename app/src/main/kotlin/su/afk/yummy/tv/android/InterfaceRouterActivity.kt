package su.afk.yummy.tv.android

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import dagger.hilt.android.AndroidEntryPoint
import su.afk.yummy.tv.android.yanime.observeInterfaceLanguageChangesRecreate
import su.afk.yummy.tv.android.yanime.routeToDetectedInterface
import su.afk.yummy.tv.core.preferences.interface_language.AppInterfaceLanguageContext
import su.afk.yummy.tv.core.preferences.device.DeviceTypeDetector
import su.afk.yummy.tv.core.preferences.interface_mode.AppInterfaceModePreferences
import javax.inject.Inject

/**
 * Единая точка входа для обычного launcher, Android TV launcher и диплинков.
 *
 * При первом запуске предлагает выбрать интерфейс. После выбора всегда направляет исходный
 * Intent в [MobileActivity] или [TvActivity], не полагаясь на тип устройства из Configuration.
 */
@AndroidEntryPoint
class InterfaceRouterActivity : ComponentActivity() {

    @Inject
    lateinit var deviceTypeDetector: DeviceTypeDetector

    @Inject
    lateinit var interfaceModePreferences: AppInterfaceModePreferences

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppInterfaceLanguageContext.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        observeInterfaceLanguageChangesRecreate()

        openDetectedInterface()
    }

    private fun openDetectedInterface() =
        routeToDetectedInterface(FORWARDED_URI_PERMISSION_FLAGS)

    private companion object {
        const val FORWARDED_URI_PERMISSION_FLAGS =
            Intent.FLAG_GRANT_READ_URI_PERMISSION or
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or
                Intent.FLAG_GRANT_PREFIX_URI_PERMISSION
    }

}

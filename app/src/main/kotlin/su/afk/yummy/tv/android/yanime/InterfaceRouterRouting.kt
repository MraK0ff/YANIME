package su.afk.yummy.tv.android.yanime

import android.content.Intent
import su.afk.yummy.tv.android.InterfaceRouterActivity
import su.afk.yummy.tv.android.MobileActivity
import su.afk.yummy.tv.android.TvActivity
import su.afk.yummy.tv.core.preferences.interface_mode.AppInterfaceMode

/**
 * YANIME: выбор целевого интерфейса в [InterfaceRouterActivity] по настройке
 * (AUTO → [su.afk.yummy.tv.core.preferences.device.DeviceTypeDetector]).
 * [forwardedUriPermissionFlags] — битовая маска пропускаемых URI-разрешений,
 * константа остаётся private в upstream-классе.
 */
fun InterfaceRouterActivity.routeToDetectedInterface(forwardedUriPermissionFlags: Int) {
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
        flags = (sourceIntent.flags and forwardedUriPermissionFlags) or
            Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
    }
    startActivity(targetIntent)
    finish()
}

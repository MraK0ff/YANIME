package su.afk.yummy.tv.feature.account.ui.mobile.view.profile

import android.content.res.Configuration
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp

internal actual fun isWideBannerAvifSupported(): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

@Composable
internal actual fun isProfileHeroTopActionsCentered(): Boolean {
    val density = LocalDensity.current
    val view = LocalView.current
    val configuration = LocalConfiguration.current
    val displayCutout = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        view.rootWindowInsets?.displayCutout
    } else null
    val cutoutTop = with(density) { (displayCutout?.safeInsetTop ?: 0).toDp() }
    val hasTopSideCutout = view.width > 0 && cutoutTop > 0.dp && displayCutout?.boundingRects?.any { bounds ->
        val centerX = bounds.centerX()
        centerX < view.width * 0.35f || centerX > view.width * 0.65f
    } == true
    return configuration.orientation == Configuration.ORIENTATION_PORTRAIT && hasTopSideCutout
}

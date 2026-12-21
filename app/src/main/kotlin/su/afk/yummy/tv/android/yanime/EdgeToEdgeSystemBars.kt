package su.afk.yummy.tv.android.yanime

import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.core.view.WindowCompat

/**
 * YANIME: явно оставляет окно edge-to-edge: статус-бар должен показывать размытый фон hero,
 * а не отдельную чёрную полосу над Compose-контентом на прошивках с legacy decor fitting.
 */
fun ComponentActivity.applyTransparentSystemBars() {
    WindowCompat.setDecorFitsSystemWindows(window, false)
    @Suppress("DEPRECATION")
    run {
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
    }
}

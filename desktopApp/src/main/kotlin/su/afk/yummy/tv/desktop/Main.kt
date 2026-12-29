package su.afk.yummy.tv.desktop

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.map.Mapper
import coil3.request.crossfade
import kotlinx.coroutines.flow.receiveAsFlow
import okio.Path.Companion.toOkioPath
import org.jetbrains.compose.resources.stringResource
import org.koin.dsl.koinApplication
import su.afk.yummy.tv.core.common.storage.AppDirectories
import su.afk.yummy.tv.core.designsystem.desktop.Res
import su.afk.yummy.tv.core.designsystem.desktop.tray_exit
import su.afk.yummy.tv.core.designsystem.desktop.tray_mode
import su.afk.yummy.tv.core.designsystem.desktop.tray_show
import su.afk.yummy.tv.core.model.anime.utils.normalizeYaniStaticUrl
import su.afk.yummy.tv.core.utils.episode.EpisodeThumbnailFetcher
import su.afk.yummy.tv.core.utils.episode.EpisodeThumbnailKeyer
import su.afk.yummy.tv.core.utils.episode.EpisodeThumbnailResolver
import su.afk.yummy.tv.core.utils.kodik.KodikThumbnailCacheIO
import su.afk.yummy.tv.desktop.di.desktopMainArchitectureModules
import su.afk.yummy.tv.domain.settings.repository.ClientSettingsRepository
import su.afk.yummy.tv.feature.main.ui.desktop.DesktopScreen
import java.awt.Dimension
import java.awt.Frame
import java.awt.GraphicsEnvironment
import java.awt.Rectangle
import java.awt.SystemTray
import java.awt.TrayIcon
import java.awt.event.ComponentAdapter
import java.awt.event.ComponentEvent
import java.awt.image.BufferedImage
import java.util.Locale
import java.util.prefs.Preferences
import javax.imageio.ImageIO
import javax.swing.Timer

private const val APP_NAME = "YANIME"

fun main(args: Array<String>) = application {
    var visible by remember { mutableStateOf(true) }
    val requests = remember { kotlinx.coroutines.channels.Channel<String>(16) }
    val links = remember { requests.receiveAsFlow() }
    DisposableEffect(Unit) {
        args.forEach { requests.trySend(it) }
        val desktop = if (java.awt.Desktop.isDesktopSupported()) java.awt.Desktop.getDesktop() else null
        if (desktop?.isSupported(java.awt.Desktop.Action.APP_OPEN_URI) == true) {
            desktop.setOpenURIHandler {
                visible = true
                requests.trySend(it.uri.toString())
            }
        }
        onDispose { requests.close() }
    }
    val prefs = remember { Preferences.userRoot().node("su/afk/yummy/desktop") }
    val bounds = remember {
        Rectangle(prefs.getInt("x", 0), prefs.getInt("y", 0), prefs.getInt("w", 1160), prefs.getInt("h", 780))
    }
    val screens = remember {
        GraphicsEnvironment.getLocalGraphicsEnvironment().screenDevices.map { it.defaultConfiguration.bounds }
    }
    val restoredBounds = remember { restoreWindowBounds(bounds, screens, prefs.get("x", null) != null) }
    val position = restoredBounds?.let { WindowPosition(it.x.dp, it.y.dp) } ?: WindowPosition.PlatformDefault
    val initialBounds = restoredBounds ?: Rectangle(0, 0, DEFAULT_WINDOW_WIDTH, DEFAULT_WINDOW_HEIGHT)
    val state = rememberWindowState(position = position, width = initialBounds.width.dp, height = initialBounds.height.dp)
    val graph = remember {
        koinApplication {
            allowOverride(false)
            modules(desktopMainArchitectureModules())
        }.also { app ->
            val language = app.koin.get<ClientSettingsRepository>().state.value.interfaceLanguage
            if (language != "system") Locale.setDefault(Locale.forLanguageTag(language))
            val resolver = app.koin.get<EpisodeThumbnailResolver>()
            val cacheIO = app.koin.get<KodikThumbnailCacheIO>()
            val cacheDir = app.koin.get<AppDirectories>().cacheDir
            SingletonImageLoader.setSafe { context ->
                ImageLoader.Builder(context)
                    .crossfade(true)
                    .diskCache {
                        DiskCache.Builder()
                            .directory(cacheDir.resolve("image_cache").toOkioPath())
                            .maxSizeBytes(150L * 1024L * 1024L)
                            .build()
                    }
                    .components {
                        add(
                            Mapper<String, String> { data, _ ->
                                normalizeYaniStaticUrl(data).takeIf { it != data }
                            },
                        )
                        add(EpisodeThumbnailKeyer())
                        add(EpisodeThumbnailFetcher.Factory(resolver, cacheIO))
                    }
                    .build()
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            graph.close()
        }
    }
    var tray by remember { mutableStateOf<TrayIcon?>(null) }
    val show = stringResource(Res.string.tray_show)
    val quit = stringResource(Res.string.tray_exit)
    val mode = stringResource(Res.string.tray_mode)
    DisposableEffect(Unit) {
        if (SystemTray.isSupported()) {
            runCatching {
                val icon = runCatching {
                    TrayIcon::class.java.getResourceAsStream("/icon.png")?.use(ImageIO::read)
                }.getOrNull() ?: BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB).also { fallback ->
                    fallback.createGraphics().apply {
                        color = java.awt.Color(114, 71, 218)
                        fillRoundRect(0, 0, 32, 32, 10, 10)
                        color = java.awt.Color.WHITE
                        fillPolygon(intArrayOf(10, 10, 25), intArrayOf(6, 26, 16), 3)
                        dispose()
                    }
                }
                val popup = java.awt.PopupMenu().apply {
                    add(java.awt.MenuItem(show).apply { addActionListener { visible = true } })
                    add(
                        java.awt.CheckboxMenuItem(mode, prefs.getBoolean("stayInTray", false)).apply {
                            addItemListener { prefs.putBoolean("stayInTray", this.state) }
                        },
                    )
                    add(java.awt.MenuItem(quit).apply { addActionListener { exitApplication() } })
                }
                val item = TrayIcon(icon, APP_NAME, popup).apply {
                    isImageAutoSize = true
                    addActionListener { visible = true }
                }
                SystemTray.getSystemTray().add(item)
                tray = item
            }
        }
        onDispose { tray?.let { SystemTray.getSystemTray().remove(it) } }
    }
    var previousPlacement by remember { mutableStateOf(WindowPlacement.Floating) }
    Window(visible = visible, onCloseRequest = {
        if (tray != null && prefs.getBoolean("stayInTray", false)) visible = false else exitApplication()
    }, title = APP_NAME, state = state) {
        DisposableEffect(window) {
            window.minimumSize = Dimension(540, 460)
            fun saveBounds() {
                if (state.placement != WindowPlacement.Floating || window.extendedState != Frame.NORMAL) return
                val rect = window.bounds
                if (restoreWindowBounds(rect, screens, hasSavedPosition = true) == null) return
                prefs.putInt("x", rect.x)
                prefs.putInt("y", rect.y)
                prefs.putInt("w", rect.width)
                prefs.putInt("h", rect.height)
            }
            val timer = Timer(350) { saveBounds() }.apply { isRepeats = false }
            val componentListener = object : ComponentAdapter() {
                override fun componentMoved(event: ComponentEvent) { timer.restart() }
                override fun componentResized(event: ComponentEvent) { timer.restart() }
            }
            val windowListener = object : java.awt.event.WindowAdapter() {
                override fun windowClosing(event: java.awt.event.WindowEvent) { saveBounds() }
            }
            window.addComponentListener(componentListener)
            window.addWindowListener(windowListener)
            onDispose {
                timer.stop()
                saveBounds()
                window.removeComponentListener(componentListener)
                window.removeWindowListener(windowListener)
            }
        }
        DesktopScreen(
            koin = graph.koin,
            links = links,
            notifyEpisode = { message ->
                tray?.displayMessage(APP_NAME, message, TrayIcon.MessageType.INFO)
            },
            onFullscreenChanged = { fullscreen ->
                if (fullscreen) {
                    if (state.placement != WindowPlacement.Fullscreen) {
                        previousPlacement = state.placement
                        state.placement = WindowPlacement.Fullscreen
                    }
                } else if (state.placement == WindowPlacement.Fullscreen) {
                    state.placement = previousPlacement
                }
            },
        )
    }
}

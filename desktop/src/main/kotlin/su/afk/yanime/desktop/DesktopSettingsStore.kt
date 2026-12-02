package su.afk.yanime.desktop

import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.Properties

internal data class DesktopSettings(
    val darkTheme: Boolean = true,
    val uiScale: Float = 1f,
)

internal object DesktopSettingsStore {
    private val directory: File by lazy {
        val os = System.getProperty("os.name").lowercase()
        val base = when {
            os.contains("win") -> System.getenv("LOCALAPPDATA")
                ?.takeIf(String::isNotBlank)
                ?.let(::File)
                ?: File(System.getProperty("user.home"), "AppData/Local")
            else -> System.getenv("XDG_CONFIG_HOME")
                ?.takeIf(String::isNotBlank)
                ?.let(::File)
                ?: File(System.getProperty("user.home"), ".config")
        }
        File(base, "YANIME")
    }

    private val settingsFile: File
        get() = File(directory, "desktop.properties")

    fun load(): DesktopSettings = runCatching {
        if (!settingsFile.isFile) return DesktopSettings()
        Properties().apply {
            FileInputStream(settingsFile).use(::load)
        }.toSettings()
    }.getOrDefault(DesktopSettings())

    fun save(settings: DesktopSettings) {
        directory.mkdirs()
        val properties = Properties().apply {
            setProperty("darkTheme", settings.darkTheme.toString())
            setProperty("uiScale", settings.uiScale.toString())
        }
        val temporary = File(directory, "desktop.properties.tmp")
        FileOutputStream(temporary).use { properties.store(it, "YANIME Desktop settings") }
        runCatching {
            Files.move(
                temporary.toPath(),
                settingsFile.toPath(),
                StandardCopyOption.ATOMIC_MOVE,
                StandardCopyOption.REPLACE_EXISTING,
            )
        }.getOrElse {
            Files.move(
                temporary.toPath(),
                settingsFile.toPath(),
                StandardCopyOption.REPLACE_EXISTING,
            )
        }
    }

    fun exportTo(file: File) {
        // A first-run user may export defaults before changing anything.
        if (!settingsFile.isFile) save(load())
        file.parentFile?.mkdirs()
        Files.copy(settingsFile.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING)
    }

    fun importFrom(file: File): DesktopSettings {
        val imported = Properties().apply {
            FileInputStream(file).use(::load)
        }.toSettings()
        save(imported)
        return imported
    }

    private fun Properties.toSettings() = DesktopSettings(
        darkTheme = getProperty("darkTheme")?.toBooleanStrictOrNull() ?: true,
        uiScale = getProperty("uiScale")?.toFloatOrNull()?.coerceIn(0.8f, 1.4f) ?: 1f,
    )
}

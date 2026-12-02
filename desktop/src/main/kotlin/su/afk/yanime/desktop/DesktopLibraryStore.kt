package su.afk.yanime.desktop

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.time.Instant

@Serializable
internal data class DesktopSavedAnime(
    val id: Int,
    val title: String,
    val description: String = "",
    val posterUrl: String? = null,
    val rating: Double? = null,
    val year: Int? = null,
    val savedAt: Long = Instant.now().toEpochMilli(),
)

@Serializable
internal data class DesktopWatchEntry(
    val animeId: Int,
    val title: String,
    val posterUrl: String? = null,
    val episode: String = "",
    val dubbing: String = "",
    val player: String = "",
    val sourceUrl: String,
    val watchedAt: Long = Instant.now().toEpochMilli(),
)

@Serializable
internal data class DesktopBackupFile(
    val version: Int = 1,
    val darkTheme: Boolean = true,
    val uiScale: Float = 1f,
    val library: DesktopLibrarySnapshot = DesktopLibrarySnapshot(),
)

internal data class DesktopLibraryImport(
    val library: DesktopLibrarySnapshot,
    val settings: DesktopSettings,
)

@Serializable
internal data class DesktopLibrarySnapshot(
    val version: Int = 1,
    val saved: List<DesktopSavedAnime> = emptyList(),
    val history: List<DesktopWatchEntry> = emptyList(),
)

internal object DesktopLibraryStore {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val file: Path by lazy {
        val os = System.getProperty("os.name").orEmpty().lowercase()
        val base = if (os.contains("win")) {
            System.getenv("LOCALAPPDATA")?.takeIf(String::isNotBlank)
                ?.let { Path.of(it) } ?: Path.of(System.getProperty("user.home"), "AppData", "Local")
        } else {
            System.getenv("XDG_DATA_HOME")?.takeIf(String::isNotBlank)
                ?.let { Path.of(it) } ?: Path.of(System.getProperty("user.home"), ".local", "share")
        }
        base.resolve("YANIME").resolve("library.json")
    }

    @Synchronized
    fun load(): DesktopLibrarySnapshot = runCatching {
        if (!Files.isRegularFile(file)) DesktopLibrarySnapshot()
        else json.decodeFromString<DesktopLibrarySnapshot>(Files.readString(file))
    }.getOrElse { DesktopLibrarySnapshot() }

    @Synchronized
    fun save(snapshot: DesktopLibrarySnapshot) {
        val normalized = snapshot.copy(
            version = 1,
            saved = snapshot.saved.distinctBy { it.id }.sortedByDescending { it.savedAt },
            history = snapshot.history.distinctBy { it.animeId to it.sourceUrl }
                .sortedByDescending { it.watchedAt }.take(MAX_HISTORY),
        )
        Files.createDirectories(file.parent)
        val temporary = file.resolveSibling("${file.fileName}.tmp")
        Files.writeString(temporary, json.encodeToString(normalized))
        try {
            Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
        } catch (_: Exception) {
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING)
        }
    }

    @Synchronized
    fun exportTo(destination: Path, settings: DesktopSettings) {
        val backup = DesktopBackupFile(
            darkTheme = settings.darkTheme,
            uiScale = settings.uiScale,
            library = load(),
        )
        Files.writeString(destination, json.encodeToString(backup))
    }

    @Synchronized
    fun importFrom(source: Path): DesktopLibraryImport {
        val imported = json.decodeFromString<DesktopBackupFile>(Files.readString(source))
        require(imported.version == 1) { "Неподдерживаемая версия резервной копии" }
        require(imported.uiScale.isFinite() && imported.uiScale in 0.8f..1.4f) { "Некорректный масштаб интерфейса в резервной копии" }
        val current = load()
        val merged = DesktopLibrarySnapshot(
            saved = (current.saved + imported.library.saved).distinctBy { it.id },
            history = (current.history + imported.library.history).distinctBy { it.animeId to it.sourceUrl }
                .sortedByDescending { it.watchedAt }.take(MAX_HISTORY),
        )
        save(merged)
        return DesktopLibraryImport(load(), DesktopSettings(imported.darkTheme, imported.uiScale))
    }

    private const val MAX_HISTORY = 500
}

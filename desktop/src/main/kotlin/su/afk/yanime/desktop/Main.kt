package su.afk.yanime.desktop

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import java.io.File
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "YANIME",
        state = rememberWindowState(size = DpSize(980.dp, 700.dp)),
    ) {
        var settings by remember { mutableStateOf(DesktopSettingsStore.load()) }
        var message by remember { mutableStateOf<String?>(null) }
        val density = LocalDensity.current

        MaterialTheme(
            colorScheme = if (settings.darkTheme) darkColorScheme() else lightColorScheme(),
        ) {
            CompositionLocalProvider(
                LocalDensity provides density.copy(density = density.density * settings.uiScale),
            ) {
                Surface(Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(32.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        Text("YANIME", style = MaterialTheme.typography.headlineLarge)
                        Text(
                            "Настройки Desktop",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Card(Modifier.fillMaxWidth()) {
                            Column(
                                Modifier.fillMaxWidth().padding(24.dp),
                                verticalArrangement = Arrangement.spacedBy(20.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text("Тёмная тема", style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            "Использовать тёмную цветовую схему",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Switch(
                                        checked = settings.darkTheme,
                                        onCheckedChange = { enabled ->
                                            settings = settings.copy(darkTheme = enabled)
                                            DesktopSettingsStore.save(settings)
                                            message = null
                                        },
                                    )
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Масштаб интерфейса", Modifier.weight(1f))
                                        Text("${(settings.uiScale * 100).toInt()}%")
                                    }
                                    Slider(
                                        value = settings.uiScale,
                                        onValueChange = { scale ->
                                            settings = settings.copy(uiScale = scale)
                                            DesktopSettingsStore.save(settings)
                                            message = null
                                        },
                                        valueRange = 0.8f..1.4f,
                                    )
                                }
                            }
                        }

                        Card(Modifier.fillMaxWidth()) {
                            Column(
                                Modifier.fillMaxWidth().padding(24.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text("Резервная копия настроек", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Экспортируйте настройки в файл или восстановите их на другом компьютере. " +
                                        "Файл не содержит историю просмотра и другие данные профиля.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Button(onClick = {
                                        val chooser = JFileChooser().apply {
                                            dialogTitle = "Экспорт настроек YANIME"
                                            selectedFile = File("yanime-desktop-settings.properties")
                                            fileFilter = FileNameExtensionFilter("YANIME settings (*.properties)", "properties")
                                        }
                                        if (chooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
                                            runCatching {
                                                val destination = chooser.selectedFile.let {
                                                    if (it.extension.isEmpty()) File(it.parentFile, "${it.name}.properties") else it
                                                }
                                                DesktopSettingsStore.save(settings)
                                                DesktopSettingsStore.exportTo(destination)
                                            }.onSuccess {
                                                message = "Настройки экспортированы."
                                            }.onFailure {
                                                message = "Не удалось экспортировать настройки: ${it.message}"
                                            }
                                        }
                                    }) {
                                        Text("Экспортировать")
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    TextButton(onClick = {
                                        val chooser = JFileChooser().apply {
                                            dialogTitle = "Импорт настроек YANIME"
                                            fileFilter = FileNameExtensionFilter("YANIME settings (*.properties)", "properties")
                                        }
                                        if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                                            runCatching {
                                                DesktopSettingsStore.importFrom(chooser.selectedFile)
                                            }.onSuccess {
                                                settings = it
                                                message = "Настройки импортированы."
                                            }.onFailure {
                                                message = "Не удалось импортировать настройки: ${it.message}"
                                            }
                                        }
                                    }) {
                                        Text("Импортировать")
                                    }
                                }
                                message?.let {
                                    Text(it, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }

                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Локальные настройки хранятся в пользовательской директории системы, " +
                                "а не рядом с установленным приложением.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }
    }
}

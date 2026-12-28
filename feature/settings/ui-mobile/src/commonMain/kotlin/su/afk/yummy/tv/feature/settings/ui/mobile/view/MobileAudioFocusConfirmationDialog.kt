package su.afk.yummy.tv.feature.settings.ui.mobile.view

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import su.afk.yummy.tv.core.designsystem.mobile.MobileAlertDialog
import su.afk.yummy.tv.core.designsystem.ui.resources.Res as CoreRes
import su.afk.yummy.tv.core.designsystem.ui.resources.common_cancel
import su.afk.yummy.tv.feature.settings.resources.Res
import su.afk.yummy.tv.feature.settings.resources.settings_audio_focus_confirm
import su.afk.yummy.tv.feature.settings.resources.settings_audio_focus_confirm_message
import su.afk.yummy.tv.feature.settings.resources.settings_audio_focus_confirm_title

/** Предупреждение перед отключением аудиофокуса плеера. */
@Composable
internal fun MobileAudioFocusConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    MobileAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.settings_audio_focus_confirm_title)) },
        confirmText = stringResource(Res.string.settings_audio_focus_confirm),
        onConfirm = onConfirm,
        dismissText = stringResource(CoreRes.string.common_cancel),
        onDismiss = onDismiss,
        content = { Text(stringResource(Res.string.settings_audio_focus_confirm_message)) },
    )
}

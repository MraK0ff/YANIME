package su.afk.yummy.tv.feature.settings.ui.mobile.view

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.feature.settings.ui.common.android.utils.color
import su.afk.yummy.tv.feature.settings.ui.common.android.utils.hint
import su.afk.yummy.tv.feature.settings.ui.common.android.utils.label
import su.afk.yummy.tv.core.designsystem.mobile.settings.MobileSettingOptionRow

@Composable
internal fun SettingsMobileOptionRow(
    label: String,
    value: String,
    hint: String = "",
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    /** Переопределяет цвет значения — например, чтобы показать реальный цвет субтитров. */
    valueColor: Color? = null,
    /** Если задана, вместо текста значения показывается значок; текст уходит в contentDescription. */
    valueIcon: ImageVector? = null,
) {
    MobileSettingOptionRow(
        label = label,
        value = value,
        hint = hint,
        onClick = onClick,
        modifier = modifier,
        valueColor = valueColor,
        valueIcon = valueIcon,
        valueMaxWidthFraction = 0.4f,
        valueMaxLines = 2,
    )
}

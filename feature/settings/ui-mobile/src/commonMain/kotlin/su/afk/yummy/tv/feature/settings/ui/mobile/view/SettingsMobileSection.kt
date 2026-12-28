package su.afk.yummy.tv.feature.settings.ui.mobile.view

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.feature.settings.ui.common.android.utils.color
import su.afk.yummy.tv.core.designsystem.mobile.settings.MobileSettingSection

@Composable
internal fun SettingsMobileSection(
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    content: @Composable () -> Unit,
) {
    MobileSettingSection(
        modifier = modifier,
        title = title,
        subtitle = subtitle,
        content = content,
    )
}

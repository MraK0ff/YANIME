package su.afk.yummy.tv.core.designsystem.baseScreen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import org.jetbrains.compose.resources.stringResource
import su.afk.yummy.tv.core.designsystem.theme.YummySpacing
import su.afk.yummy.tv.core.designsystem.ui.resources.Res
import su.afk.yummy.tv.core.designsystem.ui.resources.empty_screen

@Composable
internal fun DefaultEmptyContent() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(YummySpacing.Large),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(Res.string.empty_screen),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = YummySpacing.Small),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.headlineSmallEmphasized,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

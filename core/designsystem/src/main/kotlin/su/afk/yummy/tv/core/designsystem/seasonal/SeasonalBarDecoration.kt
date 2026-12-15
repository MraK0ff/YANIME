package su.afk.yummy.tv.core.designsystem.seasonal

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.core.model.seasonal.SeasonalTheme

/** Украшение верхней кромки бара для текущей праздничной темы; вне сезона ничего не рисует.
 *
 * @param height высота слоя декора; по умолчанию свой для каждой темы.
 * @param edgeInset отступ от боковых кромок — для баров со скруглёнными углами (капсула),
 *  чтобы гирлянда/паутина не свисали за пределы видимой кромки.
 * @param avoidFraction позиция активной вкладки 0..1 по ширине бара (центр слота): тематические
 *  предметы (котёл) смещаются, чтобы не перекрывать её.
 * @param cornerRadius радиус скругления бара-капсулы: декор вжимается от кромок не меньше, чем
 *  на эту величину, чтобы не свисать над скруглёнными углами.
 */
@Composable
fun SeasonalBarDecoration(
    modifier: Modifier = Modifier,
    height: Dp? = null,
    edgeInset: Dp = 0.dp,
    avoidFraction: Float? = null,
    cornerRadius: Dp = 0.dp,
) {
    val inset = if (cornerRadius > edgeInset) cornerRadius else edgeInset
    when (rememberSeasonalTheme()) {
        SeasonalTheme.CHRISTMAS, SeasonalTheme.NEW_YEAR -> NewYearGarland(
            modifier,
            height = height ?: GarlandHeight,
            edgeInset = inset,
        )
        SeasonalTheme.HALLOWEEN -> HalloweenBarDecoration(
            modifier,
            height = height ?: HalloweenDecorationHeight,
            edgeInset = inset,
            avoidFraction = avoidFraction,
        )
        SeasonalTheme.NONE -> Unit
    }
}

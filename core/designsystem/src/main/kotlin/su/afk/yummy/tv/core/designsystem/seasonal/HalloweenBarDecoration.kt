package su.afk.yummy.tv.core.designsystem.seasonal

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import su.afk.yummy.tv.core.designsystem.skeleton.rememberAnimationsEnabled

internal val HalloweenDecorationHeight = 32.dp
private const val BubbleMillis = 3_000

/** Позиции котла по ширине бара (доли); выбирается самая далёкая от активной вкладки. */
private val CauldronFractions = listOf(0.30f, 0.385f, 0.62f)

/**
 * Хэллоуин на верхней кромке бара: тыква в левом углу, котёл с булькающим зельем и паутина в правом.
 * Касания не перехватывает.
 *
 * @param edgeInset отступ от кромок для баров со скруглёнными углами.
 * @param avoidFraction центр активной вкладки 0..1: котёл смещается в ближайший свободный просвет.
 */
@Composable
fun HalloweenBarDecoration(
    modifier: Modifier = Modifier,
    height: Dp = HalloweenDecorationHeight,
    edgeInset: Dp = 0.dp,
    avoidFraction: Float? = null,
) {
    val bubbles: State<Float> = if (rememberAnimationsEnabled()) {
        rememberInfiniteTransition(label = "barCauldron").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(BubbleMillis, easing = LinearEasing)),
            label = "barCauldronPhase",
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }
    Canvas(modifier.fillMaxWidth().height(height)) {
        val h = size.height
        val w = size.width
        val inset = edgeInset.toPx()
        val usable = (w - inset * 2f).coerceAtLeast(w * 0.5f)
        fun fx(fraction: Float) = inset + usable * fraction
        // Три символа: тыква в левом углу, котёл между вкладками, паутина в правом углу. Котёл
        // встаёт в просвет, максимально удалённый от активной вкладки.
        val cauldronFraction = avoidFraction?.let { avoid ->
            CauldronFractions.maxByOrNull { kotlin.math.abs(it - avoid) } ?: 0.385f
        } ?: 0.385f
        drawPumpkin(Offset(fx(0.038f), h), h * 0.55f)
        drawCauldron(Offset(fx(cauldronFraction), h), h * 0.62f, bubbles.value)
        drawCornerWeb(Offset(w - inset, 0f), -1f, h)
    }
}

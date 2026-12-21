package su.afk.yummy.tv.core.designsystem.seasonal

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private const val FlakeCount = 72
private const val SEED = 20261221
private const val NanosPerSecond = 1_000_000_000.0
private const val DissolveChance = 0.18f
private const val DissolveFadeLength = 0.16f

private class Flake(
    val x: Float,
    val offset: Float,
    val speed: Float,
    val radiusDp: Float,
    val alpha: Float,
    val sway: Float,
    val phase: Float,
    val swayDp: Float,
)

/** Один Canvas на весь экран: анимация обновляет только слой рисования, не пересобирая UI. */
@Composable
internal fun Snowfall(modifier: Modifier = Modifier) {
    val flakes = remember {
        val random = Random(SEED)
        List(FlakeCount) {
            val depth = random.nextFloat()
            Flake(
                x = random.nextFloat(),
                offset = random.nextFloat(),
                speed = 0.035f + depth * 0.105f,
                radiusDp = 1.1f + depth * 2.5f,
                alpha = 0.13f + depth * 0.38f,
                sway = 0.35f + random.nextFloat() * 0.85f,
                phase = random.nextFloat() * 6.28f,
                swayDp = 4f + depth * 14f + random.nextFloat() * 4f,
            )
        }
    }
    val snowflake = remember { snowflakePath() }
    val stroke = remember { Stroke(width = 0.2f, cap = StrokeCap.Round) }
    val nanos = remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        var firstFrame: Long? = null
        while (true) {
            withFrameNanos { frame ->
                val start = firstFrame ?: frame.also { firstFrame = it }
                nanos.longValue = frame - start
            }
        }
    }

    Canvas(modifier.fillMaxSize()) {
        val time = nanos.longValue / NanosPerSecond
        flakes.forEachIndexed { index, flake ->
            val radius = flake.radiusDp.dp.toPx()
            val travelled = flake.offset + time * flake.speed
            val progress = (travelled % 1.0).toFloat()
            val y = progress * (size.height + radius * 4f) - radius * 2f
            val x = flake.x * size.width +
                sin(time * flake.sway + flake.phase).toFloat() * flake.swayDp.dp.toPx()
            val alpha = flake.alpha * dissolveFactor(index, travelled.toInt(), progress)

            if (alpha > 0f) {
                withTransform({
                    translate(x, y)
                    scale(radius, radius, pivot = Offset.Zero)
                }) {
                    drawCircle(
                        color = Color.White,
                        radius = 1.7f,
                        center = Offset.Zero,
                        alpha = alpha * 0.11f,
                    )
                    drawPath(snowflake, Color.White, alpha = alpha, style = stroke)
                    drawCircle(
                        color = Color.White,
                        radius = 0.13f,
                        center = Offset.Zero,
                        alpha = alpha * 0.8f,
                    )
                }
            }
        }
    }
}

/** Шестилучевая снежинка с короткими ответвлениями, нормализованная для всех размеров. */
private fun snowflakePath(): Path = Path().apply {
    repeat(3) { arm ->
        val angle = arm * Math.PI / 3.0
        val axisX = cos(angle).toFloat()
        val axisY = sin(angle).toFloat()
        val normalX = -axisY
        val normalY = axisX

        moveTo(-axisX, -axisY)
        lineTo(axisX, axisY)

        listOf(-1f, 1f).forEach { direction ->
            val originX = axisX * 0.55f * direction
            val originY = axisY * 0.55f * direction
            listOf(-1f, 1f).forEach { side ->
                moveTo(originX, originY)
                lineTo(
                    axisX * 0.32f * direction + normalX * 0.2f * side,
                    axisY * 0.32f * direction + normalY * 0.2f * side,
                )
            }
        }
    }
}

private fun dissolveFactor(flakeIndex: Int, fallIndex: Int, progress: Float): Float {
    val hash = (flakeIndex * 73856093) xor (fallIndex * 19349663)
    val chance = (hash and 0xFFFF) / 65535f
    if (chance >= DissolveChance) return 1f
    val endsAt = 0.4f + ((hash ushr 16) and 0xFFFF) / 65535f * 0.48f
    val start = endsAt - DissolveFadeLength
    return (1f - (progress - start) / DissolveFadeLength).coerceIn(0f, 1f)
}

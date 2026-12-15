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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random
import java.util.concurrent.atomic.AtomicLong

private const val FlakeCount = 76
private const val NanosPerSecond = 1_000_000_000f
private const val MaxFrameDeltaSeconds = 0.05f
private const val TwoPi = (2.0 * PI).toFloat()

/**
 * Частица хранит только параметры своего слоя и текущую позицию. Все объекты создаются один раз:
 * в кадре нет генерации снежинок, списков, путей или пересоздания модели частиц.
 */
private class Flake(
    var x: Float,
    var y: Float,
    val speed: Float,
    val radiusPx: Float,
    val alpha: Float,
    val wind: Float,
    val swayAmplitudePx: Float,
    val swayFrequency: Float,
    val phase: Float,
    val depth: Float,
)

@Composable
internal fun Snowfall(modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val flakes = remember(density) {
        val random = Random(0x51A0F)
        Array(FlakeCount) {
            val depth = random.nextFloat()
            Flake(
                x = random.nextFloat(),
                y = random.nextFloat(),
                speed = 0.055f + depth * 0.105f,
                radiusPx = with(density) { (0.65f + depth * 1.75f).dp.toPx() },
                alpha = 0.24f + depth * 0.48f,
                wind = (random.nextFloat() - 0.5f) * (0.018f + depth * 0.035f),
                swayAmplitudePx = with(density) { (2f + depth * 13f).dp.toPx() },
                swayFrequency = 0.45f + random.nextFloat() * 0.7f,
                phase = random.nextFloat() * TwoPi,
                depth = depth,
            )
        }
    }
    // State читается в draw-блоке Canvas, поэтому кадры инвалидируют только отрисовку,
    // а не всю Compose-композицию.
    val frameNanos = remember { mutableLongStateOf(0L) }
    val previousFrameNanos = remember { AtomicLong(0L) }
    LaunchedEffect(Unit) {
        while (true) {
            frameNanos.longValue = withFrameNanos { it }
        }
    }

    Canvas(modifier.fillMaxSize()) {
        val now = frameNanos.longValue
        val previous = previousFrameNanos.getAndSet(now)
        val delta = if (previous == 0L) 0f else {
            ((now - previous) / NanosPerSecond).coerceIn(0f, MaxFrameDeltaSeconds)
        }
        val elapsed = now / NanosPerSecond
        val width = size.width
        val height = size.height

        for (flake in flakes) {
            flake.y += flake.speed * delta
            flake.x += flake.wind * delta
            if (flake.y > 1.08f) {
                flake.y = -0.06f
                flake.x = (flake.x + 0.618034f) % 1f
            }
            if (flake.x < -0.08f) flake.x += 1.16f
            if (flake.x > 1.08f) flake.x -= 1.16f

            // Два медленных колебания вместо резкого хаотичного дрожания: лёгкий боковой ветер.
            val drift = sin(elapsed * flake.swayFrequency + flake.phase) * flake.swayAmplitudePx
            val secondaryDrift = sin(elapsed * 0.23f + flake.phase * 1.7f) *
                flake.swayAmplitudePx * 0.22f
            val x = flake.x * width + drift + secondaryDrift
            val y = flake.y * height
            val fadeIn = (flake.y / 0.12f).coerceIn(0f, 1f)
            val fadeOut = ((1.08f - flake.y) / 0.12f).coerceIn(0f, 1f)
            val alpha = flake.alpha * fadeIn * fadeOut

            if (alpha > 0.008f) {
                drawCircle(
                    color = Color.White.copy(alpha = alpha),
                    radius = flake.radiusPx,
                    center = Offset(x, y),
                )
                // Ближние хлопья слегка вытягиваются по ветру, дальние остаются мягкими точками.
                if (flake.depth > 0.72f) {
                    val streak = flake.radiusPx * (1.1f + flake.depth)
                    drawLine(
                        color = Color.White.copy(alpha = alpha * 0.28f),
                        start = Offset(x - streak * 0.22f, y - streak * 0.5f),
                        end = Offset(x + streak * 0.22f, y + streak * 0.5f),
                        strokeWidth = (flake.radiusPx * 0.35f).coerceAtLeast(0.5f),
                    )
                }
            }
        }
    }
}

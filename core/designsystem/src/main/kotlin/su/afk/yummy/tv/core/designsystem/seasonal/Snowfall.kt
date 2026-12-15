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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

private const val FlakeCount = 112
private const val NanosPerSecond = 1_000_000_000f
private const val MaxFrameDeltaSeconds = 0.032f
private const val TwoPi = (2.0 * PI).toFloat()

/**
 * Лёгкая модель частиц по мотивам Telegram SnowflakesEffect:
 * индивидуальные скорость/ветер/время жизни/прозрачность и повторное использование объектов.
 * Все частицы создаются один раз; в цикле кадра нет аллокаций коллекций или геометрии.
 */
private class Flake(
    var x: Float,
    var y: Float,
    var age: Float,
    val lifetime: Float,
    val speed: Float,
    val radiusPx: Float,
    val alpha: Float,
    val wind: Float,
    var horizontalVelocity: Float,
    val swayAmplitudePx: Float,
    val swayFrequency: Float,
    val phase: Float,
    val depth: Float,
)

@Composable
internal fun Snowfall(modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val random = remember { Random(0x51A0F) }
    val flakes = remember(density) {
        Array(FlakeCount) {
            val depth = random.nextFloat()
            val speed = 0.045f + depth * 0.14f
            val initialY = random.nextFloat()
            // Время жизни рассчитано по вертикальной скорости: частица не телепортируется
            // посреди экрана, а успевает естественно выйти за нижнюю границу.
            val lifetime = 1.16f / speed + 2f
            val age = initialY / speed
            Flake(
                x = random.nextFloat(),
                y = initialY,
                age = age,
                lifetime = lifetime,
                speed = speed,
                radiusPx = with(density) { (0.55f + depth * 1.9f).dp.toPx() },
                alpha = 0.16f + depth * 0.62f,
                wind = (random.nextFloat() - 0.5f) * (0.006f + depth * 0.012f),
                horizontalVelocity = (random.nextFloat() - 0.5f) * (0.006f + depth * 0.012f),
                swayAmplitudePx = with(density) { (1.2f + depth * 3.2f).dp.toPx() },
                swayFrequency = 0.12f + random.nextFloat() * 0.22f,
                phase = random.nextFloat() * TwoPi,
                depth = depth,
            )
        }
    }

    // State читается только Canvas draw-блоком: кадры не запускают повторную композицию экрана.
    val frameNanos = remember { mutableLongStateOf(0L) }
    val previousFrameNanos = remember { AtomicLong(0L) }
    LaunchedEffect(Unit) {
        while (true) frameNanos.longValue = withFrameNanos { it }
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
        // Ветер меняется медленно; частицы имеют инерцию и не разворачиваются мгновенно.
        val windGust = sin(elapsed * 0.055f) * 0.0035f +
            sin(elapsed * 0.021f + 1.4f) * 0.002f

        for (flake in flakes) {
            flake.age += delta
            if (flake.age >= flake.lifetime || flake.y > 1.08f) {
                // Повторно используем ту же частицу: плавное появление сверху без скачка в поле зрения.
                flake.age = 0f
                flake.y = -0.04f
                flake.x = (flake.x + 0.618034f) % 1f
            }

            // Падение с небольшой инерцией ветра и медленным боковым покачиванием.
            flake.y += flake.speed * delta
            val targetWind = flake.wind + windGust * (0.35f + flake.depth)
            val windResponse = (1f - exp(-delta / 2.8f))
            flake.horizontalVelocity += (targetWind - flake.horizontalVelocity) * windResponse
            flake.x += flake.horizontalVelocity * delta
            if (flake.x < -0.08f) flake.x += 1.16f
            if (flake.x > 1.08f) flake.x -= 1.16f

            val sway = sin(elapsed * flake.swayFrequency + flake.phase) * flake.swayAmplitudePx
            val x = flake.x * width + sway
            val y = flake.y * height
            val lifeProgress = (flake.age / flake.lifetime).coerceIn(0f, 1f)
            val fadeIn = (lifeProgress / 0.12f).coerceIn(0f, 1f)
            val fadeOut = ((1f - lifeProgress) / 0.16f).coerceIn(0f, 1f)
            val edgeFade = (flake.y / 0.09f).coerceIn(0f, 1f)
            val alpha = flake.alpha * minOf(fadeIn, edgeFade) * fadeOut

            if (alpha <= 0.008f) continue
            val center = Offset(x, y)
            val radius = flake.radiusPx
            val color = Color.White.copy(alpha = alpha)

            when {
                flake.depth < 0.38f -> {
                    // Дальние хлопья: маленькие мягкие точки с низкой контрастностью.
                    drawCircle(color.copy(alpha = alpha * 0.68f), radius * 0.72f, center)
                }
                flake.depth < 0.78f -> {
                    drawCircle(color, radius, center)
                    drawLine(
                        color.copy(alpha = alpha * 0.22f),
                        Offset(x, y - radius * 1.2f),
                        Offset(x + radius * 0.18f, y + radius * 1.2f),
                        strokeWidth = (radius * 0.28f).coerceAtLeast(0.45f),
                    )
                }
                else -> {
                    // Ближние снежинки — тонкие шестилучевые кристаллы, слегка вращающиеся в потоке.
                    drawCircle(color.copy(alpha = alpha * 0.18f), radius * 1.8f, center)
                    rotate(degrees = (elapsed * (12f + flake.depth * 18f) + flake.phase * 57.3f) % 360f, pivot = center) {
                        val stroke = (radius * 0.24f).coerceAtLeast(0.55f)
                        for (arm in 0..2) {
                            rotate(degrees = arm * 60f, pivot = center) {
                                drawLine(color, Offset(x - radius, y), Offset(x + radius, y), strokeWidth = stroke)
                                val branchX = radius * 0.42f
                                val branchY = radius * 0.34f
                                drawLine(color, Offset(x - branchX, y), Offset(x - radius * 0.76f, y - branchY), strokeWidth = stroke)
                                drawLine(color, Offset(x + branchX, y), Offset(x + radius * 0.76f, y + branchY), strokeWidth = stroke)
                            }
                        }
                    }
                }
            }
        }
    }
}

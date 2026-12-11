package dev.ghostbyte.nowandagain.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.ghostbyte.nowandagain.ui.theme.LocalStatusColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private enum class ParticleType { Dot, Line }

private data class Particle(
    val type: ParticleType,
    val angle: Double,
    val maxDistancePx: Float,
    val radiusPx: Float,
    val lengthPx: Float,
    val color: Color,
    val speedMultiplier: Float,
)

@Composable
fun ParticleBurstBox(
    trigger: Int,
    modifier: Modifier = Modifier,
    burstRadius: Dp = 75.dp,
    colors: List<Color> = emptyList(),
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val progress = remember { Animatable(0f) }

    val successColor = LocalStatusColors.current.success
    val primaryColor = MaterialTheme.colorScheme.primary
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface

    val particleColors = remember(colors, successColor, primaryColor, onSurfaceColor) {
        colors.ifEmpty {
            listOf(
                successColor,
                successColor.copy(alpha = 0.85f),
                primaryColor,
                onSurfaceColor.copy(alpha = 0.7f),
            )
        }
    }

    val maxDistancePx = with(density) { burstRadius.toPx() }
    val minRadiusPx = with(density) { 2.5.dp.toPx() }
    val maxRadiusPx = with(density) { 5.dp.toPx() }
    val lineLengthPx = with(density) { 8.dp.toPx() }

    val particles = remember(particleColors, maxDistancePx) {
        val count = 24
        List(count) { index ->
            val baseAngle = (2 * PI / count) * index
            val jitter = (Random.nextDouble() - 0.5) * (PI / count)
            val angle = baseAngle + jitter
            val isLine = index % 3 == 0
            Particle(
                type = if (isLine) ParticleType.Line else ParticleType.Dot,
                angle = angle,
                maxDistancePx = maxDistancePx * (0.65f + Random.nextFloat() * 0.35f),
                radiusPx = minRadiusPx + Random.nextFloat() * (maxRadiusPx - minRadiusPx),
                lengthPx = lineLengthPx * (0.8f + Random.nextFloat() * 0.4f),
                color = particleColors[index % particleColors.size],
                speedMultiplier = 0.75f + Random.nextFloat() * 0.5f,
            )
        }
    }

    LaunchedEffect(trigger) {
        if (trigger > 0) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            )
        }
    }

    Box(
        modifier = modifier.drawWithContent {
            drawContent()
            val p = progress.value
            if (p in 0.01f..0.99f) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val alpha = (1f - p * 1.1f).coerceIn(0f, 1f)

                particles.forEach { (type, angle, maxDistance, radius, length, color, speed) ->
                    val dist = maxDistance * p * speed
                    val cosA = cos(angle).toFloat()
                    val sinA = sin(angle).toFloat()
                    val x = center.x + cosA * dist
                    val y = center.y + sinA * dist
                    val drawColor = color.copy(alpha = color.alpha * alpha)

                    when (type) {
                        ParticleType.Dot -> {
                            val r = radius * (1f - p * 0.3f)
                            drawCircle(
                                color = drawColor,
                                radius = r,
                                center = Offset(x, y),
                            )
                        }

                        ParticleType.Line -> {
                            val l = length * (1f - p * 0.2f)
                            val startX = x - cosA * (l / 2f)
                            val startY = y - sinA * (l / 2f)
                            val endX = x + cosA * (l / 2f)
                            val endY = y + sinA * (l / 2f)
                            drawLine(
                                color = drawColor,
                                start = Offset(startX, startY),
                                end = Offset(endX, endY),
                                strokeWidth = radius * 1.2f,
                                cap = StrokeCap.Round,
                            )
                        }
                    }
                }
            }
        },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

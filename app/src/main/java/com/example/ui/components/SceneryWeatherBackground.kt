package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.model.AnimationLevel
import com.example.model.GraphicsQuality
import com.example.model.ThemeMode
import com.example.model.WeatherEnvironment
import com.example.ui.theme.LocalAppPreferences
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class WeatherParticle(
    val xSeed: Float,
    val ySeed: Float,
    val speed: Float,
    val size: Float,
    val drift: Float,
    val colorIndex: Int
)

@Composable
fun SceneryWeatherBackground(
    modifier: Modifier = Modifier
) {
    val prefs = LocalAppPreferences.current
    val env = prefs.weatherEnvironment
    val isDark = when (prefs.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    if (env == WeatherEnvironment.OFF) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        )
        return
    }

    val particleCount = when {
        prefs.animationLevel == AnimationLevel.OFF -> 0
        prefs.batterySaver || prefs.graphicsQuality == GraphicsQuality.ECO -> 12
        prefs.graphicsQuality == GraphicsQuality.MEDIUM -> 22
        else -> 34
    }

    val particles = remember(particleCount) {
        List(particleCount) { idx ->
            val s1 = ((idx * 37 + 13) % 100) / 100f
            val s2 = ((idx * 73 + 29) % 100) / 100f
            WeatherParticle(
                xSeed = s1,
                ySeed = s2,
                speed = 0.55f + ((idx % 5) * 0.14f),
                size = 5f + ((idx % 4) * 3f),
                drift = ((idx % 3) - 1) * 0.25f,
                colorIndex = idx % 4
            )
        }
    }

    val phase = if (prefs.animationLevel == AnimationLevel.OFF) {
        0.25f
    } else {
        val transition = rememberInfiniteTransition(label = "weather_phase")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 14_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "phase_val"
        ).value
    }

    val skyColors = remember(env, isDark) {
        when (env) {
            WeatherEnvironment.LEAVES -> if (isDark) {
                listOf(Color(0xFF0A1929), Color(0xFF0F291E), Color(0xFF0B1F16))
            } else {
                listOf(Color(0xFFE0F2FE), Color(0xFFECFDF5), Color(0xFFD1FAE5))
            }
            WeatherEnvironment.SUNSHINE -> if (isDark) {
                listOf(Color(0xFF1E1B4B), Color(0xFF312E81), Color(0xFF064E3B))
            } else {
                listOf(Color(0xFFFEF9C3), Color(0xFFECFEFF), Color(0xFFD1FAE5))
            }
            WeatherEnvironment.RAIN -> if (isDark) {
                listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF0F2922))
            } else {
                listOf(Color(0xFFCBD5E1), Color(0xFFE2E8F0), Color(0xFFD1FAE5))
            }
            WeatherEnvironment.SNOW -> if (isDark) {
                listOf(Color(0xFF0B132B), Color(0xFF1C2541), Color(0xFF1E293B))
            } else {
                listOf(Color(0xFFE0F2FE), Color(0xFFF1F5F9), Color(0xFFFFFFFF))
            }
            WeatherEnvironment.MOONLIGHT -> listOf(
                Color(0xFF050816),
                Color(0xFF0F172A),
                Color(0xFF172554)
            )
            WeatherEnvironment.OFF -> listOf(Color.Transparent, Color.Transparent)
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(colors = skyColors),
            size = size
        )

        val w = size.width
        val h = size.height

        // Scenery Meadow / Mountain Silhouettes
        val backHillColor = when (env) {
            WeatherEnvironment.MOONLIGHT -> Color(0xFF0F1E3A).copy(alpha = 0.72f)
            WeatherEnvironment.SNOW -> if (isDark) Color(0xFF334155) else Color(0xFFCBD5E1).copy(alpha = 0.65f)
            else -> if (isDark) Color(0xFF064E3B).copy(alpha = 0.55f) else Color(0xFF6EE7B7).copy(alpha = 0.42f)
        }
        val frontHillColor = when (env) {
            WeatherEnvironment.MOONLIGHT -> Color(0xFF091326).copy(alpha = 0.85f)
            WeatherEnvironment.SNOW -> if (isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0).copy(alpha = 0.85f)
            else -> if (isDark) Color(0xFF022C22).copy(alpha = 0.68f) else Color(0xFF34D399).copy(alpha = 0.30f)
        }

        val backHill = Path().apply {
            moveTo(0f, h * 0.78f)
            quadraticTo(w * 0.25f, h * 0.69f, w * 0.55f, h * 0.76f)
            quadraticTo(w * 0.82f, h * 0.82f, w, h * 0.72f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(backHill, color = backHillColor)

        val frontHill = Path().apply {
            moveTo(0f, h * 0.86f)
            quadraticTo(w * 0.38f, h * 0.79f, w * 0.72f, h * 0.87f)
            quadraticTo(w * 0.88f, h * 0.90f, w, h * 0.84f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(frontHill, color = frontHillColor)

        // Environment Specific Celestial & Particle Effects
        when (env) {
            WeatherEnvironment.SUNSHINE -> {
                val sunCenter = Offset(w * 0.84f, h * 0.14f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFDE047).copy(alpha = 0.65f), Color.Transparent),
                        center = sunCenter,
                        radius = w * 0.34f
                    ),
                    center = sunCenter,
                    radius = w * 0.34f
                )
                drawCircle(
                    color = Color(0xFFFACC15).copy(alpha = 0.85f),
                    radius = 28f,
                    center = sunCenter
                )
                particles.forEach { p ->
                    val y = ((p.ySeed + phase * p.speed) % 1f) * h
                    val x = (p.xSeed * w + sin((phase * 2 * PI + p.xSeed * 6).toDouble()).toFloat() * 24f)
                    drawCircle(
                        color = Color(0xFFFDE047).copy(alpha = 0.35f),
                        radius = p.size * 0.6f,
                        center = Offset(x, y)
                    )
                }
            }

            WeatherEnvironment.LEAVES -> {
                val leafColors = listOf(
                    Color(0xFF10B981),
                    Color(0xFFF59E0B),
                    Color(0xFFEA580C),
                    Color(0xFF059669)
                )
                particles.forEachIndexed { idx, p ->
                    val progress = (p.ySeed + phase * p.speed) % 1f
                    val fromLeftCorner = idx % 2 == 0
                    val baseX = if (fromLeftCorner) p.xSeed * w * 0.55f else w - (p.xSeed * w * 0.55f)
                    val sway = sin((progress * 4 * PI + idx).toDouble()).toFloat() * 34f
                    val x = (baseX + sway + progress * (if (fromLeftCorner) 60f else -60f)).coerceIn(0f, w)
                    val y = progress * h
                    rotate(degrees = progress * 240f + idx * 35f, pivot = Offset(x, y)) {
                        drawOval(
                            color = leafColors[p.colorIndex].copy(alpha = 0.42f),
                            topLeft = Offset(x - p.size, y - p.size * 0.5f),
                            size = Size(p.size * 2f, p.size)
                        )
                    }
                }
            }

            WeatherEnvironment.RAIN -> {
                // Soft clouds at top
                val cloudColor = if (isDark) Color(0xFF475569).copy(alpha = 0.38f) else Color.White.copy(alpha = 0.6f)
                val drift = sin((phase * 2 * PI).toDouble()).toFloat() * 18f
                drawCircle(cloudColor, radius = 58f, center = Offset(w * 0.22f + drift, h * 0.11f))
                drawCircle(cloudColor, radius = 70f, center = Offset(w * 0.32f + drift, h * 0.10f))
                drawCircle(cloudColor, radius = 56f, center = Offset(w * 0.72f - drift, h * 0.13f))
                drawCircle(cloudColor, radius = 64f, center = Offset(w * 0.82f - drift, h * 0.12f))

                particles.forEach { p ->
                    val y = ((p.ySeed + phase * p.speed * 2.4f) % 1f) * h
                    val x = (p.xSeed * w + phase * 80f) % w
                    drawLine(
                        color = Color(0xFF60A5FA).copy(alpha = 0.42f),
                        start = Offset(x, y),
                        end = Offset(x - 6f, y + p.size * 2.2f),
                        strokeWidth = 2.2f
                    )
                }
            }

            WeatherEnvironment.SNOW -> {
                particles.forEachIndexed { idx, p ->
                    val progress = (p.ySeed + phase * p.speed * 0.85f) % 1f
                    val x = (p.xSeed * w + cos((progress * 3 * PI + idx).toDouble()).toFloat() * 20f)
                    val y = progress * h
                    drawCircle(
                        color = Color.White.copy(alpha = if (isDark) 0.55f else 0.82f),
                        radius = p.size * 0.55f,
                        center = Offset(x, y)
                    )
                }
            }

            WeatherEnvironment.MOONLIGHT -> {
                val moonPos = Offset(w * 0.18f, h * 0.14f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFEF08A).copy(alpha = 0.35f), Color.Transparent),
                        center = moonPos,
                        radius = 140f
                    ),
                    center = moonPos,
                    radius = 140f
                )
                drawCircle(
                    color = Color(0xFFFEF9C3),
                    radius = 28f,
                    center = moonPos
                )
                particles.forEachIndexed { idx, p ->
                    val twinkle = 0.25f + 0.55f * ((sin((phase * 6 * PI + idx).toDouble()).toFloat() + 1f) / 2f)
                    drawCircle(
                        color = Color(0xFFE0F2FE).copy(alpha = twinkle),
                        radius = (p.size * 0.28f).coerceAtLeast(1.8f),
                        center = Offset(p.xSeed * w, p.ySeed * h * 0.65f)
                    )
                }
            }

            WeatherEnvironment.OFF -> Unit
        }
    }
}

@Composable
fun CelebrationConfettiOverlay(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    val prefs = LocalAppPreferences.current
    if (!visible || prefs.animationLevel == AnimationLevel.OFF) return

    val transition = rememberInfiniteTransition(label = "confetti")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confetti_p"
    )

    val colors = remember {
        listOf(
            Color(0xFFF59E0B),
            Color(0xFF10B981),
            Color(0xFF3B82F6),
            Color(0xFFEC4899),
            Color(0xFFFDE047)
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height * 0.25f)
        // Golden celebration rays
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x55FDE047), Color.Transparent),
                center = center,
                radius = size.width * 0.65f
            ),
            center = center,
            radius = size.width * 0.65f
        )

        repeat(28) { idx ->
            val angle = (idx / 28f) * (2f * PI.toFloat())
            val dist = (0.1f + progress * 0.85f) * (size.minDimension * 0.65f)
            val x = center.x + cos(angle) * dist
            val y = center.y + sin(angle) * dist + progress * 160f
            rotate(degrees = progress * 360f + idx * 25f, pivot = Offset(x, y)) {
                drawRect(
                    color = colors[idx % colors.size].copy(alpha = (1f - progress).coerceIn(0f, 1f)),
                    topLeft = Offset(x - 6f, y - 4f),
                    size = Size(12f, 8f)
                )
            }
        }
    }
}

package com.laura.launcher.feature.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.laura.launcher.core.data.weather.WeatherState
import com.laura.launcher.core.designsystem.theme.LocalMotionConfig
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import kotlin.math.cos
import kotlin.math.sin

/**
 * Option 3: Kinetic Glyph Weather Ring (28-dot dial + red rain arc + tap to cycle metrics).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GlyphWeatherRing(
    weather: WeatherState,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    var mode by remember { mutableIntStateOf(0) } // 0: Temp, 1: Rain%, 2: Wind

    val windDuration = (6500 - (weather.windKmh.coerceIn(0, 60) * 70)).coerceAtLeast(1400)
    val rotationAngle = if (motion.isOff) {
        0f
    } else {
        val inf = rememberInfiniteTransition(label = "glyph_weather")
        val v by inf.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(motion.scaledMs(windDuration), easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "glyph_rot",
        )
        v
    }

    val pulse = if (motion.isOff) {
        1f
    } else {
        val inf = rememberInfiniteTransition(label = "glyph_pulse")
        val v by inf.animateFloat(
            initialValue = 0.55f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(motion.scaledMs(1600)),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "glyph_p",
        )
        v
    }

    Box(
        modifier = modifier
            .size(54.dp)
            .combinedClickable(
                onClick = { mode = (mode + 1) % 3 },
                onLongClick = onRefresh,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(54.dp)) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val ringRadius = size.minDimension * 0.43f
            val dots = 28

            for (i in 0 until dots) {
                val deg = (i * (360f / dots)) + rotationAngle
                val rad = Math.toRadians(deg.toDouble())
                val x = cx + (ringRadius * cos(rad)).toFloat()
                val y = cy + (ringRadius * sin(rad)).toFloat()
                val active = i % 2 == 0 || pulse > 0.78f
                drawCircle(
                    color = if (active) palette.textSecondary else palette.textTertiary.copy(alpha = 0.4f),
                    radius = if (i % 7 == 0) 1.5.dp.toPx() else 1.0.dp.toPx(),
                    center = Offset(x, y),
                )
            }

            // Red #D71921 arc for rain probability
            val sweep = (weather.rainProbPct.coerceIn(6, 100) / 100f) * 360f
            drawArc(
                color = palette.accentRed,
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(cx - ringRadius, cy - ringRadius),
                size = Size(ringRadius * 2f, ringRadius * 2f),
                style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round),
            )
        }

        AnimatedContent(
            targetState = mode,
            transitionSpec = {
                fadeIn(motion.tweenSpec(140)) togetherWith fadeOut(motion.tweenSpec(100))
            },
            label = "weather_mode",
        ) { m ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                when (m) {
                    0 -> {
                        Text(
                            text = "${weather.tempC}°",
                            color = palette.textPrimary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    1 -> {
                        Text(
                            text = "${weather.rainProbPct}%",
                            color = palette.accentRed,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "LLUV",
                            color = palette.textSecondary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 7.sp,
                        )
                    }
                    else -> {
                        Text(
                            text = "${weather.windKmh}",
                            color = palette.textPrimary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "KM/H",
                            color = palette.textSecondary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 7.sp,
                        )
                    }
                }
            }
        }
    }
}

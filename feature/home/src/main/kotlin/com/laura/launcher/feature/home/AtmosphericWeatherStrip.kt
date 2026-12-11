package com.laura.launcher.feature.home

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.laura.launcher.core.data.weather.WeatherState
import com.laura.launcher.core.designsystem.theme.LocalMotionConfig
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import kotlin.math.cos
import kotlin.math.sin

/**
 * Option 1: Matriz Atmosférica — cardless dot-matrix particle weather strip integrated below the clock.
 */
@Composable
fun AtmosphericWeatherStrip(
    weather: WeatherState,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current

    val tick = if (motion.isOff) {
        0f
    } else {
        val inf = rememberInfiniteTransition(label = "atmos_weather")
        val v by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(motion.scaledMs(1600), easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "atmos_tick",
        )
        v
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onRefresh() },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "${weather.tempC}°",
                        color = palette.textPrimary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 22.sp,
                    )
                    Text(
                        text = weather.conditionLabel,
                        color = palette.accentRed,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        letterSpacing = 1.2.sp,
                        modifier = Modifier.padding(bottom = 3.dp),
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "VIENTO ${weather.windKmh} KM/H · HUM ${weather.humidityPct}% · LLUV ${weather.rainProbPct}%",
                    color = palette.textSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    letterSpacing = 1.sp,
                )
            }

            // Dot-matrix animated particle field
            Canvas(modifier = Modifier.size(width = 76.dp, height = 36.dp)) {
                when (weather.conditionLabel) {
                    "DESPEJADO" -> {
                        val cx = size.width * 0.65f
                        val cy = size.height * 0.5f
                        val rOrbit = 12.dp.toPx()
                        val angleOffset = tick * 6.283f
                        for (i in 0 until 12) {
                            val a = (i / 12f) * 6.283f + angleOffset
                            drawCircle(
                                color = palette.textPrimary.copy(alpha = 0.85f),
                                radius = 1.6.dp.toPx(),
                                center = Offset(cx + cos(a) * rOrbit, cy + sin(a) * rOrbit),
                            )
                        }
                        drawCircle(
                            color = palette.accentRed,
                            radius = 4.2.dp.toPx(),
                            center = Offset(cx, cy),
                        )
                    }
                    "LLUVIA", "TORMENTA", "NIEVE" -> {
                        val isStorm = weather.conditionLabel == "TORMENTA"
                        for (i in 0 until 14) {
                            val x = (8.dp.toPx()) + i * 4.8.dp.toPx()
                            val phase = (tick + (i % 5) * 0.2f) % 1f
                            val y = phase * size.height
                            val alpha = sin(phase * Math.PI).toFloat().coerceIn(0f, 1f)
                            val isSpark = isStorm && i % 4 == 0 && phase > 0.45f && phase < 0.7f
                            drawCircle(
                                color = (if (isSpark) palette.accentRed else palette.textPrimary).copy(alpha = alpha),
                                radius = if (isSpark) 2.4.dp.toPx() else 1.5.dp.toPx(),
                                center = Offset(x, y),
                            )
                        }
                    }
                    else -> {
                        // Nublado / Niebla / Variable: drifting dot cluster
                        for (i in 0 until 10) {
                            val baseX = 14.dp.toPx() + (i % 5) * 11.dp.toPx()
                            val drift = sin((tick * 6.283f) + i) * 3.dp.toPx()
                            val y = (if (i < 5) 12.dp else 23.dp).toPx()
                            drawCircle(
                                color = if (i == 7) palette.accentRed else palette.textSecondary,
                                radius = if (i % 3 == 0) 2.2.dp.toPx() else 1.6.dp.toPx(),
                                center = Offset(baseX + drift, y),
                            )
                        }
                    }
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = palette.border)
    }
}

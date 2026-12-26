package com.laura.launcher.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.laura.launcher.core.designsystem.theme.LocalMotionConfig
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sin

enum class AtmosphericCondition {
    PURE_OLED,
    RAIN,
    WIND,
    SUNSET,
    CLEAR,
}

/**
 * Nothing OS dot-grid surface with subtle top-to-bottom fade, circular reveal on theme change,
 * optional touch ripple, and weather/time-reactive atmospheric dot-matrix layer.
 */
@Composable
fun DotGridSurface(
    themeKey: Any = Unit,
    atmosphericCondition: AtmosphericCondition = AtmosphericCondition.PURE_OLED,
    modifier: Modifier = Modifier,
    spacing: Dp = 16.dp,
    dotRadius: Dp = 0.95.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val scope = rememberCoroutineScope()
    val revealProgress = remember { Animatable(1f) }
    val touchRippleProgress = remember { Animatable(1f) }
    var touchRippleOrigin by remember { mutableStateOf(Offset.Zero) }

    val activeAtmosphere = if (motion.isOff || !motion.atmosphericDotGridEnabled) {
        AtmosphericCondition.PURE_OLED
    } else {
        atmosphericCondition
    }

    val atmosPhase = if (activeAtmosphere != AtmosphericCondition.PURE_OLED) {
        val transition = rememberInfiniteTransition(label = "dot_grid_atmosphere")
        val durationMs = when (activeAtmosphere) {
            AtmosphericCondition.RAIN -> 2400
            AtmosphericCondition.WIND -> 3200
            AtmosphericCondition.SUNSET -> 5200
            AtmosphericCondition.CLEAR -> 6000
            AtmosphericCondition.PURE_OLED -> 1000
        }
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = durationMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "atmos_phase",
        )
        anim
    } else {
        0f
    }

    LaunchedEffect(themeKey) {
        if (!motion.isOff) {
            revealProgress.snapTo(0f)
            revealProgress.animateTo(1f, motion.tweenSpec(460))
        } else {
            revealProgress.snapTo(1f)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .pointerInput(motion.dotGridRippleEnabled, motion.isOff) {
                if (motion.dotGridRippleEnabled && !motion.isOff) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val down = event.changes.firstOrNull { it.changedToDownIgnoreConsumed() }
                            if (down != null) {
                                touchRippleOrigin = down.position
                                scope.launch {
                                    touchRippleProgress.snapTo(0f)
                                    touchRippleProgress.animateTo(1f, motion.tweenSpec(520))
                                }
                            }
                        }
                    }
                }
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = spacing.toPx()
            val radius = dotRadius.toPx()
            val fadeLimitY = size.height * 0.42f
            val cols = (size.width / step).toInt() + 1
            val rows = (fadeLimitY / step).toInt() + 1

            // Adaptive OLED Chroma Mood backdrop (rendered subtly before the dot grid)
            if (motion.oledContrastVignetteEnabled && size.width > 0f && size.height > 0f) {
                when (motion.oledChromaMood) {
                    "ATARDECER_CMF" -> {
                        drawRect(
                            brush = Brush.radialGradient(
                                0f to Color(0xFFD71921).copy(alpha = if (palette.isDark) 0.18f else 0.10f),
                                0.45f to Color(0xFFF59E0B).copy(alpha = 0.06f),
                                1f to Color.Transparent,
                                center = Offset(size.width * 0.88f, size.height * 0.08f),
                                radius = (size.width * 0.95f).coerceAtLeast(1f),
                            ),
                        )
                    }
                    "CROMO_CLARO" -> {
                        drawRect(
                            brush = Brush.radialGradient(
                                0f to Color(0xFF94A3B8).copy(alpha = if (palette.isDark) 0.16f else 0.12f),
                                1f to Color.Transparent,
                                center = Offset(size.width * 0.12f, size.height * 0.10f),
                                radius = (size.width * 0.88f).coerceAtLeast(1f),
                            ),
                        )
                        drawRect(
                            brush = Brush.radialGradient(
                                0f to Color(0xFFCBD5E1).copy(alpha = if (palette.isDark) 0.08f else 0.06f),
                                1f to Color.Transparent,
                                center = Offset(size.width * 0.88f, size.height * 0.90f),
                                radius = (size.width * 0.78f).coerceAtLeast(1f),
                            ),
                        )
                    }
                    else -> Unit // "OLED_PURO": pure deep OLED ground
                }
            }

            // Subtle atmospheric background tint (preserves 100% text legibility)
            when (activeAtmosphere) {
                AtmosphericCondition.RAIN -> {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF38BDF8).copy(alpha = 0.08f),
                                Color.Transparent,
                            ),
                            startY = 0f,
                            endY = size.height * 0.48f,
                        ),
                    )
                }
                AtmosphericCondition.SUNSET -> {
                    val pulse = 0.11f + 0.04f * sin(atmosPhase * 2f * PI.toFloat())
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                palette.accentRed.copy(alpha = pulse),
                                Color(0xFFF59E0B).copy(alpha = 0.04f),
                                Color.Transparent,
                            ),
                            center = Offset(size.width * 0.84f, size.height * 0.10f),
                            radius = size.width * 0.85f,
                        ),
                    )
                }
                else -> Unit
            }

            for (r in 0..rows) {
                val y = r * step
                val fade = (1f - (y / fadeLimitY)).coerceIn(0f, 1f)
                if (fade <= 0.02f) continue
                val clearBreath = if (activeAtmosphere == AtmosphericCondition.CLEAR) {
                    0.85f + 0.25f * sin(atmosPhase * 2f * PI.toFloat())
                } else {
                    1f
                }
                val baseDotColor = palette.dotGrid.copy(alpha = (palette.dotGrid.alpha * fade * clearBreath).coerceIn(0f, 1f))
                for (c in 0..cols) {
                    val cx = c * step
                    when (activeAtmosphere) {
                        AtmosphericCondition.RAIN -> {
                            val isRainCol = (c * 37 + 11) % 5 == 0
                            if (isRainCol) {
                                val dropWave = ((r.toFloat() / rows.coerceAtLeast(1)) - atmosPhase + 1f) % 1f
                                val streak = if (dropWave < 0.22f) (1f - dropWave / 0.22f) else 0f
                                val dotColor = if (streak > 0.15f) {
                                    palette.textPrimary.copy(alpha = (0.14f + 0.26f * streak) * fade)
                                } else {
                                    baseDotColor
                                }
                                drawCircle(
                                    color = dotColor,
                                    radius = radius + (0.45.dp.toPx() * streak),
                                    center = Offset(cx, y),
                                )
                            } else {
                                drawCircle(color = baseDotColor, radius = radius, center = Offset(cx, y))
                            }
                        }
                        AtmosphericCondition.WIND -> {
                            val gust = (sin(c * 0.35f - atmosPhase * 2f * PI.toFloat()) + 1f) * 0.5f
                            val dotColor = palette.dotGrid.copy(
                                alpha = (palette.dotGrid.alpha * fade * (0.75f + 0.65f * gust)).coerceIn(0f, 0.55f),
                            )
                            drawCircle(
                                color = dotColor,
                                radius = radius + 0.25.dp.toPx() * gust,
                                center = Offset(cx, y),
                            )
                        }
                        AtmosphericCondition.SUNSET -> {
                            val horizonGlow = if (r < rows * 0.55f && c > cols * 0.45f) {
                                val breath = 0.5f + 0.5f * sin(atmosPhase * 2f * PI.toFloat() + c * 0.2f)
                                breath * 0.28f * fade
                            } else {
                                0f
                            }
                            val dotColor = if (horizonGlow > 0.05f) {
                                palette.accentRed.copy(alpha = (palette.dotGrid.alpha + horizonGlow).coerceIn(0f, 0.55f))
                            } else {
                                baseDotColor
                            }
                            drawCircle(color = dotColor, radius = radius, center = Offset(cx, y))
                        }
                        else -> {
                            drawCircle(
                                color = baseDotColor,
                                radius = radius,
                                center = Offset(cx, y),
                            )
                        }
                    }
                }
            }

            // Optional Propuesta 8: Touch-reactive Dot-Grid Ripple
            val tr = touchRippleProgress.value
            if (motion.dotGridRippleEnabled && !motion.isOff && tr < 0.99f) {
                val maxTouchR = 260.dp.toPx()
                val curR = maxTouchR * tr
                val band = 32.dp.toPx()
                val fadeOut = 1f - tr
                val minC = ((touchRippleOrigin.x - curR - band) / step).toInt().coerceAtLeast(0)
                val maxC = ((touchRippleOrigin.x + curR + band) / step).toInt().coerceAtMost(cols)
                val minR = ((touchRippleOrigin.y - curR - band) / step).toInt().coerceAtLeast(0)
                val maxR = ((touchRippleOrigin.y + curR + band) / step).toInt().coerceAtMost((size.height / step).toInt() + 1)
                for (r in minR..maxR) {
                    val py = r * step
                    for (c in minC..maxC) {
                        val px = c * step
                        val d = abs(hypot(px - touchRippleOrigin.x, py - touchRippleOrigin.y) - curR)
                        if (d < band) {
                            val intensity = (1f - d / band) * fadeOut
                            val dotColor = if (intensity > 0.55f) {
                                palette.accentRed.copy(alpha = intensity)
                            } else {
                                palette.textPrimary.copy(alpha = intensity * 0.75f)
                            }
                            drawCircle(
                                color = dotColor,
                                radius = radius + 1.4.dp.toPx() * intensity,
                                center = Offset(px, py),
                            )
                        }
                    }
                }
            }

            // Circular dot-grid reveal wave on theme/skin change
            val p = revealProgress.value
            if (p < 0.99f) {
                val origin = Offset(size.width * 0.88f, size.height * 0.08f)
                val maxR = hypot(size.width, size.height)
                drawCircle(
                    color = palette.accentRed.copy(alpha = (1f - p) * 0.45f),
                    radius = maxR * p,
                    center = origin,
                    style = Stroke(width = 2.dp.toPx()),
                )
            }

            // Propuesta C: Adaptive OLED Contrast Vignette + Top/Bottom HUD Scrim + Dot-Matrix Mask
            if (motion.oledContrastVignetteEnabled && size.width > 0f && size.height > 0f) {
                val intensity = motion.oledVignetteIntensity.coerceIn(0f, 1f)
                if (intensity > 0.01f) {
                    val vignetteBase = if (palette.isDark) Color.Black else Color(0xFF0A0A0C)
                    val edgeAlpha = (if (palette.isDark) 0.58f else 0.10f) * intensity
                    val scrimAlpha = (if (palette.isDark) 0.26f else 0.06f) * intensity
                    drawRect(
                        brush = Brush.radialGradient(
                            0f to Color.Transparent,
                            0.52f to Color.Transparent,
                            1f to vignetteBase.copy(alpha = edgeAlpha),
                            center = Offset(size.width * 0.5f, size.height * 0.46f),
                            radius = (hypot(size.width, size.height) * 0.58f).coerceAtLeast(1f),
                        ),
                    )
                    drawRect(
                        brush = Brush.verticalGradient(
                            0f to vignetteBase.copy(alpha = scrimAlpha),
                            0.22f to Color.Transparent,
                            0.76f to Color.Transparent,
                            1f to vignetteBase.copy(alpha = scrimAlpha),
                            startY = 0f,
                            endY = size.height,
                        ),
                    )
                }

                // Subtle contrast dot-matrix mask over top & bottom HUD reading zones
                if (motion.oledDotMaskEnabled) {
                    val maskDotRadius = 0.8.dp.toPx()
                    val baseMaskAlpha = if (palette.isDark) 0.075f else 0.055f
                    val topZoneH = size.height * 0.22f
                    val topRows = (topZoneH / step).toInt()
                    for (r in 0..topRows) {
                        val y = r * step
                        val zoneFade = (1f - (y / topZoneH)).coerceIn(0f, 1f)
                        if (zoneFade <= 0.05f) continue
                        val maskColor = palette.textPrimary.copy(alpha = baseMaskAlpha * zoneFade)
                        for (c in 0..cols) {
                            drawCircle(color = maskColor, radius = maskDotRadius, center = Offset(c * step, y))
                        }
                    }
                    val bottomStartY = size.height * 0.78f
                    val bottomZoneH = (size.height - bottomStartY).coerceAtLeast(1f)
                    val bottomStartRow = (bottomStartY / step).toInt().coerceAtLeast(0)
                    val bottomEndRow = (size.height / step).toInt() + 1
                    for (r in bottomStartRow..bottomEndRow) {
                        val y = r * step
                        val zoneFade = ((y - bottomStartY) / bottomZoneH).coerceIn(0f, 1f)
                        if (zoneFade <= 0.05f) continue
                        val maskColor = palette.textPrimary.copy(alpha = baseMaskAlpha * zoneFade)
                        for (c in 0..cols) {
                            drawCircle(color = maskColor, radius = maskDotRadius, center = Offset(c * step, y))
                        }
                    }
                }
            }
        }
        content()
    }
}

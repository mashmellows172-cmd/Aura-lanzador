package com.laura.launcher.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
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

private const val TWO_PI = (2.0 * PI).toFloat()

@Composable
private fun rememberAtmosphericPhaseState(
    activeAtmosphere: AtmosphericCondition,
): State<Float> {
    if (activeAtmosphere == AtmosphericCondition.PURE_OLED) {
        return remember { mutableFloatStateOf(0f) }
    }
    val transition = rememberInfiniteTransition(label = "dot_grid_atmosphere")
    val durationMs = when (activeAtmosphere) {
        AtmosphericCondition.RAIN -> 2400
        AtmosphericCondition.WIND -> 3200
        AtmosphericCondition.SUNSET -> 5200
        AtmosphericCondition.CLEAR -> 6000
        AtmosphericCondition.PURE_OLED -> 1000
    }
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "atmos_phase",
    )
}

/**
 * Nothing OS dot-grid surface with subtle top-to-bottom fade, circular reveal on theme change,
 * optional touch ripple, and weather/time-reactive atmospheric dot-matrix layer.
 *
 * Optimized for 144 Hz pOLED:
 * - Zero infinite animation loops when [MotionConfig.isOff] or [!MotionConfig.atmosphericDotGridEnabled].
 * - Atmospheric phase is read strictly in the draw phase (zero 144 Hz recompositions).
 * - Static brushes, grid coordinates, and HUD mask rows are cached via [Modifier.drawWithCache]
 *   and rendered with batched [drawPoints] calls to minimize per-frame allocations.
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
    val touchRippleOrigin = remember { mutableStateOf(Offset.Zero) }
    val lastThemeKey = remember { mutableStateOf(themeKey) }

    val activeAtmosphere = if (motion.isOff || !motion.atmosphericDotGridEnabled) {
        AtmosphericCondition.PURE_OLED
    } else {
        atmosphericCondition
    }

    val atmosPhaseState = rememberAtmosphericPhaseState(activeAtmosphere)

    if (!motion.isOff && themeKey != lastThemeKey.value) {
        LaunchedEffect(themeKey) {
            lastThemeKey.value = themeKey
            revealProgress.snapTo(0f)
            revealProgress.animateTo(1f, motion.tweenSpec(460))
        }
    } else if (themeKey != lastThemeKey.value) {
        lastThemeKey.value = themeKey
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
                                touchRippleOrigin.value = down.position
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
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val step = spacing.toPx().coerceAtLeast(1f)
                    val radius = dotRadius.toPx()
                    val dotDiameter = radius * 2f
                    val fadeLimitY = size.height * 0.42f
                    val cols = (size.width / step).toInt() + 1
                    val rows = (fadeLimitY / step).toInt() + 1

                    val rainExtraRadiusPx = 0.45.dp.toPx()
                    val windExtraRadiusPx = 0.25.dp.toPx()
                    val touchMaxR = 260.dp.toPx()
                    val touchBand = 32.dp.toPx()
                    val touchExtraRadiusPx = 1.4.dp.toPx()
                    val revealStroke = Stroke(width = 2.dp.toPx())
                    val revealOrigin = Offset(size.width * 0.88f, size.height * 0.08f)
                    val revealMaxR = hypot(size.width, size.height)

                    // Precompute static dot-grid rows and fades once per size/palette/config change
                    val rowFades = FloatArray(rows + 1) { r ->
                        (1f - ((r * step) / fadeLimitY.coerceAtLeast(1f))).coerceIn(0f, 1f)
                    }
                    val allRowPoints = Array<List<Offset>>(rows + 1) { r ->
                        if (rowFades[r] <= 0.02f) {
                            emptyList()
                        } else {
                            val y = r * step
                            List(cols + 1) { c -> Offset(c * step, y) }
                        }
                    }

                    // Pre-split rain vs non-rain columns when RAIN is active
                    val isRainCol = BooleanArray(cols + 1) { c -> (c * 37 + 11) % 5 == 0 }
                    val nonRainRowPoints = if (activeAtmosphere == AtmosphericCondition.RAIN) {
                        Array<List<Offset>>(rows + 1) { r ->
                            if (rowFades[r] <= 0.02f) {
                                emptyList()
                            } else {
                                val y = r * step
                                buildList(cols + 1) {
                                    for (c in 0..cols) {
                                        if (!isRainCol[c]) add(Offset(c * step, y))
                                    }
                                }
                            }
                        }
                    } else {
                        emptyArray()
                    }
                    val rainColIndices = if (activeAtmosphere == AtmosphericCondition.RAIN) {
                        buildList {
                            for (c in 0..cols) if (isRainCol[c]) add(c)
                        }.toIntArray()
                    } else {
                        IntArray(0)
                    }

                    // Reusable scratch buffer for per-column waves (avoids repeated trig inside inner loop)
                    val colWaveBuffer = FloatArray(cols + 1)

                    // Precompute static OLED Chroma Mood brushes
                    val hasArea = size.width > 0f && size.height > 0f
                    val chromaBrushPrimary: Brush? = if (motion.oledContrastVignetteEnabled && hasArea) {
                        when (motion.oledChromaMood) {
                            "ATARDECER_CMF" -> Brush.radialGradient(
                                0f to Color(0xFFD71921).copy(alpha = if (palette.isDark) 0.18f else 0.10f),
                                0.45f to Color(0xFFF59E0B).copy(alpha = 0.06f),
                                1f to Color.Transparent,
                                center = Offset(size.width * 0.88f, size.height * 0.08f),
                                radius = (size.width * 0.95f).coerceAtLeast(1f),
                            )
                            "CROMO_CLARO" -> Brush.radialGradient(
                                0f to Color(0xFF94A3B8).copy(alpha = if (palette.isDark) 0.16f else 0.12f),
                                1f to Color.Transparent,
                                center = Offset(size.width * 0.12f, size.height * 0.10f),
                                radius = (size.width * 0.88f).coerceAtLeast(1f),
                            )
                            else -> null
                        }
                    } else {
                        null
                    }
                    val chromaBrushSecondary: Brush? =
                        if (motion.oledContrastVignetteEnabled && hasArea && motion.oledChromaMood == "CROMO_CLARO") {
                            Brush.radialGradient(
                                0f to Color(0xFFCBD5E1).copy(alpha = if (palette.isDark) 0.08f else 0.06f),
                                1f to Color.Transparent,
                                center = Offset(size.width * 0.88f, size.height * 0.90f),
                                radius = (size.width * 0.78f).coerceAtLeast(1f),
                            )
                        } else {
                            null
                        }

                    val rainTintBrush: Brush? = if (activeAtmosphere == AtmosphericCondition.RAIN && hasArea) {
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF38BDF8).copy(alpha = 0.08f),
                                Color.Transparent,
                            ),
                            startY = 0f,
                            endY = size.height * 0.48f,
                        )
                    } else {
                        null
                    }

                    // Precompute OLED contrast vignette brushes
                    val vignetteIntensity = motion.oledVignetteIntensity.coerceIn(0f, 1f)
                    val drawVignette = motion.oledContrastVignetteEnabled && hasArea && vignetteIntensity > 0.01f
                    val vignetteRadialBrush: Brush? = if (drawVignette) {
                        val vignetteBase = if (palette.isDark) Color.Black else Color(0xFF0A0A0C)
                        val edgeAlpha = (if (palette.isDark) 0.58f else 0.10f) * vignetteIntensity
                        Brush.radialGradient(
                            0f to Color.Transparent,
                            0.52f to Color.Transparent,
                            1f to vignetteBase.copy(alpha = edgeAlpha),
                            center = Offset(size.width * 0.5f, size.height * 0.46f),
                            radius = (hypot(size.width, size.height) * 0.58f).coerceAtLeast(1f),
                        )
                    } else {
                        null
                    }
                    val vignetteVerticalBrush: Brush? = if (drawVignette) {
                        val vignetteBase = if (palette.isDark) Color.Black else Color(0xFF0A0A0C)
                        val scrimAlpha = (if (palette.isDark) 0.26f else 0.06f) * vignetteIntensity
                        Brush.verticalGradient(
                            0f to vignetteBase.copy(alpha = scrimAlpha),
                            0.22f to Color.Transparent,
                            0.76f to Color.Transparent,
                            1f to vignetteBase.copy(alpha = scrimAlpha),
                            startY = 0f,
                            endY = size.height,
                        )
                    } else {
                        null
                    }

                    // Precompute HUD dot-matrix mask rows (top & bottom reading zones)
                    val maskDotDiameter = 0.8.dp.toPx() * 2f
                    val canvasHeight = size.height
                    val hudMaskRows: List<Pair<Color, List<Offset>>> =
                        if (motion.oledContrastVignetteEnabled && motion.oledDotMaskEnabled && hasArea) {
                            val baseMaskAlpha = if (palette.isDark) 0.075f else 0.055f
                            buildList {
                                val topZoneH = canvasHeight * 0.22f
                                val topRows = (topZoneH / step).toInt()
                                for (r in 0..topRows) {
                                    val y = r * step
                                    val zoneFade = (1f - (y / topZoneH.coerceAtLeast(1f))).coerceIn(0f, 1f)
                                    if (zoneFade <= 0.05f) continue
                                    add(
                                        palette.textPrimary.copy(alpha = baseMaskAlpha * zoneFade) to
                                            List(cols + 1) { c -> Offset(c * step, y) },
                                    )
                                }
                                val bottomStartY = canvasHeight * 0.78f
                                val bottomZoneH = (canvasHeight - bottomStartY).coerceAtLeast(1f)
                                val bottomStartRow = (bottomStartY / step).toInt().coerceAtLeast(0)
                                val bottomEndRow = (canvasHeight / step).toInt() + 1
                                for (r in bottomStartRow..bottomEndRow) {
                                    val y = r * step
                                    val zoneFade = ((y - bottomStartY) / bottomZoneH).coerceIn(0f, 1f)
                                    if (zoneFade <= 0.05f) continue
                                    add(
                                        palette.textPrimary.copy(alpha = baseMaskAlpha * zoneFade) to
                                            List(cols + 1) { c -> Offset(c * step, y) },
                                    )
                                }
                            }
                        } else {
                            emptyList()
                        }

                    val sunsetCenter = Offset(size.width * 0.84f, size.height * 0.10f)
                    val sunsetRadius = (size.width * 0.85f).coerceAtLeast(1f)
                    val sunsetRowLimit = (rows * 0.55f).toInt()
                    val sunsetColStart = (cols * 0.45f).toInt() + 1
                    val rowsDenom = rows.coerceAtLeast(1).toFloat()

                    onDrawBehind {
                        val atmosPhase = atmosPhaseState.value
                        val phaseAngle = atmosPhase * TWO_PI

                        // Adaptive OLED Chroma Mood backdrop
                        if (chromaBrushPrimary != null) drawRect(brush = chromaBrushPrimary)
                        if (chromaBrushSecondary != null) drawRect(brush = chromaBrushSecondary)

                        // Subtle atmospheric background tint (preserves 100% text legibility)
                        when (activeAtmosphere) {
                            AtmosphericCondition.RAIN -> {
                                if (rainTintBrush != null) drawRect(brush = rainTintBrush)
                            }
                            AtmosphericCondition.SUNSET -> {
                                val pulse = 0.11f + 0.04f * sin(phaseAngle)
                                drawRect(
                                    brush = Brush.radialGradient(
                                        0f to palette.accentRed.copy(alpha = pulse),
                                        0.5f to Color(0xFFF59E0B).copy(alpha = 0.04f),
                                        1f to Color.Transparent,
                                        center = sunsetCenter,
                                        radius = sunsetRadius,
                                    ),
                                )
                            }
                            else -> Unit
                        }

                        // Precompute per-column wave once per frame for WIND / SUNSET
                        when (activeAtmosphere) {
                            AtmosphericCondition.WIND -> {
                                for (c in 0..cols) {
                                    colWaveBuffer[c] = (sin(c * 0.35f - phaseAngle) + 1f) * 0.5f
                                }
                            }
                            AtmosphericCondition.SUNSET -> {
                                for (c in sunsetColStart..cols) {
                                    colWaveBuffer[c] = 0.5f + 0.5f * sin(phaseAngle + c * 0.2f)
                                }
                            }
                            else -> Unit
                        }

                        val clearBreath = if (activeAtmosphere == AtmosphericCondition.CLEAR) {
                            0.85f + 0.25f * sin(phaseAngle)
                        } else {
                            1f
                        }

                        // Dot grid rendering
                        for (r in 0..rows) {
                            val fade = rowFades[r]
                            if (fade <= 0.02f) continue
                            val rowPoints = allRowPoints[r]
                            if (rowPoints.isEmpty()) continue
                            val baseDotColor = palette.dotGrid.copy(
                                alpha = (palette.dotGrid.alpha * fade * clearBreath).coerceIn(0f, 1f),
                            )

                            when (activeAtmosphere) {
                                AtmosphericCondition.RAIN -> {
                                    val staticPts = nonRainRowPoints[r]
                                    if (staticPts.isNotEmpty()) {
                                        drawPoints(
                                            points = staticPts,
                                            pointMode = PointMode.Points,
                                            color = baseDotColor,
                                            strokeWidth = dotDiameter,
                                            cap = StrokeCap.Round,
                                        )
                                    }
                                    val dropWave = ((r.toFloat() / rowsDenom) - atmosPhase + 1f) % 1f
                                    val streak = if (dropWave < 0.22f) (1f - dropWave / 0.22f) else 0f
                                    val dotColor = if (streak > 0.15f) {
                                        palette.textPrimary.copy(alpha = (0.14f + 0.26f * streak) * fade)
                                    } else {
                                        baseDotColor
                                    }
                                    val rainRadius = radius + (rainExtraRadiusPx * streak)
                                    for (i in rainColIndices.indices) {
                                        val c = rainColIndices[i]
                                        drawCircle(
                                            color = dotColor,
                                            radius = rainRadius,
                                            center = rowPoints[c],
                                        )
                                    }
                                }
                                AtmosphericCondition.WIND -> {
                                    for (c in 0..cols) {
                                        val gust = colWaveBuffer[c]
                                        val dotColor = palette.dotGrid.copy(
                                            alpha = (palette.dotGrid.alpha * fade * (0.75f + 0.65f * gust)).coerceIn(0f, 0.55f),
                                        )
                                        drawCircle(
                                            color = dotColor,
                                            radius = radius + windExtraRadiusPx * gust,
                                            center = rowPoints[c],
                                        )
                                    }
                                }
                                AtmosphericCondition.SUNSET -> {
                                    if (r < sunsetRowLimit) {
                                        if (sunsetColStart > 0) {
                                            drawPoints(
                                                points = rowPoints.subList(0, sunsetColStart.coerceAtMost(rowPoints.size)),
                                                pointMode = PointMode.Points,
                                                color = baseDotColor,
                                                strokeWidth = dotDiameter,
                                                cap = StrokeCap.Round,
                                            )
                                        }
                                        for (c in sunsetColStart..cols) {
                                            val horizonGlow = colWaveBuffer[c] * 0.28f * fade
                                            val dotColor = if (horizonGlow > 0.05f) {
                                                palette.accentRed.copy(alpha = (palette.dotGrid.alpha + horizonGlow).coerceIn(0f, 0.55f))
                                            } else {
                                                baseDotColor
                                            }
                                            drawCircle(color = dotColor, radius = radius, center = rowPoints[c])
                                        }
                                    } else {
                                        drawPoints(
                                            points = rowPoints,
                                            pointMode = PointMode.Points,
                                            color = baseDotColor,
                                            strokeWidth = dotDiameter,
                                            cap = StrokeCap.Round,
                                        )
                                    }
                                }
                                else -> {
                                    drawPoints(
                                        points = rowPoints,
                                        pointMode = PointMode.Points,
                                        color = baseDotColor,
                                        strokeWidth = dotDiameter,
                                        cap = StrokeCap.Round,
                                    )
                                }
                            }
                        }

                        // Optional Propuesta 8: Touch-reactive Dot-Grid Ripple
                        val tr = touchRippleProgress.value
                        if (motion.dotGridRippleEnabled && !motion.isOff && tr < 0.99f) {
                            val origin = touchRippleOrigin.value
                            val curR = touchMaxR * tr
                            val fadeOut = 1f - tr
                            val minC = ((origin.x - curR - touchBand) / step).toInt().coerceAtLeast(0)
                            val maxC = ((origin.x + curR + touchBand) / step).toInt().coerceAtMost(cols)
                            val minR = ((origin.y - curR - touchBand) / step).toInt().coerceAtLeast(0)
                            val maxR = ((origin.y + curR + touchBand) / step).toInt().coerceAtMost((size.height / step).toInt() + 1)
                            for (r in minR..maxR) {
                                val py = r * step
                                for (c in minC..maxC) {
                                    val px = c * step
                                    val d = abs(hypot(px - origin.x, py - origin.y) - curR)
                                    if (d < touchBand) {
                                        val intensity = (1f - d / touchBand) * fadeOut
                                        val dotColor = if (intensity > 0.55f) {
                                            palette.accentRed.copy(alpha = intensity)
                                        } else {
                                            palette.textPrimary.copy(alpha = intensity * 0.75f)
                                        }
                                        drawCircle(
                                            color = dotColor,
                                            radius = radius + touchExtraRadiusPx * intensity,
                                            center = Offset(px, py),
                                        )
                                    }
                                }
                            }
                        }

                        // Circular dot-grid reveal wave on theme/skin change
                        val p = revealProgress.value
                        if (p < 0.99f) {
                            drawCircle(
                                color = palette.accentRed.copy(alpha = (1f - p) * 0.45f),
                                radius = revealMaxR * p,
                                center = revealOrigin,
                                style = revealStroke,
                            )
                        }

                        // Propuesta C: Adaptive OLED Contrast Vignette + Top/Bottom HUD Scrim + Dot-Matrix Mask
                        if (vignetteRadialBrush != null) drawRect(brush = vignetteRadialBrush)
                        if (vignetteVerticalBrush != null) drawRect(brush = vignetteVerticalBrush)
                        for (i in hudMaskRows.indices) {
                            val (maskColor, maskPoints) = hudMaskRows[i]
                            drawPoints(
                                points = maskPoints,
                                pointMode = PointMode.Points,
                                color = maskColor,
                                strokeWidth = maskDotDiameter,
                                cap = StrokeCap.Round,
                            )
                        }
                    }
                },
        )
        content()
    }
}

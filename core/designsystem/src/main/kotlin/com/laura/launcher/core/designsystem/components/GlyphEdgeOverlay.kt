package com.laura.launcher.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.laura.launcher.core.designsystem.theme.LocalMotionConfig
import com.laura.launcher.core.designsystem.theme.NothingRed

/**
 * Minimalist Nothing OS Glyph-style edge light strip overlay.
 *
 * Non-blocking ([Canvas] without pointer interception) and battery-friendly:
 * - Pulses Nothing Red (#D71921) + white along top-right & side Glyph segments when
 *   [activeNotifCount] increases, driven by [Animatable] + `motion.springSpec()`.
 * - Breathes subtle low-alpha white/red micro-segments along the lower side edges
 *   while [isMediaPlaying] is true.
 * - Renders nothing when [glyphEdgesEnabled] is false, and avoids infinite
 *   animations when `motion.isOff` is true.
 */
@Composable
fun GlyphEdgeOverlay(
    activeNotifCount: Int,
    isMediaPlaying: Boolean,
    glyphEdgesEnabled: Boolean,
    isCharging: Boolean = false,
    batteryPct: Int = 100,
    modifier: Modifier = Modifier,
) {
    if (!glyphEdgesEnabled) return

    val motion = LocalMotionConfig.current
    var previousNotifCount by remember { mutableIntStateOf(activeNotifCount) }
    val notifPulse = remember { Animatable(0f) }

    LaunchedEffect(activeNotifCount, motion.isOff) {
        if (activeNotifCount > previousNotifCount && !motion.isOff) {
            notifPulse.snapTo(1f)
            notifPulse.animateTo(0f, animationSpec = motion.springSpec())
        } else if (motion.isOff) {
            notifPulse.snapTo(0f)
        }
        previousNotifCount = activeNotifCount
    }

    val mediaPhase = if (isMediaPlaying) {
        if (motion.isOff) {
            0.5f
        } else {
            val transition = rememberInfiniteTransition(label = "glyph_media_eq")
            val phase by transition.animateFloat(
                initialValue = 0f,
                targetValue = (2.0 * PI).toFloat(),
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = motion.scaledMs(1400).coerceAtLeast(500),
                        easing = LinearEasing,
                    ),
                    repeatMode = RepeatMode.Restart,
                ),
                label = "glyph_media_phase",
            )
            phase
        }
    } else {
        -1f
    }

    val chargeSweep = if (isCharging) {
        if (motion.isOff) {
            0.5f
        } else {
            val transition = rememberInfiniteTransition(label = "glyph_charge_sweep")
            val sweep by transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = motion.scaledMs(1600).coerceAtLeast(600),
                        easing = LinearEasing,
                    ),
                    repeatMode = RepeatMode.Restart,
                ),
                label = "glyph_charge_alpha",
            )
            sweep
        }
    } else {
        -1f
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val pulse = notifPulse.value.coerceIn(0f, 1f)
        if (pulse <= 0.005f && mediaPhase < 0f && chargeSweep < 0f) return@Canvas

        val edgeInset = 5.dp.toPx()
        val strokeWidth = 2.dp.toPx()
        val thinStroke = 1.5.dp.toPx()
        val cornerRadius = 26.dp.toPx()
        val w = size.width
        val h = size.height

        // Notification pulse: top-right curved Glyph arc + upper side segments
        if (pulse > 0.005f) {
            val redPulse = NothingRed.copy(alpha = (pulse * 0.92f).coerceIn(0f, 1f))
            val whitePulse = Color.White.copy(alpha = (pulse * 0.78f).coerceIn(0f, 1f))

            // Top-right corner curved Glyph strip (Nothing Red)
            val arcDiameter = cornerRadius * 2f
            drawArc(
                color = redPulse,
                startAngle = -84f,
                sweepAngle = 74f,
                useCenter = false,
                topLeft = Offset(w - edgeInset - arcDiameter, edgeInset),
                size = Size(arcDiameter, arcDiameter),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )

            // Right upper vertical Glyph segments (white + Nothing Red accent tick)
            val rightX = w - edgeInset
            val upperTop = edgeInset + cornerRadius + 10.dp.toPx()
            val primarySegLen = 56.dp.toPx() * (0.45f + 0.55f * pulse)
            drawLine(
                color = whitePulse,
                start = Offset(rightX, upperTop),
                end = Offset(rightX, upperTop + primarySegLen),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round,
            )

            val tickStart = upperTop + primarySegLen + 8.dp.toPx()
            drawLine(
                color = redPulse,
                start = Offset(rightX, tickStart),
                end = Offset(rightX, tickStart + 14.dp.toPx()),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round,
            )

            // Left upper mirror Glyph segment (crisp white + subtle red dot)
            val leftX = edgeInset
            val leftTop = h * 0.14f
            val leftSegLen = 40.dp.toPx() * (0.45f + 0.55f * pulse)
            drawLine(
                color = whitePulse.copy(alpha = whitePulse.alpha * 0.85f),
                start = Offset(leftX, leftTop),
                end = Offset(leftX, leftTop + leftSegLen),
                strokeWidth = thinStroke,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = redPulse,
                radius = 1.6.dp.toPx(),
                center = Offset(leftX, leftTop + leftSegLen + 8.dp.toPx()),
            )
        }

        // Media playing: Audio-reactive 10-segment equalizer strips on both curved pOLED edges
        if (mediaPhase >= 0f) {
            val leftX = edgeInset
            val rightX = w - edgeInset
            val totalSegs = 10
            val segHeight = 9.dp.toPx()
            val gap = 5.dp.toPx()
            val baseBottomY = h * 0.78f
            val level = (3 + 7 * abs(sin(mediaPhase.toDouble()))).roundToInt().coerceIn(2, totalSegs)

            for (i in 0 until totalSegs) {
                val yBottom = baseBottomY - i * (segHeight + gap)
                val yTop = yBottom - segHeight
                val isLit = i < level
                val isPeak = isLit && i >= level - 2
                val segColor = when {
                    isPeak -> NothingRed.copy(alpha = 0.55f)
                    isLit -> Color.White.copy(alpha = 0.34f)
                    else -> Color.White.copy(alpha = 0.06f)
                }
                val stroke = if (isPeak) strokeWidth else thinStroke
                drawLine(segColor, Offset(leftX, yTop), Offset(leftX, yBottom), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(segColor, Offset(rightX, yTop), Offset(rightX, yBottom), strokeWidth = stroke, cap = StrokeCap.Round)
            }
        }

        // Charging: Progressive vertical liquid-charge LED strip on edges
        if (chargeSweep >= 0f) {
            val leftX = edgeInset
            val rightX = w - edgeInset
            val totalSegs = 10
            val segHeight = 8.dp.toPx()
            val gap = 4.dp.toPx()
            val baseBottomY = h * 0.56f
            val litCount = ((batteryPct.coerceIn(0, 100) / 100f) * totalSegs).roundToInt().coerceIn(1, totalSegs)
            val sweepSeg = (chargeSweep * litCount).toInt().coerceIn(0, litCount - 1)

            for (i in 0 until totalSegs) {
                val yBottom = baseBottomY - i * (segHeight + gap)
                val yTop = yBottom - segHeight
                val isLit = i < litCount
                val isSweep = isLit && i == sweepSeg
                val segColor = when {
                    isSweep -> NothingRed.copy(alpha = 0.72f)
                    isLit -> Color.White.copy(alpha = 0.32f)
                    else -> Color.White.copy(alpha = 0.06f)
                }
                val stroke = if (isSweep) strokeWidth else thinStroke
                drawLine(segColor, Offset(leftX, yTop), Offset(leftX, yBottom), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(segColor, Offset(rightX, yTop), Offset(rightX, yBottom), strokeWidth = stroke, cap = StrokeCap.Round)
            }
        }
    }
}

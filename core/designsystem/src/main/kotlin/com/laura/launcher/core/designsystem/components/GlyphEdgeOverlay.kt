package com.laura.launcher.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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

    val mediaBreathAlpha = if (isMediaPlaying) {
        if (motion.isOff) {
            0.16f
        } else {
            val transition = rememberInfiniteTransition(label = "glyph_media_breath")
            val breath by transition.animateFloat(
                initialValue = 0.08f,
                targetValue = 0.26f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = motion.scaledMs(1800).coerceAtLeast(600),
                        easing = FastOutSlowInEasing,
                    ),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "glyph_media_alpha",
            )
            breath
        }
    } else {
        0f
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val pulse = notifPulse.value.coerceIn(0f, 1f)
        if (pulse <= 0.005f && mediaBreathAlpha <= 0.005f) return@Canvas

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

        // Media playing: subtle low-alpha breathing white/red micro-segments along lower side edges
        if (mediaBreathAlpha > 0.005f) {
            val whiteBreath = Color.White.copy(alpha = mediaBreathAlpha)
            val redBreath = NothingRed.copy(alpha = (mediaBreathAlpha * 1.15f).coerceIn(0f, 0.35f))
            val leftX = edgeInset
            val rightX = w - edgeInset
            val lowerBaseY = h * 0.72f
            val segLen = 18.dp.toPx()
            val gap = 7.dp.toPx()

            // Lower-left micro-segments (white, red, white)
            drawLine(
                color = whiteBreath,
                start = Offset(leftX, lowerBaseY),
                end = Offset(leftX, lowerBaseY + segLen),
                strokeWidth = thinStroke,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = redBreath,
                start = Offset(leftX, lowerBaseY + segLen + gap),
                end = Offset(leftX, lowerBaseY + segLen + gap + 8.dp.toPx()),
                strokeWidth = thinStroke,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = whiteBreath,
                start = Offset(leftX, lowerBaseY + segLen + gap + 8.dp.toPx() + gap),
                end = Offset(leftX, lowerBaseY + segLen * 2f + gap * 2f + 8.dp.toPx()),
                strokeWidth = thinStroke,
                cap = StrokeCap.Round,
            )

            // Lower-right micro-segments (red, white)
            val rightBaseY = h * 0.75f
            drawLine(
                color = redBreath,
                start = Offset(rightX, rightBaseY),
                end = Offset(rightX, rightBaseY + 10.dp.toPx()),
                strokeWidth = thinStroke,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = whiteBreath,
                start = Offset(rightX, rightBaseY + 10.dp.toPx() + gap),
                end = Offset(rightX, rightBaseY + 10.dp.toPx() + gap + segLen),
                strokeWidth = thinStroke,
                cap = StrokeCap.Round,
            )
        }
    }
}

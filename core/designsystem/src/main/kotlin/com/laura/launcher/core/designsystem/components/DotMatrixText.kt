package com.laura.launcher.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.laura.launcher.core.designsystem.theme.LocalMotionConfig
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * 5x7 dot-matrix bitmap renderer for Nothing OS style clocks, headings, and A-Z bubble.
 * Supports Propuesta 2 (Particle Dissolve Morph) when [morphOnChange] is enabled.
 */
@Composable
fun DotMatrixText(
    text: String,
    modifier: Modifier = Modifier,
    dotSize: Dp = 3.dp,
    dotGap: Dp = 1.5.dp,
    charGap: Dp = 5.dp,
    color: Color = LocalNothingPalette.current.textPrimary,
    inactiveDotColor: Color = Color.Transparent,
    morphOnChange: Boolean = false,
    accentColor: Color = LocalNothingPalette.current.accentRed,
) {
    val upper = text.uppercase()
    val motion = LocalMotionConfig.current
    val cols = 5
    val rows = 7
    val cellStep = dotSize + dotGap
    val charWidth = cellStep * cols - dotGap
    val totalWidth = if (upper.isEmpty()) 0.dp else charWidth * upper.length + charGap * (upper.length - 1)
    val totalHeight = cellStep * rows - dotGap

    var previousText by remember { mutableStateOf(upper) }
    val morphProgress = remember { Animatable(1f) }

    LaunchedEffect(upper, morphOnChange, motion.isOff) {
        if (morphOnChange && !motion.isOff && previousText != upper && previousText.length == upper.length) {
            morphProgress.snapTo(0f)
            morphProgress.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = 360f))
        } else {
            morphProgress.snapTo(1f)
        }
        previousText = upper
    }

    val colonPulse = if (morphOnChange && !motion.isOff) {
        val inf = rememberInfiniteTransition(label = "clock_colon")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = PI.toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "colon_alpha",
        )
        0.45f + 0.55f * abs(sin(p))
    } else {
        1f
    }

    Canvas(modifier = modifier.size(width = totalWidth, height = totalHeight)) {
        val dotPx = dotSize.toPx()
        val radius = dotPx / 2f
        val stepPx = (dotSize + dotGap).toPx()
        val charAdvancePx = (charWidth + charGap).toPx()
        val progress = morphProgress.value
        val bell = if (morphOnChange && progress < 1f) sin(progress * PI.toFloat()).coerceAtLeast(0f) else 0f
        val scatterPx = dotPx * 3.2f

        upper.forEachIndexed { index, ch ->
            val bitmap = DOT_FONT_5X7[ch] ?: DOT_FONT_5X7[' ']!!
            val charChanged = morphOnChange && index < previousText.length && previousText[index] != ch
            val originX = index * charAdvancePx
            for (r in 0 until rows) {
                val rowBits = bitmap[r]
                for (c in 0 until cols) {
                    val active = (rowBits and (1 shl (4 - c))) != 0
                    val baseColor = when {
                        morphOnChange && ch == ':' && active -> accentColor.copy(alpha = colonPulse)
                        active && charChanged && bell > 0.35f -> accentColor
                        active -> color
                        else -> inactiveDotColor
                    }
                    if (baseColor != Color.Transparent) {
                        var cx = originX + c * stepPx + radius
                        var cy = r * stepPx + radius
                        if (charChanged && bell > 0.01f && active) {
                            cx += sin((r * 12 + c * 7).toFloat()) * scatterPx * bell
                            cy += cos((r * 9 + c * 5).toFloat()) * scatterPx * bell
                        }
                        drawCircle(
                            color = baseColor,
                            radius = if (active && charChanged && bell > 0.2f) radius * (1f + 0.2f * bell) else radius,
                            center = Offset(cx, cy),
                        )
                    }
                }
            }
        }
    }
}

private val DOT_FONT_5X7: Map<Char, IntArray> = mapOf(
    '0' to intArrayOf(0x0E, 0x11, 0x13, 0x15, 0x19, 0x11, 0x0E),
    '1' to intArrayOf(0x04, 0x0C, 0x04, 0x04, 0x04, 0x04, 0x0E),
    '2' to intArrayOf(0x0E, 0x11, 0x01, 0x02, 0x04, 0x08, 0x1F),
    '3' to intArrayOf(0x1F, 0x02, 0x04, 0x02, 0x01, 0x11, 0x0E),
    '4' to intArrayOf(0x02, 0x06, 0x0A, 0x12, 0x1F, 0x02, 0x02),
    '5' to intArrayOf(0x1F, 0x10, 0x1E, 0x01, 0x01, 0x11, 0x0E),
    '6' to intArrayOf(0x06, 0x08, 0x10, 0x1E, 0x11, 0x11, 0x0E),
    '7' to intArrayOf(0x1F, 0x01, 0x02, 0x04, 0x08, 0x08, 0x08),
    '8' to intArrayOf(0x0E, 0x11, 0x11, 0x0E, 0x11, 0x11, 0x0E),
    '9' to intArrayOf(0x0E, 0x11, 0x11, 0x0F, 0x01, 0x02, 0x0C),
    ':' to intArrayOf(0x00, 0x04, 0x04, 0x00, 0x04, 0x04, 0x00),
    '.' to intArrayOf(0x00, 0x00, 0x00, 0x00, 0x00, 0x04, 0x04),
    '-' to intArrayOf(0x00, 0x00, 0x00, 0x1F, 0x00, 0x00, 0x00),
    '+' to intArrayOf(0x00, 0x04, 0x04, 0x1F, 0x04, 0x04, 0x00),
    '%' to intArrayOf(0x18, 0x19, 0x02, 0x04, 0x08, 0x13, 0x03),
    ' ' to intArrayOf(0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00),
    'A' to intArrayOf(0x0E, 0x11, 0x11, 0x1F, 0x11, 0x11, 0x11),
    'B' to intArrayOf(0x1E, 0x11, 0x11, 0x1E, 0x11, 0x11, 0x1E),
    'C' to intArrayOf(0x0E, 0x11, 0x10, 0x10, 0x10, 0x11, 0x0E),
    'D' to intArrayOf(0x1C, 0x12, 0x11, 0x11, 0x11, 0x12, 0x1C),
    'E' to intArrayOf(0x1F, 0x10, 0x10, 0x1E, 0x10, 0x10, 0x1F),
    'F' to intArrayOf(0x1F, 0x10, 0x10, 0x1E, 0x10, 0x10, 0x10),
    'G' to intArrayOf(0x0E, 0x11, 0x10, 0x17, 0x11, 0x11, 0x0F),
    'H' to intArrayOf(0x11, 0x11, 0x11, 0x1F, 0x11, 0x11, 0x11),
    'I' to intArrayOf(0x0E, 0x04, 0x04, 0x04, 0x04, 0x04, 0x0E),
    'J' to intArrayOf(0x07, 0x02, 0x02, 0x02, 0x02, 0x12, 0x0C),
    'K' to intArrayOf(0x11, 0x12, 0x14, 0x18, 0x14, 0x12, 0x11),
    'L' to intArrayOf(0x10, 0x10, 0x10, 0x10, 0x10, 0x10, 0x1F),
    'M' to intArrayOf(0x11, 0x1B, 0x15, 0x15, 0x11, 0x11, 0x11),
    'N' to intArrayOf(0x11, 0x11, 0x19, 0x15, 0x13, 0x11, 0x11),
    'O' to intArrayOf(0x0E, 0x11, 0x11, 0x11, 0x11, 0x11, 0x0E),
    'P' to intArrayOf(0x1E, 0x11, 0x11, 0x1E, 0x10, 0x10, 0x10),
    'Q' to intArrayOf(0x0E, 0x11, 0x11, 0x11, 0x15, 0x12, 0x0D),
    'R' to intArrayOf(0x1E, 0x11, 0x11, 0x1E, 0x14, 0x12, 0x11),
    'S' to intArrayOf(0x0F, 0x10, 0x10, 0x0E, 0x01, 0x01, 0x1E),
    'T' to intArrayOf(0x1F, 0x04, 0x04, 0x04, 0x04, 0x04, 0x04),
    'U' to intArrayOf(0x11, 0x11, 0x11, 0x11, 0x11, 0x11, 0x0E),
    'V' to intArrayOf(0x11, 0x11, 0x11, 0x11, 0x11, 0x0A, 0x04),
    'W' to intArrayOf(0x11, 0x11, 0x11, 0x15, 0x15, 0x1B, 0x11),
    'X' to intArrayOf(0x11, 0x11, 0x0A, 0x04, 0x0A, 0x11, 0x11),
    'Y' to intArrayOf(0x11, 0x11, 0x0A, 0x04, 0x04, 0x04, 0x04),
    'Z' to intArrayOf(0x1F, 0x01, 0x02, 0x04, 0x08, 0x10, 0x1F),
    '#' to intArrayOf(0x0A, 0x1F, 0x0A, 0x0A, 0x1F, 0x0A, 0x00),
)

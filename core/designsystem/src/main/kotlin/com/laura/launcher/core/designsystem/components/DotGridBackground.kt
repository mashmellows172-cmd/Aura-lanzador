package com.laura.launcher.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.laura.launcher.core.designsystem.theme.LocalMotionConfig
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import kotlin.math.hypot

/**
 * Nothing OS dot-grid surface with subtle top-to-bottom fade and circular reveal on theme change.
 */
@Composable
fun DotGridSurface(
    themeKey: Any = Unit,
    modifier: Modifier = Modifier,
    spacing: Dp = 16.dp,
    dotRadius: Dp = 0.95.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val revealProgress = remember { Animatable(1f) }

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
            .background(palette.background),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = spacing.toPx()
            val radius = dotRadius.toPx()
            val fadeLimitY = size.height * 0.42f
            val cols = (size.width / step).toInt() + 1
            val rows = (fadeLimitY / step).toInt() + 1
            for (r in 0..rows) {
                val y = r * step
                val fade = (1f - (y / fadeLimitY)).coerceIn(0f, 1f)
                if (fade <= 0.02f) continue
                val dotColor = palette.dotGrid.copy(alpha = palette.dotGrid.alpha * fade)
                for (c in 0..cols) {
                    drawCircle(
                        color = dotColor,
                        radius = radius,
                        center = Offset(c * step, y),
                    )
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
        }
        content()
    }
}

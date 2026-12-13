package com.laura.launcher.core.designsystem.components

import androidx.compose.animation.core.Animatable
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.laura.launcher.core.designsystem.theme.LocalMotionConfig
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import kotlinx.coroutines.launch
import kotlin.math.abs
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
    val scope = rememberCoroutineScope()
    val revealProgress = remember { Animatable(1f) }
    val touchRippleProgress = remember { Animatable(1f) }
    var touchRippleOrigin by remember { mutableStateOf(Offset.Zero) }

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
        }
        content()
    }
}

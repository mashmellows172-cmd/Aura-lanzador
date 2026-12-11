package com.laura.launcher.core.designsystem.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.laura.launcher.core.designsystem.theme.LocalMotionConfig
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette

/**
 * Animated 5x5 Nothing red (#D71921) dot-matrix sparkle matching NIAGARA PURE.
 */
@Composable
fun DotMatrixSparkle(modifier: Modifier = Modifier) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current

    val pulse = if (motion.isOff) {
        1f
    } else {
        val inf = rememberInfiniteTransition(label = "sparkle")
        val v by inf.animateFloat(
            initialValue = 0.50f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(motion.scaledMs(1200)),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "sparkle_alpha",
        )
        v
    }

    Canvas(
        modifier = modifier
            .size(16.dp)
            .graphicsLayer {
                alpha = pulse
                val s = 0.92f + 0.16f * pulse
                scaleX = s
                scaleY = s
            },
    ) {
        val step = size.width / 5f
        val r = 1.25.dp.toPx()
        // 5x5 asterisk / sparkle pattern in Nothing red
        val coords = listOf(
            2 to 0,
            1 to 1, 2 to 1, 3 to 1,
            0 to 2, 1 to 2, 2 to 2, 3 to 2, 4 to 2,
            1 to 3, 2 to 3, 3 to 3,
            2 to 4,
        )
        coords.forEach { (c, row) ->
            drawCircle(
                color = palette.accentRed,
                radius = r,
                center = Offset((c + 0.5f) * step, (row + 0.5f) * step),
            )
        }
    }
}

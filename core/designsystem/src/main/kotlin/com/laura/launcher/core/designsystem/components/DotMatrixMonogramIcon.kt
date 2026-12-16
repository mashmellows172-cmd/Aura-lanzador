package com.laura.launcher.core.designsystem.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette

/**
 * 5x5 dot-matrix monogram badge for Nothing OS minimal app icons.
 */
@Composable
fun DotMatrixMonogramIcon(
    label: String,
    hasNotification: Boolean = false,
    size: Dp = 34.dp,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val monogram = remember(label) { extractMonogram(label) }
    val shape = RoundedCornerShape((size.value * 0.29f).dp)

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(palette.surfaceElevated)
            .border(
                width = 1.dp,
                color = if (hasNotification) palette.accentRed.copy(alpha = 0.7f) else palette.border,
                shape = shape,
            )
            .padding((size.value * 0.16f).dp),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val g1 = glyph5x5(monogram[0])
            val g2 = glyph5x5(monogram.getOrElse(1) { ' ' })
            val cols = if (monogram.length > 1) 11 else 5
            val rows = 5
            val cellW = this.size.width / cols
            val cellH = this.size.height / rows
            val radius = (minOf(cellW, cellH) * 0.36f).coerceAtLeast(1f)

            for (r in 0 until rows) {
                for (c in 0 until 5) {
                    val on = ((g1[r] shr (4 - c)) and 1) == 1
                    val cx = (c + 0.5f) * cellW
                    val cy = (r + 0.5f) * cellH
                    drawCircle(
                        color = if (on) palette.textPrimary else palette.textSecondary.copy(alpha = 0.14f),
                        radius = radius,
                        center = Offset(cx, cy),
                    )
                }
                if (monogram.length > 1) {
                    for (c in 0 until 5) {
                        val on = ((g2[r] shr (4 - c)) and 1) == 1
                        val cx = (c + 6 + 0.5f) * cellW
                        val cy = (r + 0.5f) * cellH
                        val isNotifAccent = hasNotification && r == 0 && c == 4
                        drawCircle(
                            color = when {
                                isNotifAccent -> palette.accentRed
                                on -> palette.textPrimary
                                else -> palette.textSecondary.copy(alpha = 0.14f)
                            },
                            radius = radius,
                            center = Offset(cx, cy),
                        )
                    }
                }
            }
        }
    }
}

private fun extractMonogram(label: String): String {
    val words = label.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return when {
        words.size >= 2 -> "${words[0][0].uppercaseChar()}${words[1][0].uppercaseChar()}"
        words.size == 1 && words[0].length >= 2 -> words[0].take(2).uppercase()
        words.size == 1 -> words[0].take(1).uppercase()
        else -> "AP"
    }
}

private fun glyph5x5(ch: Char): IntArray = when (ch.uppercaseChar()) {
    'A' -> intArrayOf(0b01110, 0b10001, 0b11111, 0b10001, 0b10001)
    'B' -> intArrayOf(0b11110, 0b10001, 0b11110, 0b10001, 0b11110)
    'C' -> intArrayOf(0b01111, 0b10000, 0b10000, 0b10000, 0b01111)
    'D' -> intArrayOf(0b11110, 0b10001, 0b10001, 0b10001, 0b11110)
    'E' -> intArrayOf(0b11111, 0b10000, 0b11110, 0b10000, 0b11111)
    'F' -> intArrayOf(0b11111, 0b10000, 0b11110, 0b10000, 0b10000)
    'G' -> intArrayOf(0b01111, 0b10000, 0b10111, 0b10001, 0b01110)
    'H' -> intArrayOf(0b10001, 0b10001, 0b11111, 0b10001, 0b10001)
    'I' -> intArrayOf(0b11111, 0b00100, 0b00100, 0b00100, 0b11111)
    'J' -> intArrayOf(0b00111, 0b00010, 0b00010, 0b10010, 0b01100)
    'K' -> intArrayOf(0b10001, 0b10010, 0b11100, 0b10010, 0b10001)
    'L' -> intArrayOf(0b10000, 0b10000, 0b10000, 0b10000, 0b11111)
    'M' -> intArrayOf(0b10001, 0b11011, 0b10101, 0b10001, 0b10001)
    'N' -> intArrayOf(0b10001, 0b11001, 0b10101, 0b10011, 0b10001)
    'O' -> intArrayOf(0b01110, 0b10001, 0b10001, 0b10001, 0b01110)
    'P' -> intArrayOf(0b11110, 0b10001, 0b11110, 0b10000, 0b10000)
    'Q' -> intArrayOf(0b01110, 0b10001, 0b10101, 0b10010, 0b01101)
    'R' -> intArrayOf(0b11110, 0b10001, 0b11110, 0b10010, 0b10001)
    'S' -> intArrayOf(0b01111, 0b10000, 0b01110, 0b00001, 0b11110)
    'T' -> intArrayOf(0b11111, 0b00100, 0b00100, 0b00100, 0b00100)
    'U' -> intArrayOf(0b10001, 0b10001, 0b10001, 0b10001, 0b01110)
    'V' -> intArrayOf(0b10001, 0b10001, 0b10001, 0b01010, 0b00100)
    'W' -> intArrayOf(0b10001, 0b10001, 0b10101, 0b11011, 0b10001)
    'X' -> intArrayOf(0b10001, 0b01010, 0b00100, 0b01010, 0b10001)
    'Y' -> intArrayOf(0b10001, 0b01010, 0b00100, 0b00100, 0b00100)
    'Z' -> intArrayOf(0b11111, 0b00010, 0b00100, 0b01000, 0b11111)
    '0' -> intArrayOf(0b01110, 0b10011, 0b10101, 0b11001, 0b01110)
    '1' -> intArrayOf(0b00100, 0b01100, 0b00100, 0b00100, 0b01110)
    '2' -> intArrayOf(0b01110, 0b10001, 0b00110, 0b01000, 0b11111)
    '3' -> intArrayOf(0b11110, 0b00001, 0b01110, 0b00001, 0b11110)
    '4' -> intArrayOf(0b10010, 0b10010, 0b11111, 0b00010, 0b00010)
    '5' -> intArrayOf(0b11111, 0b10000, 0b11110, 0b00001, 0b11110)
    '6' -> intArrayOf(0b01110, 0b10000, 0b11110, 0b10001, 0b01110)
    '7' -> intArrayOf(0b11111, 0b00010, 0b00100, 0b01000, 0b01000)
    '8' -> intArrayOf(0b01110, 0b10001, 0b01110, 0b10001, 0b01110)
    '9' -> intArrayOf(0b01110, 0b10001, 0b01111, 0b00001, 0b01110)
    ' ' -> intArrayOf(0, 0, 0, 0, 0)
    else -> intArrayOf(0b01110, 0b10001, 0b10101, 0b10001, 0b01110)
}

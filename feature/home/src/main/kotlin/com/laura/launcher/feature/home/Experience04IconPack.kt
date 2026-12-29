package com.laura.launcher.feature.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.laura.launcher.core.data.model.AppEntry
import kotlin.math.cos
import kotlin.math.sin

private val STARBURST_LENGTH_RHYTHM = floatArrayOf(
    1.00f, 0.78f, 0.94f, 0.72f,
    0.98f, 0.80f, 1.00f, 0.74f,
    0.92f, 0.82f, 0.96f, 0.76f,
)

/**
 * Draws Anthropic Claude's signature 12-ray organic asymmetric starburst spark
 * with rounded ray caps and a soft central anchor dot.
 */
internal fun DrawScope.drawClaudeStarburstSymbol(
    center: Offset,
    radius: Float,
    color: Color,
    rotationDeg: Float = 0f,
) {
    if (radius <= 0f) return
    val innerRadius = radius * 0.20f
    val rayStrokeWidth = radius * 0.17f
    val stepDeg = 360f / STARBURST_LENGTH_RHYTHM.size

    for (i in STARBURST_LENGTH_RHYTHM.indices) {
        val angleRad = Math.toRadians((i * stepDeg + rotationDeg).toDouble())
        val cosA = cos(angleRad).toFloat()
        val sinA = sin(angleRad).toFloat()
        val outerRadius = radius * STARBURST_LENGTH_RHYTHM[i]

        drawLine(
            color = color,
            start = Offset(center.x + cosA * innerRadius, center.y + sinA * innerRadius),
            end = Offset(center.x + cosA * outerRadius, center.y + sinA * outerRadius),
            strokeWidth = rayStrokeWidth,
            cap = StrokeCap.Round,
        )
    }

    drawCircle(
        color = color.copy(alpha = color.alpha * 0.88f),
        radius = radius * 0.16f,
        center = center,
    )
}

/**
 * Claude Editorial Atelier Icon Pack: Warm Vellum Editorial Stamp +
 * Anthropic Editorial Pen & Terracotta Wash glyphs covering all 45 [SemanticIconGlyph] values.
 */
@Composable
internal fun ClaudeAtelierThemeIcon(
    app: AppEntry,
    isDark: Boolean,
    inkColor: Color,
    terracotta: Color = Color(0xFFD97757),
    size: Dp = 36.dp,
    modifier: Modifier = Modifier,
) {
    val glyph = remember(app.packageName, app.customLabel) {
        ThemeIconClassifier.classify(app)
    }
    val stampRadius = size * 0.28f

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(stampRadius))
            .drawWithCache {
                val rPx = stampRadius.toPx().coerceAtMost(this.size.minDimension * 0.5f)
                val cr = CornerRadius(rPx, rPx)
                val borderPx = 1.dp.toPx()
                val halfBorder = borderPx * 0.5f

                val bgColor = if (isDark) Color(0xFF262420) else Color(0xFFFAF9F5)
                val borderColor = if (isDark) Color(0xFF3B3832) else Color(0xFFDEDAD0)

                val catchlightBrush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (isDark) 0.04f else 0.72f),
                        Color.Transparent,
                    ),
                    startY = borderPx,
                    endY = (this.size.height * 0.36f).coerceAtLeast(borderPx + 1f),
                )

                val innerRadius = (rPx - halfBorder).coerceAtLeast(0f)
                val innerSize = Size(
                    (this.size.width - borderPx).coerceAtLeast(0f),
                    (this.size.height - borderPx).coerceAtLeast(0f),
                )

                onDrawBehind {
                    drawRoundRect(color = bgColor, cornerRadius = cr)
                    drawRoundRect(brush = catchlightBrush, cornerRadius = cr)
                    drawRoundRect(
                        color = borderColor,
                        topLeft = Offset(halfBorder, halfBorder),
                        size = innerSize,
                        cornerRadius = CornerRadius(innerRadius, innerRadius),
                        style = Stroke(width = borderPx),
                    )
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size * 0.54f)) {
            val strokePx = 1.55.dp.toPx()
            val stroke = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val washColor = terracotta.copy(alpha = if (isDark) 0.22f else 0.16f)

            drawSemanticAtelierGlyph(
                glyph = glyph,
                inkColor = inkColor,
                terracotta = terracotta,
                washColor = washColor,
                stroke = stroke,
                strokePx = strokePx,
            )
        }
    }
}

private fun DrawScope.drawSemanticAtelierGlyph(
    glyph: SemanticIconGlyph,
    inkColor: Color,
    terracotta: Color,
    washColor: Color,
    stroke: Stroke,
    strokePx: Float,
) {
    val w = size.width
    val h = size.height
    val dotR = (w * 0.052f).coerceAtLeast(1.1.dp.toPx())

    when (glyph) {
        SemanticIconGlyph.WHATSAPP -> {
            val bubble = Path().apply {
                moveTo(w * 0.50f, h * 0.10f)
                cubicTo(w * 0.74f, h * 0.10f, w * 0.90f, h * 0.26f, w * 0.90f, h * 0.49f)
                cubicTo(w * 0.90f, h * 0.72f, w * 0.73f, h * 0.88f, w * 0.50f, h * 0.88f)
                cubicTo(w * 0.42f, h * 0.88f, w * 0.34f, h * 0.86f, w * 0.28f, h * 0.82f)
                lineTo(w * 0.12f, h * 0.88f)
                lineTo(w * 0.18f, h * 0.72f)
                cubicTo(w * 0.13f, h * 0.65f, w * 0.10f, h * 0.57f, w * 0.10f, h * 0.49f)
                cubicTo(w * 0.10f, h * 0.26f, w * 0.27f, h * 0.10f, w * 0.50f, h * 0.10f)
                close()
            }
            drawPath(bubble, washColor)
            drawPath(bubble, inkColor, style = stroke)
            val handset = Path().apply {
                moveTo(w * 0.35f, h * 0.35f)
                cubicTo(w * 0.33f, h * 0.49f, w * 0.50f, h * 0.65f, w * 0.65f, h * 0.63f)
            }
            drawPath(handset, terracotta, style = stroke)
        }

        SemanticIconGlyph.TELEGRAM -> {
            val plane = Path().apply {
                moveTo(w * 0.88f, h * 0.15f)
                lineTo(w * 0.11f, h * 0.46f)
                lineTo(w * 0.41f, h * 0.58f)
                lineTo(w * 0.69f, h * 0.86f)
                close()
            }
            drawPath(plane, washColor)
            drawPath(plane, inkColor, style = stroke)
            drawLine(
                color = terracotta,
                start = Offset(w * 0.41f, h * 0.58f),
                end = Offset(w * 0.85f, h * 0.18f),
                strokeWidth = strokePx * 0.90f,
                cap = StrokeCap.Round,
            )
        }

        SemanticIconGlyph.CHAT_BUBBLE -> {
            val bubble = Path().apply {
                moveTo(w * 0.24f, h * 0.14f)
                lineTo(w * 0.76f, h * 0.14f)
                cubicTo(w * 0.86f, h * 0.14f, w * 0.91f, h * 0.21f, w * 0.91f, h * 0.31f)
                lineTo(w * 0.91f, h * 0.61f)
                cubicTo(w * 0.91f, h * 0.71f, w * 0.86f, h * 0.77f, w * 0.76f, h * 0.77f)
                lineTo(w * 0.38f, h * 0.77f)
                lineTo(w * 0.18f, h * 0.88f)
                lineTo(w * 0.22f, h * 0.76f)
                cubicTo(w * 0.13f, h * 0.74f, w * 0.09f, h * 0.68f, w * 0.09f, h * 0.61f)
                lineTo(w * 0.09f, h * 0.31f)
                cubicTo(w * 0.09f, h * 0.21f, w * 0.14f, h * 0.14f, w * 0.24f, h * 0.14f)
                close()
            }
            drawPath(bubble, washColor)
            drawPath(bubble, inkColor, style = stroke)
            drawCircle(inkColor, dotR, Offset(w * 0.34f, h * 0.46f))
            drawCircle(terracotta, dotR, Offset(w * 0.50f, h * 0.46f))
            drawCircle(inkColor, dotR, Offset(w * 0.66f, h * 0.46f))
        }

        SemanticIconGlyph.SOCIAL_CAMERA -> {
            val cr = CornerRadius(w * 0.25f, w * 0.25f)
            drawRoundRect(washColor, Offset(w * 0.12f, h * 0.12f), Size(w * 0.76f, h * 0.76f), cr)
            drawRoundRect(inkColor, Offset(w * 0.12f, h * 0.12f), Size(w * 0.76f, h * 0.76f), cr, style = stroke)
            drawCircle(inkColor, w * 0.18f, Offset(w * 0.50f, h * 0.50f), style = stroke)
            drawCircle(terracotta, dotR, Offset(w * 0.71f, h * 0.29f))
        }

        SemanticIconGlyph.SOCIAL_FEED -> {
            val cr = CornerRadius(w * 0.16f, w * 0.16f)
            drawRoundRect(washColor, Offset(w * 0.14f, h * 0.12f), Size(w * 0.72f, h * 0.76f), cr)
            drawRoundRect(inkColor, Offset(w * 0.14f, h * 0.12f), Size(w * 0.72f, h * 0.76f), cr, style = stroke)
            drawLine(inkColor, Offset(w * 0.27f, h * 0.34f), Offset(w * 0.73f, h * 0.34f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.27f, h * 0.51f), Offset(w * 0.73f, h * 0.51f), strokePx, StrokeCap.Round)
            drawLine(terracotta, Offset(w * 0.27f, h * 0.68f), Offset(w * 0.54f, h * 0.68f), strokePx, StrokeCap.Round)
        }

        SemanticIconGlyph.PHONE_HANDSET -> {
            val handset = Path().apply {
                moveTo(w * 0.26f, h * 0.15f)
                lineTo(w * 0.40f, h * 0.29f)
                cubicTo(w * 0.42f, h * 0.32f, w * 0.37f, h * 0.38f, w * 0.34f, h * 0.41f)
                cubicTo(w * 0.39f, h * 0.51f, w * 0.49f, h * 0.61f, w * 0.59f, h * 0.66f)
                cubicTo(w * 0.62f, h * 0.63f, w * 0.68f, h * 0.58f, w * 0.71f, h * 0.60f)
                lineTo(w * 0.85f, h * 0.74f)
                cubicTo(w * 0.88f, h * 0.78f, w * 0.81f, h * 0.88f, w * 0.71f, h * 0.88f)
                cubicTo(w * 0.45f, h * 0.86f, w * 0.14f, h * 0.55f, w * 0.12f, h * 0.29f)
                cubicTo(w * 0.12f, h * 0.19f, w * 0.22f, h * 0.12f, w * 0.26f, h * 0.15f)
                close()
            }
            drawPath(handset, washColor)
            drawPath(handset, inkColor, style = stroke)
            drawArc(
                color = terracotta,
                startAngle = -85f,
                sweepAngle = 80f,
                useCenter = false,
                topLeft = Offset(w * 0.56f, h * 0.15f),
                size = Size(w * 0.28f, h * 0.28f),
                style = stroke,
            )
        }

        SemanticIconGlyph.CONTACTS_ID -> {
            val cr = CornerRadius(w * 0.18f, w * 0.18f)
            drawRoundRect(washColor, Offset(w * 0.14f, h * 0.12f), Size(w * 0.72f, h * 0.76f), cr)
            drawRoundRect(inkColor, Offset(w * 0.14f, h * 0.12f), Size(w * 0.72f, h * 0.76f), cr, style = stroke)
            drawCircle(terracotta, w * 0.125f, Offset(w * 0.50f, h * 0.38f), style = stroke)
            val shoulders = Path().apply {
                moveTo(w * 0.30f, h * 0.74f)
                cubicTo(w * 0.33f, h * 0.57f, w * 0.67f, h * 0.57f, w * 0.70f, h * 0.74f)
            }
            drawPath(shoulders, inkColor, style = stroke)
        }

        SemanticIconGlyph.VIDEO_CALL -> {
            val cr = CornerRadius(w * 0.16f, w * 0.16f)
            drawRoundRect(washColor, Offset(w * 0.09f, h * 0.25f), Size(w * 0.56f, h * 0.50f), cr)
            drawRoundRect(inkColor, Offset(w * 0.09f, h * 0.25f), Size(w * 0.56f, h * 0.50f), cr, style = stroke)
            val cone = Path().apply {
                moveTo(w * 0.65f, h * 0.41f)
                lineTo(w * 0.90f, h * 0.26f)
                lineTo(w * 0.90f, h * 0.74f)
                lineTo(w * 0.65f, h * 0.59f)
                close()
            }
            drawPath(cone, washColor)
            drawPath(cone, inkColor, style = stroke)
            drawCircle(terracotta, dotR, Offset(w * 0.24f, h * 0.39f))
        }

        SemanticIconGlyph.AI_SPARKLE -> {
            val center = Offset(w * 0.50f, h * 0.50f)
            drawCircle(washColor, w * 0.39f, center)
            drawClaudeStarburstSymbol(
                center = center,
                radius = w * 0.44f,
                color = terracotta,
            )
        }

        SemanticIconGlyph.CODE_TERMINAL -> {
            val cr = CornerRadius(w * 0.18f, w * 0.18f)
            drawRoundRect(washColor, Offset(w * 0.10f, h * 0.17f), Size(w * 0.80f, h * 0.66f), cr)
            drawRoundRect(inkColor, Offset(w * 0.10f, h * 0.17f), Size(w * 0.80f, h * 0.66f), cr, style = stroke)
            val chevron = Path().apply {
                moveTo(w * 0.27f, h * 0.38f)
                lineTo(w * 0.42f, h * 0.50f)
                lineTo(w * 0.27f, h * 0.62f)
            }
            drawPath(chevron, inkColor, style = stroke)
            drawLine(terracotta, Offset(w * 0.50f, h * 0.62f), Offset(w * 0.72f, h * 0.62f), strokePx, StrokeCap.Round)
        }

        SemanticIconGlyph.GIT_NODE -> {
            val r = w * 0.105f
            drawLine(inkColor, Offset(w * 0.32f, h * 0.31f), Offset(w * 0.32f, h * 0.69f), strokePx, StrokeCap.Round)
            val fork = Path().apply {
                moveTo(w * 0.32f, h * 0.63f)
                cubicTo(w * 0.34f, h * 0.48f, w * 0.68f, h * 0.50f, w * 0.68f, h * 0.37f)
            }
            drawPath(fork, inkColor, style = stroke)
            val topLeft = Offset(w * 0.32f, h * 0.21f)
            val bottomLeft = Offset(w * 0.32f, h * 0.79f)
            val branchRight = Offset(w * 0.68f, h * 0.26f)
            drawCircle(washColor, r, topLeft)
            drawCircle(inkColor, r, topLeft, style = stroke)
            drawCircle(washColor, r, bottomLeft)
            drawCircle(inkColor, r, bottomLeft, style = stroke)
            drawCircle(washColor, r, branchRight)
            drawCircle(terracotta, r, branchRight, style = stroke)
        }

        SemanticIconGlyph.SPOTIFY_WAVES -> {
            drawCircle(washColor, w * 0.41f, Offset(w * 0.50f, h * 0.50f))
            drawCircle(inkColor, w * 0.41f, Offset(w * 0.50f, h * 0.50f), style = stroke)
            val wave1 = Path().apply {
                moveTo(w * 0.27f, h * 0.39f)
                cubicTo(w * 0.42f, h * 0.33f, w * 0.61f, h * 0.35f, w * 0.74f, h * 0.43f)
            }
            val wave2 = Path().apply {
                moveTo(w * 0.30f, h * 0.53f)
                cubicTo(w * 0.43f, h * 0.48f, w * 0.58f, h * 0.50f, w * 0.70f, h * 0.56f)
            }
            val wave3 = Path().apply {
                moveTo(w * 0.34f, h * 0.66f)
                cubicTo(w * 0.45f, h * 0.62f, w * 0.56f, h * 0.63f, w * 0.65f, h * 0.68f)
            }
            drawPath(wave1, inkColor, style = stroke)
            drawPath(wave2, terracotta, style = stroke)
            drawPath(wave3, inkColor, style = stroke)
        }

        SemanticIconGlyph.MUSIC_NOTE -> {
            val head1 = Offset(w * 0.29f, h * 0.73f)
            val head2 = Offset(w * 0.69f, h * 0.66f)
            drawCircle(washColor, w * 0.12f, head1)
            drawCircle(inkColor, w * 0.12f, head1, style = stroke)
            drawCircle(washColor, w * 0.12f, head2)
            drawCircle(terracotta, w * 0.12f, head2, style = stroke)
            val beam = Path().apply {
                moveTo(w * 0.41f, h * 0.71f)
                lineTo(w * 0.41f, h * 0.24f)
                lineTo(w * 0.81f, h * 0.16f)
                lineTo(w * 0.81f, h * 0.64f)
            }
            drawPath(beam, inkColor, style = stroke)
        }

        SemanticIconGlyph.HEADPHONES_EQ -> {
            val band = Path().apply {
                moveTo(w * 0.17f, h * 0.58f)
                lineTo(w * 0.17f, h * 0.47f)
                cubicTo(w * 0.17f, h * 0.12f, w * 0.83f, h * 0.12f, w * 0.83f, h * 0.47f)
                lineTo(w * 0.83f, h * 0.58f)
            }
            drawPath(band, inkColor, style = stroke)
            val cr = CornerRadius(w * 0.11f, w * 0.11f)
            drawRoundRect(washColor, Offset(w * 0.12f, h * 0.52f), Size(w * 0.20f, h * 0.34f), cr)
            drawRoundRect(inkColor, Offset(w * 0.12f, h * 0.52f), Size(w * 0.20f, h * 0.34f), cr, style = stroke)
            drawRoundRect(washColor, Offset(w * 0.68f, h * 0.52f), Size(w * 0.20f, h * 0.34f), cr)
            drawRoundRect(inkColor, Offset(w * 0.68f, h * 0.52f), Size(w * 0.20f, h * 0.34f), cr, style = stroke)
            drawLine(terracotta, Offset(w * 0.50f, h * 0.55f), Offset(w * 0.50f, h * 0.77f), strokePx, StrokeCap.Round)
        }

        SemanticIconGlyph.MIC_WAVE -> {
            val cr = CornerRadius(w * 0.16f, w * 0.16f)
            drawRoundRect(washColor, Offset(w * 0.34f, h * 0.11f), Size(w * 0.32f, h * 0.48f), cr)
            drawRoundRect(inkColor, Offset(w * 0.34f, h * 0.11f), Size(w * 0.32f, h * 0.48f), cr, style = stroke)
            drawLine(terracotta, Offset(w * 0.42f, h * 0.31f), Offset(w * 0.58f, h * 0.31f), strokePx, StrokeCap.Round)
            val cradle = Path().apply {
                moveTo(w * 0.22f, h * 0.46f)
                cubicTo(w * 0.22f, h * 0.78f, w * 0.78f, h * 0.78f, w * 0.78f, h * 0.46f)
            }
            drawPath(cradle, inkColor, style = stroke)
            drawLine(inkColor, Offset(w * 0.50f, h * 0.70f), Offset(w * 0.50f, h * 0.87f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.34f, h * 0.87f), Offset(w * 0.66f, h * 0.87f), strokePx, StrokeCap.Round)
        }

        SemanticIconGlyph.VIDEO_PLAY -> {
            val cr = CornerRadius(w * 0.22f, w * 0.22f)
            drawRoundRect(washColor, Offset(w * 0.09f, h * 0.19f), Size(w * 0.82f, h * 0.62f), cr)
            drawRoundRect(inkColor, Offset(w * 0.09f, h * 0.19f), Size(w * 0.82f, h * 0.62f), cr, style = stroke)
            // better-ui optical alignment: shift play triangle slightly toward its point
            translate(left = 0.8.dp.toPx()) {
                val tri = Path().apply {
                    moveTo(w * 0.40f, h * 0.36f)
                    lineTo(w * 0.65f, h * 0.50f)
                    lineTo(w * 0.40f, h * 0.64f)
                    close()
                }
                drawPath(tri, terracotta)
            }
        }

        SemanticIconGlyph.CAMERA_SHUTTER -> {
            val body = Path().apply {
                moveTo(w * 0.17f, h * 0.29f)
                lineTo(w * 0.31f, h * 0.29f)
                lineTo(w * 0.37f, h * 0.17f)
                lineTo(w * 0.63f, h * 0.17f)
                lineTo(w * 0.69f, h * 0.29f)
                lineTo(w * 0.83f, h * 0.29f)
                cubicTo(w * 0.89f, h * 0.29f, w * 0.91f, h * 0.34f, w * 0.91f, h * 0.40f)
                lineTo(w * 0.91f, h * 0.75f)
                cubicTo(w * 0.91f, h * 0.82f, w * 0.87f, h * 0.85f, w * 0.80f, h * 0.85f)
                lineTo(w * 0.20f, h * 0.85f)
                cubicTo(w * 0.13f, h * 0.85f, w * 0.09f, h * 0.82f, w * 0.09f, h * 0.75f)
                lineTo(w * 0.09f, h * 0.40f)
                cubicTo(w * 0.09f, h * 0.34f, w * 0.11f, h * 0.29f, w * 0.17f, h * 0.29f)
                close()
            }
            drawPath(body, washColor)
            drawPath(body, inkColor, style = stroke)
            drawCircle(inkColor, w * 0.17f, Offset(w * 0.50f, h * 0.56f), style = stroke)
            drawCircle(terracotta, dotR, Offset(w * 0.50f, h * 0.56f))
        }

        SemanticIconGlyph.PHOTO_APERTURE -> {
            val cr = CornerRadius(w * 0.20f, w * 0.20f)
            drawRoundRect(washColor, Offset(w * 0.12f, h * 0.14f), Size(w * 0.76f, h * 0.72f), cr)
            drawRoundRect(inkColor, Offset(w * 0.12f, h * 0.14f), Size(w * 0.76f, h * 0.72f), cr, style = stroke)
            drawCircle(terracotta, w * 0.068f, Offset(w * 0.33f, h * 0.34f))
            val mountain = Path().apply {
                moveTo(w * 0.16f, h * 0.76f)
                lineTo(w * 0.42f, h * 0.50f)
                lineTo(w * 0.58f, h * 0.64f)
                lineTo(w * 0.72f, h * 0.46f)
                lineTo(w * 0.86f, h * 0.73f)
            }
            drawPath(mountain, inkColor, style = stroke)
        }

        SemanticIconGlyph.CREATIVE_CANVAS -> {
            val topLayer = Path().apply {
                moveTo(w * 0.50f, h * 0.14f)
                lineTo(w * 0.86f, h * 0.37f)
                lineTo(w * 0.50f, h * 0.60f)
                lineTo(w * 0.14f, h * 0.37f)
                close()
            }
            drawPath(topLayer, washColor)
            drawPath(topLayer, inkColor, style = stroke)
            val midLayer = Path().apply {
                moveTo(w * 0.17f, h * 0.53f)
                lineTo(w * 0.50f, h * 0.74f)
                lineTo(w * 0.83f, h * 0.53f)
            }
            val botLayer = Path().apply {
                moveTo(w * 0.17f, h * 0.68f)
                lineTo(w * 0.50f, h * 0.88f)
                lineTo(w * 0.83f, h * 0.68f)
            }
            drawPath(midLayer, terracotta, style = stroke)
            drawPath(botLayer, inkColor, style = stroke)
        }

        SemanticIconGlyph.MAIL_ENVELOPE -> {
            val cr = CornerRadius(w * 0.18f, w * 0.18f)
            drawRoundRect(washColor, Offset(w * 0.10f, h * 0.20f), Size(w * 0.80f, h * 0.60f), cr)
            drawRoundRect(inkColor, Offset(w * 0.10f, h * 0.20f), Size(w * 0.80f, h * 0.60f), cr, style = stroke)
            val flap = Path().apply {
                moveTo(w * 0.14f, h * 0.27f)
                lineTo(w * 0.50f, h * 0.56f)
                lineTo(w * 0.86f, h * 0.27f)
            }
            drawPath(flap, inkColor, style = stroke)
            drawCircle(terracotta, dotR * 1.1f, Offset(w * 0.50f, h * 0.56f))
        }

        SemanticIconGlyph.BROWSER_COMPASS -> {
            drawCircle(washColor, w * 0.40f, Offset(w * 0.50f, h * 0.50f))
            drawCircle(inkColor, w * 0.40f, Offset(w * 0.50f, h * 0.50f), style = stroke)
            val northNeedle = Path().apply {
                moveTo(w * 0.67f, h * 0.33f)
                lineTo(w * 0.56f, h * 0.56f)
                lineTo(w * 0.44f, h * 0.44f)
                close()
            }
            drawPath(northNeedle, terracotta)
            val needle = Path().apply {
                moveTo(w * 0.67f, h * 0.33f)
                lineTo(w * 0.56f, h * 0.56f)
                lineTo(w * 0.33f, h * 0.67f)
                lineTo(w * 0.44f, h * 0.44f)
                close()
            }
            drawPath(needle, inkColor, style = stroke)
        }

        SemanticIconGlyph.SEARCH_LENS -> {
            val lensCenter = Offset(w * 0.43f, h * 0.43f)
            drawCircle(washColor, w * 0.28f, lensCenter)
            drawCircle(inkColor, w * 0.28f, lensCenter, style = stroke)
            drawArc(
                color = terracotta,
                startAngle = 200f,
                sweepAngle = 70f,
                useCenter = false,
                topLeft = Offset(w * 0.26f, h * 0.26f),
                size = Size(w * 0.34f, h * 0.34f),
                style = stroke,
            )
            drawLine(
                color = inkColor,
                start = Offset(w * 0.63f, h * 0.63f),
                end = Offset(w * 0.87f, h * 0.87f),
                strokeWidth = strokePx * 1.1f,
                cap = StrokeCap.Round,
            )
        }

        SemanticIconGlyph.CALENDAR_DATE -> {
            val cr = CornerRadius(w * 0.18f, w * 0.18f)
            drawRoundRect(washColor, Offset(w * 0.13f, h * 0.20f), Size(w * 0.74f, h * 0.68f), cr)
            drawRoundRect(inkColor, Offset(w * 0.13f, h * 0.20f), Size(w * 0.74f, h * 0.68f), cr, style = stroke)
            drawLine(inkColor, Offset(w * 0.33f, h * 0.11f), Offset(w * 0.33f, h * 0.26f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.67f, h * 0.11f), Offset(w * 0.67f, h * 0.26f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.14f, h * 0.40f), Offset(w * 0.86f, h * 0.40f), strokePx * 0.9f, StrokeCap.Round)
            drawCircle(terracotta, w * 0.068f, Offset(w * 0.50f, h * 0.63f))
        }

        SemanticIconGlyph.CLOCK_CHRONO -> {
            drawCircle(washColor, w * 0.40f, Offset(w * 0.50f, h * 0.50f))
            drawCircle(inkColor, w * 0.40f, Offset(w * 0.50f, h * 0.50f), style = stroke)
            drawLine(inkColor, Offset(w * 0.50f, h * 0.50f), Offset(w * 0.50f, h * 0.28f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.50f, h * 0.50f), Offset(w * 0.67f, h * 0.58f), strokePx, StrokeCap.Round)
            drawCircle(terracotta, dotR, Offset(w * 0.50f, h * 0.50f))
        }

        SemanticIconGlyph.CALCULATOR_GRID -> {
            val cr = CornerRadius(w * 0.18f, w * 0.18f)
            drawRoundRect(washColor, Offset(w * 0.17f, h * 0.10f), Size(w * 0.66f, h * 0.80f), cr)
            drawRoundRect(inkColor, Offset(w * 0.17f, h * 0.10f), Size(w * 0.66f, h * 0.80f), cr, style = stroke)
            drawLine(inkColor, Offset(w * 0.31f, h * 0.31f), Offset(w * 0.69f, h * 0.31f), strokePx, StrokeCap.Round)
            val cols = floatArrayOf(w * 0.34f, w * 0.50f, w * 0.66f)
            val rows = floatArrayOf(h * 0.52f, h * 0.71f)
            for (rIdx in rows.indices) {
                for (cIdx in cols.indices) {
                    val color = if (rIdx == 1 && cIdx == 2) terracotta else inkColor
                    drawCircle(color, dotR, Offset(cols[cIdx], rows[rIdx]))
                }
            }
        }

        SemanticIconGlyph.NOTES_STYLUS -> {
            val cr = CornerRadius(w * 0.16f, w * 0.16f)
            drawRoundRect(washColor, Offset(w * 0.15f, h * 0.12f), Size(w * 0.64f, h * 0.76f), cr)
            drawRoundRect(inkColor, Offset(w * 0.15f, h * 0.12f), Size(w * 0.64f, h * 0.76f), cr, style = stroke)
            drawLine(inkColor, Offset(w * 0.29f, h * 0.34f), Offset(w * 0.64f, h * 0.34f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.29f, h * 0.51f), Offset(w * 0.54f, h * 0.51f), strokePx, StrokeCap.Round)
            drawLine(terracotta, Offset(w * 0.56f, h * 0.82f), Offset(w * 0.86f, h * 0.48f), strokePx * 1.1f, StrokeCap.Round)
        }

        SemanticIconGlyph.CLOUD_DRIVE -> {
            val cloud = Path().apply {
                moveTo(w * 0.25f, h * 0.74f)
                lineTo(w * 0.74f, h * 0.74f)
                cubicTo(w * 0.89f, h * 0.74f, w * 0.92f, h * 0.46f, w * 0.75f, h * 0.43f)
                cubicTo(w * 0.71f, h * 0.20f, w * 0.38f, h * 0.19f, w * 0.31f, h * 0.42f)
                cubicTo(w * 0.12f, h * 0.43f, w * 0.10f, h * 0.74f, w * 0.25f, h * 0.74f)
                close()
            }
            drawPath(cloud, washColor)
            drawPath(cloud, inkColor, style = stroke)
            drawCircle(terracotta, dotR, Offset(w * 0.50f, h * 0.56f))
        }

        SemanticIconGlyph.FOLDER_STORAGE -> {
            val folder = Path().apply {
                moveTo(w * 0.12f, h * 0.26f)
                cubicTo(w * 0.12f, h * 0.20f, w * 0.16f, h * 0.18f, w * 0.22f, h * 0.18f)
                lineTo(w * 0.39f, h * 0.18f)
                lineTo(w * 0.47f, h * 0.28f)
                lineTo(w * 0.80f, h * 0.28f)
                cubicTo(w * 0.86f, h * 0.28f, w * 0.89f, h * 0.32f, w * 0.89f, h * 0.38f)
                lineTo(w * 0.89f, h * 0.73f)
                cubicTo(w * 0.89f, h * 0.79f, w * 0.85f, h * 0.82f, w * 0.79f, h * 0.82f)
                lineTo(w * 0.21f, h * 0.82f)
                cubicTo(w * 0.15f, h * 0.82f, w * 0.12f, h * 0.79f, w * 0.12f, h * 0.73f)
                close()
            }
            drawPath(folder, washColor)
            drawPath(folder, inkColor, style = stroke)
            drawLine(terracotta, Offset(w * 0.26f, h * 0.47f), Offset(w * 0.48f, h * 0.47f), strokePx, StrokeCap.Round)
        }

        SemanticIconGlyph.SCANNER_PRINTER -> {
            val cr = CornerRadius(w * 0.14f, w * 0.14f)
            drawRoundRect(washColor, Offset(w * 0.12f, h * 0.36f), Size(w * 0.76f, h * 0.34f), cr)
            drawRoundRect(inkColor, Offset(w * 0.12f, h * 0.36f), Size(w * 0.76f, h * 0.34f), cr, style = stroke)
            val topSheet = Path().apply {
                moveTo(w * 0.28f, h * 0.36f)
                lineTo(w * 0.28f, h * 0.15f)
                lineTo(w * 0.72f, h * 0.15f)
                lineTo(w * 0.72f, h * 0.36f)
            }
            drawPath(topSheet, inkColor, style = stroke)
            val outSheet = Path().apply {
                moveTo(w * 0.28f, h * 0.59f)
                lineTo(w * 0.28f, h * 0.85f)
                lineTo(w * 0.72f, h * 0.85f)
                lineTo(w * 0.72f, h * 0.59f)
            }
            drawPath(outSheet, washColor)
            drawPath(outSheet, inkColor, style = stroke)
            drawCircle(terracotta, dotR * 0.9f, Offset(w * 0.75f, h * 0.47f))
        }

        SemanticIconGlyph.BANK_COLUMNS -> {
            val roof = Path().apply {
                moveTo(w * 0.50f, h * 0.14f)
                lineTo(w * 0.86f, h * 0.36f)
                lineTo(w * 0.14f, h * 0.36f)
                close()
            }
            drawPath(roof, washColor)
            drawPath(roof, inkColor, style = stroke)
            drawLine(inkColor, Offset(w * 0.27f, h * 0.44f), Offset(w * 0.27f, h * 0.74f), strokePx, StrokeCap.Round)
            drawLine(terracotta, Offset(w * 0.50f, h * 0.44f), Offset(w * 0.50f, h * 0.74f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.73f, h * 0.44f), Offset(w * 0.73f, h * 0.74f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.14f, h * 0.82f), Offset(w * 0.86f, h * 0.82f), strokePx, StrokeCap.Round)
        }

        SemanticIconGlyph.WALLET_CARD -> {
            val cr = CornerRadius(w * 0.18f, w * 0.18f)
            drawRoundRect(washColor, Offset(w * 0.10f, h * 0.21f), Size(w * 0.80f, h * 0.58f), cr)
            drawRoundRect(inkColor, Offset(w * 0.10f, h * 0.21f), Size(w * 0.80f, h * 0.58f), cr, style = stroke)
            drawLine(inkColor, Offset(w * 0.12f, h * 0.40f), Offset(w * 0.88f, h * 0.40f), strokePx, StrokeCap.Round)
            drawRoundRect(terracotta, Offset(w * 0.23f, h * 0.54f), Size(w * 0.17f, h * 0.12f), CornerRadius(w * 0.04f))
        }

        SemanticIconGlyph.SHOPPING_BAG -> {
            val bag = Path().apply {
                moveTo(w * 0.21f, h * 0.34f)
                lineTo(w * 0.79f, h * 0.34f)
                lineTo(w * 0.84f, h * 0.79f)
                cubicTo(w * 0.85f, h * 0.85f, w * 0.80f, h * 0.88f, w * 0.74f, h * 0.88f)
                lineTo(w * 0.26f, h * 0.88f)
                cubicTo(w * 0.20f, h * 0.88f, w * 0.15f, h * 0.85f, w * 0.16f, h * 0.79f)
                close()
            }
            drawPath(bag, washColor)
            drawPath(bag, inkColor, style = stroke)
            val handle = Path().apply {
                moveTo(w * 0.35f, h * 0.34f)
                cubicTo(w * 0.35f, h * 0.12f, w * 0.65f, h * 0.12f, w * 0.65f, h * 0.34f)
            }
            drawPath(handle, inkColor, style = stroke)
            drawCircle(terracotta, dotR, Offset(w * 0.50f, h * 0.56f))
        }

        SemanticIconGlyph.FOOD_FORK -> {
            drawLine(inkColor, Offset(w * 0.25f, h * 0.15f), Offset(w * 0.25f, h * 0.36f), strokePx * 0.9f, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.34f, h * 0.15f), Offset(w * 0.34f, h * 0.86f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.43f, h * 0.15f), Offset(w * 0.43f, h * 0.36f), strokePx * 0.9f, StrokeCap.Round)
            val forkNeck = Path().apply {
                moveTo(w * 0.25f, h * 0.36f)
                cubicTo(w * 0.25f, h * 0.49f, w * 0.43f, h * 0.49f, w * 0.43f, h * 0.36f)
            }
            drawPath(forkNeck, inkColor, style = stroke)
            val blade = Path().apply {
                moveTo(w * 0.69f, h * 0.14f)
                cubicTo(w * 0.56f, h * 0.22f, w * 0.56f, h * 0.52f, w * 0.69f, h * 0.56f)
                close()
            }
            drawPath(blade, washColor)
            drawPath(blade, inkColor, style = stroke)
            drawLine(terracotta, Offset(w * 0.69f, h * 0.56f), Offset(w * 0.69f, h * 0.86f), strokePx, StrokeCap.Round)
        }

        SemanticIconGlyph.MAP_NAVIGATION -> {
            val pin = Path().apply {
                moveTo(w * 0.50f, h * 0.11f)
                cubicTo(w * 0.72f, h * 0.11f, w * 0.82f, h * 0.29f, w * 0.82f, h * 0.44f)
                cubicTo(w * 0.82f, h * 0.64f, w * 0.57f, h * 0.82f, w * 0.50f, h * 0.90f)
                cubicTo(w * 0.43f, h * 0.82f, w * 0.18f, h * 0.64f, w * 0.18f, h * 0.44f)
                cubicTo(w * 0.18f, h * 0.29f, w * 0.28f, h * 0.11f, w * 0.50f, h * 0.11f)
                close()
            }
            drawPath(pin, washColor)
            drawPath(pin, inkColor, style = stroke)
            drawCircle(terracotta, w * 0.11f, Offset(w * 0.50f, h * 0.43f), style = stroke)
        }

        SemanticIconGlyph.CAR_MOBILITY -> {
            val body = Path().apply {
                moveTo(w * 0.21f, h * 0.47f)
                lineTo(w * 0.30f, h * 0.24f)
                cubicTo(w * 0.32f, h * 0.19f, w * 0.36f, h * 0.18f, w * 0.42f, h * 0.18f)
                lineTo(w * 0.58f, h * 0.18f)
                cubicTo(w * 0.64f, h * 0.18f, w * 0.68f, h * 0.19f, w * 0.70f, h * 0.24f)
                lineTo(w * 0.79f, h * 0.47f)
                cubicTo(w * 0.86f, h * 0.49f, w * 0.88f, h * 0.54f, w * 0.88f, h * 0.60f)
                lineTo(w * 0.88f, h * 0.75f)
                lineTo(w * 0.12f, h * 0.75f)
                lineTo(w * 0.12f, h * 0.60f)
                cubicTo(w * 0.12f, h * 0.54f, w * 0.14f, h * 0.49f, w * 0.21f, h * 0.47f)
                close()
            }
            drawPath(body, washColor)
            drawPath(body, inkColor, style = stroke)
            drawLine(inkColor, Offset(w * 0.22f, h * 0.47f), Offset(w * 0.78f, h * 0.47f), strokePx * 0.9f, StrokeCap.Round)
            drawCircle(inkColor, w * 0.055f, Offset(w * 0.29f, h * 0.61f))
            drawCircle(inkColor, w * 0.055f, Offset(w * 0.71f, h * 0.61f))
            drawLine(terracotta, Offset(w * 0.42f, h * 0.61f), Offset(w * 0.58f, h * 0.61f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.23f, h * 0.75f), Offset(w * 0.23f, h * 0.84f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.77f, h * 0.75f), Offset(w * 0.77f, h * 0.84f), strokePx, StrokeCap.Round)
        }

        SemanticIconGlyph.TRANSIT_METRO -> {
            val cr = CornerRadius(w * 0.18f, w * 0.18f)
            drawRoundRect(washColor, Offset(w * 0.21f, h * 0.13f), Size(w * 0.58f, h * 0.60f), cr)
            drawRoundRect(inkColor, Offset(w * 0.21f, h * 0.13f), Size(w * 0.58f, h * 0.60f), cr, style = stroke)
            drawLine(inkColor, Offset(w * 0.22f, h * 0.45f), Offset(w * 0.78f, h * 0.45f), strokePx * 0.9f, StrokeCap.Round)
            drawCircle(inkColor, w * 0.05f, Offset(w * 0.35f, h * 0.59f))
            drawCircle(inkColor, w * 0.05f, Offset(w * 0.65f, h * 0.59f))
            drawLine(terracotta, Offset(w * 0.40f, h * 0.26f), Offset(w * 0.60f, h * 0.26f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.36f, h * 0.73f), Offset(w * 0.25f, h * 0.88f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.64f, h * 0.73f), Offset(w * 0.75f, h * 0.88f), strokePx, StrokeCap.Round)
        }

        SemanticIconGlyph.TELECOM_TOWER -> {
            val mast = Path().apply {
                moveTo(w * 0.50f, h * 0.44f)
                lineTo(w * 0.67f, h * 0.87f)
                lineTo(w * 0.33f, h * 0.87f)
                close()
            }
            drawPath(mast, washColor)
            drawPath(mast, inkColor, style = stroke)
            drawCircle(terracotta, w * 0.068f, Offset(w * 0.50f, h * 0.38f))
            val innerTopLeft = Offset(w * 0.29f, h * 0.17f)
            val innerSize = Size(w * 0.42f, h * 0.42f)
            drawArc(inkColor, -38f, 76f, false, innerTopLeft, innerSize, style = stroke)
            drawArc(inkColor, 142f, 76f, false, innerTopLeft, innerSize, style = stroke)
            val outerTopLeft = Offset(w * 0.14f, h * 0.04f)
            val outerSize = Size(w * 0.72f, h * 0.68f)
            drawArc(inkColor, -34f, 68f, false, outerTopLeft, outerSize, style = stroke)
            drawArc(inkColor, 146f, 68f, false, outerTopLeft, outerSize, style = stroke)
        }

        SemanticIconGlyph.SMART_HOME -> {
            val house = Path().apply {
                moveTo(w * 0.50f, h * 0.13f)
                lineTo(w * 0.87f, h * 0.44f)
                lineTo(w * 0.87f, h * 0.79f)
                cubicTo(w * 0.87f, h * 0.84f, w * 0.83f, h * 0.87f, w * 0.78f, h * 0.87f)
                lineTo(w * 0.22f, h * 0.87f)
                cubicTo(w * 0.17f, h * 0.87f, w * 0.13f, h * 0.84f, w * 0.13f, h * 0.79f)
                lineTo(w * 0.13f, h * 0.44f)
                close()
            }
            drawPath(house, washColor)
            drawPath(house, inkColor, style = stroke)
            drawRoundRect(
                color = terracotta,
                topLeft = Offset(w * 0.41f, h * 0.57f),
                size = Size(w * 0.18f, h * 0.30f),
                cornerRadius = CornerRadius(w * 0.09f, w * 0.09f),
                style = stroke,
            )
        }

        SemanticIconGlyph.GAME_CONTROLLER -> {
            val pad = Path().apply {
                moveTo(w * 0.27f, h * 0.28f)
                lineTo(w * 0.73f, h * 0.28f)
                cubicTo(w * 0.87f, h * 0.28f, w * 0.93f, h * 0.48f, w * 0.89f, h * 0.70f)
                cubicTo(w * 0.86f, h * 0.81f, w * 0.74f, h * 0.82f, w * 0.67f, h * 0.69f)
                lineTo(w * 0.62f, h * 0.61f)
                lineTo(w * 0.38f, h * 0.61f)
                lineTo(w * 0.33f, h * 0.69f)
                cubicTo(w * 0.26f, h * 0.82f, w * 0.14f, h * 0.81f, w * 0.11f, h * 0.70f)
                cubicTo(w * 0.07f, h * 0.48f, w * 0.13f, h * 0.28f, w * 0.27f, h * 0.28f)
                close()
            }
            drawPath(pad, washColor)
            drawPath(pad, inkColor, style = stroke)
            drawLine(inkColor, Offset(w * 0.24f, h * 0.46f), Offset(w * 0.38f, h * 0.46f), strokePx * 0.9f, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.31f, h * 0.39f), Offset(w * 0.31f, h * 0.53f), strokePx * 0.9f, StrokeCap.Round)
            drawCircle(terracotta, dotR, Offset(w * 0.67f, h * 0.41f))
            drawCircle(inkColor, dotR, Offset(w * 0.74f, h * 0.51f))
        }

        SemanticIconGlyph.HEALTH_HEART -> {
            val heart = Path().apply {
                moveTo(w * 0.50f, h * 0.84f)
                cubicTo(w * 0.20f, h * 0.66f, w * 0.10f, h * 0.47f, w * 0.10f, h * 0.34f)
                cubicTo(w * 0.10f, h * 0.18f, w * 0.24f, h * 0.14f, w * 0.36f, h * 0.17f)
                cubicTo(w * 0.43f, h * 0.19f, w * 0.48f, h * 0.24f, w * 0.50f, h * 0.29f)
                cubicTo(w * 0.52f, h * 0.24f, w * 0.57f, h * 0.19f, w * 0.64f, h * 0.17f)
                cubicTo(w * 0.76f, h * 0.14f, w * 0.90f, h * 0.18f, w * 0.90f, h * 0.34f)
                cubicTo(w * 0.90f, h * 0.47f, w * 0.80f, h * 0.66f, w * 0.50f, h * 0.84f)
                close()
            }
            drawPath(heart, washColor)
            drawPath(heart, inkColor, style = stroke)
            val pulse = Path().apply {
                moveTo(w * 0.30f, h * 0.47f)
                lineTo(w * 0.42f, h * 0.47f)
                lineTo(w * 0.48f, h * 0.38f)
                lineTo(w * 0.55f, h * 0.55f)
                lineTo(w * 0.61f, h * 0.47f)
                lineTo(w * 0.70f, h * 0.47f)
            }
            drawPath(pulse, terracotta, style = stroke)
        }

        SemanticIconGlyph.SHIELD_KEY -> {
            val shield = Path().apply {
                moveTo(w * 0.50f, h * 0.11f)
                lineTo(w * 0.83f, h * 0.23f)
                lineTo(w * 0.83f, h * 0.50f)
                cubicTo(w * 0.83f, h * 0.69f, w * 0.66f, h * 0.83f, w * 0.50f, h * 0.89f)
                cubicTo(w * 0.34f, h * 0.83f, w * 0.17f, h * 0.69f, w * 0.17f, h * 0.50f)
                lineTo(w * 0.17f, h * 0.23f)
                close()
            }
            drawPath(shield, washColor)
            drawPath(shield, inkColor, style = stroke)
            drawCircle(terracotta, w * 0.085f, Offset(w * 0.50f, h * 0.44f), style = stroke)
            drawLine(terracotta, Offset(w * 0.50f, h * 0.53f), Offset(w * 0.50f, h * 0.65f), strokePx, StrokeCap.Round)
        }

        SemanticIconGlyph.WEATHER_ATMOS -> {
            drawArc(
                color = terracotta,
                startAngle = 195f,
                sweepAngle = 190f,
                useCenter = false,
                topLeft = Offset(w * 0.46f, h * 0.15f),
                size = Size(w * 0.34f, h * 0.34f),
                style = stroke,
            )
            val cloud = Path().apply {
                moveTo(w * 0.24f, h * 0.78f)
                lineTo(w * 0.69f, h * 0.78f)
                cubicTo(w * 0.83f, h * 0.78f, w * 0.85f, h * 0.53f, w * 0.69f, h * 0.50f)
                cubicTo(w * 0.65f, h * 0.31f, w * 0.36f, h * 0.30f, w * 0.30f, h * 0.50f)
                cubicTo(w * 0.13f, h * 0.51f, w * 0.12f, h * 0.78f, w * 0.24f, h * 0.78f)
                close()
            }
            drawPath(cloud, washColor)
            drawPath(cloud, inkColor, style = stroke)
        }

        SemanticIconGlyph.DESKTOP_LINK -> {
            val cr = CornerRadius(w * 0.14f, w * 0.14f)
            drawRoundRect(washColor, Offset(w * 0.10f, h * 0.16f), Size(w * 0.80f, h * 0.52f), cr)
            drawRoundRect(inkColor, Offset(w * 0.10f, h * 0.16f), Size(w * 0.80f, h * 0.52f), cr, style = stroke)
            drawCircle(terracotta, dotR, Offset(w * 0.50f, h * 0.42f))
            drawLine(inkColor, Offset(w * 0.50f, h * 0.68f), Offset(w * 0.50f, h * 0.83f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.31f, h * 0.83f), Offset(w * 0.69f, h * 0.83f), strokePx, StrokeCap.Round)
        }

        SemanticIconGlyph.STORE_BAG -> {
            val bag = Path().apply {
                moveTo(w * 0.19f, h * 0.33f)
                lineTo(w * 0.81f, h * 0.33f)
                lineTo(w * 0.85f, h * 0.80f)
                cubicTo(w * 0.86f, h * 0.85f, w * 0.81f, h * 0.88f, w * 0.75f, h * 0.88f)
                lineTo(w * 0.25f, h * 0.88f)
                cubicTo(w * 0.19f, h * 0.88f, w * 0.14f, h * 0.85f, w * 0.15f, h * 0.80f)
                close()
            }
            drawPath(bag, washColor)
            drawPath(bag, inkColor, style = stroke)
            val handle = Path().apply {
                moveTo(w * 0.35f, h * 0.33f)
                cubicTo(w * 0.35f, h * 0.12f, w * 0.65f, h * 0.12f, w * 0.65f, h * 0.33f)
            }
            drawPath(handle, inkColor, style = stroke)
            // better-ui optical alignment: shift play triangle slightly toward its point
            translate(left = 0.7.dp.toPx()) {
                val play = Path().apply {
                    moveTo(w * 0.43f, h * 0.49f)
                    lineTo(w * 0.61f, h * 0.60f)
                    lineTo(w * 0.43f, h * 0.71f)
                    close()
                }
                drawPath(play, terracotta)
            }
        }

        SemanticIconGlyph.SETTINGS_SLIDERS -> {
            val ys = floatArrayOf(h * 0.24f, h * 0.50f, h * 0.76f)
            val knobXs = floatArrayOf(w * 0.34f, w * 0.66f, w * 0.42f)
            val knobR = w * 0.088f
            for (i in ys.indices) {
                val y = ys[i]
                val kx = knobXs[i]
                val knobStrokeColor = if (i == 1) terracotta else inkColor
                drawLine(inkColor, Offset(w * 0.13f, y), Offset(kx - knobR, y), strokePx, StrokeCap.Round)
                drawLine(inkColor, Offset(kx + knobR, y), Offset(w * 0.87f, y), strokePx, StrokeCap.Round)
                drawCircle(washColor, knobR, Offset(kx, y))
                drawCircle(knobStrokeColor, knobR, Offset(kx, y), style = stroke)
            }
        }
    }
}

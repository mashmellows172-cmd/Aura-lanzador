package com.laura.launcher.feature.home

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.laura.launcher.core.data.model.AppEntry
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Specialist 3 — CMF × Teenage Engineering Hardware Keycap Icon Pack.
 * Physical machined Braun Ceramic / Anodized Carbon OP-1 keycap housing an
 * orthographic 1.65.dp technical schematic glyph with a signature #FF4D00
 * mechanical indicator element across all 45 SemanticIconGlyph archetypes.
 */
@Composable
internal fun CmfInstrumentThemeIcon(
    app: AppEntry,
    isDark: Boolean,
    inkColor: Color,
    orangeAccent: Color = Color(0xFFFF4D00),
    size: Dp = 36.dp,
    modifier: Modifier = Modifier,
) {
    val glyph = remember(app.packageName, app.customLabel) {
        ThemeIconClassifier.classify(app)
    }

    val keycapShape = RoundedCornerShape(size * 0.28f)
    val bottomLipColor = Color.Black.copy(alpha = if (isDark) 0.55f else 0.22f)
    val surfaceColor = if (isDark) Color(0xFF1B1D23) else Color(0xFFF7F5F0)
    val borderColor = if (isDark) {
        Color.White.copy(alpha = 0.14f)
    } else {
        Color.Black.copy(alpha = 0.12f)
    }
    val topBevelHighlight = if (isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color.White.copy(alpha = 0.85f)
    }

    // Outer housing provides the 1.5.dp machined bottom bevel lip
    Box(
        modifier = modifier
            .size(size)
            .clip(keycapShape)
            .background(bottomLipColor, keycapShape),
    ) {
        // Raised physical keycap surface with concentric inset & perimeter border
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 1.5.dp)
                .clip(keycapShape)
                .background(surfaceColor, keycapShape)
                .border(1.dp, borderColor, keycapShape)
                .drawBehind {
                    val grooveRadius = this.size.minDimension * 0.37f
                    val c = Offset(this.size.width * 0.5f, this.size.height * 0.5f)
                    // Subtle top specular bevel inside perimeter
                    val bevelInset = this.size.minDimension * 0.28f * 0.48f
                    drawLine(
                        color = topBevelHighlight,
                        start = Offset(bevelInset, 1.2.dp.toPx()),
                        end = Offset(this.size.width - bevelInset, 1.2.dp.toPx()),
                        strokeWidth = 1.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    // Tiny recessed circular engraving groove
                    drawCircle(
                        color = inkColor.copy(alpha = 0.07f),
                        radius = grooveRadius,
                        center = c,
                        style = Stroke(width = 0.85.dp.toPx()),
                    )
                    // Top-right micro calibration dot
                    drawCircle(
                        color = inkColor.copy(alpha = 0.26f),
                        radius = 1.1.dp.toPx(),
                        center = Offset(this.size.width - 4.6.dp.toPx(), 4.6.dp.toPx()),
                    )
                },
        ) {
            Canvas(modifier = Modifier.size(size * 0.56f)) {
                drawCmfTechnicalGlyph(
                    glyph = glyph,
                    inkColor = inkColor,
                    orangeAccent = orangeAccent,
                )
            }
        }
    }
}

private fun DrawScope.drawCmfTechnicalGlyph(
    glyph: SemanticIconGlyph,
    inkColor: Color,
    orangeAccent: Color,
) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    val s = 1.65.dp.toPx()
    val stroke = Stroke(width = s, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val dotR = (s * 0.85f).coerceAtLeast(1.4.dp.toPx())

    when (glyph) {
        SemanticIconGlyph.WHATSAPP -> {
            // Acoustic receiver ring with lower-left comms tail + handset arc + orange LED
            val r = w * 0.37f
            val path = Path().apply {
                addArc(
                    oval = Rect(cx - r, cy - r, cx + r, cy + r),
                    startAngleDegrees = 148f,
                    sweepAngleDegrees = 324f,
                )
                lineTo(w * 0.14f, h * 0.86f)
                close()
            }
            drawPath(path = path, color = inkColor, style = stroke)
            val handset = Path().apply {
                moveTo(w * 0.36f, h * 0.36f)
                quadraticTo(w * 0.38f, h * 0.62f, w * 0.64f, h * 0.64f)
            }
            drawPath(path = handset, color = inkColor, style = stroke)
            drawCircle(
                color = orangeAccent,
                radius = dotR,
                center = Offset(w * 0.77f, h * 0.23f),
            )
        }

        SemanticIconGlyph.TELEGRAM -> {
            val wing = Path().apply {
                moveTo(w * 0.12f, h * 0.46f)
                lineTo(w * 0.88f, h * 0.16f)
                lineTo(w * 0.64f, h * 0.84f)
                lineTo(w * 0.45f, h * 0.57f)
                close()
            }
            drawPath(path = wing, color = inkColor, style = stroke)
            drawLine(
                color = orangeAccent,
                start = Offset(w * 0.45f, h * 0.57f),
                end = Offset(w * 0.86f, h * 0.18f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = orangeAccent,
                radius = dotR * 0.8f,
                center = Offset(w * 0.86f, h * 0.18f),
            )
        }

        SemanticIconGlyph.CHAT_BUBBLE -> {
            val bubble = Path().apply {
                moveTo(w * 0.22f, h * 0.16f)
                lineTo(w * 0.78f, h * 0.16f)
                quadraticTo(w * 0.88f, h * 0.16f, w * 0.88f, h * 0.26f)
                lineTo(w * 0.88f, h * 0.62f)
                quadraticTo(w * 0.88f, h * 0.72f, w * 0.78f, h * 0.72f)
                lineTo(w * 0.40f, h * 0.72f)
                lineTo(w * 0.20f, h * 0.86f)
                lineTo(w * 0.24f, h * 0.72f)
                lineTo(w * 0.22f, h * 0.72f)
                quadraticTo(w * 0.12f, h * 0.72f, w * 0.12f, h * 0.62f)
                lineTo(w * 0.12f, h * 0.26f)
                quadraticTo(w * 0.12f, h * 0.16f, w * 0.22f, h * 0.16f)
                close()
            }
            drawPath(path = bubble, color = inkColor, style = stroke)
            drawLine(
                color = inkColor,
                start = Offset(w * 0.30f, h * 0.38f),
                end = Offset(w * 0.70f, h * 0.38f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = orangeAccent,
                start = Offset(w * 0.30f, h * 0.53f),
                end = Offset(w * 0.56f, h * 0.53f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
        }

        SemanticIconGlyph.SOCIAL_CAMERA -> {
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.14f, h * 0.14f),
                size = Size(w * 0.72f, h * 0.72f),
                cornerRadius = CornerRadius(w * 0.20f, w * 0.20f),
                style = stroke,
            )
            drawCircle(
                color = inkColor,
                radius = w * 0.18f,
                center = Offset(cx, cy),
                style = stroke,
            )
            drawCircle(
                color = orangeAccent,
                radius = dotR * 0.9f,
                center = Offset(w * 0.71f, h * 0.29f),
            )
        }

        SemanticIconGlyph.SOCIAL_FEED -> {
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.14f, h * 0.16f),
                size = Size(w * 0.72f, h * 0.68f),
                cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
                style = stroke,
            )
            drawCircle(
                color = orangeAccent,
                radius = w * 0.085f,
                center = Offset(w * 0.34f, h * 0.36f),
            )
            drawLine(
                color = inkColor,
                start = Offset(w * 0.50f, h * 0.36f),
                end = Offset(w * 0.72f, h * 0.36f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = inkColor,
                start = Offset(w * 0.28f, h * 0.55f),
                end = Offset(w * 0.72f, h * 0.55f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = inkColor,
                start = Offset(w * 0.28f, h * 0.69f),
                end = Offset(w * 0.56f, h * 0.69f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
        }

        SemanticIconGlyph.PHONE_HANDSET -> {
            val handset = Path().apply {
                moveTo(w * 0.22f, h * 0.24f)
                lineTo(w * 0.34f, h * 0.14f)
                lineTo(w * 0.44f, h * 0.30f)
                lineTo(w * 0.35f, h * 0.40f)
                quadraticTo(w * 0.42f, h * 0.58f, w * 0.60f, h * 0.65f)
                lineTo(w * 0.70f, h * 0.56f)
                lineTo(w * 0.86f, h * 0.66f)
                lineTo(w * 0.76f, h * 0.78f)
                quadraticTo(w * 0.38f, h * 0.76f, w * 0.22f, h * 0.24f)
                close()
            }
            drawPath(path = handset, color = inkColor, style = stroke)
            drawArc(
                color = orangeAccent,
                startAngle = -78f,
                sweepAngle = 68f,
                useCenter = false,
                topLeft = Offset(w * 0.46f, h * 0.14f),
                size = Size(w * 0.38f, h * 0.38f),
                style = stroke,
            )
        }

        SemanticIconGlyph.CONTACTS_ID -> {
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.14f, h * 0.14f),
                size = Size(w * 0.72f, h * 0.72f),
                cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
                style = stroke,
            )
            drawCircle(
                color = inkColor,
                radius = w * 0.11f,
                center = Offset(w * 0.44f, h * 0.39f),
                style = stroke,
            )
            val shoulders = Path().apply {
                moveTo(w * 0.26f, h * 0.72f)
                quadraticTo(w * 0.44f, h * 0.54f, w * 0.62f, h * 0.72f)
            }
            drawPath(path = shoulders, color = inkColor, style = stroke)
            drawLine(
                color = orangeAccent,
                start = Offset(w * 0.74f, h * 0.28f),
                end = Offset(w * 0.74f, h * 0.72f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
        }

        SemanticIconGlyph.VIDEO_CALL -> {
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.10f, h * 0.24f),
                size = Size(w * 0.52f, h * 0.52f),
                cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                style = stroke,
            )
            val lensCone = Path().apply {
                moveTo(w * 0.62f, h * 0.40f)
                lineTo(w * 0.88f, h * 0.26f)
                lineTo(w * 0.88f, h * 0.74f)
                lineTo(w * 0.62f, h * 0.60f)
                close()
            }
            drawPath(path = lensCone, color = inkColor, style = stroke)
            drawCircle(
                color = orangeAccent,
                radius = dotR,
                center = Offset(w * 0.25f, h * 0.39f),
            )
        }

        SemanticIconGlyph.AI_SPARKLE -> {
            val star = Path().apply {
                moveTo(cx, h * 0.10f)
                lineTo(w * 0.60f, h * 0.40f)
                lineTo(w * 0.90f, cy)
                lineTo(w * 0.60f, h * 0.60f)
                lineTo(cx, h * 0.90f)
                lineTo(w * 0.40f, h * 0.60f)
                lineTo(w * 0.10f, cy)
                lineTo(w * 0.40f, h * 0.40f)
                close()
            }
            drawPath(path = star, color = inkColor, style = stroke)
            drawCircle(
                color = orangeAccent,
                radius = dotR * 1.15f,
                center = Offset(cx, cy),
            )
            drawCircle(
                color = orangeAccent,
                radius = dotR * 0.65f,
                center = Offset(w * 0.82f, h * 0.18f),
            )
        }

        SemanticIconGlyph.CODE_TERMINAL -> {
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.10f, h * 0.16f),
                size = Size(w * 0.80f, h * 0.68f),
                cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
                style = stroke,
            )
            val prompt = Path().apply {
                moveTo(w * 0.26f, h * 0.36f)
                lineTo(w * 0.43f, h * 0.50f)
                lineTo(w * 0.26f, h * 0.64f)
            }
            drawPath(path = prompt, color = inkColor, style = stroke)
            drawLine(
                color = orangeAccent,
                start = Offset(w * 0.51f, h * 0.64f),
                end = Offset(w * 0.72f, h * 0.64f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
        }

        SemanticIconGlyph.GIT_NODE -> {
            drawLine(
                color = inkColor,
                start = Offset(w * 0.30f, h * 0.28f),
                end = Offset(w * 0.30f, h * 0.72f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            val branch = Path().apply {
                moveTo(w * 0.30f, h * 0.64f)
                quadraticTo(w * 0.58f, h * 0.60f, w * 0.69f, h * 0.39f)
            }
            drawPath(path = branch, color = inkColor, style = stroke)
            drawCircle(
                color = inkColor,
                radius = w * 0.085f,
                center = Offset(w * 0.30f, h * 0.20f),
                style = stroke,
            )
            drawCircle(
                color = inkColor,
                radius = w * 0.085f,
                center = Offset(w * 0.30f, h * 0.80f),
                style = stroke,
            )
            drawCircle(
                color = orangeAccent,
                radius = w * 0.105f,
                center = Offset(w * 0.70f, h * 0.30f),
            )
        }

        SemanticIconGlyph.SPOTIFY_WAVES -> {
            drawCircle(
                color = inkColor,
                radius = w * 0.40f,
                center = Offset(cx, cy),
                style = stroke,
            )
            val wave1 = Path().apply {
                moveTo(w * 0.26f, h * 0.38f)
                quadraticTo(cx, h * 0.29f, w * 0.74f, h * 0.40f)
            }
            val wave2 = Path().apply {
                moveTo(w * 0.30f, h * 0.52f)
                quadraticTo(cx, h * 0.44f, w * 0.70f, h * 0.53f)
            }
            val wave3 = Path().apply {
                moveTo(w * 0.35f, h * 0.66f)
                quadraticTo(cx, h * 0.60f, w * 0.65f, h * 0.67f)
            }
            drawPath(path = wave1, color = orangeAccent, style = stroke)
            drawPath(path = wave2, color = inkColor, style = stroke)
            drawPath(path = wave3, color = inkColor, style = stroke)
        }

        SemanticIconGlyph.MUSIC_NOTE -> {
            val beam = Path().apply {
                moveTo(w * 0.36f, h * 0.68f)
                lineTo(w * 0.36f, h * 0.24f)
                lineTo(w * 0.74f, h * 0.16f)
                lineTo(w * 0.74f, h * 0.60f)
            }
            drawPath(path = beam, color = inkColor, style = stroke)
            drawCircle(
                color = orangeAccent,
                radius = w * 0.105f,
                center = Offset(w * 0.28f, h * 0.73f),
            )
            drawCircle(
                color = inkColor,
                radius = w * 0.095f,
                center = Offset(w * 0.66f, h * 0.65f),
                style = stroke,
            )
        }

        SemanticIconGlyph.HEADPHONES_EQ -> {
            drawArc(
                color = inkColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.18f, h * 0.18f),
                size = Size(w * 0.64f, h * 0.64f),
                style = stroke,
            )
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.14f, h * 0.48f),
                size = Size(w * 0.15f, h * 0.32f),
                cornerRadius = CornerRadius(w * 0.07f, w * 0.07f),
                style = stroke,
            )
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.71f, h * 0.48f),
                size = Size(w * 0.15f, h * 0.32f),
                cornerRadius = CornerRadius(w * 0.07f, w * 0.07f),
                style = stroke,
            )
            drawLine(
                color = orangeAccent,
                start = Offset(w * 0.42f, h * 0.56f),
                end = Offset(w * 0.42f, h * 0.74f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = orangeAccent,
                start = Offset(cx, h * 0.48f),
                end = Offset(cx, h * 0.74f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = orangeAccent,
                start = Offset(w * 0.58f, h * 0.60f),
                end = Offset(w * 0.58f, h * 0.74f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
        }

        SemanticIconGlyph.MIC_WAVE -> {
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.36f, h * 0.12f),
                size = Size(w * 0.28f, h * 0.44f),
                cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
                style = stroke,
            )
            drawArc(
                color = inkColor,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.24f, h * 0.30f),
                size = Size(w * 0.52f, h * 0.40f),
                style = stroke,
            )
            drawLine(
                color = inkColor,
                start = Offset(cx, h * 0.70f),
                end = Offset(cx, h * 0.87f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = inkColor,
                start = Offset(w * 0.34f, h * 0.87f),
                end = Offset(w * 0.66f, h * 0.87f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = orangeAccent,
                radius = dotR * 0.9f,
                center = Offset(cx, h * 0.30f),
            )
        }

        SemanticIconGlyph.VIDEO_PLAY -> {
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.10f, h * 0.18f),
                size = Size(w * 0.80f, h * 0.64f),
                cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
                style = stroke,
            )
            // better-ui optical nudge toward apex (+0.03f * w)
            val play = Path().apply {
                moveTo(w * 0.42f, h * 0.34f)
                lineTo(w * 0.68f, cy)
                lineTo(w * 0.42f, h * 0.66f)
                close()
            }
            drawPath(path = play, color = orangeAccent)
        }

        SemanticIconGlyph.CAMERA_SHUTTER -> {
            val body = Path().apply {
                moveTo(w * 0.10f, h * 0.34f)
                quadraticTo(w * 0.10f, h * 0.25f, w * 0.19f, h * 0.25f)
                lineTo(w * 0.31f, h * 0.25f)
                lineTo(w * 0.37f, h * 0.15f)
                lineTo(w * 0.63f, h * 0.15f)
                lineTo(w * 0.69f, h * 0.25f)
                lineTo(w * 0.81f, h * 0.25f)
                quadraticTo(w * 0.90f, h * 0.25f, w * 0.90f, h * 0.34f)
                lineTo(w * 0.90f, h * 0.74f)
                quadraticTo(w * 0.90f, h * 0.83f, w * 0.81f, h * 0.83f)
                lineTo(w * 0.19f, h * 0.83f)
                quadraticTo(w * 0.10f, h * 0.83f, w * 0.10f, h * 0.74f)
                close()
            }
            drawPath(path = body, color = inkColor, style = stroke)
            drawCircle(
                color = inkColor,
                radius = w * 0.17f,
                center = Offset(cx, h * 0.54f),
                style = stroke,
            )
            drawCircle(
                color = orangeAccent,
                radius = dotR * 0.9f,
                center = Offset(w * 0.77f, h * 0.18f),
            )
            drawCircle(
                color = orangeAccent,
                radius = dotR * 0.8f,
                center = Offset(cx, h * 0.54f),
            )
        }

        SemanticIconGlyph.PHOTO_APERTURE -> {
            val rOuter = w * 0.39f
            val rInner = w * 0.14f
            drawCircle(
                color = inkColor,
                radius = rOuter,
                center = Offset(cx, cy),
                style = stroke,
            )
            for (k in 0 until 6) {
                val a0 = (k * 60f) * (PI.toFloat() / 180f)
                val a1 = ((k * 60f) + 52f) * (PI.toFloat() / 180f)
                drawLine(
                    color = inkColor,
                    start = Offset(cx + cos(a0) * rInner, cy + sin(a0) * rInner),
                    end = Offset(cx + cos(a1) * rOuter, cy + sin(a1) * rOuter),
                    strokeWidth = s * 0.85f,
                    cap = StrokeCap.Round,
                )
            }
            drawCircle(
                color = orangeAccent,
                radius = rInner,
                center = Offset(cx, cy),
                style = stroke,
            )
        }

        SemanticIconGlyph.CREATIVE_CANVAS -> {
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.14f, h * 0.24f),
                size = Size(w * 0.60f, h * 0.60f),
                cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                style = stroke,
            )
            drawLine(
                color = inkColor,
                start = Offset(w * 0.44f, h * 0.56f),
                end = Offset(w * 0.86f, h * 0.14f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = orangeAccent,
                radius = dotR * 1.1f,
                center = Offset(w * 0.44f, h * 0.56f),
            )
            drawCircle(
                color = orangeAccent,
                radius = dotR * 0.75f,
                center = Offset(w * 0.86f, h * 0.14f),
            )
        }

        SemanticIconGlyph.MAIL_ENVELOPE -> {
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.10f, h * 0.20f),
                size = Size(w * 0.80f, h * 0.60f),
                cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                style = stroke,
            )
            val flap = Path().apply {
                moveTo(w * 0.14f, h * 0.26f)
                lineTo(cx, h * 0.54f)
                lineTo(w * 0.86f, h * 0.26f)
            }
            drawPath(path = flap, color = inkColor, style = stroke)
            drawCircle(
                color = orangeAccent,
                radius = dotR,
                center = Offset(cx, h * 0.54f),
            )
        }

        SemanticIconGlyph.BROWSER_COMPASS -> {
            val r = w * 0.39f
            drawCircle(
                color = inkColor,
                radius = r,
                center = Offset(cx, cy),
                style = stroke,
            )
            val north = Path().apply {
                moveTo(cx, h * 0.22f)
                lineTo(w * 0.60f, cy)
                lineTo(w * 0.40f, cy)
                close()
            }
            val south = Path().apply {
                moveTo(w * 0.40f, cy)
                lineTo(w * 0.60f, cy)
                lineTo(cx, h * 0.78f)
                close()
            }
            drawPath(path = north, color = orangeAccent)
            drawPath(path = south, color = inkColor, style = stroke)
        }

        SemanticIconGlyph.SEARCH_LENS -> {
            val lensCenter = Offset(w * 0.42f, h * 0.42f)
            drawCircle(
                color = inkColor,
                radius = w * 0.26f,
                center = lensCenter,
                style = stroke,
            )
            drawLine(
                color = inkColor,
                start = Offset(w * 0.61f, h * 0.61f),
                end = Offset(w * 0.86f, h * 0.86f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = orangeAccent,
                radius = dotR,
                center = lensCenter,
            )
        }

        SemanticIconGlyph.CALENDAR_DATE -> {
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.14f, h * 0.20f),
                size = Size(w * 0.72f, h * 0.66f),
                cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                style = stroke,
            )
            drawLine(
                color = inkColor,
                start = Offset(w * 0.14f, h * 0.40f),
                end = Offset(w * 0.86f, h * 0.40f),
                strokeWidth = s,
            )
            drawLine(
                color = inkColor,
                start = Offset(w * 0.34f, h * 0.11f),
                end = Offset(w * 0.34f, h * 0.26f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = inkColor,
                start = Offset(w * 0.66f, h * 0.11f),
                end = Offset(w * 0.66f, h * 0.26f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawRoundRect(
                color = orangeAccent,
                topLeft = Offset(w * 0.29f, h * 0.54f),
                size = Size(w * 0.18f, h * 0.18f),
                cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
            )
        }

        SemanticIconGlyph.CLOCK_CHRONO -> {
            val r = w * 0.39f
            drawCircle(
                color = inkColor,
                radius = r,
                center = Offset(cx, cy),
                style = stroke,
            )
            drawLine(
                color = inkColor,
                start = Offset(cx, cy),
                end = Offset(cx, h * 0.27f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = inkColor,
                start = Offset(cx, cy),
                end = Offset(w * 0.69f, cy),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = orangeAccent,
                start = Offset(cx, cy),
                end = Offset(w * 0.33f, h * 0.67f),
                strokeWidth = s * 0.85f,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = orangeAccent,
                radius = dotR * 0.85f,
                center = Offset(cx, cy),
            )
        }

        SemanticIconGlyph.CALCULATOR_GRID -> {
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.18f, h * 0.10f),
                size = Size(w * 0.64f, h * 0.80f),
                cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                style = stroke,
            )
            drawLine(
                color = inkColor,
                start = Offset(w * 0.31f, h * 0.28f),
                end = Offset(w * 0.69f, h * 0.28f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawCircle(color = inkColor, radius = dotR * 0.7f, center = Offset(w * 0.34f, h * 0.49f))
            drawCircle(color = inkColor, radius = dotR * 0.7f, center = Offset(cx, h * 0.49f))
            drawCircle(color = inkColor, radius = dotR * 0.7f, center = Offset(w * 0.66f, h * 0.49f))
            drawCircle(color = inkColor, radius = dotR * 0.7f, center = Offset(w * 0.34f, h * 0.68f))
            drawCircle(color = inkColor, radius = dotR * 0.7f, center = Offset(cx, h * 0.68f))
            drawCircle(color = orangeAccent, radius = dotR * 0.9f, center = Offset(w * 0.66f, h * 0.68f))
        }

        SemanticIconGlyph.NOTES_STYLUS -> {
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.14f, h * 0.14f),
                size = Size(w * 0.54f, h * 0.72f),
                cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                style = stroke,
            )
            drawLine(
                color = inkColor,
                start = Offset(w * 0.27f, h * 0.34f),
                end = Offset(w * 0.55f, h * 0.34f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = inkColor,
                start = Offset(w * 0.27f, h * 0.52f),
                end = Offset(w * 0.47f, h * 0.52f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = inkColor,
                start = Offset(w * 0.56f, h * 0.66f),
                end = Offset(w * 0.87f, h * 0.22f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = orangeAccent,
                radius = dotR * 0.9f,
                center = Offset(w * 0.56f, h * 0.66f),
            )
        }

        SemanticIconGlyph.CLOUD_DRIVE -> {
            val cloud = Path().apply {
                moveTo(w * 0.26f, h * 0.72f)
                cubicTo(w * 0.10f, h * 0.72f, w * 0.10f, h * 0.46f, w * 0.27f, h * 0.44f)
                cubicTo(w * 0.31f, h * 0.22f, w * 0.65f, h * 0.20f, w * 0.71f, h * 0.43f)
                cubicTo(w * 0.88f, h * 0.44f, w * 0.88f, h * 0.72f, w * 0.73f, h * 0.72f)
                close()
            }
            drawPath(path = cloud, color = inkColor, style = stroke)
            drawLine(
                color = orangeAccent,
                start = Offset(cx, h * 0.60f),
                end = Offset(cx, h * 0.42f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            val arrow = Path().apply {
                moveTo(w * 0.41f, h * 0.50f)
                lineTo(cx, h * 0.41f)
                lineTo(w * 0.59f, h * 0.50f)
            }
            drawPath(path = arrow, color = orangeAccent, style = stroke)
        }

        SemanticIconGlyph.FOLDER_STORAGE -> {
            val folder = Path().apply {
                moveTo(w * 0.12f, h * 0.24f)
                lineTo(w * 0.40f, h * 0.24f)
                lineTo(w * 0.49f, h * 0.34f)
                lineTo(w * 0.88f, h * 0.34f)
                lineTo(w * 0.88f, h * 0.78f)
                lineTo(w * 0.12f, h * 0.78f)
                close()
            }
            drawPath(path = folder, color = inkColor, style = stroke)
            drawLine(
                color = orangeAccent,
                start = Offset(w * 0.58f, h * 0.54f),
                end = Offset(w * 0.76f, h * 0.54f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
        }

        SemanticIconGlyph.SCANNER_PRINTER -> {
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.12f, h * 0.34f),
                size = Size(w * 0.76f, h * 0.34f),
                cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                style = stroke,
            )
            drawLine(
                color = inkColor,
                start = Offset(w * 0.30f, h * 0.34f),
                end = Offset(w * 0.30f, h * 0.14f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = inkColor,
                start = Offset(w * 0.30f, h * 0.14f),
                end = Offset(w * 0.70f, h * 0.14f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = inkColor,
                start = Offset(w * 0.70f, h * 0.14f),
                end = Offset(w * 0.70f, h * 0.34f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.30f, h * 0.68f),
                size = Size(w * 0.40f, h * 0.18f),
                cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
                style = stroke,
            )
            drawLine(
                color = orangeAccent,
                start = Offset(w * 0.24f, h * 0.51f),
                end = Offset(w * 0.76f, h * 0.51f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
        }

        SemanticIconGlyph.BANK_COLUMNS -> {
            val roof = Path().apply {
                moveTo(w * 0.14f, h * 0.36f)
                lineTo(cx, h * 0.14f)
                lineTo(w * 0.86f, h * 0.36f)
                close()
            }
            drawPath(path = roof, color = inkColor, style = stroke)
            drawLine(
                color = inkColor,
                start = Offset(w * 0.28f, h * 0.44f),
                end = Offset(w * 0.28f, h * 0.74f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = inkColor,
                start = Offset(cx, h * 0.44f),
                end = Offset(cx, h * 0.74f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = inkColor,
                start = Offset(w * 0.72f, h * 0.44f),
                end = Offset(w * 0.72f, h * 0.74f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = inkColor,
                start = Offset(w * 0.14f, h * 0.84f),
                end = Offset(w * 0.86f, h * 0.84f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = orangeAccent,
                radius = dotR * 0.8f,
                center = Offset(cx, h * 0.27f),
            )
        }

        SemanticIconGlyph.WALLET_CARD -> {
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.10f, h * 0.22f),
                size = Size(w * 0.80f, h * 0.56f),
                cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                style = stroke,
            )
            drawLine(
                color = inkColor,
                start = Offset(w * 0.10f, h * 0.40f),
                end = Offset(w * 0.90f, h * 0.40f),
                strokeWidth = s,
            )
            drawRoundRect(
                color = orangeAccent,
                topLeft = Offset(w * 0.21f, h * 0.52f),
                size = Size(w * 0.18f, h * 0.13f),
                cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
            )
        }

        SemanticIconGlyph.SHOPPING_BAG -> {
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.18f, h * 0.32f),
                size = Size(w * 0.64f, h * 0.54f),
                cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                style = stroke,
            )
            drawArc(
                color = inkColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.34f, h * 0.14f),
                size = Size(w * 0.32f, h * 0.34f),
                style = stroke,
            )
            drawCircle(
                color = orangeAccent,
                radius = dotR,
                center = Offset(w * 0.66f, h * 0.50f),
            )
        }

        SemanticIconGlyph.FOOD_FORK -> {
            // Left precision fork
            drawLine(
                color = inkColor,
                start = Offset(w * 0.32f, h * 0.16f),
                end = Offset(w * 0.32f, h * 0.84f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            val forkU = Path().apply {
                moveTo(w * 0.20f, h * 0.16f)
                lineTo(w * 0.20f, h * 0.38f)
                quadraticTo(w * 0.32f, h * 0.46f, w * 0.44f, h * 0.38f)
                lineTo(w * 0.44f, h * 0.16f)
            }
            drawPath(path = forkU, color = inkColor, style = stroke)
            // Right knife
            drawLine(
                color = inkColor,
                start = Offset(w * 0.68f, h * 0.16f),
                end = Offset(w * 0.68f, h * 0.84f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = orangeAccent,
                radius = dotR,
                center = Offset(w * 0.68f, h * 0.30f),
            )
        }

        SemanticIconGlyph.MAP_NAVIGATION -> {
            val pin = Path().apply {
                moveTo(cx, h * 0.78f)
                lineTo(w * 0.27f, h * 0.46f)
                arcTo(
                    rect = Rect(w * 0.25f, h * 0.14f, w * 0.75f, h * 0.60f),
                    startAngleDegrees = 162f,
                    sweepAngleDegrees = 216f,
                    forceMoveTo = false,
                )
                close()
            }
            drawPath(path = pin, color = inkColor, style = stroke)
            drawLine(
                color = inkColor,
                start = Offset(w * 0.24f, h * 0.86f),
                end = Offset(w * 0.76f, h * 0.86f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = orangeAccent,
                radius = dotR * 1.1f,
                center = Offset(cx, h * 0.36f),
            )
        }

        SemanticIconGlyph.CAR_MOBILITY -> {
            val cabin = Path().apply {
                moveTo(w * 0.22f, h * 0.46f)
                lineTo(w * 0.32f, h * 0.22f)
                lineTo(w * 0.68f, h * 0.22f)
                lineTo(w * 0.78f, h * 0.46f)
            }
            drawPath(path = cabin, color = inkColor, style = stroke)
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.12f, h * 0.46f),
                size = Size(w * 0.76f, h * 0.26f),
                cornerRadius = CornerRadius(w * 0.09f, w * 0.09f),
                style = stroke,
            )
            drawLine(
                color = inkColor,
                start = Offset(w * 0.25f, h * 0.72f),
                end = Offset(w * 0.25f, h * 0.84f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = inkColor,
                start = Offset(w * 0.75f, h * 0.72f),
                end = Offset(w * 0.75f, h * 0.84f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawCircle(color = orangeAccent, radius = dotR * 0.85f, center = Offset(w * 0.27f, h * 0.59f))
            drawCircle(color = orangeAccent, radius = dotR * 0.85f, center = Offset(w * 0.73f, h * 0.59f))
        }

        SemanticIconGlyph.TRANSIT_METRO -> {
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.24f, h * 0.14f),
                size = Size(w * 0.52f, h * 0.58f),
                cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
                style = stroke,
            )
            drawLine(
                color = inkColor,
                start = Offset(w * 0.26f, h * 0.44f),
                end = Offset(w * 0.74f, h * 0.44f),
                strokeWidth = s,
            )
            drawLine(
                color = inkColor,
                start = Offset(w * 0.36f, h * 0.72f),
                end = Offset(w * 0.24f, h * 0.86f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = inkColor,
                start = Offset(w * 0.64f, h * 0.72f),
                end = Offset(w * 0.76f, h * 0.86f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawCircle(color = orangeAccent, radius = dotR * 0.8f, center = Offset(w * 0.38f, h * 0.58f))
            drawCircle(color = orangeAccent, radius = dotR * 0.8f, center = Offset(w * 0.62f, h * 0.58f))
        }

        SemanticIconGlyph.TELECOM_TOWER -> {
            val mast = Path().apply {
                moveTo(w * 0.28f, h * 0.86f)
                lineTo(cx, h * 0.26f)
                lineTo(w * 0.72f, h * 0.86f)
            }
            drawPath(path = mast, color = inkColor, style = stroke)
            drawLine(
                color = inkColor,
                start = Offset(w * 0.36f, h * 0.64f),
                end = Offset(w * 0.64f, h * 0.64f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawArc(
                color = inkColor,
                startAngle = -50f,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = Offset(w * 0.24f, h * 0.08f),
                size = Size(w * 0.52f, h * 0.36f),
                style = stroke,
            )
            drawArc(
                color = inkColor,
                startAngle = 130f,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = Offset(w * 0.24f, h * 0.08f),
                size = Size(w * 0.52f, h * 0.36f),
                style = stroke,
            )
            drawCircle(
                color = orangeAccent,
                radius = dotR * 1.1f,
                center = Offset(cx, h * 0.22f),
            )
        }

        SemanticIconGlyph.SMART_HOME -> {
            val house = Path().apply {
                moveTo(w * 0.14f, h * 0.46f)
                lineTo(cx, h * 0.16f)
                lineTo(w * 0.86f, h * 0.46f)
            }
            drawPath(path = house, color = inkColor, style = stroke)
            val walls = Path().apply {
                moveTo(w * 0.24f, h * 0.42f)
                lineTo(w * 0.24f, h * 0.84f)
                lineTo(w * 0.76f, h * 0.84f)
                lineTo(w * 0.76f, h * 0.42f)
            }
            drawPath(path = walls, color = inkColor, style = stroke)
            drawCircle(
                color = orangeAccent,
                radius = w * 0.105f,
                center = Offset(cx, h * 0.60f),
                style = stroke,
            )
            drawCircle(
                color = orangeAccent,
                radius = dotR * 0.65f,
                center = Offset(cx, h * 0.60f),
            )
        }

        SemanticIconGlyph.GAME_CONTROLLER -> {
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.10f, h * 0.26f),
                size = Size(w * 0.80f, h * 0.48f),
                cornerRadius = CornerRadius(w * 0.22f, w * 0.22f),
                style = stroke,
            )
            drawLine(
                color = inkColor,
                start = Offset(w * 0.24f, cy),
                end = Offset(w * 0.40f, cy),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = inkColor,
                start = Offset(w * 0.32f, h * 0.42f),
                end = Offset(w * 0.32f, h * 0.58f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawCircle(color = orangeAccent, radius = dotR * 0.85f, center = Offset(w * 0.63f, h * 0.45f))
            drawCircle(color = orangeAccent, radius = dotR * 0.85f, center = Offset(w * 0.73f, h * 0.55f))
        }

        SemanticIconGlyph.HEALTH_HEART -> {
            val heart = Path().apply {
                moveTo(cx, h * 0.82f)
                cubicTo(w * 0.10f, h * 0.56f, w * 0.12f, h * 0.20f, w * 0.35f, h * 0.20f)
                cubicTo(w * 0.44f, h * 0.20f, cx, h * 0.28f, cx, h * 0.33f)
                cubicTo(cx, h * 0.28f, w * 0.56f, h * 0.20f, w * 0.65f, h * 0.20f)
                cubicTo(w * 0.88f, h * 0.20f, w * 0.90f, h * 0.56f, cx, h * 0.82f)
                close()
            }
            drawPath(path = heart, color = inkColor, style = stroke)
            val ecg = Path().apply {
                moveTo(w * 0.25f, h * 0.50f)
                lineTo(w * 0.39f, h * 0.50f)
                lineTo(w * 0.46f, h * 0.38f)
                lineTo(w * 0.54f, h * 0.62f)
                lineTo(w * 0.61f, h * 0.50f)
                lineTo(w * 0.75f, h * 0.50f)
            }
            drawPath(path = ecg, color = orangeAccent, style = stroke)
        }

        SemanticIconGlyph.SHIELD_KEY -> {
            val shield = Path().apply {
                moveTo(cx, h * 0.12f)
                lineTo(w * 0.82f, h * 0.22f)
                lineTo(w * 0.82f, h * 0.52f)
                quadraticTo(w * 0.80f, h * 0.74f, cx, h * 0.88f)
                quadraticTo(w * 0.20f, h * 0.74f, w * 0.18f, h * 0.52f)
                lineTo(w * 0.18f, h * 0.22f)
                close()
            }
            drawPath(path = shield, color = inkColor, style = stroke)
            drawCircle(
                color = orangeAccent,
                radius = dotR * 1.05f,
                center = Offset(cx, h * 0.43f),
            )
            drawLine(
                color = orangeAccent,
                start = Offset(cx, h * 0.45f),
                end = Offset(cx, h * 0.65f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
        }

        SemanticIconGlyph.WEATHER_ATMOS -> {
            drawCircle(
                color = orangeAccent,
                radius = w * 0.13f,
                center = Offset(w * 0.68f, h * 0.31f),
            )
            val cloud = Path().apply {
                moveTo(w * 0.24f, h * 0.78f)
                cubicTo(w * 0.10f, h * 0.78f, w * 0.10f, h * 0.54f, w * 0.26f, h * 0.52f)
                cubicTo(w * 0.30f, h * 0.32f, w * 0.62f, h * 0.31f, w * 0.67f, h * 0.52f)
                cubicTo(w * 0.84f, h * 0.53f, w * 0.84f, h * 0.78f, w * 0.70f, h * 0.78f)
                close()
            }
            drawPath(path = cloud, color = inkColor, style = stroke)
        }

        SemanticIconGlyph.DESKTOP_LINK -> {
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.12f, h * 0.18f),
                size = Size(w * 0.76f, h * 0.50f),
                cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                style = stroke,
            )
            drawLine(
                color = inkColor,
                start = Offset(cx, h * 0.68f),
                end = Offset(cx, h * 0.82f),
                strokeWidth = s,
            )
            drawLine(
                color = inkColor,
                start = Offset(w * 0.32f, h * 0.82f),
                end = Offset(w * 0.68f, h * 0.82f),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = orangeAccent,
                radius = dotR,
                center = Offset(w * 0.72f, h * 0.34f),
            )
        }

        SemanticIconGlyph.STORE_BAG -> {
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.16f, h * 0.28f),
                size = Size(w * 0.68f, h * 0.58f),
                cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                style = stroke,
            )
            drawArc(
                color = inkColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.36f, h * 0.12f),
                size = Size(w * 0.28f, h * 0.30f),
                style = stroke,
            )
            // better-ui optical play/install wedge
            val wedge = Path().apply {
                moveTo(w * 0.43f, h * 0.44f)
                lineTo(w * 0.63f, h * 0.57f)
                lineTo(w * 0.43f, h * 0.70f)
                close()
            }
            drawPath(path = wedge, color = orangeAccent)
        }

        SemanticIconGlyph.SETTINGS_SLIDERS -> {
            val yTop = h * 0.34f
            val yBot = h * 0.66f
            val kTopX = w * 0.36f
            val kBotX = w * 0.64f
            val knobR = w * 0.11f

            drawLine(
                color = inkColor,
                start = Offset(w * 0.14f, yTop),
                end = Offset(kTopX - knobR, yTop),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = inkColor,
                start = Offset(kTopX + knobR, yTop),
                end = Offset(w * 0.86f, yTop),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = inkColor,
                radius = knobR,
                center = Offset(kTopX, yTop),
                style = stroke,
            )
            drawCircle(
                color = orangeAccent,
                radius = knobR * 0.55f,
                center = Offset(kTopX, yTop),
            )

            drawLine(
                color = inkColor,
                start = Offset(w * 0.14f, yBot),
                end = Offset(kBotX - knobR, yBot),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = inkColor,
                start = Offset(kBotX + knobR, yBot),
                end = Offset(w * 0.86f, yBot),
                strokeWidth = s,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = inkColor,
                radius = knobR,
                center = Offset(kBotX, yBot),
                style = stroke,
            )
            drawCircle(
                color = orangeAccent,
                radius = knobR * 0.55f,
                center = Offset(kBotX, yBot),
            )
        }
    }
}

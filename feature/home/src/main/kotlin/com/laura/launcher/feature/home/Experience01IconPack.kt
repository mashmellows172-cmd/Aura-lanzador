package com.laura.launcher.feature.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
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
 * Propuesta 01 — Nothing Pure Matrix Bespoke Vector Icon Pack.
 * Zero-box architectural 1.5.dp linework with corner registration micro-dots
 * and one deliberate Nothing Red focal LED dot or needle per glyph.
 */
@Composable
internal fun PureMatrixThemeIcon(
    app: AppEntry,
    inkColor: Color,
    accentColor: Color,
    size: Dp = 28.dp,
    modifier: Modifier = Modifier,
) {
    val glyph = remember(app.packageName, app.customLabel) {
        ThemeIconClassifier.classify(app)
    }
    val path = remember { Path() }

    Canvas(modifier = modifier.size(size)) {
        val regInset = 1.4.dp.toPx()
        val regRadius = 0.8.dp.toPx()
        val regColor = inkColor.copy(alpha = 0.18f)
        drawCircle(regColor, regRadius, Offset(regInset, regInset))
        drawCircle(regColor, regRadius, Offset(this.size.width - regInset, regInset))
        drawCircle(regColor, regRadius, Offset(regInset, this.size.height - regInset))
        drawCircle(regColor, regRadius, Offset(this.size.width - regInset, this.size.height - regInset))

        val strokePx = 1.5.dp.toPx()
        val stroke = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val ledR = (this.size.minDimension * 0.068f).coerceIn(1.3.dp.toPx(), 1.9.dp.toPx())
        val playNudgePx = 1.dp.toPx()

        when (glyph) {
            SemanticIconGlyph.WHATSAPP,
            SemanticIconGlyph.TELEGRAM,
            SemanticIconGlyph.CHAT_BUBBLE,
            SemanticIconGlyph.SOCIAL_CAMERA,
            SemanticIconGlyph.SOCIAL_FEED,
            SemanticIconGlyph.PHONE_HANDSET,
            SemanticIconGlyph.CONTACTS_ID,
            SemanticIconGlyph.VIDEO_CALL,
            -> drawSocialAndCommsGlyph(glyph, path, inkColor, accentColor, stroke, strokePx, ledR)

            SemanticIconGlyph.AI_SPARKLE,
            SemanticIconGlyph.CODE_TERMINAL,
            SemanticIconGlyph.GIT_NODE,
            SemanticIconGlyph.SPOTIFY_WAVES,
            SemanticIconGlyph.MUSIC_NOTE,
            SemanticIconGlyph.HEADPHONES_EQ,
            SemanticIconGlyph.MIC_WAVE,
            SemanticIconGlyph.VIDEO_PLAY,
            -> drawAiDevAndAudioGlyph(glyph, path, inkColor, accentColor, stroke, strokePx, ledR, playNudgePx)

            SemanticIconGlyph.CAMERA_SHUTTER,
            SemanticIconGlyph.PHOTO_APERTURE,
            SemanticIconGlyph.CREATIVE_CANVAS,
            SemanticIconGlyph.MAIL_ENVELOPE,
            SemanticIconGlyph.BROWSER_COMPASS,
            SemanticIconGlyph.SEARCH_LENS,
            SemanticIconGlyph.CALENDAR_DATE,
            SemanticIconGlyph.CLOCK_CHRONO,
            -> drawImagingWebAndTimeGlyph(glyph, path, inkColor, accentColor, stroke, strokePx, ledR)

            SemanticIconGlyph.CALCULATOR_GRID,
            SemanticIconGlyph.NOTES_STYLUS,
            SemanticIconGlyph.CLOUD_DRIVE,
            SemanticIconGlyph.FOLDER_STORAGE,
            SemanticIconGlyph.SCANNER_PRINTER,
            SemanticIconGlyph.BANK_COLUMNS,
            SemanticIconGlyph.WALLET_CARD,
            SemanticIconGlyph.SHOPPING_BAG,
            SemanticIconGlyph.FOOD_FORK,
            -> drawProductivityAndCommerceGlyph(glyph, path, inkColor, accentColor, stroke, strokePx, ledR)

            SemanticIconGlyph.MAP_NAVIGATION,
            SemanticIconGlyph.CAR_MOBILITY,
            SemanticIconGlyph.TRANSIT_METRO,
            SemanticIconGlyph.TELECOM_TOWER,
            SemanticIconGlyph.SMART_HOME,
            SemanticIconGlyph.GAME_CONTROLLER,
            SemanticIconGlyph.HEALTH_HEART,
            SemanticIconGlyph.SHIELD_KEY,
            SemanticIconGlyph.WEATHER_ATMOS,
            SemanticIconGlyph.DESKTOP_LINK,
            SemanticIconGlyph.STORE_BAG,
            SemanticIconGlyph.SETTINGS_SLIDERS,
            -> drawMobilityAndSystemGlyph(glyph, path, inkColor, accentColor, stroke, strokePx, ledR, playNudgePx)
        }
    }
}

private fun DrawScope.drawSocialAndCommsGlyph(
    glyph: SemanticIconGlyph,
    path: Path,
    inkColor: Color,
    accentColor: Color,
    stroke: Stroke,
    strokePx: Float,
    ledR: Float,
) {
    val w = size.width
    val h = size.height
    when (glyph) {
        SemanticIconGlyph.WHATSAPP -> {
            path.reset()
            path.moveTo(w * 0.24f, h * 0.66f)
            path.lineTo(w * 0.19f, h * 0.82f)
            path.lineTo(w * 0.36f, h * 0.76f)
            drawPath(path, inkColor, style = stroke)
            drawArc(
                color = inkColor,
                startAngle = 148f,
                sweepAngle = 310f,
                useCenter = false,
                topLeft = Offset(w * 0.18f, h * 0.18f),
                size = Size(w * 0.64f, h * 0.64f),
                style = stroke,
            )
            path.reset()
            path.moveTo(w * 0.38f, h * 0.38f)
            path.quadraticTo(w * 0.42f, h * 0.56f, w * 0.60f, h * 0.61f)
            drawPath(path, inkColor, style = stroke)
            drawCircle(accentColor, ledR, Offset(w * 0.74f, h * 0.25f))
        }

        SemanticIconGlyph.TELEGRAM -> {
            path.reset()
            path.moveTo(w * 0.82f, h * 0.22f)
            path.lineTo(w * 0.16f, h * 0.49f)
            path.lineTo(w * 0.44f, h * 0.57f)
            path.lineTo(w * 0.67f, h * 0.78f)
            path.close()
            drawPath(path, inkColor, style = stroke)
            drawLine(inkColor, Offset(w * 0.44f, h * 0.57f), Offset(w * 0.82f, h * 0.22f), strokePx, StrokeCap.Round)
            drawCircle(accentColor, ledR, Offset(w * 0.82f, h * 0.22f))
        }

        SemanticIconGlyph.CHAT_BUBBLE -> {
            path.reset()
            path.moveTo(w * 0.22f, h * 0.22f)
            path.lineTo(w * 0.78f, h * 0.22f)
            path.quadraticTo(w * 0.84f, h * 0.22f, w * 0.84f, h * 0.29f)
            path.lineTo(w * 0.84f, h * 0.64f)
            path.quadraticTo(w * 0.84f, h * 0.71f, w * 0.78f, h * 0.71f)
            path.lineTo(w * 0.39f, h * 0.71f)
            path.lineTo(w * 0.20f, h * 0.82f)
            path.lineTo(w * 0.22f, h * 0.70f)
            path.quadraticTo(w * 0.16f, h * 0.69f, w * 0.16f, h * 0.64f)
            path.lineTo(w * 0.16f, h * 0.29f)
            path.quadraticTo(w * 0.16f, h * 0.22f, w * 0.22f, h * 0.22f)
            path.close()
            drawPath(path, inkColor, style = stroke)
            drawLine(inkColor, Offset(w * 0.32f, h * 0.42f), Offset(w * 0.66f, h * 0.42f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.32f, h * 0.55f), Offset(w * 0.54f, h * 0.55f), strokePx, StrokeCap.Round)
            drawCircle(accentColor, ledR, Offset(w * 0.70f, h * 0.55f))
        }

        SemanticIconGlyph.SOCIAL_CAMERA -> {
            val cr = w * 0.16f
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.18f, h * 0.18f),
                size = Size(w * 0.64f, h * 0.64f),
                cornerRadius = CornerRadius(cr, cr),
                style = stroke,
            )
            drawCircle(inkColor, w * 0.15f, Offset(w * 0.50f, h * 0.50f), style = stroke)
            drawCircle(accentColor, ledR, Offset(w * 0.69f, h * 0.31f))
        }

        SemanticIconGlyph.SOCIAL_FEED -> {
            val cr = w * 0.10f
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.18f, h * 0.18f),
                size = Size(w * 0.64f, h * 0.64f),
                cornerRadius = CornerRadius(cr, cr),
                style = stroke,
            )
            drawCircle(inkColor, w * 0.07f, Offset(w * 0.33f, h * 0.34f), style = stroke)
            drawLine(inkColor, Offset(w * 0.47f, h * 0.34f), Offset(w * 0.68f, h * 0.34f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.28f, h * 0.52f), Offset(w * 0.72f, h * 0.52f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.28f, h * 0.66f), Offset(w * 0.58f, h * 0.66f), strokePx, StrokeCap.Round)
            drawCircle(accentColor, ledR, Offset(w * 0.70f, h * 0.66f))
        }

        SemanticIconGlyph.PHONE_HANDSET -> {
            path.reset()
            path.moveTo(w * 0.26f, h * 0.22f)
            path.lineTo(w * 0.38f, h * 0.22f)
            path.lineTo(w * 0.42f, h * 0.37f)
            path.lineTo(w * 0.34f, h * 0.44f)
            path.quadraticTo(w * 0.41f, h * 0.59f, w * 0.56f, h * 0.66f)
            path.lineTo(w * 0.63f, h * 0.58f)
            path.lineTo(w * 0.78f, h * 0.62f)
            path.lineTo(w * 0.78f, h * 0.74f)
            path.quadraticTo(w * 0.76f, h * 0.82f, w * 0.66f, h * 0.81f)
            path.quadraticTo(w * 0.24f, h * 0.76f, w * 0.19f, h * 0.34f)
            path.quadraticTo(w * 0.18f, h * 0.24f, w * 0.26f, h * 0.22f)
            path.close()
            drawPath(path, inkColor, style = stroke)
            drawCircle(accentColor, ledR, Offset(w * 0.72f, h * 0.28f))
        }

        SemanticIconGlyph.CONTACTS_ID -> {
            val cr = w * 0.10f
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.18f, h * 0.22f),
                size = Size(w * 0.64f, h * 0.56f),
                cornerRadius = CornerRadius(cr, cr),
                style = stroke,
            )
            drawCircle(inkColor, w * 0.09f, Offset(w * 0.44f, h * 0.41f), style = stroke)
            drawArc(
                color = inkColor,
                startAngle = 195f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(w * 0.28f, h * 0.53f),
                size = Size(w * 0.32f, h * 0.26f),
                style = stroke,
            )
            drawCircle(accentColor, ledR, Offset(w * 0.70f, h * 0.34f))
        }

        SemanticIconGlyph.VIDEO_CALL -> {
            val cr = w * 0.09f
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.16f, h * 0.28f),
                size = Size(w * 0.46f, h * 0.44f),
                cornerRadius = CornerRadius(cr, cr),
                style = stroke,
            )
            path.reset()
            path.moveTo(w * 0.62f, h * 0.42f)
            path.lineTo(w * 0.84f, h * 0.30f)
            path.lineTo(w * 0.84f, h * 0.70f)
            path.lineTo(w * 0.62f, h * 0.58f)
            path.close()
            drawPath(path, inkColor, style = stroke)
            drawCircle(accentColor, ledR, Offset(w * 0.27f, h * 0.39f))
        }

        else -> Unit
    }
}

private fun DrawScope.drawAiDevAndAudioGlyph(
    glyph: SemanticIconGlyph,
    path: Path,
    inkColor: Color,
    accentColor: Color,
    stroke: Stroke,
    strokePx: Float,
    ledR: Float,
    playNudgePx: Float,
) {
    val w = size.width
    val h = size.height
    when (glyph) {
        SemanticIconGlyph.AI_SPARKLE -> {
            path.reset()
            path.moveTo(w * 0.50f, h * 0.15f)
            path.quadraticTo(w * 0.53f, h * 0.47f, w * 0.85f, h * 0.50f)
            path.quadraticTo(w * 0.53f, h * 0.53f, w * 0.50f, h * 0.85f)
            path.quadraticTo(w * 0.47f, h * 0.53f, w * 0.15f, h * 0.50f)
            path.quadraticTo(w * 0.47f, h * 0.47f, w * 0.50f, h * 0.15f)
            path.close()
            drawPath(path, inkColor, style = stroke)
            drawCircle(accentColor, ledR, Offset(w * 0.50f, h * 0.50f))
        }

        SemanticIconGlyph.CODE_TERMINAL -> {
            val cr = w * 0.10f
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.16f, h * 0.22f),
                size = Size(w * 0.68f, h * 0.56f),
                cornerRadius = CornerRadius(cr, cr),
                style = stroke,
            )
            path.reset()
            path.moveTo(w * 0.29f, h * 0.39f)
            path.lineTo(w * 0.42f, h * 0.50f)
            path.lineTo(w * 0.29f, h * 0.61f)
            drawPath(path, inkColor, style = stroke)
            drawLine(inkColor, Offset(w * 0.49f, h * 0.61f), Offset(w * 0.66f, h * 0.61f), strokePx, StrokeCap.Round)
            drawCircle(accentColor, ledR, Offset(w * 0.72f, h * 0.34f))
        }

        SemanticIconGlyph.GIT_NODE -> {
            val nodeR = w * 0.08f
            drawCircle(inkColor, nodeR, Offset(w * 0.32f, h * 0.26f), style = stroke)
            drawCircle(inkColor, nodeR, Offset(w * 0.32f, h * 0.74f), style = stroke)
            drawCircle(inkColor, nodeR, Offset(w * 0.70f, h * 0.42f), style = stroke)
            drawLine(inkColor, Offset(w * 0.32f, h * 0.34f), Offset(w * 0.32f, h * 0.66f), strokePx, StrokeCap.Round)
            path.reset()
            path.moveTo(w * 0.32f, h * 0.62f)
            path.quadraticTo(w * 0.52f, h * 0.60f, w * 0.64f, h * 0.48f)
            drawPath(path, inkColor, style = stroke)
            drawCircle(accentColor, ledR, Offset(w * 0.70f, h * 0.42f))
        }

        SemanticIconGlyph.SPOTIFY_WAVES -> {
            drawCircle(inkColor, w * 0.34f, Offset(w * 0.50f, h * 0.50f), style = stroke)
            drawArc(
                color = inkColor,
                startAngle = 225f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(w * 0.26f, h * 0.33f),
                size = Size(w * 0.48f, h * 0.28f),
                style = stroke,
            )
            drawArc(
                color = inkColor,
                startAngle = 228f,
                sweepAngle = 84f,
                useCenter = false,
                topLeft = Offset(w * 0.31f, h * 0.46f),
                size = Size(w * 0.38f, h * 0.22f),
                style = stroke,
            )
            drawArc(
                color = inkColor,
                startAngle = 232f,
                sweepAngle = 76f,
                useCenter = false,
                topLeft = Offset(w * 0.36f, h * 0.58f),
                size = Size(w * 0.28f, h * 0.16f),
                style = stroke,
            )
            drawCircle(accentColor, ledR, Offset(w * 0.73f, h * 0.29f))
        }

        SemanticIconGlyph.MUSIC_NOTE -> {
            drawCircle(inkColor, w * 0.085f, Offset(w * 0.30f, h * 0.70f), style = stroke)
            drawCircle(inkColor, w * 0.085f, Offset(w * 0.68f, h * 0.63f), style = stroke)
            drawLine(inkColor, Offset(w * 0.385f, h * 0.70f), Offset(w * 0.385f, h * 0.28f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.765f, h * 0.63f), Offset(w * 0.765f, h * 0.21f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.385f, h * 0.28f), Offset(w * 0.765f, h * 0.21f), strokePx, StrokeCap.Round)
            drawCircle(accentColor, ledR, Offset(w * 0.68f, h * 0.63f))
        }

        SemanticIconGlyph.HEADPHONES_EQ -> {
            drawArc(
                color = inkColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.20f, h * 0.20f),
                size = Size(w * 0.60f, h * 0.58f),
                style = stroke,
            )
            val cr = w * 0.06f
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.18f, h * 0.50f),
                size = Size(w * 0.14f, h * 0.26f),
                cornerRadius = CornerRadius(cr, cr),
                style = stroke,
            )
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.68f, h * 0.50f),
                size = Size(w * 0.14f, h * 0.26f),
                cornerRadius = CornerRadius(cr, cr),
                style = stroke,
            )
            drawCircle(accentColor, ledR, Offset(w * 0.75f, h * 0.63f))
        }

        SemanticIconGlyph.MIC_WAVE -> {
            val cr = w * 0.11f
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.39f, h * 0.18f),
                size = Size(w * 0.22f, h * 0.38f),
                cornerRadius = CornerRadius(cr, cr),
                style = stroke,
            )
            drawArc(
                color = inkColor,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.29f, h * 0.32f),
                size = Size(w * 0.42f, h * 0.36f),
                style = stroke,
            )
            drawLine(inkColor, Offset(w * 0.50f, h * 0.68f), Offset(w * 0.50f, h * 0.82f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.36f, h * 0.82f), Offset(w * 0.64f, h * 0.82f), strokePx, StrokeCap.Round)
            drawCircle(accentColor, ledR, Offset(w * 0.50f, h * 0.31f))
        }

        SemanticIconGlyph.VIDEO_PLAY -> {
            val cr = w * 0.12f
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.16f, h * 0.23f),
                size = Size(w * 0.68f, h * 0.54f),
                cornerRadius = CornerRadius(cr, cr),
                style = stroke,
            )
            // Optically centered play triangle (+1.dp horizontal nudge per better-ui)
            path.reset()
            path.moveTo(w * 0.40f + playNudgePx, h * 0.38f)
            path.lineTo(w * 0.61f + playNudgePx, h * 0.50f)
            path.lineTo(w * 0.40f + playNudgePx, h * 0.62f)
            path.close()
            drawPath(path, inkColor, style = stroke)
            drawCircle(accentColor, ledR, Offset(w * 0.74f, h * 0.33f))
        }

        else -> Unit
    }
}

private fun DrawScope.drawImagingWebAndTimeGlyph(
    glyph: SemanticIconGlyph,
    path: Path,
    inkColor: Color,
    accentColor: Color,
    stroke: Stroke,
    strokePx: Float,
    ledR: Float,
) {
    val w = size.width
    val h = size.height
    when (glyph) {
        SemanticIconGlyph.CAMERA_SHUTTER -> {
            path.reset()
            path.moveTo(w * 0.18f, h * 0.32f)
            path.lineTo(w * 0.34f, h * 0.32f)
            path.lineTo(w * 0.40f, h * 0.23f)
            path.lineTo(w * 0.60f, h * 0.23f)
            path.lineTo(w * 0.66f, h * 0.32f)
            path.lineTo(w * 0.82f, h * 0.32f)
            path.lineTo(w * 0.82f, h * 0.76f)
            path.lineTo(w * 0.18f, h * 0.76f)
            path.close()
            drawPath(path, inkColor, style = stroke)
            drawCircle(inkColor, w * 0.13f, Offset(w * 0.50f, h * 0.54f), style = stroke)
            drawCircle(accentColor, ledR, Offset(w * 0.72f, h * 0.41f))
        }

        SemanticIconGlyph.PHOTO_APERTURE -> {
            val cr = w * 0.10f
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.18f, h * 0.18f),
                size = Size(w * 0.64f, h * 0.64f),
                cornerRadius = CornerRadius(cr, cr),
                style = stroke,
            )
            path.reset()
            path.moveTo(w * 0.21f, h * 0.71f)
            path.lineTo(w * 0.41f, h * 0.47f)
            path.lineTo(w * 0.55f, h * 0.61f)
            path.lineTo(w * 0.65f, h * 0.51f)
            path.lineTo(w * 0.79f, h * 0.71f)
            drawPath(path, inkColor, style = stroke)
            drawCircle(accentColor, ledR, Offset(w * 0.66f, h * 0.33f))
        }

        SemanticIconGlyph.CREATIVE_CANVAS -> {
            path.reset()
            path.moveTo(w * 0.24f, h * 0.76f)
            path.lineTo(w * 0.28f, h * 0.60f)
            path.lineTo(w * 0.66f, h * 0.22f)
            path.lineTo(w * 0.78f, h * 0.34f)
            path.lineTo(w * 0.40f, h * 0.72f)
            path.close()
            drawPath(path, inkColor, style = stroke)
            drawLine(inkColor, Offset(w * 0.56f, h * 0.32f), Offset(w * 0.68f, h * 0.44f), strokePx, StrokeCap.Round)
            drawCircle(accentColor, ledR, Offset(w * 0.24f, h * 0.76f))
        }

        SemanticIconGlyph.MAIL_ENVELOPE -> {
            val cr = w * 0.09f
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.16f, h * 0.24f),
                size = Size(w * 0.68f, h * 0.52f),
                cornerRadius = CornerRadius(cr, cr),
                style = stroke,
            )
            path.reset()
            path.moveTo(w * 0.20f, h * 0.30f)
            path.lineTo(w * 0.50f, h * 0.53f)
            path.lineTo(w * 0.80f, h * 0.30f)
            drawPath(path, inkColor, style = stroke)
            drawCircle(accentColor, ledR, Offset(w * 0.75f, h * 0.33f))
        }

        SemanticIconGlyph.BROWSER_COMPASS -> {
            drawCircle(inkColor, w * 0.34f, Offset(w * 0.50f, h * 0.50f), style = stroke)
            path.reset()
            path.moveTo(w * 0.63f, h * 0.37f)
            path.lineTo(w * 0.54f, h * 0.54f)
            path.lineTo(w * 0.37f, h * 0.63f)
            path.lineTo(w * 0.46f, h * 0.46f)
            path.close()
            drawPath(path, inkColor, style = stroke)
            drawCircle(accentColor, ledR, Offset(w * 0.63f, h * 0.37f))
        }

        SemanticIconGlyph.SEARCH_LENS -> {
            drawCircle(inkColor, w * 0.24f, Offset(w * 0.43f, h * 0.43f), style = stroke)
            drawLine(inkColor, Offset(w * 0.60f, h * 0.60f), Offset(w * 0.80f, h * 0.80f), strokePx, StrokeCap.Round)
            drawCircle(accentColor, ledR, Offset(w * 0.43f, h * 0.43f))
        }

        SemanticIconGlyph.CALENDAR_DATE -> {
            val cr = w * 0.09f
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.18f, h * 0.23f),
                size = Size(w * 0.64f, h * 0.59f),
                cornerRadius = CornerRadius(cr, cr),
                style = stroke,
            )
            drawLine(inkColor, Offset(w * 0.34f, h * 0.16f), Offset(w * 0.34f, h * 0.28f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.66f, h * 0.16f), Offset(w * 0.66f, h * 0.28f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.18f, h * 0.40f), Offset(w * 0.82f, h * 0.40f), strokePx, StrokeCap.Round)
            drawCircle(accentColor, ledR, Offset(w * 0.61f, h * 0.60f))
        }

        SemanticIconGlyph.CLOCK_CHRONO -> {
            val c = Offset(w * 0.50f, h * 0.50f)
            drawCircle(inkColor, w * 0.34f, c, style = stroke)
            drawLine(inkColor, c, Offset(w * 0.50f, h * 0.29f), strokePx, StrokeCap.Round)
            drawLine(inkColor, c, Offset(w * 0.63f, h * 0.56f), strokePx, StrokeCap.Round)
            // Focal Nothing Red chronograph needle
            drawLine(accentColor, c, Offset(w * 0.68f, h * 0.34f), strokePx * 0.85f, StrokeCap.Round)
            drawCircle(accentColor, ledR * 0.85f, c)
        }

        else -> Unit
    }
}

private fun DrawScope.drawProductivityAndCommerceGlyph(
    glyph: SemanticIconGlyph,
    path: Path,
    inkColor: Color,
    accentColor: Color,
    stroke: Stroke,
    strokePx: Float,
    ledR: Float,
) {
    val w = size.width
    val h = size.height
    when (glyph) {
        SemanticIconGlyph.CALCULATOR_GRID -> {
            val cr = w * 0.09f
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.22f, h * 0.16f),
                size = Size(w * 0.56f, h * 0.68f),
                cornerRadius = CornerRadius(cr, cr),
                style = stroke,
            )
            drawLine(inkColor, Offset(w * 0.32f, h * 0.31f), Offset(w * 0.68f, h * 0.31f), strokePx, StrokeCap.Round)
            val dotR = ledR * 0.82f
            drawCircle(inkColor, dotR, Offset(w * 0.37f, h * 0.49f))
            drawCircle(inkColor, dotR, Offset(w * 0.63f, h * 0.49f))
            drawCircle(inkColor, dotR, Offset(w * 0.37f, h * 0.67f))
            drawCircle(accentColor, ledR, Offset(w * 0.63f, h * 0.67f))
        }

        SemanticIconGlyph.NOTES_STYLUS -> {
            path.reset()
            path.moveTo(w * 0.24f, h * 0.18f)
            path.lineTo(w * 0.60f, h * 0.18f)
            path.lineTo(w * 0.76f, h * 0.34f)
            path.lineTo(w * 0.76f, h * 0.82f)
            path.lineTo(w * 0.24f, h * 0.82f)
            path.close()
            drawPath(path, inkColor, style = stroke)
            path.reset()
            path.moveTo(w * 0.60f, h * 0.18f)
            path.lineTo(w * 0.60f, h * 0.34f)
            path.lineTo(w * 0.76f, h * 0.34f)
            drawPath(path, inkColor, style = stroke)
            drawLine(inkColor, Offset(w * 0.35f, h * 0.50f), Offset(w * 0.65f, h * 0.50f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.35f, h * 0.64f), Offset(w * 0.54f, h * 0.64f), strokePx, StrokeCap.Round)
            drawCircle(accentColor, ledR, Offset(w * 0.64f, h * 0.64f))
        }

        SemanticIconGlyph.CLOUD_DRIVE -> {
            path.reset()
            path.moveTo(w * 0.29f, h * 0.68f)
            path.lineTo(w * 0.70f, h * 0.68f)
            path.cubicTo(w * 0.84f, h * 0.68f, w * 0.86f, h * 0.45f, w * 0.71f, h * 0.43f)
            path.cubicTo(w * 0.67f, h * 0.24f, w * 0.37f, h * 0.24f, w * 0.33f, h * 0.43f)
            path.cubicTo(w * 0.17f, h * 0.44f, w * 0.17f, h * 0.68f, w * 0.29f, h * 0.68f)
            path.close()
            drawPath(path, inkColor, style = stroke)
            drawCircle(accentColor, ledR, Offset(w * 0.50f, h * 0.52f))
        }

        SemanticIconGlyph.FOLDER_STORAGE -> {
            path.reset()
            path.moveTo(w * 0.18f, h * 0.25f)
            path.lineTo(w * 0.42f, h * 0.25f)
            path.lineTo(w * 0.49f, h * 0.34f)
            path.lineTo(w * 0.82f, h * 0.34f)
            path.lineTo(w * 0.82f, h * 0.75f)
            path.lineTo(w * 0.18f, h * 0.75f)
            path.close()
            drawPath(path, inkColor, style = stroke)
            drawCircle(accentColor, ledR, Offset(w * 0.69f, h * 0.62f))
        }

        SemanticIconGlyph.SCANNER_PRINTER -> {
            val cr = w * 0.06f
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.18f, h * 0.38f),
                size = Size(w * 0.64f, h * 0.28f),
                cornerRadius = CornerRadius(cr, cr),
                style = stroke,
            )
            path.reset()
            path.moveTo(w * 0.32f, h * 0.38f)
            path.lineTo(w * 0.32f, h * 0.20f)
            path.lineTo(w * 0.68f, h * 0.20f)
            path.lineTo(w * 0.68f, h * 0.38f)
            drawPath(path, inkColor, style = stroke)
            path.reset()
            path.moveTo(w * 0.32f, h * 0.58f)
            path.lineTo(w * 0.32f, h * 0.80f)
            path.lineTo(w * 0.68f, h * 0.80f)
            path.lineTo(w * 0.68f, h * 0.58f)
            drawPath(path, inkColor, style = stroke)
            drawCircle(accentColor, ledR, Offset(w * 0.71f, h * 0.48f))
        }

        SemanticIconGlyph.BANK_COLUMNS -> {
            path.reset()
            path.moveTo(w * 0.18f, h * 0.36f)
            path.lineTo(w * 0.50f, h * 0.18f)
            path.lineTo(w * 0.82f, h * 0.36f)
            path.close()
            drawPath(path, inkColor, style = stroke)
            drawLine(inkColor, Offset(w * 0.28f, h * 0.44f), Offset(w * 0.28f, h * 0.72f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.50f, h * 0.44f), Offset(w * 0.50f, h * 0.72f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.72f, h * 0.44f), Offset(w * 0.72f, h * 0.72f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.18f, h * 0.79f), Offset(w * 0.82f, h * 0.79f), strokePx, StrokeCap.Round)
            drawCircle(accentColor, ledR, Offset(w * 0.50f, h * 0.29f))
        }

        SemanticIconGlyph.WALLET_CARD -> {
            val cr = w * 0.09f
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.16f, h * 0.26f),
                size = Size(w * 0.68f, h * 0.48f),
                cornerRadius = CornerRadius(cr, cr),
                style = stroke,
            )
            drawLine(inkColor, Offset(w * 0.16f, h * 0.41f), Offset(w * 0.84f, h * 0.41f), strokePx, StrokeCap.Round)
            drawCircle(accentColor, ledR, Offset(w * 0.69f, h * 0.58f))
        }

        SemanticIconGlyph.SHOPPING_BAG -> {
            path.reset()
            path.moveTo(w * 0.24f, h * 0.36f)
            path.lineTo(w * 0.76f, h * 0.36f)
            path.lineTo(w * 0.80f, h * 0.80f)
            path.lineTo(w * 0.20f, h * 0.80f)
            path.close()
            drawPath(path, inkColor, style = stroke)
            drawArc(
                color = inkColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.35f, h * 0.18f),
                size = Size(w * 0.30f, h * 0.32f),
                style = stroke,
            )
            drawCircle(accentColor, ledR, Offset(w * 0.66f, h * 0.50f))
        }

        SemanticIconGlyph.FOOD_FORK -> {
            drawLine(inkColor, Offset(w * 0.30f, h * 0.20f), Offset(w * 0.30f, h * 0.43f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.42f, h * 0.20f), Offset(w * 0.42f, h * 0.43f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.30f, h * 0.43f), Offset(w * 0.42f, h * 0.43f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.36f, h * 0.20f), Offset(w * 0.36f, h * 0.80f), strokePx, StrokeCap.Round)
            path.reset()
            path.moveTo(w * 0.65f, h * 0.80f)
            path.lineTo(w * 0.65f, h * 0.21f)
            path.quadraticTo(w * 0.76f, h * 0.31f, w * 0.73f, h * 0.52f)
            path.lineTo(w * 0.65f, h * 0.54f)
            drawPath(path, inkColor, style = stroke)
            drawCircle(accentColor, ledR, Offset(w * 0.52f, h * 0.26f))
        }

        else -> Unit
    }
}

private fun DrawScope.drawMobilityAndSystemGlyph(
    glyph: SemanticIconGlyph,
    path: Path,
    inkColor: Color,
    accentColor: Color,
    stroke: Stroke,
    strokePx: Float,
    ledR: Float,
    playNudgePx: Float,
) {
    val w = size.width
    val h = size.height
    when (glyph) {
        SemanticIconGlyph.MAP_NAVIGATION -> {
            path.reset()
            path.moveTo(w * 0.50f, h * 0.82f)
            path.lineTo(w * 0.26f, h * 0.48f)
            path.quadraticTo(w * 0.23f, h * 0.21f, w * 0.50f, h * 0.20f)
            path.quadraticTo(w * 0.77f, h * 0.21f, w * 0.74f, h * 0.48f)
            path.close()
            drawPath(path, inkColor, style = stroke)
            drawCircle(accentColor, ledR, Offset(w * 0.50f, h * 0.41f))
        }

        SemanticIconGlyph.CAR_MOBILITY -> {
            path.reset()
            path.moveTo(w * 0.22f, h * 0.48f)
            path.lineTo(w * 0.30f, h * 0.27f)
            path.lineTo(w * 0.70f, h * 0.27f)
            path.lineTo(w * 0.78f, h * 0.48f)
            path.lineTo(w * 0.82f, h * 0.68f)
            path.lineTo(w * 0.18f, h * 0.68f)
            path.close()
            drawPath(path, inkColor, style = stroke)
            drawLine(inkColor, Offset(w * 0.24f, h * 0.48f), Offset(w * 0.76f, h * 0.48f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.27f, h * 0.68f), Offset(w * 0.27f, h * 0.78f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.73f, h * 0.68f), Offset(w * 0.73f, h * 0.78f), strokePx, StrokeCap.Round)
            drawCircle(accentColor, ledR, Offset(w * 0.50f, h * 0.58f))
        }

        SemanticIconGlyph.TRANSIT_METRO -> {
            val cr = w * 0.11f
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.26f, h * 0.18f),
                size = Size(w * 0.48f, h * 0.52f),
                cornerRadius = CornerRadius(cr, cr),
                style = stroke,
            )
            drawLine(inkColor, Offset(w * 0.28f, h * 0.44f), Offset(w * 0.72f, h * 0.44f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.35f, h * 0.70f), Offset(w * 0.25f, h * 0.83f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.65f, h * 0.70f), Offset(w * 0.75f, h * 0.83f), strokePx, StrokeCap.Round)
            drawCircle(accentColor, ledR, Offset(w * 0.50f, h * 0.57f))
        }

        SemanticIconGlyph.TELECOM_TOWER -> {
            path.reset()
            path.moveTo(w * 0.34f, h * 0.82f)
            path.lineTo(w * 0.50f, h * 0.33f)
            path.lineTo(w * 0.66f, h * 0.82f)
            drawPath(path, inkColor, style = stroke)
            drawLine(inkColor, Offset(w * 0.40f, h * 0.62f), Offset(w * 0.60f, h * 0.62f), strokePx, StrokeCap.Round)
            drawArc(
                color = inkColor,
                startAngle = 140f,
                sweepAngle = 80f,
                useCenter = false,
                topLeft = Offset(w * 0.24f, h * 0.16f),
                size = Size(w * 0.52f, h * 0.32f),
                style = stroke,
            )
            drawArc(
                color = inkColor,
                startAngle = -40f,
                sweepAngle = 80f,
                useCenter = false,
                topLeft = Offset(w * 0.24f, h * 0.16f),
                size = Size(w * 0.52f, h * 0.32f),
                style = stroke,
            )
            drawCircle(accentColor, ledR, Offset(w * 0.50f, h * 0.30f))
        }

        SemanticIconGlyph.SMART_HOME -> {
            path.reset()
            path.moveTo(w * 0.18f, h * 0.46f)
            path.lineTo(w * 0.50f, h * 0.19f)
            path.lineTo(w * 0.82f, h * 0.46f)
            path.lineTo(w * 0.76f, h * 0.46f)
            path.lineTo(w * 0.76f, h * 0.80f)
            path.lineTo(w * 0.24f, h * 0.80f)
            path.lineTo(w * 0.24f, h * 0.46f)
            path.close()
            drawPath(path, inkColor, style = stroke)
            drawCircle(accentColor, ledR, Offset(w * 0.50f, h * 0.56f))
        }

        SemanticIconGlyph.GAME_CONTROLLER -> {
            val cr = w * 0.20f
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.16f, h * 0.30f),
                size = Size(w * 0.68f, h * 0.40f),
                cornerRadius = CornerRadius(cr, cr),
                style = stroke,
            )
            drawLine(inkColor, Offset(w * 0.31f, h * 0.50f), Offset(w * 0.43f, h * 0.50f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.37f, h * 0.44f), Offset(w * 0.37f, h * 0.56f), strokePx, StrokeCap.Round)
            drawCircle(inkColor, ledR * 0.78f, Offset(w * 0.62f, h * 0.56f))
            drawCircle(accentColor, ledR, Offset(w * 0.69f, h * 0.44f))
        }

        SemanticIconGlyph.HEALTH_HEART -> {
            path.reset()
            path.moveTo(w * 0.50f, h * 0.80f)
            path.cubicTo(w * 0.16f, h * 0.58f, w * 0.16f, h * 0.25f, w * 0.35f, h * 0.23f)
            path.cubicTo(w * 0.44f, h * 0.22f, w * 0.50f, h * 0.31f, w * 0.50f, h * 0.34f)
            path.cubicTo(w * 0.50f, h * 0.31f, w * 0.56f, h * 0.22f, w * 0.65f, h * 0.23f)
            path.cubicTo(w * 0.84f, h * 0.25f, w * 0.84f, h * 0.58f, w * 0.50f, h * 0.80f)
            path.close()
            drawPath(path, inkColor, style = stroke)
            drawCircle(accentColor, ledR, Offset(w * 0.64f, h * 0.39f))
        }

        SemanticIconGlyph.SHIELD_KEY -> {
            path.reset()
            path.moveTo(w * 0.50f, h * 0.17f)
            path.lineTo(w * 0.78f, h * 0.27f)
            path.lineTo(w * 0.78f, h * 0.50f)
            path.quadraticTo(w * 0.76f, h * 0.73f, w * 0.50f, h * 0.83f)
            path.quadraticTo(w * 0.24f, h * 0.73f, w * 0.22f, h * 0.50f)
            path.lineTo(w * 0.22f, h * 0.27f)
            path.close()
            drawPath(path, inkColor, style = stroke)
            drawLine(inkColor, Offset(w * 0.50f, h * 0.52f), Offset(w * 0.50f, h * 0.64f), strokePx, StrokeCap.Round)
            drawCircle(accentColor, ledR, Offset(w * 0.50f, h * 0.45f))
        }

        SemanticIconGlyph.WEATHER_ATMOS -> {
            path.reset()
            path.moveTo(w * 0.24f, h * 0.70f)
            path.lineTo(w * 0.64f, h * 0.70f)
            path.cubicTo(w * 0.75f, h * 0.70f, w * 0.76f, h * 0.51f, w * 0.62f, h * 0.50f)
            path.cubicTo(w * 0.58f, h * 0.36f, w * 0.34f, h * 0.36f, w * 0.30f, h * 0.50f)
            path.cubicTo(w * 0.17f, h * 0.51f, w * 0.17f, h * 0.70f, w * 0.24f, h * 0.70f)
            path.close()
            drawPath(path, inkColor, style = stroke)
            val sunCenter = Offset(w * 0.68f, h * 0.30f)
            val rInner = w * 0.08f
            val rOuter = w * 0.14f
            for (i in 0 until 4) {
                val angle = (i * 90.0 + 45.0) * (PI / 180.0)
                val cx = cos(angle).toFloat()
                val sy = sin(angle).toFloat()
                drawLine(
                    inkColor,
                    Offset(sunCenter.x + cx * rInner, sunCenter.y + sy * rInner),
                    Offset(sunCenter.x + cx * rOuter, sunCenter.y + sy * rOuter),
                    strokePx * 0.9f,
                    StrokeCap.Round,
                )
            }
            drawCircle(accentColor, ledR, sunCenter)
        }

        SemanticIconGlyph.DESKTOP_LINK -> {
            val cr = w * 0.08f
            drawRoundRect(
                color = inkColor,
                topLeft = Offset(w * 0.16f, h * 0.20f),
                size = Size(w * 0.68f, h * 0.46f),
                cornerRadius = CornerRadius(cr, cr),
                style = stroke,
            )
            drawLine(inkColor, Offset(w * 0.50f, h * 0.66f), Offset(w * 0.50f, h * 0.79f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.34f, h * 0.79f), Offset(w * 0.66f, h * 0.79f), strokePx, StrokeCap.Round)
            drawCircle(accentColor, ledR, Offset(w * 0.73f, h * 0.56f))
        }

        SemanticIconGlyph.STORE_BAG -> {
            path.reset()
            path.moveTo(w * 0.22f, h * 0.34f)
            path.lineTo(w * 0.78f, h * 0.34f)
            path.lineTo(w * 0.78f, h * 0.80f)
            path.lineTo(w * 0.22f, h * 0.80f)
            path.close()
            drawPath(path, inkColor, style = stroke)
            drawArc(
                color = inkColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.36f, h * 0.17f),
                size = Size(w * 0.28f, h * 0.28f),
                style = stroke,
            )
            // Optically nudged +1.dp horizontal play triangle per better-ui
            path.reset()
            path.moveTo(w * 0.42f + playNudgePx, h * 0.47f)
            path.lineTo(w * 0.60f + playNudgePx, h * 0.57f)
            path.lineTo(w * 0.42f + playNudgePx, h * 0.67f)
            path.close()
            drawPath(path, inkColor, style = stroke)
            drawCircle(accentColor, ledR, Offset(w * 0.68f, h * 0.45f))
        }

        SemanticIconGlyph.SETTINGS_SLIDERS -> {
            drawLine(inkColor, Offset(w * 0.18f, h * 0.28f), Offset(w * 0.82f, h * 0.28f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.18f, h * 0.50f), Offset(w * 0.82f, h * 0.50f), strokePx, StrokeCap.Round)
            drawLine(inkColor, Offset(w * 0.18f, h * 0.72f), Offset(w * 0.82f, h * 0.72f), strokePx, StrokeCap.Round)
            drawCircle(inkColor, ledR * 1.15f, Offset(w * 0.35f, h * 0.28f))
            drawCircle(accentColor, ledR * 1.25f, Offset(w * 0.66f, h * 0.50f))
            drawCircle(inkColor, ledR * 1.15f, Offset(w * 0.43f, h * 0.72f))
        }

        else -> Unit
    }
}

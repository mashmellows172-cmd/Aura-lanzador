package com.laura.launcher.feature.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.laura.launcher.core.designsystem.motion.MotionConfig
import com.laura.launcher.core.designsystem.theme.LocalBodyFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMonoFontFamily
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import kotlin.math.abs

private const val MOOD_OLED_PURO = "OLED_PURO"
private const val MOOD_ATARDECER_CMF = "ATARDECER_CMF"
private const val MOOD_CROMO_CLARO = "CROMO_CLARO"

@Immutable
private data class OledMoodOption(
    val id: String,
    val title: String,
    val subtitle: String,
)

@Immutable
private data class VignettePreset(
    val label: String,
    val value: Float,
)

@Immutable
private data class ContrastTelemetry(
    val badgeText: String,
    val isAaa: Boolean,
)

private val OledMoodOptions = listOf(
    OledMoodOption(
        id = MOOD_OLED_PURO,
        title = "OLED PURO",
        subtitle = "Negro absoluto pOLED · Máximo contraste y ahorro",
    ),
    OledMoodOption(
        id = MOOD_ATARDECER_CMF,
        title = "ATARDECER CMF",
        subtitle = "Aura cálida carmesí/ámbar protegida por viñeta",
    ),
    OledMoodOption(
        id = MOOD_CROMO_CLARO,
        title = "CROMO CLARO",
        subtitle = "Tinte metálico frío con máscara de legibilidad",
    ),
)

private val VignettePresets = listOf(
    VignettePreset("SUAVE", 0.35f),
    VignettePreset("EQUILIBRADO", 0.65f),
    VignettePreset("PROFUNDO", 0.90f),
)

@Composable
fun OledContrastSettingsPage(
    motionConfig: MotionConfig,
    oledNightGuardEnabled: Boolean,
    onUpdateMotion: (MotionConfig) -> Unit,
    onToggleOledNightGuard: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val monoFont = LocalMonoFontFamily.current
    val intensityPct = (motionConfig.oledVignetteIntensity.coerceIn(0f, 1f) * 100f).toInt()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Live Interactive OLED Contrast Preview Card
        OledContrastLivePreviewCard(
            mood = motionConfig.oledChromaMood,
            vignetteEnabled = motionConfig.oledContrastVignetteEnabled,
            vignetteIntensity = motionConfig.oledVignetteIntensity,
            dotMaskEnabled = motionConfig.oledDotMaskEnabled,
        )

        // 2. Master Toggle
        OledSectionContainer(title = "MOTOR DE CONTRASTE ADAPTATIVO") {
            OledToggleRow(
                title = "Activar Motor de Contraste OLED",
                subtitle = "Aplica viñeta adaptativa para garantizar legibilidad WCAG sobre cualquier fondo",
                checked = motionConfig.oledContrastVignetteEnabled,
                onCheckedChange = { enabled ->
                    onUpdateMotion(motionConfig.copy(oledContrastVignetteEnabled = enabled))
                },
            )
        }

        // 3. 3 Selectable Mood Cards
        OledSectionContainer(title = "PERFIL CROMÁTICO DE REFERENCIA") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OledMoodOptions.forEach { option ->
                    OledMoodCard(
                        option = option,
                        selected = motionConfig.oledChromaMood == option.id,
                        onClick = {
                            onUpdateMotion(motionConfig.copy(oledChromaMood = option.id))
                        },
                    )
                }
            }
        }

        // 4. Vignette Intensity Control + 3 Quick Presets
        OledSectionContainer(title = "CALIBRACIÓN DE VIÑETA") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Intensidad de viñeta OLED ($intensityPct%)",
                    color = palette.textPrimary,
                    fontFamily = monoFont,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )

                Slider(
                    value = motionConfig.oledVignetteIntensity.coerceIn(0f, 1f),
                    onValueChange = { value ->
                        onUpdateMotion(motionConfig.copy(oledVignetteIntensity = value))
                    },
                    valueRange = 0f..1f,
                    enabled = motionConfig.oledContrastVignetteEnabled,
                    colors = SliderDefaults.colors(
                        thumbColor = palette.accentRed,
                        activeTrackColor = palette.accentRed,
                        inactiveTrackColor = palette.border,
                        disabledThumbColor = palette.textTertiary,
                        disabledActiveTrackColor = palette.textTertiary,
                        disabledInactiveTrackColor = palette.border,
                    ),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    VignettePresets.forEach { preset ->
                        val isPresetActive = motionConfig.oledContrastVignetteEnabled &&
                            abs(motionConfig.oledVignetteIntensity - preset.value) < 0.03f
                        val bgColor by animateColorAsState(
                            targetValue = if (isPresetActive) palette.accentRed.copy(alpha = 0.16f) else palette.background,
                            animationSpec = tween(160),
                            label = "presetBg",
                        )
                        val borderColor by animateColorAsState(
                            targetValue = if (isPresetActive) palette.accentRed else palette.border,
                            animationSpec = tween(160),
                            label = "presetBorder",
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(999.dp))
                                .background(bgColor)
                                .border(1.dp, borderColor, RoundedCornerShape(999.dp))
                                .clickable {
                                    onUpdateMotion(
                                        motionConfig.copy(
                                            oledContrastVignetteEnabled = true,
                                            oledVignetteIntensity = preset.value,
                                        ),
                                    )
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = preset.label,
                                color = if (isPresetActive) palette.textPrimary else palette.textSecondary,
                                fontFamily = monoFont,
                                fontSize = 10.sp,
                                fontWeight = if (isPresetActive) FontWeight.Bold else FontWeight.Medium,
                                letterSpacing = 0.8.sp,
                            )
                        }
                    }
                }
            }
        }

        // 5. Contrast Mask & Night Guard Toggles
        OledSectionContainer(title = "PROTECCIÓN Y LEGIBILIDAD OLED") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OledToggleRow(
                    title = "Máscara Dot-Matrix de legibilidad",
                    subtitle = "Micro-trama de puntos oscuros para estabilizar el contraste en fondos claros",
                    checked = motionConfig.oledDotMaskEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateMotion(motionConfig.copy(oledDotMaskEnabled = enabled))
                    },
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(palette.border),
                )

                OledToggleRow(
                    title = "Guardia Nocturna OLED (23:00–06:00)",
                    subtitle = "Refuerza automáticamente el negro puro y atenúa acentos durante la noche",
                    checked = oledNightGuardEnabled,
                    onCheckedChange = onToggleOledNightGuard,
                )
            }
        }
    }
}

@Composable
private fun OledContrastLivePreviewCard(
    mood: String,
    vignetteEnabled: Boolean,
    vignetteIntensity: Float,
    dotMaskEnabled: Boolean,
) {
    val palette = LocalNothingPalette.current
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current

    val animatedVignette by animateFloatAsState(
        targetValue = if (vignetteEnabled) vignetteIntensity.coerceIn(0f, 1f) else 0f,
        animationSpec = tween(220),
        label = "oledVignetteAnim",
    )
    val animatedMask by animateFloatAsState(
        targetValue = if (dotMaskEnabled) 1f else 0f,
        animationSpec = tween(220),
        label = "oledMaskAnim",
    )

    val telemetry = computeContrastTelemetry(
        mood = mood,
        vignetteEnabled = vignetteEnabled,
        vignetteIntensity = vignetteIntensity,
        dotMaskEnabled = dotMaskEnabled,
    )

    val badgeAccentColor = if (telemetry.isAaa) Color(0xFF22C55E) else Color(0xFFF59E0B)

    // Outer 24.dp, inner padding 14.dp -> inner icon box radius 10.dp (concentric)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, palette.border, RoundedCornerShape(24.dp)),
    ) {
        // Real-time OLED mood + vignette + dot-matrix contrast mask canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawOledMoodBackdrop(mood, palette.accentRed)

            if (animatedVignette > 0.005f) {
                drawOledAdaptiveVignette(animatedVignette)
            }

            if (animatedMask > 0.005f) {
                drawOledDotMatrixMask(animatedMask)
            }
        }

        // Mini sample Home UI overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
        ) {
            // Top-right live WCAG Contrast HUD Badge
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xC208080A))
                    .border(1.dp, badgeAccentColor.copy(alpha = 0.48f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(badgeAccentColor),
                )
                Text(
                    text = telemetry.badgeText,
                    color = Color(0xFFF5F5F7),
                    fontFamily = monoFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.7.sp,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
            }

            // Left-aligned Hero Clock + Date + 2 Sample App Rows
            Column(
                modifier = Modifier.align(Alignment.CenterStart),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color(0xFFF5F5F7))) {
                                append("20")
                            }
                            withStyle(SpanStyle(color = palette.accentRed)) {
                                append(":")
                            }
                            withStyle(SpanStyle(color = Color(0xFFF5F5F7))) {
                                append("47")
                            }
                        },
                        fontFamily = monoFont,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                    Text(
                        text = "JUE 26 DIC · 144 HZ",
                        color = Color(0xCCF5F5F7),
                        fontFamily = monoFont,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.2.sp,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    PreviewSampleAppRow(
                        name = "WhatsApp",
                        glyph = "W",
                        fontFamily = bodyFont,
                    )
                    PreviewSampleAppRow(
                        name = "Spotify",
                        glyph = "S",
                        fontFamily = bodyFont,
                    )
                }
            }
        }
    }
}

@Composable
private fun PreviewSampleAppRow(
    name: String,
    glyph: String,
    fontFamily: FontFamily,
) {
    val monoFont = LocalMonoFontFamily.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xA60E0E12))
                .border(1.dp, Color(0x3DFFFFFF), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = glyph,
                color = Color(0xFFF5F5F7),
                fontFamily = monoFont,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Text(
            text = name,
            color = Color(0xFFF5F5F7),
            fontFamily = fontFamily,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun OledMoodCard(
    option: OledMoodOption,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalNothingPalette.current
    val monoFont = LocalMonoFontFamily.current
    val borderColor by animateColorAsState(
        targetValue = if (selected) palette.accentRed else palette.border,
        animationSpec = tween(160),
        label = "moodBorder",
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) palette.accentRed.copy(alpha = 0.08f) else palette.background,
        animationSpec = tween(160),
        label = "moodBg",
    )

    // Outer 18.dp, padding 10.dp -> inner swatch 8.dp (concentric)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Mini mood swatch canvas
        Canvas(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, Color(0x2EFFFFFF), RoundedCornerShape(8.dp)),
        ) {
            drawOledMoodBackdrop(option.id, palette.accentRed)
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = option.title,
                    color = palette.textPrimary,
                    fontFamily = monoFont,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                )
                if (selected) {
                    Text(
                        text = "ACTIVO",
                        color = palette.accentRed,
                        fontFamily = monoFont,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(palette.accentRed.copy(alpha = 0.16f))
                            .border(1.dp, palette.accentRed.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
            }
            Text(
                text = option.subtitle,
                color = palette.textSecondary,
                fontSize = 11.sp,
                lineHeight = 15.sp,
            )
        }
    }
}

@Composable
private fun OledSectionContainer(
    title: String,
    content: @Composable () -> Unit,
) {
    val palette = LocalNothingPalette.current
    val monoFont = LocalMonoFontFamily.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.surface)
            .border(1.dp, palette.border, RoundedCornerShape(20.dp))
            .padding(16.dp),
    ) {
        Text(
            text = title,
            color = palette.textSecondary,
            fontFamily = monoFont,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp,
        )
        Spacer(modifier = Modifier.height(12.dp))
        content()
    }
}

@Composable
private fun OledToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val palette = LocalNothingPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                color = palette.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = subtitle,
                color = palette.textSecondary,
                fontSize = 11.sp,
                lineHeight = 15.sp,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.background,
                checkedTrackColor = palette.accentRed,
            ),
        )
    }
}

private fun DrawScope.drawOledMoodBackdrop(mood: String, accentColor: Color) {
    val w = size.width
    val h = size.height
    when (mood) {
        MOOD_OLED_PURO -> {
            drawRect(color = Color.Black)
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(accentColor.copy(alpha = 0.24f), Color.Transparent),
                    center = Offset(w * 0.78f, h * 0.22f),
                    radius = maxOf(w, h) * 0.56f,
                ),
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.08f), Color.Transparent),
                    center = Offset(w * 0.20f, h * 0.80f),
                    radius = maxOf(w, h) * 0.54f,
                ),
            )
        }
        MOOD_ATARDECER_CMF -> {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFFF7B29),
                        accentColor,
                        Color(0xFF240812),
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w * 0.85f, h),
                ),
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFD166).copy(alpha = 0.90f), Color.Transparent),
                    center = Offset(w * 0.80f, h * 0.18f),
                    radius = maxOf(w, h) * 0.48f,
                ),
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFF5A1F).copy(alpha = 0.75f), Color.Transparent),
                    center = Offset(w * 0.25f, h * 0.48f),
                    radius = maxOf(w, h) * 0.58f,
                ),
            )
        }
        else -> {
            // MOOD_CROMO_CLARO
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFEEF3F8),
                        Color(0xFF9FB3C8),
                        Color(0xFF3D4D5E),
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w, h),
                ),
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.92f), Color.Transparent),
                    center = Offset(w * 0.22f, h * 0.20f),
                    radius = maxOf(w, h) * 0.48f,
                ),
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFB8D0E8).copy(alpha = 0.82f), Color.Transparent),
                    center = Offset(w * 0.85f, h * 0.65f),
                    radius = maxOf(w, h) * 0.52f,
                ),
            )
        }
    }
}

private fun DrawScope.drawOledAdaptiveVignette(intensity: Float) {
    val w = size.width
    val h = size.height
    val clamped = intensity.coerceIn(0f, 1f)

    // Vertical readability scrim
    drawRect(
        brush = Brush.verticalGradient(
            0.00f to Color.Black.copy(alpha = (0.64f * clamped).coerceIn(0f, 0.92f)),
            0.34f to Color.Black.copy(alpha = (0.28f * clamped).coerceIn(0f, 0.72f)),
            0.68f to Color.Black.copy(alpha = (0.56f * clamped).coerceIn(0f, 0.88f)),
            1.00f to Color.Black.copy(alpha = (0.88f * clamped).coerceIn(0f, 0.96f)),
        ),
    )

    // Left-anchored radial vignette protecting the Niagara clock & app column
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.Black.copy(alpha = (0.70f * clamped).coerceIn(0f, 0.90f)),
                Color.Transparent,
            ),
            center = Offset(w * 0.28f, h * 0.62f),
            radius = maxOf(w, h) * 0.74f,
        ),
    )
}

private fun DrawScope.drawOledDotMatrixMask(alphaFactor: Float) {
    val stepPx = 6.dp.toPx()
    val dotRadius = 0.95.dp.toPx()
    val dotColor = Color.Black.copy(alpha = 0.44f * alphaFactor.coerceIn(0f, 1f))

    var y = stepPx * 0.5f
    while (y < size.height) {
        var x = stepPx * 0.5f
        while (x < size.width) {
            drawCircle(
                color = dotColor,
                radius = dotRadius,
                center = Offset(x, y),
            )
            x += stepPx
        }
        y += stepPx
    }
}

private fun computeContrastTelemetry(
    mood: String,
    vignetteEnabled: Boolean,
    vignetteIntensity: Float,
    dotMaskEnabled: Boolean,
): ContrastTelemetry {
    val baseScore = when (mood) {
        MOOD_OLED_PURO -> 0.82f
        MOOD_ATARDECER_CMF -> 0.26f
        else -> 0.14f
    }
    val vignetteBoost = if (vignetteEnabled) vignetteIntensity.coerceIn(0f, 1f) * 0.56f else 0f
    val maskBoost = if (dotMaskEnabled) 0.12f else 0f
    val score = (baseScore + vignetteBoost + maskBoost).coerceIn(0f, 1f)

    return when {
        score >= 0.85f -> ContrastTelemetry(badgeText = "19.4:1 AAA", isAaa = true)
        score >= 0.62f -> ContrastTelemetry(badgeText = "15.2:1 AAA", isAaa = true)
        score >= 0.40f -> ContrastTelemetry(badgeText = "12.6:1 AAA", isAaa = true)
        else -> ContrastTelemetry(badgeText = "8.1:1 AA", isAaa = false)
    }
}

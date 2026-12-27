package com.laura.launcher.feature.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.laura.launcher.core.data.battery.BatteryFleetState
import com.laura.launcher.core.data.weather.WeatherState
import com.laura.launcher.core.designsystem.theme.LocalBodyFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMonoFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMotionConfig
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val EaseOutCubic = CubicBezierEasing(0.33f, 1f, 0.68f, 1f)
private val ChargingGreen = Color(0xFF22C55E)

/**
 * Compact horizontal instrument clock with a 60 micro-LED orbital ring on the left
 * and an oversized light editorial time readout on the right.
 */
@Composable
fun OrbitalSecondsClockFace(
    timeStr: String,
    seconds: Int,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    val liveSec = ((seconds % 60) + 60) % 60

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(64.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width * 0.5f, size.height * 0.5f)
                val ringRadius = 28.dp.toPx()
                val majorDotR = 1.8.dp.toPx()
                val minorDotR = 1.1.dp.toPx()
                val headDotR = 2.8.dp.toPx()
                val headHaloR = 5.dp.toPx()

                val passedColor = palette.textPrimary.copy(alpha = 0.55f)
                val inactiveColor = palette.textPrimary.copy(alpha = 0.14f)
                val headColor = palette.accentRed
                val haloColor = palette.accentRed.copy(alpha = 0.25f)

                var headCenter = center
                for (i in 0 until 60) {
                    val angleRad = (-90.0 + i * 6.0) * (PI / 180.0)
                    val pos = Offset(
                        x = center.x + (ringRadius * cos(angleRad)).toFloat(),
                        y = center.y + (ringRadius * sin(angleRad)).toFloat(),
                    )
                    if (i == liveSec) {
                        headCenter = pos
                    } else {
                        val dotRadius = if (i % 5 == 0) majorDotR else minorDotR
                        val dotColor = if (i < liveSec) passedColor else inactiveColor
                        drawCircle(color = dotColor, radius = dotRadius, center = pos)
                    }
                }
                drawCircle(color = haloColor, radius = headHaloR, center = headCenter)
                drawCircle(color = headColor, radius = headDotR, center = headCenter)
            }

            Text(
                text = liveSec.toString().padStart(2, '0'),
                style = TextStyle(
                    fontFamily = monoFont,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    fontFeatureSettings = "tnum",
                    color = palette.textPrimary,
                ),
                maxLines = 1,
                softWrap = false,
            )
        }

        Column(verticalArrangement = Arrangement.Center) {
            Text(
                text = timeStr,
                style = TextStyle(
                    fontFamily = bodyFont,
                    fontSize = 46.sp,
                    lineHeight = 46.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-1.8).sp,
                    fontFeatureSettings = "tnum",
                    color = palette.textPrimary,
                ),
                maxLines = 1,
                softWrap = false,
            )
            Text(
                text = "ORBITAL // 60-LED",
                style = TextStyle(
                    fontFamily = monoFont,
                    fontSize = 8.sp,
                    letterSpacing = 1.2.sp,
                    color = palette.textSecondary,
                ),
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

/**
 * Sculpted Braun / OP-1 tactile hardware keycap icon with concentric concave dish,
 * top specular rim, and notification LED pin.
 */
@Composable
fun CmfHardwareKeycapIcon(
    label: String,
    iconBitmap: ImageBitmap?,
    hasNotification: Boolean,
    showMonochrome: Boolean,
    grayscaleFilter: ColorFilter,
    size: Dp = 34.dp,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val monoFont = LocalMonoFontFamily.current

    val outerRadius = (size.value * 0.30f).dp
    val innerRadius = (size.value * 0.30f - 2f).coerceAtLeast(3f).dp
    val outerShape = RoundedCornerShape(outerRadius)
    val innerShape = RoundedCornerShape(innerRadius)

    val borderColor = if (hasNotification) {
        palette.accentRed.copy(alpha = 0.72f)
    } else {
        palette.border
    }
    val shellBg = if (palette.isDark) palette.surfaceElevated else palette.surface
    val dishGradient = remember(palette.isDark) {
        if (palette.isDark) {
            Brush.verticalGradient(listOf(Color(0xFF0D0D10), Color(0xFF1D1D22)))
        } else {
            Brush.verticalGradient(listOf(Color(0xFFE6E3DC), Color(0xFFFDFCFA)))
        }
    }
    val specularAlpha = if (palette.isDark) 0.16f else 0.72f

    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(outerShape)
                .background(shellBg)
                .drawWithContent {
                    drawContent()
                    val rimHeight = 1.5.dp.toPx()
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = specularAlpha), Color.Transparent),
                            startY = 0f,
                            endY = rimHeight * 2.5f,
                        ),
                        size = Size(this.size.width, rimHeight * 2.5f),
                    )
                }
                .border(1.dp, borderColor, outerShape)
                .padding(2.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(innerShape)
                    .background(dishGradient),
                contentAlignment = Alignment.Center,
            ) {
                if (iconBitmap != null) {
                    Image(
                        bitmap = iconBitmap,
                        contentDescription = label,
                        colorFilter = if (showMonochrome) grayscaleFilter else null,
                        modifier = Modifier.size(size * 0.58f),
                    )
                } else {
                    val monogram = remember(label) {
                        label.trim().take(2).uppercase().ifEmpty { "AP" }
                    }
                    Text(
                        text = monogram,
                        style = TextStyle(
                            fontFamily = monoFont,
                            fontSize = (size.value * 0.30f).sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.4.sp,
                            color = palette.textPrimary.copy(alpha = 0.88f),
                        ),
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

        if (hasNotification) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 1.dp, y = (-1).dp)
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(palette.accentRed)
                    .border(1.dp, palette.surface, CircleShape),
            )
        }
    }
}

/**
 * Dual side-by-side CMF ceramic micro-gauge cards for Weather and Battery telemetry,
 * featuring eased count-up numerals and live arc gauges.
 */
@Composable
fun CmfDualMicroGaugesBar(
    weather: WeatherState,
    batteryFleet: BatteryFleetState,
    showIcons: Boolean,
    onExpandWeather: () -> Unit,
    onExpandBattery: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current

    val tempAnim = remember { Animatable(0f) }
    val pctAnim = remember { Animatable(0f) }

    LaunchedEffect(weather.tempC, motion.isOff, motion.speedScale) {
        val target = weather.tempC.toFloat()
        if (motion.isOff) {
            tempAnim.snapTo(target)
        } else {
            tempAnim.animateTo(
                targetValue = target,
                animationSpec = tween(durationMillis = motion.scaledMs(620), easing = EaseOutCubic),
            )
        }
    }

    LaunchedEffect(batteryFleet.phonePct, motion.isOff, motion.speedScale) {
        val target = batteryFleet.phonePct.coerceIn(0, 100).toFloat()
        if (motion.isOff) {
            pctAnim.snapTo(target)
        } else {
            pctAnim.animateTo(
                targetValue = target,
                animationSpec = tween(durationMillis = motion.scaledMs(620), easing = EaseOutCubic),
            )
        }
    }

    val weatherSweepFraction = ((tempAnim.value + 5f) / 45f).coerceIn(0.08f, 1f)
    val batterySweepFraction = (pctAnim.value / 100f).coerceIn(0f, 1f)
    val batteryAccent = if (batteryFleet.isCharging) ChargingGreen else palette.accentRed
    val batterySubLabel = if (batteryFleet.isCharging) {
        "CARGANDO"
    } else {
        "BT (${batteryFleet.devices.size})"
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CmfMicroGaugeCard(
            modifier = Modifier.weight(1f),
            showIcon = showIcons,
            sweepFraction = weatherSweepFraction,
            arcColor = palette.accentRed,
            valueNumber = tempAnim.value.roundToInt().toString(),
            valueUnit = "°",
            subLabel = weather.conditionLabel.uppercase(),
            subLabelColor = palette.textSecondary,
            bodyFont = bodyFont,
            monoFont = monoFont,
            onClick = onExpandWeather,
        )

        CmfMicroGaugeCard(
            modifier = Modifier.weight(1f),
            showIcon = showIcons,
            sweepFraction = batterySweepFraction,
            arcColor = batteryAccent,
            valueNumber = pctAnim.value.roundToInt().toString(),
            valueUnit = "%",
            subLabel = batterySubLabel,
            subLabelColor = if (batteryFleet.isCharging) ChargingGreen else palette.textSecondary,
            bodyFont = bodyFont,
            monoFont = monoFont,
            onClick = onExpandBattery,
        )
    }
}

@Composable
private fun CmfMicroGaugeCard(
    showIcon: Boolean,
    sweepFraction: Float,
    arcColor: Color,
    valueNumber: String,
    valueUnit: String,
    subLabel: String,
    subLabelColor: Color,
    bodyFont: androidx.compose.ui.text.font.FontFamily,
    monoFont: androidx.compose.ui.text.font.FontFamily,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val cardShape = RoundedCornerShape(22.dp)
    val sheenAlpha = if (palette.isDark) 0.09f else 0.65f

    Row(
        modifier = modifier
            .clip(cardShape)
            .background(palette.surface)
            .drawWithContent {
                drawContent()
                val sheenHeight = 14.dp.toPx()
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = sheenAlpha), Color.Transparent),
                        startY = 0f,
                        endY = sheenHeight,
                    ),
                    size = Size(size.width, sheenHeight),
                )
            }
            .border(1.dp, palette.border, cardShape)
            .clickable(onClick = onClick)
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showIcon) {
            Canvas(modifier = Modifier.size(40.dp)) {
                val strokePx = 3.dp.toPx()
                val inset = strokePx * 0.5f + 2.dp.toPx()
                val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                val topLeft = Offset(inset, inset)
                val startAngle = 140f
                val maxSweep = 260f
                val activeSweep = (maxSweep * sweepFraction.coerceIn(0f, 1f))

                drawArc(
                    color = palette.textPrimary.copy(alpha = 0.12f),
                    startAngle = startAngle,
                    sweepAngle = maxSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
                drawArc(
                    color = arcColor,
                    startAngle = startAngle,
                    sweepAngle = activeSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )

                val radius = arcSize.width * 0.5f
                val center = Offset(size.width * 0.5f, size.height * 0.5f)
                val headAngleRad = (startAngle + activeSweep) * (PI / 180.0)
                val headPos = Offset(
                    x = center.x + (radius * cos(headAngleRad)).toFloat(),
                    y = center.y + (radius * sin(headAngleRad)).toFloat(),
                )
                drawCircle(
                    color = arcColor.copy(alpha = 0.24f),
                    radius = 4.6.dp.toPx(),
                    center = headPos,
                )
                drawCircle(
                    color = arcColor,
                    radius = 2.4.dp.toPx(),
                    center = headPos,
                )
                drawCircle(
                    color = palette.textSecondary.copy(alpha = 0.35f),
                    radius = 1.4.dp.toPx(),
                    center = center,
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = palette.textPrimary)) {
                        append(valueNumber)
                    }
                    withStyle(SpanStyle(color = palette.accentRed)) {
                        append(valueUnit)
                    }
                },
                style = TextStyle(
                    fontFamily = bodyFont,
                    fontSize = 20.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum",
                ),
                maxLines = 1,
                softWrap = false,
            )
            Text(
                text = subLabel,
                style = TextStyle(
                    fontFamily = monoFont,
                    fontSize = 9.sp,
                    letterSpacing = 0.8.sp,
                    color = subLabelColor,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

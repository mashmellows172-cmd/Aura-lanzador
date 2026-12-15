package com.laura.launcher.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.laura.launcher.core.data.battery.BatteryFleetState
import com.laura.launcher.core.data.weather.HourlyForecastPoint
import com.laura.launcher.core.data.weather.WeatherState
import java.time.LocalTime
import com.laura.launcher.core.designsystem.theme.LocalMonoFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMotionConfig
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

const val WIDGET_ID_KINETIC_ACCORDION = "NOTHING_KINETIC_ACCORDION"

/**
 * Propuesta 3 · Nothing Kinetic Accordion Dock (Dot-Matrix Edition).
 * Two live LED dot-matrix capsules (Clima + Energía/BT) that grow and shrink dynamically
 * on contingencies (rain, low battery <20%, Bluetooth connected) or tap, and auto-compact
 * when the user drags the A–Z rail.
 */
@Composable
fun NothingKineticAccordionWidget(
    weather: WeatherState,
    batteryFleet: BatteryFleetState,
    isAzDragging: Boolean,
    showIcons: Boolean = true,
    onRefreshWeather: () -> Unit,
    onRefreshBattery: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val monoFont = LocalMonoFontFamily.current

    // Manual override: null = auto contingency, "WEATHER", "BATTERY", or "NONE"
    var manualTarget by remember { mutableStateOf<String?>(null) }

    val isRainy = remember(weather.conditionLabel, weather.rainProbPct) {
        val c = weather.conditionLabel.lowercase()
        weather.rainProbPct >= 50 || c.contains("lluv") || c.contains("torment") || c.contains("rain") || c.contains("storm")
    }
    val isLowBattery = batteryFleet.phonePct in 1..20
    val hasBtDevices = batteryFleet.devices.isNotEmpty()
    val watchDevice = remember(batteryFleet.devices) { batteryFleet.devices.firstOrNull { it.kind == "WATCH" } }
    val budsDevice = remember(batteryFleet.devices) { batteryFleet.devices.firstOrNull { it.kind == "BUDS" } }

    // Both widgets remain minimized by default; tap expands/collapses
    val activeTarget: String? = when {
        isAzDragging -> null
        else -> manualTarget
    }

    val weatherExpanded = activeTarget == "WEATHER"
    val batteryExpanded = activeTarget == "BATTERY"

    val weatherWeight by animateFloatAsState(
        targetValue = when {
            weatherExpanded -> 3.0f
            batteryExpanded -> 0.85f
            else -> 1f
        },
        animationSpec = if (motion.isOff) tween(0) else spring(dampingRatio = 0.78f, stiffness = 420f),
        label = "weatherWeight",
    )
    val batteryWeight by animateFloatAsState(
        targetValue = when {
            batteryExpanded -> 3.0f
            weatherExpanded -> 0.85f
            else -> 1f
        },
        animationSpec = if (motion.isOff) tween(0) else spring(dampingRatio = 0.78f, stiffness = 420f),
        label = "batteryWeight",
    )
    val azScaleY by animateFloatAsState(
        targetValue = if (isAzDragging) 0.86f else 1f,
        animationSpec = if (motion.isOff) tween(0) else spring(dampingRatio = 0.82f, stiffness = 500f),
        label = "azScaleY",
    )
    val azAlpha by animateFloatAsState(
        targetValue = if (isAzDragging) 0.65f else 1f,
        animationSpec = tween(160),
        label = "azAlpha",
    )

    // Live animation tick for 9x7 LED dot-matrix canvases
    val infinite = rememberInfiniteTransition(label = "nothingDots")
    val animTick by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 16f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (motion.isOff) 100000 else 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "dotTick",
    )
    val tickInt = animTick.toInt()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleY = azScaleY
                alpha = azAlpha
            }
            .animateContentSize(motion.springSpec()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        // === CAPSULE 1: CLIMA DOT-MATRIX ===
        val weatherBorder = if (weatherExpanded || isRainy) palette.accentRed else palette.border
        Column(
            modifier = Modifier
                .weight(weatherWeight)
                .shadow(
                    elevation = if (!palette.isDark) 4.dp else 0.dp,
                    shape = RoundedCornerShape(24.dp),
                    clip = false,
                )
                .clip(RoundedCornerShape(24.dp))
                .background(palette.surface)
                .border(1.dp, weatherBorder, RoundedCornerShape(24.dp))
                .clickable {
                    manualTarget = if (weatherExpanded) null else "WEATHER"
                    onRefreshWeather()
                }
                .padding(horizontal = if (batteryExpanded) 10.dp else 12.dp, vertical = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (batteryExpanded) Arrangement.Center else Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (showIcons) {
                        DotMatrixWeatherCanvas(
                            isRainy = isRainy,
                            tick = tickInt,
                            onColor = palette.textPrimary,
                            offColor = palette.dotGrid,
                            accentColor = palette.accentRed,
                        )
                    }
                    if (!batteryExpanded) {
                        Column {
                            Text(
                                text = "${weather.tempC}°",
                                color = palette.textPrimary,
                                fontFamily = monoFont,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                            )
                            Text(
                                text = weather.conditionLabel.uppercase().take(10),
                                color = if (isRainy) palette.accentRed else palette.textSecondary,
                                fontFamily = monoFont,
                                fontSize = 9.sp,
                                letterSpacing = 1.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                if (isRainy && !batteryExpanded) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(palette.accentRed),
                    )
                }
            }

            AnimatedVisibility(
                visible = weatherExpanded && !isAzDragging,
                enter = expandVertically(motion.springSpec()) + fadeIn(motion.tweenSpec(180)),
                exit = shrinkVertically(motion.springSpec()) + fadeOut(motion.tweenSpec(120)),
            ) {
                WeatherHardwareRadarPanel(
                    weather = weather,
                    isRainy = isRainy,
                    tick = tickInt,
                )
            }
        }

        // === CAPSULE 2: ENERGÍA & BLUETOOTH DOT-MATRIX ===
        val batteryBorder = if (batteryExpanded || isLowBattery) palette.accentRed else palette.border
        Column(
            modifier = Modifier
                .weight(batteryWeight)
                .shadow(
                    elevation = if (!palette.isDark) 4.dp else 0.dp,
                    shape = RoundedCornerShape(24.dp),
                    clip = false,
                )
                .clip(RoundedCornerShape(24.dp))
                .background(palette.surface)
                .border(1.dp, batteryBorder, RoundedCornerShape(24.dp))
                .clickable {
                    manualTarget = if (batteryExpanded) null else "BATTERY"
                    onRefreshBattery()
                }
                .padding(horizontal = if (weatherExpanded) 10.dp else 12.dp, vertical = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (weatherExpanded) Arrangement.Center else Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (showIcons) {
                        DotMatrixBatteryCanvas(
                            percent = batteryFleet.phonePct,
                            hasBt = hasBtDevices,
                            isLow = isLowBattery,
                            tick = tickInt,
                            onColor = palette.textPrimary,
                            offColor = palette.dotGrid,
                            accentColor = palette.accentRed,
                        )
                    }
                    if (!weatherExpanded) {
                        Column {
                            Text(
                                text = "${batteryFleet.phonePct}%",
                                color = if (isLowBattery) palette.accentRed else palette.textPrimary,
                                fontFamily = monoFont,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                            )
                            Text(
                                text = when {
                                    isLowBattery -> "CRÍTICO"
                                    hasBtDevices -> "BT (${batteryFleet.devices.size})"
                                    batteryFleet.isCharging -> "CARGANDO"
                                    else -> "ENERGÍA"
                                },
                                color = if (isLowBattery || hasBtDevices) palette.accentRed else palette.textSecondary,
                                fontFamily = monoFont,
                                fontSize = 9.sp,
                                letterSpacing = 1.sp,
                                maxLines = 1,
                            )
                        }
                    }
                }
                if ((isLowBattery || hasBtDevices) && !weatherExpanded) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(palette.accentRed),
                    )
                }
            }

            AnimatedVisibility(
                visible = batteryExpanded && !isAzDragging,
                enter = expandVertically(motion.springSpec()) + fadeIn(motion.tweenSpec(180)),
                exit = shrinkVertically(motion.springSpec()) + fadeOut(motion.tweenSpec(120)),
            ) {
                BatteryGraphicalPanel(
                    batteryFleet = batteryFleet,
                    isLowBattery = isLowBattery,
                    tick = tickInt,
                )
            }
        }
    }
}

@Composable
private fun WeatherMetricBox(
    label: String,
    value: String,
    alert: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val monoFont = LocalMonoFontFamily.current
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current

    var showHourlyFace by remember { mutableStateOf(false) }
    val flipAngle by animateFloatAsState(
        targetValue = if (showHourlyFace) 180f else 0f,
        animationSpec = if (motion.isOff) tween(0) else spring(dampingRatio = 0.78f, stiffness = 360f),
        label = "weatherFlip3D",
    )
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(palette.background)
            .border(
                1.dp,
                if (alert) palette.accentRed.copy(alpha = 0.6f) else palette.border,
                RoundedCornerShape(10.dp),
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
        Text(
            text = label,
            color = palette.textSecondary,
            fontFamily = monoFont,
            fontSize = 8.sp,
            letterSpacing = 0.8.sp,
            maxLines = 1,
        )
        Text(
            text = value,
            color = if (alert) palette.accentRed else palette.textPrimary,
            fontFamily = monoFont,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}

@Composable
private fun LedDotBarRow(
    label: String,
    percent: Int,
    valueText: String,
    alert: Boolean,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val monoFont = LocalMonoFontFamily.current
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current

    var showHourlyFace by remember { mutableStateOf(false) }
    val flipAngle by animateFloatAsState(
        targetValue = if (showHourlyFace) 180f else 0f,
        animationSpec = if (motion.isOff) tween(0) else spring(dampingRatio = 0.78f, stiffness = 360f),
        label = "weatherFlip3D",
    )
    val totalDots = 12
    val litCount = ((percent.coerceIn(0, 100) / 100f) * totalDots).roundToInt()

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = label,
            color = palette.textSecondary,
            fontFamily = monoFont,
            fontSize = 9.sp,
            modifier = Modifier.width(50.dp),
            maxLines = 1,
        )
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(totalDots) { idx ->
                val isLit = idx < litCount
                Box(
                    modifier = Modifier
                        .size(4.5.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isLit && alert -> palette.accentRed
                                isLit -> palette.textPrimary
                                else -> palette.dotGrid
                            },
                        ),
                )
            }
        }
        Text(
            text = valueText,
            color = if (alert) palette.accentRed else palette.textPrimary,
            fontFamily = monoFont,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun DotMatrixWeatherCanvas(
    isRainy: Boolean,
    tick: Int,
    onColor: Color,
    offColor: Color,
    accentColor: Color,
) {
    Canvas(modifier = Modifier.size(width = 36.dp, height = 28.dp)) {
        val cols = 9
        val rows = 7
        val stepX = size.width / cols
        val stepY = size.height / rows
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val state = if (isRainy) {
                    when {
                        r == 1 && c in 2..6 -> 1
                        r == 2 && c in 1..7 -> 1
                        r >= 3 && (c == 2 || c == 4 || c == 6) && r == (3 + ((tick + c) % 4)) -> 2
                        else -> 0
                    }
                } else {
                    val dx = (c - 4).toDouble()
                    val dy = (r - 3).toDouble()
                    val dist = hypot(dx, dy)
                    val phase = tick % 2
                    when {
                        dist <= 1.5 -> 2
                        phase == 0 && (c == 4 || r == 3) && dist <= 3.1 -> 1
                        phase == 1 && abs(c - 4) == abs(r - 3) && dist <= 3.1 -> 1
                        else -> 0
                    }
                }
                val color = when (state) {
                    2 -> accentColor
                    1 -> onColor
                    else -> offColor
                }
                val radius = if (state > 0) stepX * 0.34f else stepX * 0.24f
                drawCircle(
                    color = color,
                    radius = radius,
                    center = Offset((c + 0.5f) * stepX, (r + 0.5f) * stepY),
                )
            }
        }
    }
}

@Composable
private fun DotMatrixBatteryCanvas(
    percent: Int,
    hasBt: Boolean,
    isLow: Boolean,
    tick: Int,
    onColor: Color,
    offColor: Color,
    accentColor: Color,
) {
    Canvas(modifier = Modifier.size(width = 36.dp, height = 28.dp)) {
        val cols = 9
        val rows = 7
        val stepX = size.width / cols
        val stepY = size.height / rows
        val fillCols = 2 + ((percent.coerceIn(0, 100) / 100f) * 3f).roundToInt()

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val state = if (hasBt && !isLow) {
                    val wave = (tick % 4) + 1
                    val dist = hypot((c - 2).toDouble(), (r - 3).toDouble())
                    when {
                        c == 2 && r in 1..5 -> 1
                        c > 2 && abs(dist - wave * 1.35) < 0.65 -> 2
                        else -> 0
                    }
                } else {
                    val isShell =
                        ((r == 1 || r == 5) && c in 1..6) ||
                            ((c == 1 || c == 6) && r in 1..5) ||
                            (c == 7 && r in 2..4)
                    when {
                        isShell -> 1
                        r in 2..4 && c in 2..5 -> {
                            if (isLow) {
                                if (c == 2 && tick % 2 == 0) 2 else 0
                            } else if (c <= fillCols) {
                                if (c == fillCols) 2 else 1
                            } else {
                                0
                            }
                        }
                        else -> 0
                    }
                }
                val color = when (state) {
                    2 -> accentColor
                    1 -> onColor
                    else -> offColor
                }
                val radius = if (state > 0) stepX * 0.34f else stepX * 0.24f
                drawCircle(
                    color = color,
                    radius = radius,
                    center = Offset((c + 0.5f) * stepX, (r + 0.5f) * stepY),
                )
            }
        }
    }
}


/**
 * Fusion of Propuesta 1 (Glyph Weather Radar 11x11 + 6h LED histogram)
 * and Propuesta 2 (Nothing Hardware Split: vertical segmented thermometer + wind/rain telemetry).
 */
@Composable
private fun WeatherHardwareRadarPanel(
    weather: WeatherState,
    isRainy: Boolean,
    tick: Int,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val monoFont = LocalMonoFontFamily.current
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current

    var showHourlyFace by remember { mutableStateOf(false) }
    val flipAngle by animateFloatAsState(
        targetValue = if (showHourlyFace) 180f else 0f,
        animationSpec = if (motion.isOff) tween(0) else spring(dampingRatio = 0.78f, stiffness = 360f),
        label = "weatherFlip3D",
    )

    val feelsLike = remember(weather.tempC, weather.windKmh, weather.humidityPct) {
        val windCool = if (weather.windKmh >= 15) (weather.windKmh / 10) else 0
        val humidWarm = if (weather.humidityPct >= 75 && weather.tempC >= 24) 2 else 0
        weather.tempC - windCool + humidWarm
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(palette.border),
        )

        // Flippable 3D Card: Front = TÉRMICA + RADAR | Back = POR HORAS (swipe horizontal or tap pill)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(Unit) {
                    var dragX = 0f
                    var flippedInGesture = false
                    detectHorizontalDragGestures(
                        onDragStart = {
                            dragX = 0f
                            flippedInGesture = false
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            dragX += dragAmount
                            if (!flippedInGesture && abs(dragX) > 42f) {
                                showHourlyFace = !showHourlyFace
                                flippedInGesture = true
                                if (motion.hapticsEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            }
                        },
                    )
                }
                .graphicsLayer {
                    rotationY = flipAngle
                    cameraDistance = 14f * this.density
                },
        ) {
            if (flipAngle <= 90f) {
                // FRONT FACE: Hardware Split (Thermometer + Glyph Radar)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "TELEMETRÍA",
                            color = palette.textSecondary,
                            fontFamily = monoFont,
                            fontSize = 8.sp,
                            letterSpacing = 1.sp,
                        )
                        Text(
                            text = "DESLIZA ⇄ HORAS",
                            color = palette.accentRed,
                            fontFamily = monoFont,
                            fontSize = 8.sp,
                            letterSpacing = 0.8.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(palette.surfaceElevated)
                                .border(1.dp, palette.border, RoundedCornerShape(999.dp))
                                .clickable { showHourlyFace = true }
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
            // Left: Segmented LED Thermometer + Feels Like + Humidity
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.background)
                    .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "TÉRMICA",
                        color = palette.textSecondary,
                        fontFamily = monoFont,
                        fontSize = 8.sp,
                        letterSpacing = 1.sp,
                    )
                    Text(
                        text = "ST ${feelsLike}°",
                        color = palette.textPrimary,
                        fontFamily = monoFont,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "HUM ${weather.humidityPct}%",
                        color = palette.textSecondary,
                        fontFamily = monoFont,
                        fontSize = 9.sp,
                    )
                }
                val activeSegs = ((weather.tempC / 36f) * 8f).roundToInt().coerceIn(2, 8)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    for (seg in 8 downTo 1) {
                        val isLit = seg <= activeSegs
                        val isHot = seg >= 6 && isLit && weather.tempC >= 26
                        Box(
                            modifier = Modifier
                                .width(10.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(
                                    when {
                                        isHot -> palette.accentRed
                                        isLit -> palette.textPrimary
                                        else -> palette.dotGrid
                                    },
                                ),
                        )
                    }
                }
            }

            // Right: Glyph Circular Radar 11x11 + Wind/Rain
            Row(
                modifier = Modifier
                    .weight(1.15f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.background)
                    .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "RADAR",
                        color = palette.textSecondary,
                        fontFamily = monoFont,
                        fontSize = 8.sp,
                        letterSpacing = 1.sp,
                    )
                    Text(
                        text = "${weather.windKmh} KM/H",
                        color = palette.textPrimary,
                        fontFamily = monoFont,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "LLUVIA ${weather.rainProbPct}%",
                        color = if (isRainy) palette.accentRed else palette.textSecondary,
                        fontFamily = monoFont,
                        fontSize = 9.sp,
                    )
                }
                GlyphWeatherRadarCanvas(
                    isRainy = isRainy,
                    tick = tick,
                    onColor = palette.textPrimary,
                    offColor = palette.dotGrid,
                    accentColor = palette.accentRed,
                )
            }
        }
                }
            } else {
                // BACK FACE: Graphical 5-Hour Forecast Strip (rotated 180° so text is upright)
                val hourlyItems = remember(weather.hourly, weather.tempC, weather.rainProbPct, isRainy) {
                    if (weather.hourly.isNotEmpty()) {
                        weather.hourly.take(5)
                    } else {
                        val nowHour = LocalTime.now().hour
                        (0 until 5).map { offset ->
                            val h = (nowHour + offset) % 24
                            HourlyForecastPoint(
                                hourLabel = if (offset == 0) "AHORA" else "${h.toString().padStart(2, '0')}h",
                                tempC = weather.tempC + when (offset) {
                                    1 -> 0
                                    2 -> -1
                                    3 -> -1
                                    4 -> -2
                                    else -> 0
                                },
                                rainProbPct = weather.rainProbPct,
                                isRainy = isRainy,
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { rotationY = 180f }
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.background)
                        .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "POR HORAS · TEMP & LLUVIA",
                            color = palette.textSecondary,
                            fontFamily = monoFont,
                            fontSize = 8.sp,
                            letterSpacing = 0.8.sp,
                        )
                        Text(
                            text = "⇄ RADAR",
                            color = palette.accentRed,
                            fontFamily = monoFont,
                            fontSize = 8.sp,
                            letterSpacing = 0.8.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(palette.surfaceElevated)
                                .border(1.dp, palette.border, RoundedCornerShape(999.dp))
                                .clickable { showHourlyFace = false }
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        hourlyItems.forEachIndexed { idx, pt ->
                            val highlight = pt.isRainy || pt.rainProbPct >= 45
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (idx == 0) palette.surface else Color.Transparent)
                                    .padding(vertical = 5.dp, horizontal = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = pt.hourLabel,
                                    color = if (idx == 0) palette.accentRed else palette.textSecondary,
                                    fontFamily = monoFont,
                                    fontSize = 8.sp,
                                    fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1,
                                )
                                MiniDotWeatherIcon(
                                    isRainy = pt.isRainy,
                                    onColor = palette.textPrimary,
                                    offColor = palette.dotGrid,
                                    accentColor = palette.accentRed,
                                )
                                Text(
                                    text = "${pt.tempC}°",
                                    color = palette.textPrimary,
                                    fontFamily = monoFont,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                                Box(
                                    modifier = Modifier
                                        .width(26.dp)
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(palette.dotGrid),
                                ) {
                                    val frac = (pt.rainProbPct / 100f).coerceIn(0.08f, 1f)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(frac)
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(if (highlight) palette.accentRed else palette.textPrimary),
                                    )
                                }
                                Text(
                                    text = "${pt.rainProbPct}%",
                                    color = if (highlight) palette.accentRed else palette.textSecondary,
                                    fontFamily = monoFont,
                                    fontSize = 8.sp,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom: Contextual Hardware Advice Pill (Propuesta 2)
        val weatherAdvice = when {
            isRainy -> "LLEVAR PARAGUAS · ${weather.rainProbPct}% LLUVIA"
            weather.tempC >= 30 -> "CALOR (${weather.tempC}°C) · HIDRATARSE"
            weather.tempC <= 10 -> "FRÍO (${weather.tempC}°C) · LLEVAR ABRIGO"
            else -> "CLIMA ESTABLE · BUEN MOMENTO PARA SALIR"
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (isRainy) palette.accentRed.copy(alpha = 0.14f) else palette.surfaceElevated)
                .border(
                    width = 1.dp,
                    color = if (isRainy) palette.accentRed.copy(alpha = 0.55f) else palette.border,
                    shape = RoundedCornerShape(12.dp),
                )
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = weatherAdvice,
                color = if (isRainy) palette.accentRed else palette.textPrimary,
                fontFamily = monoFont,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.6.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(if (isRainy) palette.accentRed else palette.textSecondary),
            )
        }
    }
}

@Composable
private fun GlyphWeatherRadarCanvas(
    isRainy: Boolean,
    tick: Int,
    onColor: Color,
    offColor: Color,
    accentColor: Color,
) {
    Canvas(modifier = Modifier.size(44.dp)) {
        val n = 9
        val step = size.width / n
        val sweepAngle = ((tick % 16) / 16.0) * (2.0 * PI)
        for (r in 0 until n) {
            for (c in 0 until n) {
                val dx = (c - 4).toDouble()
                val dy = (r - 4).toDouble()
                val dist = hypot(dx, dy)
                if (dist > 4.2) continue

                val state = if (isRainy) {
                    val drop = ((r - (tick % 5) + c * 2) % 4 == 0)
                    when {
                        dist <= 0.8 -> 2
                        drop && (c + r + tick) % 7 == 0 -> 2
                        drop -> 1
                        else -> 0
                    }
                } else {
                    val a = atan2(dy, dx)
                    val diff = abs(((a - sweepAngle + 3.0 * PI) % (2.0 * PI)) - PI)
                    when {
                        dist <= 0.8 -> 2
                        diff < 0.35 -> 2
                        diff < 0.75 -> 1
                        else -> 0
                    }
                }
                val color = when (state) {
                    2 -> accentColor
                    1 -> onColor
                    else -> offColor
                }
                val radius = if (state > 0) step * 0.34f else step * 0.22f
                drawCircle(
                    color = color,
                    radius = radius,
                    center = Offset((c + 0.5f) * step, (r + 0.5f) * step),
                )
            }
        }
    }
}

@Composable
internal fun DotMatrixDeviceGlyph(
    kind: String,
    onColor: Color,
    offColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(18.dp)) {
        val n = 5
        val step = size.width / n
        for (r in 0 until n) {
            for (c in 0 until n) {
                val state = when (kind) {
                    "WATCH" -> when {
                        r == 2 && c == 2 -> 2
                        (r == 0 || r == 4) && c == 2 -> 1
                        r in 1..3 && c in 1..3 -> 1
                        else -> 0
                    }
                    "BUDS" -> when {
                        r == 1 && (c == 1 || c == 3) -> 2
                        r == 0 && (c == 1 || c == 3) -> 1
                        r in 2..4 && (c == 0 || c == 4) -> 1
                        r == 1 && (c == 0 || c == 4) -> 1
                        else -> 0
                    }
                    else -> when {
                        r == 1 && c == 2 -> 2
                        (r == 0 || r == 4) && c in 1..3 -> 1
                        r in 1..3 && (c == 1 || c == 3) -> 1
                        else -> 0
                    }
                }
                val color = when (state) {
                    2 -> accentColor
                    1 -> onColor
                    else -> offColor
                }
                drawCircle(
                    color = color,
                    radius = if (state > 0) step * 0.34f else step * 0.18f,
                    center = Offset((c + 0.5f) * step, (r + 0.5f) * step),
                )
            }
        }
    }
}

@Composable
private fun MiniDotWeatherIcon(
    isRainy: Boolean,
    onColor: Color,
    offColor: Color,
    accentColor: Color,
) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val n = 5
        val step = size.width / n
        for (r in 0 until n) {
            for (c in 0 until n) {
                val state = if (isRainy) {
                    when {
                        r == 1 && c in 1..3 -> 1
                        r == 2 && c in 0..4 -> 1
                        (r == 3 && (c == 1 || c == 3)) || (r == 4 && c == 2) -> 2
                        else -> 0
                    }
                } else {
                    val dist = hypot((c - 2).toDouble(), (r - 2).toDouble())
                    when {
                        dist <= 0.8 -> 2
                        dist <= 1.6 -> 1
                        else -> 0
                    }
                }
                val color = when (state) {
                    2 -> accentColor
                    1 -> onColor
                    else -> offColor
                }
                drawCircle(
                    color = color,
                    radius = if (state > 0) step * 0.34f else step * 0.20f,
                    center = Offset((c + 0.5f) * step, (r + 0.5f) * step),
                )
            }
        }
    }
}

/**
 * Graphical Nothing OS Energy & Bluetooth hardware panel shown when Battery capsule is tapped.
 */
@Composable
private fun BatteryGraphicalPanel(
    batteryFleet: BatteryFleetState,
    isLowBattery: Boolean,
    tick: Int,
) {
    val palette = LocalNothingPalette.current
    val monoFont = LocalMonoFontFamily.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(palette.border),
        )

        // Top Graphical Gauge + Telemetry Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.background)
                .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BatteryCircularGauge(
                percent = batteryFleet.phonePct,
                isCharging = batteryFleet.isCharging,
                isLow = isLowBattery,
                tick = tick,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = when {
                        isLowBattery -> "ENERGÍA CRÍTICA"
                        batteryFleet.isCharging -> "CARGANDO"
                        else -> "AUTONOMÍA"
                    },
                    color = if (isLowBattery || batteryFleet.isCharging) palette.accentRed else palette.textSecondary,
                    fontFamily = monoFont,
                    fontSize = 8.sp,
                    letterSpacing = 1.sp,
                )
                Text(
                    text = batteryFleet.estimatedHoursText.uppercase(),
                    color = palette.textPrimary,
                    fontFamily = monoFont,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${batteryFleet.tempC.roundToInt()}°C BATERÍA · EDGE 50 ULTRA",
                    color = palette.textSecondary,
                    fontFamily = monoFont,
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // Graphical Segmented Device Cards (Phone + Bluetooth fleet)
        BatteryDeviceBarCard(
            kind = "PHONE",
            name = "EDGE 50 ULTRA",
            percent = batteryFleet.phonePct,
            alert = isLowBattery,
        )

        if (batteryFleet.devices.isNotEmpty()) {
            batteryFleet.devices.take(3).forEach { dev ->
                BatteryDeviceBarCard(
                    kind = dev.kind,
                    name = dev.name.uppercase(),
                    percent = dev.batteryPct,
                    alert = dev.batteryPct <= 20,
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.background)
                    .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "BLUETOOTH · SIN PERIFÉRICOS CONECTADOS",
                    color = palette.textSecondary,
                    fontFamily = monoFont,
                    fontSize = 9.sp,
                    letterSpacing = 0.6.sp,
                )
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(palette.dotGrid),
                )
            }
        }
    }
}

@Composable
private fun BatteryCircularGauge(
    percent: Int,
    isCharging: Boolean,
    isLow: Boolean,
    tick: Int,
) {
    val palette = LocalNothingPalette.current
    val monoFont = LocalMonoFontFamily.current
    val pct = percent.coerceIn(0, 100)
    val segments = 16
    val litSegs = ((pct / 100f) * segments).roundToInt().coerceIn(1, segments)

    Box(
        modifier = Modifier.size(52.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(52.dp)) {
            val radius = size.minDimension * 0.42f
            val center = Offset(size.width / 2f, size.height / 2f)
            for (i in 0 until segments) {
                val angleRad = ((-90.0 + (i * (360.0 / segments))) * PI / 180.0)
                val x = center.x + (radius * cos(angleRad)).toFloat()
                val y = center.y + (radius * sin(angleRad)).toFloat()
                val isLit = i < litSegs
                val pulseLead = isCharging && i == (tick % litSegs.coerceAtLeast(1))
                val color = when {
                    pulseLead -> palette.accentRed
                    isLit && isLow -> palette.accentRed
                    isLit -> palette.textPrimary
                    else -> palette.dotGrid
                }
                drawCircle(
                    color = color,
                    radius = if (isLit) 2.5.dp.toPx() else 1.7.dp.toPx(),
                    center = Offset(x, y),
                )
            }
        }
        Text(
            text = "$pct%",
            color = if (isLow) palette.accentRed else palette.textPrimary,
            fontFamily = monoFont,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun BatteryDeviceBarCard(
    kind: String,
    name: String,
    percent: Int,
    alert: Boolean,
) {
    val palette = LocalNothingPalette.current
    val monoFont = LocalMonoFontFamily.current
    val totalBlocks = 10
    val litBlocks = ((percent.coerceIn(0, 100) / 100f) * totalBlocks).roundToInt().coerceIn(0, totalBlocks)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.background)
            .border(
                width = 1.dp,
                color = if (alert) palette.accentRed.copy(alpha = 0.55f) else palette.border,
                shape = RoundedCornerShape(12.dp),
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        DotMatrixDeviceGlyph(
            kind = kind,
            onColor = if (alert) palette.accentRed else palette.textPrimary,
            offColor = palette.dotGrid,
            accentColor = palette.accentRed,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = name,
                    color = palette.textPrimary,
                    fontFamily = monoFont,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "$percent%",
                    color = if (alert) palette.accentRed else palette.textPrimary,
                    fontFamily = monoFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                repeat(totalBlocks) { idx ->
                    val isLit = idx < litBlocks
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(
                                when {
                                    isLit && alert -> palette.accentRed
                                    isLit -> palette.textPrimary
                                    else -> palette.dotGrid
                                },
                            ),
                    )
                }
            }
        }
    }
}

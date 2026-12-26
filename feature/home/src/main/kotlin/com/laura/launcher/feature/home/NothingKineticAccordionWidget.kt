package com.laura.launcher.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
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

private val InfographicEaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val TabularNumStyle = TextStyle(fontFeatureSettings = "tnum")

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

    // Eased count-up numbers for live telemetry (rounded before formatting, tabular-nums)
    val animatedTemp = remember { Animatable(weather.tempC.toFloat()) }
    LaunchedEffect(weather.tempC, weatherExpanded, motion.isOff) {
        if (motion.isOff) {
            animatedTemp.snapTo(weather.tempC.toFloat())
        } else {
            if (weatherExpanded) {
                animatedTemp.snapTo((weather.tempC - 5).toFloat())
            }
            animatedTemp.animateTo(
                targetValue = weather.tempC.toFloat(),
                animationSpec = tween(durationMillis = 480, easing = InfographicEaseOut),
            )
        }
    }
    val displayTempC = animatedTemp.value.roundToInt()

    val animatedBattery = remember { Animatable(batteryFleet.phonePct.toFloat()) }
    LaunchedEffect(batteryFleet.phonePct, batteryExpanded, motion.isOff) {
        if (motion.isOff) {
            animatedBattery.snapTo(batteryFleet.phonePct.toFloat())
        } else {
            if (batteryExpanded) {
                animatedBattery.snapTo((batteryFleet.phonePct - 18).coerceAtLeast(0).toFloat())
            }
            animatedBattery.animateTo(
                targetValue = batteryFleet.phonePct.toFloat(),
                animationSpec = tween(durationMillis = 520, easing = InfographicEaseOut),
            )
        }
    }
    val displayBatteryPct = animatedBattery.value.roundToInt().coerceIn(0, 100)

    // Crisp spring scale pop (0.88f -> 1f) on matrix icons when expanding
    val weatherIconScale = remember { Animatable(1f) }
    LaunchedEffect(weatherExpanded, motion.isOff) {
        if (weatherExpanded && !motion.isOff) {
            weatherIconScale.snapTo(0.88f)
            weatherIconScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.62f, stiffness = 460f),
            )
        } else {
            weatherIconScale.snapTo(1f)
        }
    }

    val batteryIconScale = remember { Animatable(1f) }
    LaunchedEffect(batteryExpanded, motion.isOff) {
        if (batteryExpanded && !motion.isOff) {
            batteryIconScale.snapTo(0.88f)
            batteryIconScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.62f, stiffness = 460f),
            )
        } else {
            batteryIconScale.snapTo(1f)
        }
    }

    val expandedGlassSheen = remember(palette.isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (palette.isDark) 0.11f else 0.42f),
                Color.White.copy(alpha = if (palette.isDark) 0.02f else 0.10f),
                Color.Transparent,
            ),
        )
    }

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
                .then(if (weatherExpanded) Modifier.background(expandedGlassSheen) else Modifier)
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
                            modifier = Modifier.graphicsLayer {
                                val s = weatherIconScale.value
                                scaleX = s
                                scaleY = s
                            },
                        )
                    }
                    if (!batteryExpanded) {
                        Column {
                            Text(
                                text = "${displayTempC}°",
                                color = palette.textPrimary,
                                fontFamily = monoFont,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                style = TabularNumStyle,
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
                .then(if (batteryExpanded) Modifier.background(expandedGlassSheen) else Modifier)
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
                            modifier = Modifier.graphicsLayer {
                                val s = batteryIconScale.value
                                scaleX = s
                                scaleY = s
                            },
                        )
                    }
                    if (!weatherExpanded) {
                        Column {
                            Text(
                                text = "${displayBatteryPct}%",
                                color = if (isLowBattery) palette.accentRed else palette.textPrimary,
                                fontFamily = monoFont,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                style = TabularNumStyle,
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
                    displayBatteryPct = displayBatteryPct,
                    isLowBattery = isLowBattery,
                    tick = tickInt,
                    glassSheen = expandedGlassSheen,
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
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(width = 36.dp, height = 28.dp)) {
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
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(width = 36.dp, height = 28.dp)) {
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
                // BACK FACE: Full-Width Infographic Hourly Bar/Staircase Chart (rotated 180° so text is upright)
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

                HourlyInfographicCard(
                    hourlyItems = hourlyItems,
                    onFlipToRadar = { showHourlyFace = false },
                )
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
 * Full-width infographic hourly bar/staircase chart with 40ms staggered height cascade,
 * 1.dp hairline reference grid, and #D71921 peak highlight.
 */
@Composable
private fun HourlyInfographicCard(
    hourlyItems: List<HourlyForecastPoint>,
    onFlipToRadar: () -> Unit,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val monoFont = LocalMonoFontFamily.current

    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(hourlyItems) {
        revealed = true
    }

    val maxRain = remember(hourlyItems) { hourlyItems.maxOfOrNull { it.rainProbPct } ?: 0 }
    val minTemp = remember(hourlyItems) { hourlyItems.minOfOrNull { it.tempC } ?: 0 }
    val maxTemp = remember(hourlyItems) { hourlyItems.maxOfOrNull { it.tempC } ?: 1 }
    val tempSpan = (maxTemp - minTemp).coerceAtLeast(1)

    val peakIdx = remember(hourlyItems, maxRain) {
        if (maxRain > 0) {
            hourlyItems.indices.maxByOrNull { hourlyItems[it].rainProbPct } ?: 0
        } else {
            hourlyItems.indices.maxByOrNull { hourlyItems[it].tempC } ?: 0
        }
    }

    val animatedFractions = hourlyItems.mapIndexed { idx, pt ->
        val rawNorm = if (maxRain >= 20) {
            (pt.rainProbPct / 100f).coerceIn(0.18f, 1f)
        } else {
            0.32f + ((pt.tempC - minTemp).toFloat() / tempSpan.toFloat()) * 0.68f
        }
        val target = if (revealed) rawNorm else 0f
        animateFloatAsState(
            targetValue = target,
            animationSpec = if (motion.isOff) {
                tween(0)
            } else {
                tween(
                    durationMillis = 420,
                    delayMillis = idx * 40,
                    easing = InfographicEaseOut,
                )
            },
            label = "hourlyBar_$idx",
        ).value
    }

    val peakAccent = Color(0xFFD71921)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { rotationY = 180f }
            .clip(RoundedCornerShape(12.dp))
            .background(palette.background)
            .border(1.dp, palette.border, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (maxRain >= 20) "POR HORAS · PICO LLUVIA" else "POR HORAS · CURVA TÉRMICA",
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
                    .clickable(onClick = onFlipToRadar)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            )
        }

        // Top value labels aligned over each bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            hourlyItems.forEachIndexed { idx, pt ->
                val isPeak = idx == peakIdx
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    MiniDotWeatherIcon(
                        isRainy = pt.isRainy,
                        onColor = palette.textPrimary,
                        offColor = palette.dotGrid,
                        accentColor = if (isPeak) peakAccent else palette.accentRed,
                    )
                    Text(
                        text = "${pt.tempC}°",
                        color = if (isPeak) peakAccent else palette.textPrimary,
                        fontFamily = monoFont,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        style = TabularNumStyle,
                        maxLines = 1,
                    )
                }
            }
        }

        // Full-width 1.dp hairline grid + staggered bars + staircase connector
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
        ) {
            val hairlinePx = 1.dp.toPx()
            val gridColor = palette.border.copy(alpha = 0.65f)
            val count = hourlyItems.size.coerceAtLeast(1)
            val gapPx = 6.dp.toPx()
            val totalGap = gapPx * (count - 1)
            val barWidth = ((size.width - totalGap) / count).coerceAtLeast(8f)
            val cornerPx = 5.dp.toPx()

            // Horizontal 1.dp hairline grid (top, mid, baseline)
            listOf(0.05f, 0.50f, 0.98f).forEach { frac ->
                val y = size.height * frac
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = hairlinePx,
                )
            }

            // Vertical subtle hairline dividers between slots
            for (i in 1 until count) {
                val x = i * (barWidth + gapPx) - gapPx * 0.5f
                drawLine(
                    color = gridColor.copy(alpha = 0.35f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = hairlinePx,
                )
            }

            // Animated bars + staircase path across bar peaks
            val staircasePath = Path()
            val baselineY = size.height * 0.98f
            val usableH = size.height * 0.88f

            hourlyItems.forEachIndexed { idx, pt ->
                val frac = animatedFractions[idx].coerceIn(0f, 1f)
                val barH = (usableH * frac).coerceAtLeast(if (frac > 0f) 4.dp.toPx() else 0f)
                val left = idx * (barWidth + gapPx)
                val top = baselineY - barH
                val isPeak = idx == peakIdx
                val isRainAlert = pt.isRainy || pt.rainProbPct >= 45

                val barColor = when {
                    isPeak -> peakAccent
                    isRainAlert -> palette.accentRed.copy(alpha = 0.72f)
                    idx == 0 -> palette.textPrimary
                    else -> palette.textPrimary.copy(alpha = 0.62f)
                }

                if (barH > 0f) {
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(left, top),
                        size = Size(barWidth, barH),
                        cornerRadius = CornerRadius(cornerPx, cornerPx),
                    )
                }

                if (idx == 0) {
                    staircasePath.moveTo(left, top)
                    staircasePath.lineTo(left + barWidth, top)
                } else {
                    staircasePath.lineTo(left, top)
                    staircasePath.lineTo(left + barWidth, top)
                }
            }

            drawPath(
                path = staircasePath,
                color = peakAccent.copy(alpha = 0.85f),
                style = Stroke(
                    width = 1.25.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        }

        // Bottom hour + rain percentage axis labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            hourlyItems.forEachIndexed { idx, pt ->
                val isPeak = idx == peakIdx
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    Text(
                        text = pt.hourLabel,
                        color = if (isPeak || idx == 0) peakAccent else palette.textSecondary,
                        fontFamily = monoFont,
                        fontSize = 8.sp,
                        fontWeight = if (isPeak || idx == 0) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1,
                    )
                    Text(
                        text = "${pt.rainProbPct}%",
                        color = if (isPeak || pt.rainProbPct >= 45) peakAccent else palette.textSecondary,
                        fontFamily = monoFont,
                        fontSize = 8.sp,
                        style = TabularNumStyle,
                        maxLines = 1,
                    )
                }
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
    displayBatteryPct: Int,
    isLowBattery: Boolean,
    tick: Int,
    glassSheen: Brush,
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

        // Top Graphical Gauge + Telemetry Card with specular top glass sheen
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(palette.background)
                .background(glassSheen)
                .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BatteryCircularGauge(
                percent = displayBatteryPct,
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
                    style = TabularNumStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${batteryFleet.tempC.roundToInt()}°C BATERÍA · EDGE 50 ULTRA",
                    color = palette.textSecondary,
                    fontFamily = monoFont,
                    fontSize = 9.sp,
                    style = TabularNumStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // Crisp 10-cell segmented power bar infographic with staggered 40ms fill cascade
        SegmentedPowerCellInfographic(
            percent = batteryFleet.phonePct,
            displayPercent = displayBatteryPct,
            isLow = isLowBattery,
            isCharging = batteryFleet.isCharging,
            glassSheen = glassSheen,
        )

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

/**
 * Crisp 10-cell segmented power bar infographic with staggered 40ms cell fill cascade
 * and proportional partial-cell clipping.
 */
@Composable
private fun SegmentedPowerCellInfographic(
    percent: Int,
    displayPercent: Int,
    isLow: Boolean,
    isCharging: Boolean,
    glassSheen: Brush,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val monoFont = LocalMonoFontFamily.current

    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(percent) {
        revealed = true
    }

    val totalCells = 10
    val clampedPct = percent.coerceIn(0, 100)
    val exactCells = clampedPct / 10f
    val leadCellIdx = ((clampedPct - 1).coerceAtLeast(0)) / 10

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.background)
            .background(glassSheen)
            .border(
                width = 1.dp,
                color = if (isLow) palette.accentRed.copy(alpha = 0.55f) else palette.border,
                shape = RoundedCornerShape(12.dp),
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (isCharging) "CELDAS · CARGA ACTIVA" else "CELDAS DE ENERGÍA",
                color = palette.textSecondary,
                fontFamily = monoFont,
                fontSize = 8.sp,
                letterSpacing = 0.8.sp,
            )
            Text(
                text = "${displayPercent}%",
                color = if (isLow || isCharging) palette.accentRed else palette.textPrimary,
                fontFamily = monoFont,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                style = TabularNumStyle,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            repeat(totalCells) { idx ->
                val targetFill = (exactCells - idx).coerceIn(0f, 1f)
                val animatedFill by animateFloatAsState(
                    targetValue = if (revealed) targetFill else 0f,
                    animationSpec = if (motion.isOff) {
                        tween(0)
                    } else {
                        tween(
                            durationMillis = 320,
                            delayMillis = idx * 40,
                            easing = InfographicEaseOut,
                        )
                    },
                    label = "powerCell_$idx",
                )
                val isLeadCell = idx == leadCellIdx && targetFill > 0f
                val fillColor = when {
                    isLow -> palette.accentRed
                    isLeadCell -> palette.accentRed
                    else -> palette.textPrimary
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .background(palette.dotGrid.copy(alpha = 0.55f))
                        .border(
                            width = 1.dp,
                            color = if (targetFill > 0f) fillColor.copy(alpha = 0.35f) else palette.border,
                            shape = RoundedCornerShape(4.dp),
                        ),
                ) {
                    if (animatedFill > 0.01f) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedFill)
                                .background(fillColor),
                        )
                    }
                }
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
            style = TabularNumStyle,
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
                    style = TabularNumStyle,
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

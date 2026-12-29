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
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.laura.launcher.core.data.battery.BatteryFleetState
import com.laura.launcher.core.data.weather.HourlyForecastPoint
import com.laura.launcher.core.data.weather.WeatherState
import com.laura.launcher.core.designsystem.theme.LocalMonoFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMotionConfig
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import java.time.LocalTime
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

const val WIDGET_ID_KINETIC_ACCORDION = "NOTHING_KINETIC_ACCORDION"

private val ChargingGreen = Color(0xFF22C55E)
private val InfographicEaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val TabularNumStyle = TextStyle(fontFeatureSettings = "tnum")

// Outer capsule = 26.dp; padding = 12.dp -> inner concentric modules = 14.dp; BT chips = 14.dp
private val OuterCapsuleShape = RoundedCornerShape(26.dp)
private val InnerCardShape = RoundedCornerShape(14.dp)
private val DeviceChipShape = RoundedCornerShape(14.dp)
private val PillShape = RoundedCornerShape(999.dp)

/**
 * Propuesta 3 · Nothing Kinetic Accordion Dock (Nothing OS 4.0 / CMF Hardware Edition).
 * Two live LED dot-matrix capsules (Clima + Energía/BT) minimized by default; tap expands
 * with machined glass concentric surfaces, 3D flippable weather telemetry, and segmented power bars.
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

    // Manual override: null = minimized by default, "WEATHER", or "BATTERY"
    var manualTarget by remember { mutableStateOf<String?>(null) }

    val isRainy = remember(weather.conditionLabel, weather.rainProbPct) {
        val c = weather.conditionLabel.lowercase()
        weather.rainProbPct >= 50 || c.contains("lluv") || c.contains("torment") || c.contains("rain") || c.contains("storm")
    }
    val isLowBattery = batteryFleet.phonePct in 1..20
    val hasBtDevices = batteryFleet.devices.isNotEmpty()

    // Both widgets remain minimized by default; tap expands/collapses
    val activeTarget: String? = if (isAzDragging) null else manualTarget
    val weatherExpanded = activeTarget == "WEATHER"
    val batteryExpanded = activeTarget == "BATTERY"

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

    // Live animation tick for 9x7 LED dot-matrix canvases (paused when collapsed or motion.isOff; read inside Canvas only)
    val anyExpanded = weatherExpanded || batteryExpanded
    val animTickState: State<Float> = if (!motion.isOff && anyExpanded) {
        val infinite = rememberInfiniteTransition(label = "nothingDots")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 16f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "dotTick",
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }
    val tickProvider: () -> Int = { animTickState.value.toInt() }

    // Smoothly animate live telemetry from real values (rounded before formatting, tabular-nums)
    val animatedTemp = remember { Animatable(weather.tempC.toFloat()) }
    LaunchedEffect(weather.tempC, motion.isOff) {
        if (motion.isOff) {
            animatedTemp.snapTo(weather.tempC.toFloat())
        } else {
            animatedTemp.animateTo(
                targetValue = weather.tempC.toFloat(),
                animationSpec = tween(durationMillis = 480, easing = InfographicEaseOut),
            )
        }
    }
    val displayTempC = animatedTemp.value.roundToInt()

    val animatedBattery = remember { Animatable(batteryFleet.phonePct.toFloat()) }
    LaunchedEffect(batteryFleet.phonePct, motion.isOff) {
        if (motion.isOff) {
            animatedBattery.snapTo(batteryFleet.phonePct.toFloat())
        } else {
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

    // iOS × Nothing frosted glass specular sheen & 0.75dp top-lit rim
    val capsuleSpecularSheen = remember(palette.isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (palette.isDark) 0.06f else 0.18f),
                Color.Transparent,
            ),
        )
    }
    val expandedCardSheen = remember(palette.isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (palette.isDark) 0.04f else 0.14f),
                Color.Transparent,
            ),
        )
    }
    val specularRimBrush = remember(palette.glassBorderTop, palette.glassBorderBottom) {
        Brush.verticalGradient(
            colors = listOf(palette.glassBorderTop, palette.glassBorderBottom),
        )
    }
    val activeRimBrush = remember(palette.accentRed, palette.glassBorderBottom) {
        Brush.verticalGradient(
            colors = listOf(
                palette.accentRed.copy(alpha = 0.75f),
                palette.glassBorderBottom,
            ),
        )
    }

    if (palette.isCmfCeramic && activeTarget == null && !isAzDragging) {
        CmfDualMicroGaugesBar(
            weather = weather,
            batteryFleet = batteryFleet,
            showIcons = showIcons,
            onExpandWeather = {
                manualTarget = "WEATHER"
                onRefreshWeather()
            },
            onExpandBattery = {
                manualTarget = "BATTERY"
                onRefreshBattery()
            },
            modifier = modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleY = azScaleY
                    alpha = azAlpha
                },
        )
        return
    }

    val capsuleRimBrush = if (weatherExpanded || batteryExpanded || isRainy || isLowBattery) {
        activeRimBrush
    } else {
        specularRimBrush
    }

    // Unified iOS × Nothing Frosted Glass Capsule (26.dp outer, 12.dp padding -> 14.dp inner)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleY = azScaleY
                alpha = azAlpha
            }
            .shadow(
                elevation = if (!palette.isDark) 4.dp else 0.dp,
                shape = OuterCapsuleShape,
                clip = false,
            )
            .clip(OuterCapsuleShape)
            .background(palette.glassSurface)
            .background(capsuleSpecularSheen)
            .border(0.75.dp, capsuleRimBrush, OuterCapsuleShape)
            .animateContentSize(motion.springSpec())
            .padding(12.dp),
    ) {
        // Unified Twin Header Bar — zero nested boxes, split by whisper-thin 0.5dp vertical hairline
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // LEFT HALF: CLIMA DOT-MATRIX
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(InnerCardShape)
                    .clickable {
                        manualTarget = if (weatherExpanded) null else "WEATHER"
                        onRefreshWeather()
                    }
                    .padding(start = 2.dp, end = 10.dp, top = 2.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (showIcons) {
                        DotMatrixWeatherCanvas(
                            isRainy = isRainy,
                            tickProvider = tickProvider,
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
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = buildAnnotatedString {
                                append(displayTempC.toString())
                                withStyle(SpanStyle(color = palette.accentRed)) { append("°") }
                            },
                            color = palette.textPrimary,
                            fontFamily = monoFont,
                            fontSize = if (weatherExpanded) 22.sp else 20.sp,
                            fontWeight = FontWeight.Bold,
                            style = TabularNumStyle,
                            maxLines = 1,
                        )
                        Text(
                            text = weather.conditionLabel.uppercase().take(12),
                            color = if (isRainy || weatherExpanded) palette.accentRed else palette.textSecondary,
                            fontFamily = monoFont,
                            fontSize = 8.5.sp,
                            letterSpacing = 1.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (isRainy || weatherExpanded) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(palette.accentRed),
                    )
                }
            }

            // Whisper-thin 0.5dp vertical hairline divider
            Box(
                modifier = Modifier
                    .width(0.5.dp)
                    .fillMaxHeight()
                    .padding(vertical = 4.dp)
                    .background(palette.border.copy(alpha = 0.35f)),
            )

            // RIGHT HALF: ENERGÍA & BLUETOOTH DOT-MATRIX
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(InnerCardShape)
                    .clickable {
                        manualTarget = if (batteryExpanded) null else "BATTERY"
                        onRefreshBattery()
                    }
                    .padding(start = 10.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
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
                            tickProvider = tickProvider,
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
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = buildAnnotatedString {
                                append(displayBatteryPct.toString())
                                withStyle(SpanStyle(color = palette.accentRed)) { append("%") }
                            },
                            color = if (isLowBattery) palette.accentRed else palette.textPrimary,
                            fontFamily = monoFont,
                            fontSize = if (batteryExpanded) 22.sp else 20.sp,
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
                            color = when {
                                isLowBattery || hasBtDevices || batteryExpanded -> palette.accentRed
                                batteryFleet.isCharging -> ChargingGreen
                                else -> palette.textSecondary
                            },
                            fontFamily = monoFont,
                            fontSize = 8.5.sp,
                            letterSpacing = 1.sp,
                            maxLines = 1,
                        )
                    }
                }
                if (isLowBattery || hasBtDevices || batteryExpanded) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(palette.accentRed),
                    )
                }
            }
        }

        // Expanded Weather Telemetry Drawer
        AnimatedVisibility(
            visible = weatherExpanded && !isAzDragging,
            enter = expandVertically(motion.springSpec()) + fadeIn(motion.tweenSpec(180)),
            exit = shrinkVertically(motion.springSpec()) + fadeOut(motion.tweenSpec(120)),
        ) {
            WeatherHardwareRadarPanel(
                weather = weather,
                isRainy = isRainy,
                tickProvider = tickProvider,
                cardSheen = expandedCardSheen,
                rimBrush = specularRimBrush,
            )
        }

        // Expanded Energy & Bluetooth Telemetry Drawer
        AnimatedVisibility(
            visible = batteryExpanded && !isAzDragging,
            enter = expandVertically(motion.springSpec()) + fadeIn(motion.tweenSpec(180)),
            exit = shrinkVertically(motion.springSpec()) + fadeOut(motion.tweenSpec(120)),
        ) {
            BatteryGraphicalPanel(
                batteryFleet = batteryFleet,
                displayBatteryPct = displayBatteryPct,
                isLowBattery = isLowBattery,
                tickProvider = tickProvider,
                cardSheen = expandedCardSheen,
                rimBrush = specularRimBrush,
            )
        }
    }
}

@Composable
private fun TelemetryHeaderRow(
    title: String,
    trailingAction: (@Composable () -> Unit)? = null,
) {
    val palette = LocalNothingPalette.current
    val monoFont = LocalMonoFontFamily.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(palette.accentRed),
            )
            Text(
                text = title,
                color = palette.textSecondary,
                fontFamily = monoFont,
                fontSize = 8.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.2.sp,
                maxLines = 1,
            )
        }
        trailingAction?.invoke()
    }
}

@Composable
private fun DotMatrixWeatherCanvas(
    isRainy: Boolean,
    tickProvider: () -> Int,
    onColor: Color,
    offColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(width = 36.dp, height = 28.dp)) {
        val tick = tickProvider()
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
    tickProvider: () -> Int,
    onColor: Color,
    offColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(width = 36.dp, height = 28.dp)) {
        val tick = tickProvider()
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
 * Refined Weather Hardware Panel:
 * - Micro-engraved header ("CLIMA // EN VIVO") with #D71921 live dot
 * - Flippable 3D card: Front = 3-pill concentric telemetry strip + circular dot-matrix radar;
 *   Back = full-width hourly staircase/bar chart with 1.dp reference lines & peak indicator dot.
 * - Always-visible contextual tip banner with #D71921 vertical accent bar.
 */
@Composable
private fun WeatherHardwareRadarPanel(
    weather: WeatherState,
    isRainy: Boolean,
    tickProvider: () -> Int,
    cardSheen: Brush,
    rimBrush: Brush,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val monoFont = LocalMonoFontFamily.current
    val haptics = LocalHapticFeedback.current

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
                .height(0.5.dp)
                .background(palette.border.copy(alpha = 0.35f)),
        )

        TelemetryHeaderRow(
            title = "CLIMA // EN VIVO",
            trailingAction = {
                Text(
                    text = if (showHourlyFace) "⇄ RADAR" else "⇄ HORAS",
                    color = palette.accentRed,
                    fontFamily = monoFont,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier
                        .clip(PillShape)
                        .background(palette.surfaceElevated.copy(alpha = 0.55f))
                        .border(0.75.dp, palette.border.copy(alpha = 0.40f), PillShape)
                        .clickable {
                            showHourlyFace = !showHourlyFace
                            if (motion.hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        }
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                )
            },
        )

        // Flippable 3D Card: Front = 3-pill strip + Radar | Back = Hourly Infographic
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
                // FRONT FACE: 3-Pill Concentric Telemetry Strip + Circular Dot-Matrix Radar
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        TelemetryPillCard(
                            label = "SENSACIÓN",
                            value = "${feelsLike}°",
                            alert = feelsLike >= 30 || feelsLike <= 8,
                            modifier = Modifier.weight(1f),
                        )
                        TelemetryPillCard(
                            label = "HUMEDAD",
                            value = "${weather.humidityPct}%",
                            alert = weather.humidityPct >= 80,
                            modifier = Modifier.weight(1f),
                        )
                        TelemetryPillCard(
                            label = "VIENTO",
                            value = "${weather.windKmh} KM/H",
                            alert = weather.windKmh >= 35,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    // Circular Dot-Matrix Radar + Thermal Gauge Card
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(InnerCardShape)
                            .background(palette.surfaceElevated.copy(alpha = 0.55f))
                            .background(cardSheen)
                            .border(0.75.dp, rimBrush, InnerCardShape)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            val activeSegs = ((weather.tempC / 36f) * 8f).roundToInt().coerceIn(2, 8)
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                for (seg in 8 downTo 1) {
                                    val isLit = seg <= activeSegs
                                    val isHot = seg >= 6 && isLit && weather.tempC >= 26
                                    Box(
                                        modifier = Modifier
                                            .width(10.dp)
                                            .height(3.dp)
                                            .clip(PillShape)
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
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "RADAR // PRECIPITACIÓN",
                                    color = palette.textSecondary,
                                    fontFamily = monoFont,
                                    fontSize = 7.5.sp,
                                    letterSpacing = 0.9.sp,
                                    maxLines = 1,
                                )
                                Text(
                                    text = buildAnnotatedString {
                                        append("LLUVIA ${weather.rainProbPct}")
                                        withStyle(SpanStyle(color = if (isRainy) palette.accentRed else palette.textSecondary)) {
                                            append("%")
                                        }
                                    },
                                    color = if (isRainy) palette.accentRed else palette.textPrimary,
                                    fontFamily = monoFont,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    style = TabularNumStyle,
                                    maxLines = 1,
                                )
                                Text(
                                    text = if (isRainy) "PRECIPITACIÓN ACTIVA" else "DESLIZA PARA VER HORAS",
                                    color = palette.textSecondary,
                                    fontFamily = monoFont,
                                    fontSize = 8.sp,
                                    letterSpacing = 0.6.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(palette.background)
                                .border(
                                    width = 1.dp,
                                    color = if (isRainy) palette.accentRed.copy(alpha = 0.5f) else palette.border,
                                    shape = CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            GlyphWeatherRadarCanvas(
                                isRainy = isRainy,
                                tickProvider = tickProvider,
                                onColor = palette.textPrimary,
                                offColor = palette.dotGrid,
                                accentColor = palette.accentRed,
                            )
                        }
                    }
                }
            } else {
                // BACK FACE: Full-Width Hourly Staircase/Bar Chart (rotated 180° so text is upright)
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
                    cardSheen = cardSheen,
                    rimBrush = rimBrush,
                )
            }
        }

        // Always-visible Contextual Tip Banner with #D71921 accent bar
        val weatherAdvice = when {
            isRainy -> "LLEVAR PARAGUAS · ${weather.rainProbPct}% LLUVIA"
            weather.tempC >= 30 -> "CALOR (${weather.tempC}°C) · HIDRATARSE"
            weather.tempC <= 10 -> "FRÍO (${weather.tempC}°C) · LLEVAR ABRIGO"
            else -> "CLIMA ESTABLE · BUEN MOMENTO PARA SALIR"
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .clip(InnerCardShape)
                .background(if (isRainy) palette.accentRed.copy(alpha = 0.12f) else palette.surfaceElevated.copy(alpha = 0.55f))
                .border(
                    width = 0.75.dp,
                    color = if (isRainy) palette.accentRed.copy(alpha = 0.50f) else palette.border.copy(alpha = 0.35f),
                    shape = InnerCardShape,
                )
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .clip(PillShape)
                    .background(palette.accentRed),
            )
            Text(
                text = weatherAdvice,
                color = if (isRainy) palette.accentRed else palette.textPrimary,
                fontFamily = monoFont,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.6.sp,
                style = TabularNumStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun TelemetryPillCard(
    label: String,
    value: String,
    alert: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val monoFont = LocalMonoFontFamily.current
    Column(
        modifier = modifier
            .clip(InnerCardShape)
            .background(palette.surfaceElevated.copy(alpha = 0.55f))
            .border(
                width = 0.75.dp,
                color = if (alert) palette.accentRed.copy(alpha = 0.50f) else palette.border.copy(alpha = 0.35f),
                shape = InnerCardShape,
            )
            .padding(horizontal = 8.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            color = palette.textSecondary,
            fontFamily = monoFont,
            fontSize = 7.5.sp,
            letterSpacing = 0.8.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            color = if (alert) palette.accentRed else palette.textPrimary,
            fontFamily = monoFont,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            style = TabularNumStyle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun GlyphWeatherRadarCanvas(
    isRainy: Boolean,
    tickProvider: () -> Int,
    onColor: Color,
    offColor: Color,
    accentColor: Color,
) {
    Canvas(modifier = Modifier.size(40.dp)) {
        val tick = tickProvider()
        val n = 9
        val step = size.width / n
        val sweepAngle = ((tick % 16) / 16.0) * (2.0 * PI)
        for (r in 0 until n) {
            for (c in 0 until n) {
                val dx = (c - 4).toDouble()
                val dy = (r - 4).toDouble()
                val dist = hypot(dx, dy)
                if (dist > 4.1) continue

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
                val radius = if (state > 0) step * 0.34f else step * 0.21f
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
    Canvas(modifier = Modifier.size(16.dp)) {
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
 * 1.dp hairline reference lines, #D71921 peak-hour indicator dot, and tabular-nums labels.
 */
@Composable
private fun HourlyInfographicCard(
    hourlyItems: List<HourlyForecastPoint>,
    cardSheen: Brush,
    rimBrush: Brush,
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
            (pt.rainProbPct / 100f).coerceIn(0.20f, 1f)
        } else {
            0.34f + ((pt.tempC - minTemp).toFloat() / tempSpan.toFloat()) * 0.66f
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

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { rotationY = 180f }
            .clip(InnerCardShape)
            .background(palette.surfaceElevated.copy(alpha = 0.55f))
            .background(cardSheen)
            .border(0.75.dp, rimBrush, InnerCardShape)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (maxRain >= 20) "PRONÓSTICO // PICO LLUVIA" else "PRONÓSTICO // CURVA TÉRMICA",
                color = palette.textSecondary,
                fontFamily = monoFont,
                fontSize = 7.5.sp,
                letterSpacing = 0.9.sp,
                maxLines = 1,
            )
            Text(
                text = "MAX ${maxTemp}°",
                color = palette.accentRed,
                fontFamily = monoFont,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                style = TabularNumStyle,
                maxLines = 1,
            )
        }

        // Top icon + temperature labels aligned over each bar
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
                        accentColor = palette.accentRed,
                    )
                    Text(
                        text = buildAnnotatedString {
                            append(pt.tempC.toString())
                            withStyle(SpanStyle(color = if (isPeak) palette.accentRed else palette.textSecondary)) {
                                append("°")
                            }
                        },
                        color = if (isPeak) palette.accentRed else palette.textPrimary,
                        fontFamily = monoFont,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        style = TabularNumStyle,
                        maxLines = 1,
                    )
                }
            }
        }

        // Full-width 1.dp hairline reference lines + staggered bars + staircase + peak indicator dot
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {
            val hairlinePx = 1.dp.toPx()
            val gridColor = palette.border.copy(alpha = 0.6f)
            val count = hourlyItems.size.coerceAtLeast(1)
            val gapPx = 6.dp.toPx()
            val totalGap = gapPx * (count - 1)
            val barWidth = ((size.width - totalGap) / count).coerceAtLeast(8f)
            val cornerPx = 5.dp.toPx()

            // Horizontal 1.dp reference lines
            listOf(0.10f, 0.52f, 0.96f).forEach { frac ->
                val y = size.height * frac
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = hairlinePx,
                )
            }

            val staircasePath = Path()
            val baselineY = size.height * 0.96f
            val usableH = size.height * 0.78f
            var peakCenter = Offset.Zero

            hourlyItems.forEachIndexed { idx, pt ->
                val frac = animatedFractions[idx].coerceIn(0f, 1f)
                val barH = (usableH * frac).coerceAtLeast(if (frac > 0f) 4.dp.toPx() else 0f)
                val left = idx * (barWidth + gapPx)
                val top = baselineY - barH
                val isPeak = idx == peakIdx
                val isRainAlert = pt.isRainy || pt.rainProbPct >= 45

                val barColor = when {
                    isPeak -> palette.accentRed
                    isRainAlert -> palette.accentRed.copy(alpha = 0.68f)
                    idx == 0 -> palette.textPrimary
                    else -> palette.textPrimary.copy(alpha = 0.55f)
                }

                if (barH > 0f) {
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(left, top),
                        size = Size(barWidth, barH),
                        cornerRadius = CornerRadius(cornerPx, cornerPx),
                    )
                }

                if (isPeak) {
                    peakCenter = Offset(left + barWidth * 0.5f, (top - 5.dp.toPx()).coerceAtLeast(4.dp.toPx()))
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
                color = palette.accentRed.copy(alpha = 0.85f),
                style = Stroke(
                    width = 1.25.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )

            // Peak-hour indicator dot with subtle halo
            if (peakCenter != Offset.Zero) {
                drawCircle(
                    color = palette.accentRed.copy(alpha = 0.24f),
                    radius = 5.dp.toPx(),
                    center = peakCenter,
                )
                drawCircle(
                    color = palette.accentRed,
                    radius = 2.6.dp.toPx(),
                    center = peakCenter,
                )
            }
        }

        // Bottom hour + rain percentage labels (tabular-nums)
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
                        color = if (isPeak || idx == 0) palette.accentRed else palette.textSecondary,
                        fontFamily = monoFont,
                        fontSize = 8.sp,
                        fontWeight = if (isPeak || idx == 0) FontWeight.Bold else FontWeight.Normal,
                        style = TabularNumStyle,
                        maxLines = 1,
                    )
                    Text(
                        text = "${pt.rainProbPct}%",
                        color = if (isPeak || pt.rainProbPct >= 45) palette.accentRed else palette.textSecondary,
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
 * Refined Nothing OS 4.0 Energy & Bluetooth Hardware Panel:
 * - Micro-engraved header ("ENERGÍA // TELEMETRÍA") with #D71921 live dot
 * - Hero percentage + autonomy pill + temperature badge + circular dot gauge
 * - Crisp 10-cell segmented power bar (high contrast, #D71921 <= 20%, green charging, textPrimary healthy)
 * - Concentric 12.dp Bluetooth device hardware chips with mini segmented level bars.
 */
@Composable
private fun BatteryGraphicalPanel(
    batteryFleet: BatteryFleetState,
    displayBatteryPct: Int,
    isLowBattery: Boolean,
    tickProvider: () -> Int,
    cardSheen: Brush,
    rimBrush: Brush,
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
                .height(0.5.dp)
                .background(palette.border.copy(alpha = 0.35f)),
        )

        TelemetryHeaderRow(
            title = "ENERGÍA // TELEMETRÍA",
            trailingAction = {
                Text(
                    text = "${batteryFleet.tempC.roundToInt()}°C",
                    color = if (batteryFleet.tempC >= 40f) palette.accentRed else palette.textPrimary,
                    fontFamily = monoFont,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    style = TabularNumStyle,
                    modifier = Modifier
                        .clip(PillShape)
                        .background(palette.surfaceElevated.copy(alpha = 0.55f))
                        .border(
                            width = 0.75.dp,
                            color = if (batteryFleet.tempC >= 40f) palette.accentRed.copy(alpha = 0.50f) else palette.border.copy(alpha = 0.35f),
                            shape = PillShape,
                        )
                        .padding(horizontal = 8.dp, vertical = 2.5.dp),
                )
            },
        )

        // Hero Percentage + Autonomy Pill + Circular Dot Gauge
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(InnerCardShape)
                .background(palette.surfaceElevated.copy(alpha = 0.55f))
                .background(cardSheen)
                .border(
                    width = 0.75.dp,
                    color = if (isLowBattery) palette.accentRed.copy(alpha = 0.50f) else palette.border.copy(alpha = 0.35f),
                    shape = InnerCardShape,
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    text = buildAnnotatedString {
                        append(displayBatteryPct.toString())
                        withStyle(SpanStyle(color = palette.accentRed, fontSize = 18.sp)) { append("%") }
                    },
                    color = if (isLowBattery) palette.accentRed else palette.textPrimary,
                    fontFamily = monoFont,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    style = TabularNumStyle,
                    maxLines = 1,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val autonomyLabel = if (batteryFleet.isCharging) {
                        "CARGANDO"
                    } else {
                        batteryFleet.estimatedHoursText.uppercase()
                    }
                    Text(
                        text = autonomyLabel,
                        color = when {
                            isLowBattery -> palette.accentRed
                            batteryFleet.isCharging -> ChargingGreen
                            else -> palette.textPrimary
                        },
                        fontFamily = monoFont,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.7.sp,
                        style = TabularNumStyle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(PillShape)
                            .background(palette.background)
                            .border(
                                width = 1.dp,
                                color = when {
                                    isLowBattery -> palette.accentRed.copy(alpha = 0.55f)
                                    batteryFleet.isCharging -> ChargingGreen.copy(alpha = 0.55f)
                                    else -> palette.border
                                },
                                shape = PillShape,
                            )
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            BatteryCircularGauge(
                percent = displayBatteryPct,
                isCharging = batteryFleet.isCharging,
                isLow = isLowBattery,
                tickProvider = tickProvider,
            )
        }

        // Crisp 10-cell segmented power bar with 40ms staggered cascade
        SegmentedPowerCellInfographic(
            percent = batteryFleet.phonePct,
            displayPercent = displayBatteryPct,
            isLow = isLowBattery,
            isCharging = batteryFleet.isCharging,
            cardSheen = cardSheen,
            rimBrush = rimBrush,
        )

        // Connected Bluetooth Devices in concentric 12.dp hardware chips
        if (batteryFleet.devices.isNotEmpty()) {
            batteryFleet.devices.take(3).forEach { dev ->
                BatteryDeviceChipCard(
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
                    .clip(DeviceChipShape)
                    .background(palette.surfaceElevated.copy(alpha = 0.55f))
                    .border(0.75.dp, palette.border.copy(alpha = 0.35f), DeviceChipShape)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "BLUETOOTH // SIN PERIFÉRICOS",
                    color = palette.textSecondary,
                    fontFamily = monoFont,
                    fontSize = 8.5.sp,
                    letterSpacing = 0.8.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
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
 * Crisp 10-cell segmented power bar with staggered 40ms cascade fill:
 * #D71921 when <= 20%, ChargingGreen when charging, high-contrast textPrimary when healthy.
 */
@Composable
private fun SegmentedPowerCellInfographic(
    percent: Int,
    displayPercent: Int,
    isLow: Boolean,
    isCharging: Boolean,
    cardSheen: Brush,
    rimBrush: Brush,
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
    val activeFillColor = when {
        isLow -> palette.accentRed
        isCharging -> ChargingGreen
        else -> palette.textPrimary
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(InnerCardShape)
            .background(palette.surfaceElevated.copy(alpha = 0.55f))
            .background(cardSheen)
            .then(
                if (isLow) {
                    Modifier.border(0.75.dp, palette.accentRed.copy(alpha = 0.50f), InnerCardShape)
                } else {
                    Modifier.border(0.75.dp, rimBrush, InnerCardShape)
                },
            )
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (isCharging) "CELDAS // CARGA ACTIVA" else "CELDAS DE ENERGÍA",
                color = palette.textSecondary,
                fontFamily = monoFont,
                fontSize = 7.5.sp,
                letterSpacing = 0.9.sp,
            )
            Text(
                text = "${displayPercent}%",
                color = when {
                    isLow -> palette.accentRed
                    isCharging -> ChargingGreen
                    else -> palette.textPrimary
                },
                fontFamily = monoFont,
                fontSize = 9.5.sp,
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

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .background(palette.background)
                        .border(
                            width = 1.dp,
                            color = if (targetFill > 0f) activeFillColor.copy(alpha = 0.35f) else palette.border,
                            shape = RoundedCornerShape(4.dp),
                        ),
                ) {
                    if (animatedFill > 0.01f) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedFill)
                                .background(activeFillColor),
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
    tickProvider: () -> Int,
) {
    val palette = LocalNothingPalette.current
    val monoFont = LocalMonoFontFamily.current
    val pct = percent.coerceIn(0, 100)
    val segments = 16
    val litSegs = ((pct / 100f) * segments).roundToInt().coerceIn(1, segments)

    Box(
        modifier = Modifier.size(50.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(50.dp)) {
            val tick = tickProvider()
            val radius = size.minDimension * 0.42f
            val center = Offset(size.width / 2f, size.height / 2f)
            for (i in 0 until segments) {
                val angleRad = ((-90.0 + (i * (360.0 / segments))) * PI / 180.0)
                val x = center.x + (radius * cos(angleRad)).toFloat()
                val y = center.y + (radius * sin(angleRad)).toFloat()
                val isLit = i < litSegs
                val pulseLead = isCharging && i == (tick % litSegs.coerceAtLeast(1))
                val color = when {
                    pulseLead -> ChargingGreen
                    isLit && isLow -> palette.accentRed
                    isLit && isCharging -> ChargingGreen
                    isLit -> palette.textPrimary
                    else -> palette.dotGrid
                }
                drawCircle(
                    color = color,
                    radius = if (isLit) 2.4.dp.toPx() else 1.6.dp.toPx(),
                    center = Offset(x, y),
                )
            }
        }
        Text(
            text = "$pct",
            color = when {
                isLow -> palette.accentRed
                isCharging -> ChargingGreen
                else -> palette.textPrimary
            },
            fontFamily = monoFont,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            style = TabularNumStyle,
        )
    }
}

@Composable
private fun BatteryDeviceChipCard(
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
            .clip(DeviceChipShape)
            .background(palette.surfaceElevated.copy(alpha = 0.55f))
            .border(
                width = 0.75.dp,
                color = if (alert) palette.accentRed.copy(alpha = 0.50f) else palette.border.copy(alpha = 0.35f),
                shape = DeviceChipShape,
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
                    letterSpacing = 0.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = buildAnnotatedString {
                        append(percent.toString())
                        withStyle(SpanStyle(color = palette.accentRed)) { append("%") }
                    },
                    color = if (alert) palette.accentRed else palette.textPrimary,
                    fontFamily = monoFont,
                    fontSize = 9.5.sp,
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
                            .clip(RoundedCornerShape(3.dp))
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

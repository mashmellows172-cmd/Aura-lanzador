package com.laura.launcher.feature.home

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.laura.launcher.core.data.battery.BatteryFleetState
import com.laura.launcher.core.data.battery.BtDeviceBattery
import com.laura.launcher.core.data.weather.WeatherState
import com.laura.launcher.core.designsystem.theme.LocalBodyFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMonoFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMotionConfig
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import kotlinx.serialization.Serializable
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

val CmfOrange = Color(0xFFFF4D00)

const val WIDGET_ID_CMF_DOCK = "CMF_DOCK"
const val WIDGET_ID_CMF_SPLIT = "CMF_SPLIT"

@Serializable
data class HomeWidgetSpec(
    val id: String,
    val enabled: Boolean = true,
    val heightDp: Int = 176,
    val widthFraction: Float = 1.0f,
)

fun defaultHomeWidgetSpecs(): List<HomeWidgetSpec> = listOf(
    HomeWidgetSpec(id = WIDGET_ID_KINETIC_ACCORDION, enabled = true, heightDp = 128, widthFraction = 1.0f),
    HomeWidgetSpec(id = WIDGET_ID_CMF_DOCK, enabled = false, heightDp = 176, widthFraction = 1.0f),
    HomeWidgetSpec(id = WIDGET_ID_CMF_SPLIT, enabled = false, heightDp = 176, widthFraction = 1.0f),
)

/**
 * Propuesta A: CMF Telemetry Dock Widget.
 * Features a CMF Orange (#FF4D00) radar sweep beam, live animated weather particles,
 * a 20-dot oscilloscope wave, and 3 segmented LED meters for Edge 50 Ultra, Watch, and Buds
 * with BT ping ring and charging animation.
 */
@Composable
fun CmfTelemetryDockWidget(
    weather: WeatherState,
    batteryFleet: BatteryFleetState,
    onRefreshWeather: () -> Unit,
    onRefreshBattery: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val monoFont = LocalMonoFontFamily.current
    val bodyFont = LocalBodyFontFamily.current

    val phaseState = rememberCmfPhase(durationMs = 2600, enabled = !motion.isOff)

    val watchDevice = remember(batteryFleet.devices) {
        batteryFleet.devices.firstOrNull { it.kind == "WATCH" }
    }
    val budsDevice = remember(batteryFleet.devices) {
        batteryFleet.devices.firstOrNull { it.kind == "BUDS" }
            ?: batteryFleet.devices.firstOrNull { it.kind == "BT" && it != watchDevice }
    }
    val hasBtConnected = batteryFleet.devices.isNotEmpty()

    // Outer radius 20.dp = inner radius 10.dp + 10.dp padding (better-ui concentric rule)
    Column(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.surface)
            .border(1.dp, palette.border, RoundedCornerShape(20.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Top strip: Weather + Particles + Radar Sweep + 20-dot Oscilloscope
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Left: Live Weather + Animated Particle Field
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.background.copy(alpha = 0.65f))
                    .border(1.dp, palette.border, RoundedCornerShape(10.dp))
                    .clickable { onRefreshWeather() }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                WeatherParticleField(
                    conditionLabel = weather.conditionLabel,
                    phaseState = phaseState,
                    accentColor = CmfOrange,
                    baseColor = palette.textPrimary,
                    modifier = Modifier.fillMaxSize(),
                )
                Column(
                    modifier = Modifier.align(Alignment.CenterStart),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "${weather.tempC}°",
                            color = palette.textPrimary,
                            fontFamily = monoFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                        )
                        Text(
                            text = weather.conditionLabel,
                            color = CmfOrange,
                            fontFamily = monoFont,
                            fontSize = 9.sp,
                            letterSpacing = 1.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(bottom = 3.dp),
                        )
                    }
                    Text(
                        text = "V ${weather.windKmh}KMH · H ${weather.humidityPct}% · L ${weather.rainProbPct}%",
                        color = palette.textSecondary,
                        fontFamily = monoFont,
                        fontSize = 8.sp,
                        letterSpacing = 0.6.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Right: Radar Sweep Beam + 20-dot Oscilloscope
            Column(
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.background.copy(alpha = 0.65f))
                    .border(1.dp, palette.border, RoundedCornerShape(10.dp))
                    .clickable { onRefreshBattery() }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        BtPingRing(
                            active = hasBtConnected,
                            phaseState = phaseState,
                            color = CmfOrange,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = if (hasBtConnected) "BT LINK" else "RADAR",
                            color = palette.textSecondary,
                            fontFamily = monoFont,
                            fontSize = 8.sp,
                            letterSpacing = 1.sp,
                        )
                    }
                    // CMF Orange Radar Sweep Dial
                    CmfRadarSweep(
                        phaseState = phaseState,
                        hasTargets = hasBtConnected,
                        ringColor = palette.textTertiary.copy(alpha = 0.45f),
                        sweepColor = CmfOrange,
                        modifier = Modifier.size(28.dp),
                    )
                }

                // 20-dot Oscilloscope Wave
                OscilloscopeDotWave(
                    phaseState = phaseState,
                    amplitudeFactor = (0.35f + (weather.windKmh.coerceIn(0, 50) / 80f)).coerceIn(0.35f, 1f),
                    activeColor = CmfOrange,
                    baselineColor = palette.textPrimary.copy(alpha = 0.14f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(18.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Bottom strip: 3 Segmented LED Meters (Edge 50 Ultra, Watch, Buds)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SegmentedLedMeter(
                label = "EDGE 50",
                pct = batteryFleet.phonePct,
                isCharging = batteryFleet.isCharging,
                connected = true,
                phaseState = phaseState,
                accentColor = CmfOrange,
                textPrimary = palette.textPrimary,
                textSecondary = palette.textSecondary,
                inactiveDot = palette.textPrimary.copy(alpha = 0.10f),
                monoFont = monoFont,
                bodyFont = bodyFont,
                modifier = Modifier.weight(1f),
            )
            SegmentedLedMeter(
                label = watchDevice?.name?.take(8)?.uppercase() ?: "WATCH",
                pct = watchDevice?.batteryPct,
                isCharging = false,
                connected = watchDevice != null,
                phaseState = phaseState,
                accentColor = CmfOrange,
                textPrimary = palette.textPrimary,
                textSecondary = palette.textSecondary,
                inactiveDot = palette.textPrimary.copy(alpha = 0.10f),
                monoFont = monoFont,
                bodyFont = bodyFont,
                modifier = Modifier.weight(1f),
            )
            SegmentedLedMeter(
                label = budsDevice?.name?.take(8)?.uppercase() ?: "BUDS",
                pct = budsDevice?.batteryPct,
                isCharging = false,
                connected = budsDevice != null,
                phaseState = phaseState,
                accentColor = CmfOrange,
                textPrimary = palette.textPrimary,
                textSecondary = palette.textSecondary,
                inactiveDot = palette.textPrimary.copy(alpha = 0.10f),
                monoFont = monoFont,
                bodyFont = bodyFont,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/**
 * Propuesta B: CMF Kinetic Split Widget.
 * Two side-by-side CMF cards with 3D `graphicsLayer { rotationY = ... }` flip animation on tap:
 * - Left: Live Weather <-> 6h Forecast in `#FF4D00` back
 * - Right: Phone + Watch + Buds LED bars <-> BT Telemetry
 */
@Composable
fun CmfKineticSplitWidget(
    weather: WeatherState,
    batteryFleet: BatteryFleetState,
    onRefreshWeather: () -> Unit,
    onRefreshBattery: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val monoFont = LocalMonoFontFamily.current
    val density = LocalDensity.current

    var leftFlipped by remember { mutableStateOf(false) }
    var rightFlipped by remember { mutableStateOf(false) }

    val leftRotation by animateFloatAsState(
        targetValue = if (leftFlipped) 180f else 0f,
        animationSpec = if (motion.isOff) tween(0) else spring(dampingRatio = 0.78f, stiffness = 360f),
        label = "cmf_left_flip",
    )
    val rightRotation by animateFloatAsState(
        targetValue = if (rightFlipped) 180f else 0f,
        animationSpec = if (motion.isOff) tween(0) else spring(dampingRatio = 0.78f, stiffness = 360f),
        label = "cmf_right_flip",
    )

    val phaseState = rememberCmfPhase(durationMs = 2400, enabled = !motion.isOff)

    val watchDevice = remember(batteryFleet.devices) {
        batteryFleet.devices.firstOrNull { it.kind == "WATCH" }
    }
    val budsDevice = remember(batteryFleet.devices) {
        batteryFleet.devices.firstOrNull { it.kind == "BUDS" }
            ?: batteryFleet.devices.firstOrNull { it.kind == "BT" && it != watchDevice }
    }

    Row(
        modifier = modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Left Card: Live Weather <-> 6h Forecast (#FF4D00 back)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .graphicsLayer {
                    rotationY = leftRotation
                    cameraDistance = 12f * density.density
                }
                .clip(RoundedCornerShape(20.dp))
                .background(if (leftRotation <= 90f) palette.surface else CmfOrange)
                .border(
                    width = 1.dp,
                    color = if (leftRotation <= 90f) palette.border else CmfOrange,
                    shape = RoundedCornerShape(20.dp),
                )
                .clickable {
                    leftFlipped = !leftFlipped
                    onRefreshWeather()
                }
                .padding(12.dp),
        ) {
            if (leftRotation <= 90f) {
                // Front: Live Weather
                Box(modifier = Modifier.fillMaxSize()) {
                    WeatherParticleField(
                        conditionLabel = weather.conditionLabel,
                        phaseState = phaseState,
                        accentColor = CmfOrange,
                        baseColor = palette.textPrimary,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "CLIMA VIVO",
                                color = palette.textSecondary,
                                fontFamily = monoFont,
                                fontSize = 8.sp,
                                letterSpacing = 1.1.sp,
                            )
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(CmfOrange),
                            )
                        }
                        Column {
                            Text(
                                text = "${weather.tempC}°",
                                color = palette.textPrimary,
                                fontFamily = monoFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp,
                            )
                            Text(
                                text = weather.conditionLabel,
                                color = CmfOrange,
                                fontFamily = monoFont,
                                fontSize = 9.sp,
                                letterSpacing = 1.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = "V ${weather.windKmh}KMH · L ${weather.rainProbPct}%",
                            color = palette.textSecondary,
                            fontFamily = monoFont,
                            fontSize = 8.sp,
                            letterSpacing = 0.6.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            } else {
                // Back: 6h Forecast in #FF4D00
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationY = 180f },
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "PRONÓSTICO 6H",
                            color = Color.Black,
                            fontFamily = monoFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.sp,
                            letterSpacing = 1.sp,
                        )
                        Text(
                            text = "TAP ↺",
                            color = Color.Black.copy(alpha = 0.7f),
                            fontFamily = monoFont,
                            fontSize = 8.sp,
                        )
                    }

                    val slots = remember(weather.hourly, weather.tempC) {
                        if (weather.hourly.isNotEmpty()) {
                            weather.hourly.take(6).map { it.hourLabel to it.tempC }
                        } else {
                            listOf(
                                "AHORA" to weather.tempC,
                                "+1H" to weather.tempC,
                                "+2H" to weather.tempC,
                                "+3H" to weather.tempC,
                                "+4H" to weather.tempC,
                                "+5H" to weather.tempC,
                            )
                        }
                    }
                    val minSlotT = remember(slots) { slots.minOfOrNull { it.second } ?: 0 }
                    val maxSlotT = remember(slots) { slots.maxOfOrNull { it.second } ?: 1 }
                    val slotSpan = (maxSlotT - minSlotT).coerceAtLeast(1)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        slots.forEach { (hourLabel, t) ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Text(
                                    text = "${t}°",
                                    color = Color.Black,
                                    fontFamily = monoFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                )
                                val norm = ((t - minSlotT).toFloat() / slotSpan.toFloat()).coerceIn(0f, 1f)
                                val barHeight = (14 + (norm * 16f).roundToInt()).dp
                                Box(
                                    modifier = Modifier
                                        .width(6.dp)
                                        .height(barHeight)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(Color.Black.copy(alpha = 0.85f)),
                                )
                                Text(
                                    text = hourLabel,
                                    color = Color.Black.copy(alpha = 0.75f),
                                    fontFamily = monoFont,
                                    fontSize = 7.sp,
                                )
                            }
                        }
                    }

                    Text(
                        text = "LLUVIA ${weather.rainProbPct}% · HUM ${weather.humidityPct}%",
                        color = Color.Black.copy(alpha = 0.85f),
                        fontFamily = monoFont,
                        fontSize = 8.sp,
                        letterSpacing = 0.6.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Right Card: Phone + Watch + Buds LED bars <-> BT Telemetry
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .graphicsLayer {
                    rotationY = rightRotation
                    cameraDistance = 12f * density.density
                }
                .clip(RoundedCornerShape(20.dp))
                .background(palette.surface)
                .border(
                    width = 1.dp,
                    color = if (rightRotation <= 90f) palette.border else CmfOrange.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(20.dp),
                )
                .clickable {
                    rightFlipped = !rightFlipped
                    onRefreshBattery()
                }
                .padding(12.dp),
        ) {
            if (rightRotation <= 90f) {
                // Front: Phone + Watch + Buds LED bars
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "FLOTA LED",
                            color = palette.textSecondary,
                            fontFamily = monoFont,
                            fontSize = 8.sp,
                            letterSpacing = 1.1.sp,
                        )
                        if (batteryFleet.isCharging) {
                            Text(
                                text = "CHG",
                                color = CmfOrange,
                                fontFamily = monoFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.sp,
                            )
                        }
                    }

                    CompactLedBarRow(
                        label = "PHONE",
                        pct = batteryFleet.phonePct,
                        isCharging = batteryFleet.isCharging,
                        connected = true,
                        phaseState = phaseState,
                        accentColor = CmfOrange,
                        textPrimary = palette.textPrimary,
                        textSecondary = palette.textSecondary,
                        inactiveDot = palette.textPrimary.copy(alpha = 0.10f),
                        monoFont = monoFont,
                    )
                    CompactLedBarRow(
                        label = "WATCH",
                        pct = watchDevice?.batteryPct,
                        isCharging = false,
                        connected = watchDevice != null,
                        phaseState = phaseState,
                        accentColor = CmfOrange,
                        textPrimary = palette.textPrimary,
                        textSecondary = palette.textSecondary,
                        inactiveDot = palette.textPrimary.copy(alpha = 0.10f),
                        monoFont = monoFont,
                    )
                    CompactLedBarRow(
                        label = "BUDS",
                        pct = budsDevice?.batteryPct,
                        isCharging = false,
                        connected = budsDevice != null,
                        phaseState = phaseState,
                        accentColor = CmfOrange,
                        textPrimary = palette.textPrimary,
                        textSecondary = palette.textSecondary,
                        inactiveDot = palette.textPrimary.copy(alpha = 0.10f),
                        monoFont = monoFont,
                    )
                }
            } else {
                // Back: BT Telemetry
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationY = 180f },
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            BtPingRing(
                                active = batteryFleet.devices.isNotEmpty(),
                                phaseState = phaseState,
                                color = CmfOrange,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "BT TELEMETRÍA",
                                color = CmfOrange,
                                fontFamily = monoFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.sp,
                                letterSpacing = 0.9.sp,
                            )
                        }
                        Text(
                            text = "TAP ↺",
                            color = palette.textSecondary,
                            fontFamily = monoFont,
                            fontSize = 8.sp,
                        )
                    }

                    if (batteryFleet.devices.isEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "SIN PERIFÉRICOS BT",
                                color = palette.textPrimary,
                                fontFamily = monoFont,
                                fontSize = 9.sp,
                            )
                            Text(
                                text = "Conecta Watch o Buds para leer batería.",
                                color = palette.textSecondary,
                                fontFamily = monoFont,
                                fontSize = 8.sp,
                                maxLines = 2,
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            batteryFleet.devices.take(3).forEach { dev: BtDeviceBattery ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "${dev.kind}: ${dev.name.take(10)}",
                                        color = palette.textPrimary,
                                        fontFamily = monoFont,
                                        fontSize = 8.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        text = "${dev.batteryPct}%",
                                        color = CmfOrange,
                                        fontFamily = monoFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 8.sp,
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = if (batteryFleet.isCharging) {
                            "EDGE 50: ${batteryFleet.phonePct}% · CARGANDO"
                        } else {
                            "EDGE 50: ${batteryFleet.phonePct}% · BATERÍA"
                        },
                        color = palette.textSecondary,
                        fontFamily = monoFont,
                        fontSize = 8.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Pixel-Resize Container wrapping each CMF widget.
 * - Normal mode: long-press anywhere enters Pixel Edit Mode (`editing = true`).
 * - Pixel Edit Mode: draws a crisp `#FF4D00` dashed/solid bounding frame with 4 corner/edge
 *   resize handles (bottom handle drags `heightDp` smoothly between `120.dp` and `280.dp`;
 *   right handle drags `widthFraction` between `0.65f` and `1.0f`), plus "↑ / ↓" move buttons,
 *   "OCULTAR" button, and "LISTO" button.
 */
@Composable
fun PixelResizableWidgetContainer(
    spec: HomeWidgetSpec,
    editing: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onEnterEditMode: () -> Unit,
    onExitEditMode: () -> Unit,
    onResize: (heightDp: Int, widthFraction: Float) -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onHide: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val palette = LocalNothingPalette.current
    val monoFont = LocalMonoFontFamily.current
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current

    var liveHeightDp by remember(spec.id, spec.heightDp) {
        mutableIntStateOf(spec.heightDp.coerceIn(96, 280))
    }
    var liveWidthFraction by remember(spec.id, spec.widthFraction) {
        mutableFloatStateOf(spec.widthFraction.coerceIn(0.60f, 1.0f))
    }
    var dragReorderY by remember(spec.id) { mutableFloatStateOf(0f) }
    var isDraggingReorder by remember(spec.id) { mutableStateOf(false) }

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val maxContainerWidthPx = with(density) { maxWidth.toPx().coerceAtLeast(1f) }
        val activeHeightDp = if (editing) liveHeightDp else spec.heightDp.coerceIn(96, 280)
        val activeWidthFraction = if (editing) liveWidthFraction else spec.widthFraction.coerceIn(0.60f, 1.0f)
        val reorderThresholdPx = with(density) { 64.dp.toPx() }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (editing) {
                // Edit Mode Toolbar: ↑ / ↓ + dimensions + OCULTAR + LISTO
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.surface)
                        .border(1.dp, CmfOrange.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        EditPillButton(
                            label = "↑",
                            enabled = canMoveUp,
                            accent = false,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onMoveUp()
                            },
                        )
                        EditPillButton(
                            label = "↓",
                            enabled = canMoveDown,
                            accent = false,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onMoveDown()
                            },
                        )
                        Text(
                            text = "${activeHeightDp}DP · ${(activeWidthFraction * 100).roundToInt()}%",
                            color = CmfOrange,
                            fontFamily = monoFont,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        EditPillButton(
                            label = "OCULTAR",
                            enabled = true,
                            accent = false,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onHide()
                            },
                        )
                        EditPillButton(
                            label = "LISTO",
                            enabled = true,
                            accent = true,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onExitEditMode()
                            },
                        )
                    }
                }
            }

            // Resizable & Nova-style Draggable Widget Box
            val sizeModifier = if (spec.id == WIDGET_ID_KINETIC_ACCORDION && !editing) {
                Modifier
                    .fillMaxWidth(activeWidthFraction)
                    .heightIn(min = activeHeightDp.dp)
            } else {
                Modifier
                    .fillMaxWidth(activeWidthFraction)
                    .height(activeHeightDp.dp)
            }
            Box(
                modifier = sizeModifier
                    .graphicsLayer {
                        translationY = dragReorderY
                        val s = if (isDraggingReorder) 1.02f else 1f
                        scaleX = s
                        scaleY = s
                    }
                    .pointerInput(editing, canMoveUp, canMoveDown) {
                        if (editing) {
                            detectDragGestures(
                                onDragStart = {
                                    isDraggingReorder = true
                                    dragReorderY = 0f
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    dragReorderY += dragAmount.y
                                    if (dragReorderY < -reorderThresholdPx && canMoveUp) {
                                        onMoveUp()
                                        dragReorderY = 0f
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    } else if (dragReorderY > reorderThresholdPx && canMoveDown) {
                                        onMoveDown()
                                        dragReorderY = 0f
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                },
                                onDragEnd = {
                                    isDraggingReorder = false
                                    dragReorderY = 0f
                                },
                                onDragCancel = {
                                    isDraggingReorder = false
                                    dragReorderY = 0f
                                },
                            )
                        } else {
                            awaitEachGesture {
                                val down = awaitFirstDown(pass = PointerEventPass.Initial)
                                val touchSlop = viewConfiguration.touchSlop
                                val longPressTimeout = viewConfiguration.longPressTimeoutMillis
                                var triggered = false
                                val upOrCancel = withTimeoutOrNull(longPressTimeout) {
                                    while (true) {
                                        val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                                        val change = event.changes.firstOrNull { it.id == down.id }
                                            ?: return@withTimeoutOrNull true
                                        if (!change.pressed) return@withTimeoutOrNull true
                                        val moved = (change.position - down.position).getDistance()
                                        if (moved > touchSlop) return@withTimeoutOrNull true
                                    }
                                }
                                if (upOrCancel == null && !triggered) {
                                    triggered = true
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onEnterEditMode()
                                    // Consume remaining pointer events until release so child clickables don't fire on UP
                                    while (true) {
                                        val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                                        event.changes.forEach { it.consume() }
                                        if (event.changes.none { it.pressed }) break
                                    }
                                }
                            }
                        }
                    },
            ) {
                content()

                if (editing) {
                    // Crisp #FF4D00 dashed + solid bounding frame + 4 corner/edge handles
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokePx = 1.8.dp.toPx()
                        val cornerRadiusPx = 20.dp.toPx()
                        // Dashed outer guide
                        drawRoundRect(
                            color = CmfOrange,
                            topLeft = Offset.Zero,
                            size = size,
                            cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                            style = Stroke(
                                width = strokePx,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 8f), 0f),
                            ),
                        )
                        // 4 Corner Pixel Handles
                        val handleRadius = 4.5.dp.toPx()
                        val corners = listOf(
                            Offset(0f, 0f),
                            Offset(size.width, 0f),
                            Offset(0f, size.height),
                            Offset(size.width, size.height),
                        )
                        corners.forEach { c ->
                            drawCircle(
                                color = CmfOrange,
                                radius = handleRadius,
                                center = c,
                            )
                            drawCircle(
                                color = Color.Black,
                                radius = handleRadius * 0.45f,
                                center = c,
                            )
                        }
                    }

                    // Bottom Edge Handle -> drags heightDp smoothly between 120.dp and 280.dp
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .offset { IntOffset(0, with(density) { 8.dp.roundToPx() }) }
                            .size(width = 52.dp, height = 16.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(CmfOrange)
                            .border(1.dp, Color.Black, RoundedCornerShape(999.dp))
                            .pointerInput(spec.id) {
                                var dragAccumPx = 0f
                                var startHeightDp = liveHeightDp
                                detectDragGestures(
                                    onDragStart = {
                                        dragAccumPx = 0f
                                        startHeightDp = liveHeightDp
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        dragAccumPx += dragAmount.y
                                        val deltaDp = (dragAccumPx / density.density).roundToInt()
                                        liveHeightDp = (startHeightDp + deltaDp).coerceIn(96, 280)
                                    },
                                    onDragEnd = {
                                        onResize(liveHeightDp, liveWidthFraction)
                                    },
                                    onDragCancel = {
                                        onResize(liveHeightDp, liveWidthFraction)
                                    },
                                )
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 22.dp, height = 3.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.Black),
                        )
                    }

                    // Right Edge Handle -> drags widthFraction smoothly between 0.65f and 1.0f
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .offset { IntOffset(with(density) { 8.dp.roundToPx() }, 0) }
                            .size(width = 16.dp, height = 52.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(CmfOrange)
                            .border(1.dp, Color.Black, RoundedCornerShape(999.dp))
                            .pointerInput(spec.id, maxContainerWidthPx) {
                                var dragAccumPx = 0f
                                var startFraction = liveWidthFraction
                                detectDragGestures(
                                    onDragStart = {
                                        dragAccumPx = 0f
                                        startFraction = liveWidthFraction
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        dragAccumPx += dragAmount.x
                                        val deltaFraction = dragAccumPx / maxContainerWidthPx
                                        liveWidthFraction = (startFraction + deltaFraction).coerceIn(0.60f, 1.0f)
                                    },
                                    onDragEnd = {
                                        onResize(liveHeightDp, liveWidthFraction)
                                    },
                                    onDragCancel = {
                                        onResize(liveHeightDp, liveWidthFraction)
                                    },
                                )
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 3.dp, height = 22.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.Black),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditPillButton(
    label: String,
    enabled: Boolean,
    accent: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalNothingPalette.current
    val monoFont = LocalMonoFontFamily.current
    val bg = when {
        accent -> CmfOrange
        else -> palette.background
    }
    val fg = when {
        !enabled -> palette.textTertiary
        accent -> Color.Black
        else -> palette.textPrimary
    }
    Text(
        text = label,
        color = fg,
        fontFamily = monoFont,
        fontWeight = if (accent) FontWeight.Bold else FontWeight.Medium,
        fontSize = 9.sp,
        letterSpacing = 0.8.sp,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .border(
                width = 1.dp,
                color = if (accent) CmfOrange else palette.border,
                shape = RoundedCornerShape(999.dp),
            )
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 9.dp, vertical = 4.dp),
    )
}

@Composable
private fun rememberCmfPhase(durationMs: Int, enabled: Boolean): State<Float> {
    if (!enabled) return remember { mutableFloatStateOf(0f) }
    val inf = rememberInfiniteTransition(label = "cmf_phase")
    return inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "cmf_phase_val",
    )
}

@Composable
private fun CmfRadarSweep(
    phaseState: State<Float>,
    hasTargets: Boolean,
    ringColor: Color,
    sweepColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val phase = phaseState.value
        val radius = size.minDimension * 0.46f
        val center = Offset(size.width * 0.5f, size.height * 0.5f)
        // Concentric radar rings
        drawCircle(color = ringColor, radius = radius, center = center, style = Stroke(width = 1.dp.toPx()))
        drawCircle(color = ringColor, radius = radius * 0.55f, center = center, style = Stroke(width = 1.dp.toPx()))
        // Crosshairs
        drawLine(
            color = ringColor,
            start = Offset(center.x - radius, center.y),
            end = Offset(center.x + radius, center.y),
            strokeWidth = 0.8.dp.toPx(),
        )
        drawLine(
            color = ringColor,
            start = Offset(center.x, center.y - radius),
            end = Offset(center.x, center.y + radius),
            strokeWidth = 0.8.dp.toPx(),
        )
        // Rotating sweep sector
        val sweepStart = phase * 360f
        drawArc(
            brush = Brush.sweepGradient(
                0f to Color.Transparent,
                0.75f to sweepColor.copy(alpha = 0.08f),
                1f to sweepColor.copy(alpha = 0.55f),
                center = center,
            ),
            startAngle = sweepStart,
            sweepAngle = 72f,
            useCenter = true,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2f, radius * 2f),
        )
        // Leading beam line
        val rad = ((sweepStart + 72f) * PI / 180.0).toFloat()
        drawLine(
            color = sweepColor,
            start = center,
            end = Offset(center.x + cos(rad) * radius, center.y + sin(rad) * radius),
            strokeWidth = 1.4.dp.toPx(),
            cap = StrokeCap.Round,
        )
        // Target blips
        if (hasTargets) {
            drawCircle(
                color = sweepColor,
                radius = 2.dp.toPx(),
                center = Offset(center.x + radius * 0.42f, center.y - radius * 0.32f),
            )
            drawCircle(
                color = sweepColor.copy(alpha = 0.75f),
                radius = 1.6.dp.toPx(),
                center = Offset(center.x - radius * 0.35f, center.y + radius * 0.45f),
            )
        }
    }
}

@Composable
private fun WeatherParticleField(
    conditionLabel: String,
    phaseState: State<Float>,
    accentColor: Color,
    baseColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val phase = phaseState.value
        val w = size.width
        val h = size.height
        when (conditionLabel) {
            "LLUVIA", "TORMENTA" -> {
                for (i in 0 until 10) {
                    val x = w * (0.55f + ((i * 19) % 42) / 100f)
                    val y = ((phase + i * 0.13f) % 1f) * h
                    drawLine(
                        color = accentColor.copy(alpha = 0.45f),
                        start = Offset(x, y),
                        end = Offset(x - 2.dp.toPx(), (y + 6.dp.toPx()).coerceAtMost(h)),
                        strokeWidth = 1.3.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }
            "NUBLADO", "NIEBLA" -> {
                for (i in 0 until 10) {
                    val x = w * (0.50f + (((phase + i * 0.11f) % 1f) * 0.46f))
                    val y = h * (0.22f + (i % 4) * 0.18f)
                    drawCircle(
                        color = baseColor.copy(alpha = 0.18f),
                        radius = 2.2.dp.toPx(),
                        center = Offset(x, y),
                    )
                }
            }
            else -> {
                val cx = w * 0.82f
                val cy = h * 0.45f
                val orbit = 12.dp.toPx()
                val baseAngle = phase * (2f * PI.toFloat())
                for (i in 0 until 8) {
                    val a = baseAngle + (i / 8f) * (2f * PI.toFloat())
                    drawCircle(
                        color = if (i % 2 == 0) accentColor.copy(alpha = 0.45f) else baseColor.copy(alpha = 0.22f),
                        radius = 1.5.dp.toPx(),
                        center = Offset(cx + cos(a) * orbit, cy + sin(a) * orbit),
                    )
                }
            }
        }
    }
}

@Composable
private fun OscilloscopeDotWave(
    phaseState: State<Float>,
    amplitudeFactor: Float,
    activeColor: Color,
    baselineColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val phase = phaseState.value
        val dots = 20
        val stepX = size.width / (dots - 1).coerceAtLeast(1)
        val midY = size.height * 0.5f
        val maxAmp = size.height * 0.36f * amplitudeFactor
        val twoPi = (2.0 * PI).toFloat()

        // Subtle baseline dots
        for (i in 0 until dots) {
            drawCircle(
                color = baselineColor,
                radius = 1.dp.toPx(),
                center = Offset(i * stepX, midY),
            )
        }

        // 20-dot animated oscilloscope wave
        for (i in 0 until dots) {
            val t = i / dots.toFloat()
            val yOffset = sin(t * twoPi * 1.8f + phase * twoPi) * maxAmp
            val alpha = 0.45f + 0.55f * ((sin(t * PI.toFloat() + phase * twoPi) + 1f) * 0.5f)
            drawCircle(
                color = activeColor.copy(alpha = alpha.coerceIn(0.35f, 1f)),
                radius = 1.8.dp.toPx(),
                center = Offset(i * stepX, midY + yOffset),
            )
        }
    }
}

@Composable
private fun BtPingRing(
    active: Boolean,
    phaseState: State<Float>,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val phase = phaseState.value
        val center = Offset(size.width * 0.5f, size.height * 0.5f)
        val maxR = size.minDimension * 0.48f
        if (active) {
            drawCircle(
                color = color.copy(alpha = (1f - phase).coerceIn(0f, 0.7f)),
                radius = (0.3f + 0.7f * phase) * maxR,
                center = center,
                style = Stroke(width = 1.3.dp.toPx()),
            )
        }
        drawCircle(
            color = if (active) color else color.copy(alpha = 0.3f),
            radius = maxR * 0.32f,
            center = center,
        )
    }
}

@Composable
private fun SegmentedLedMeter(
    label: String,
    pct: Int?,
    isCharging: Boolean,
    connected: Boolean,
    phaseState: State<Float>,
    accentColor: Color,
    textPrimary: Color,
    textSecondary: Color,
    inactiveDot: Color,
    monoFont: androidx.compose.ui.text.font.FontFamily,
    bodyFont: androidx.compose.ui.text.font.FontFamily,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(palette.background.copy(alpha = 0.65f))
            .border(1.dp, palette.border, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        val deviceKind = remember(label) {
            val upper = label.uppercase()
            when {
                upper.contains("WATCH") || upper.contains("RELOJ") -> "WATCH"
                upper.contains("BUDS") || upper.contains("EAR") || upper.contains("POD") -> "BUDS"
                else -> "PHONE"
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.weight(1f),
            ) {
                DotMatrixDeviceGlyph(
                    kind = deviceKind,
                    onColor = if (connected) textPrimary else textSecondary,
                    offColor = inactiveDot,
                    accentColor = accentColor,
                    modifier = Modifier.size(13.dp),
                )
                Text(
                    text = label,
                    color = if (connected) textPrimary else textSecondary,
                    fontFamily = bodyFont,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = when {
                    pct == null -> "--"
                    isCharging -> "+$pct%"
                    else -> "$pct%"
                },
                color = if (connected) accentColor else textSecondary,
                fontFamily = monoFont,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
            )
        }

        SegmentedLedBarCanvas(
            pct = pct ?: 0,
            isCharging = isCharging,
            connected = connected,
            phaseState = phaseState,
            accentColor = accentColor,
            inactiveColor = inactiveDot,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
        )
    }
}

@Composable
private fun CompactLedBarRow(
    label: String,
    pct: Int?,
    isCharging: Boolean,
    connected: Boolean,
    phaseState: State<Float>,
    accentColor: Color,
    textPrimary: Color,
    textSecondary: Color,
    inactiveDot: Color,
    monoFont: androidx.compose.ui.text.font.FontFamily,
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                color = if (connected) textPrimary else textSecondary,
                fontFamily = monoFont,
                fontSize = 8.sp,
            )
            Text(
                text = if (pct != null) "$pct%" else "--",
                color = if (connected) accentColor else textSecondary,
                fontFamily = monoFont,
                fontWeight = FontWeight.Bold,
                fontSize = 8.sp,
            )
        }
        SegmentedLedBarCanvas(
            pct = pct ?: 0,
            isCharging = isCharging,
            connected = connected,
            phaseState = phaseState,
            accentColor = accentColor,
            inactiveColor = inactiveDot,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
        )
    }
}

@Composable
private fun SegmentedLedBarCanvas(
    pct: Int,
    isCharging: Boolean,
    connected: Boolean,
    phaseState: State<Float>,
    accentColor: Color,
    inactiveColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val phase = phaseState.value
        val segments = 10
        val gap = 2.5.dp.toPx()
        val segWidth = ((size.width - gap * (segments - 1)) / segments).coerceAtLeast(2f)
        val litCount = if (!connected) 0 else ((pct.coerceIn(0, 100) / 100f) * segments).roundToInt().coerceAtLeast(1)
        val pulseIdx = (phase * segments).toInt() % segments

        for (i in 0 until segments) {
            val isLit = i < litCount
            val color = when {
                !isLit -> inactiveColor
                isCharging && i == pulseIdx -> Color.White
                isCharging -> accentColor
                else -> accentColor.copy(alpha = 0.9f)
            }
            drawRoundRect(
                color = color,
                topLeft = Offset(i * (segWidth + gap), 0f),
                size = Size(segWidth, size.height),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            )
        }
    }
}

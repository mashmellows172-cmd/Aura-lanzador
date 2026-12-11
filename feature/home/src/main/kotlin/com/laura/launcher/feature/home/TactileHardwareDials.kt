package com.laura.launcher.feature.home

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.provider.AlarmClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.laura.launcher.core.data.weather.WeatherState
import com.laura.launcher.core.designsystem.theme.LocalMonoFontFamily
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private const val DEFAULT_BATTERY_FALLBACK = 84
private const val BATTERY_RING_DOT_COUNT = 24

private fun readLiveBatteryPct(context: Context): Int {
    return runCatching {
        val manager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val capacity = manager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1
        if (capacity in 0..100) capacity else DEFAULT_BATTERY_FALLBACK
    }.getOrDefault(DEFAULT_BATTERY_FALLBACK)
}

/**
 * Proposal 3: 3-circle Nothing OS hardware dial row (Clock/Date, Weather, Battery).
 */
@Composable
fun TactileHardwareDials(
    timeStr: String,
    dateStr: String,
    weather: WeatherState,
    onRefreshWeather: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val monoFont = LocalMonoFontFamily.current
    val context = LocalContext.current

    var batteryPct by remember { mutableIntStateOf(readLiveBatteryPct(context)) }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                val live = readLiveBatteryPct(context)
                if (live in 0..100) {
                    batteryPct = live
                }
            }
        }
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        runCatching { context.registerReceiver(receiver, filter) }
        onDispose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Dial 1: Clock / Date -> opens Alarms
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .heightIn(max = 92.dp)
                    .aspectRatio(1f)
                    .clip(CircleShape)
                    .background(palette.surface, CircleShape)
                    .border(1.dp, palette.border, CircleShape)
                    .clickable {
                        runCatching {
                            context.startActivity(
                                Intent(AlarmClock.ACTION_SHOW_ALARMS)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                            )
                        }
                    }
                    .padding(8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = timeStr,
                        color = palette.textPrimary,
                        fontFamily = monoFont,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        maxLines = 1,
                        softWrap = false,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = dateStr,
                        color = palette.textSecondary,
                        fontFamily = monoFont,
                        fontSize = 9.sp,
                        letterSpacing = 1.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Dial 2: Weather with glowing Nothing Red (#D71921) rain arc -> refreshes weather
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .heightIn(max = 92.dp)
                    .aspectRatio(1f)
                    .clip(CircleShape)
                    .background(palette.surface, CircleShape)
                    .border(1.dp, palette.border, CircleShape)
                    .clickable { onRefreshWeather() },
                contentAlignment = Alignment.Center,
            ) {
                val sweepPct = weather.rainProbPct.coerceIn(25, 100)
                val sweepAngle = (sweepPct / 100f) * 360f

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = 2.4.dp.toPx()
                    val inset = 5.dp.toPx()
                    val arcSize = Size(
                        width = (size.width - inset * 2f).coerceAtLeast(0f),
                        height = (size.height - inset * 2f).coerceAtLeast(0f),
                    )
                    val topLeft = Offset(inset, inset)

                    // Subtle base track
                    drawArc(
                        color = palette.border.copy(alpha = 0.55f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = 1.2.dp.toPx()),
                    )

                    // Soft Nothing Red outer glow
                    drawArc(
                        color = palette.accentRed.copy(alpha = 0.28f),
                        startAngle = -90f,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx * 2.4f, cap = StrokeCap.Round),
                    )

                    // Sharp Nothing Red hardware arc
                    drawArc(
                        color = palette.accentRed,
                        startAngle = -90f,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round),
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 10.dp),
                ) {
                    Text(
                        text = "${weather.tempC}°",
                        color = palette.textPrimary,
                        fontFamily = monoFont,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = weather.conditionLabel,
                        color = palette.textSecondary,
                        fontFamily = monoFont,
                        fontSize = 8.sp,
                        letterSpacing = 0.8.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Dial 3: Live Battery with 24-dot progress ring -> opens Power Usage Summary
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .heightIn(max = 92.dp)
                    .aspectRatio(1f)
                    .clip(CircleShape)
                    .background(palette.surface, CircleShape)
                    .border(1.dp, palette.border, CircleShape)
                    .clickable {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_POWER_USAGE_SUMMARY)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                            )
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                val clampedBattery = batteryPct.coerceIn(0, 100)
                val activeDots = ((clampedBattery / 100f) * BATTERY_RING_DOT_COUNT)
                    .roundToInt()
                    .coerceIn(0, BATTERY_RING_DOT_COUNT)
                val activeDotColor = if (clampedBattery <= 20) palette.accentRed else palette.textPrimary
                val inactiveDotColor = palette.textTertiary.copy(alpha = 0.35f)

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val ringRadius = (size.minDimension / 2f) - 6.dp.toPx()
                    val dotRadius = 1.35.dp.toPx()

                    for (i in 0 until BATTERY_RING_DOT_COUNT) {
                        val angleDeg = -90f + (i * (360f / BATTERY_RING_DOT_COUNT))
                        val rad = Math.toRadians(angleDeg.toDouble())
                        val x = cx + (ringRadius * cos(rad)).toFloat()
                        val y = cy + (ringRadius * sin(rad)).toFloat()
                        drawCircle(
                            color = if (i < activeDots) activeDotColor else inactiveDotColor,
                            radius = dotRadius,
                            center = Offset(x, y),
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 10.dp),
                ) {
                    Text(
                        text = "$clampedBattery%",
                        color = palette.textPrimary,
                        fontFamily = monoFont,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "BAT",
                        color = palette.textSecondary,
                        fontFamily = monoFont,
                        fontSize = 9.sp,
                        letterSpacing = 1.2.sp,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

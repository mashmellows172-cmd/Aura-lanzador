package com.laura.launcher.feature.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.laura.launcher.core.data.battery.BatteryFleetState
import com.laura.launcher.core.data.battery.BtDeviceBattery
import com.laura.launcher.core.data.model.AppEntry
import com.laura.launcher.core.data.weather.HourlyForecastPoint
import com.laura.launcher.core.data.weather.WeatherState
import com.laura.launcher.core.designsystem.components.DotMatrixText
import com.laura.launcher.core.designsystem.theme.LocalBodyFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMonoFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMotionConfig
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import com.laura.launcher.core.designsystem.theme.SpaceGroteskFontFamily
import com.laura.launcher.feature.notifications.ActiveMediaState
import kotlinx.coroutines.delay
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

// Nothing OS 3.0 Calm × Sharp Editorial Motion Vocabulary
private val PureEnterEasing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
private val PureExitEasing = CubicBezierEasing(0.7f, 0f, 0.84f, 0f)
private val PurePopEasing = CubicBezierEasing(0.34f, 1.48f, 0.64f, 1f)
private const val TABULAR_FEATURE = "tnum"
private val RAIL_ANCHORS = setOf('A', 'D', 'G', 'J', 'M', 'P', 'S', 'V', 'Z')

private enum class PureInfoTab { CLIMA, ENERGIA }

@Immutable
private data class PureMatrixTokens(
    val isDark: Boolean,
    val canvas: Color,
    val ink: Color,
    val inkSecondary: Color,
    val inkTertiary: Color,
    val inkGhost: Color,
    val hairline: Color,
    val hairlineStrong: Color,
    val invertBg: Color,
    val invertInk: Color,
    val sheetBg: Color,
    val imageOutline: Color,
    val accentRed: Color,
)

@Composable
private fun rememberPureMatrixTokens(): PureMatrixTokens {
    val palette = LocalNothingPalette.current
    return remember(palette.isDark, palette.accentRed) {
        if (palette.isDark) {
            val ink = Color(0xFFFFFFFF)
            PureMatrixTokens(
                isDark = true,
                canvas = Color(0xFF000000),
                ink = ink,
                inkSecondary = ink.copy(alpha = 0.62f),
                inkTertiary = ink.copy(alpha = 0.34f),
                inkGhost = ink.copy(alpha = 0.14f),
                hairline = ink.copy(alpha = 0.15f),
                hairlineStrong = ink.copy(alpha = 0.32f),
                invertBg = Color(0xFFFFFFFF),
                invertInk = Color(0xFF000000),
                sheetBg = Color(0xF5000000),
                imageOutline = Color(0x1AFFFFFF),
                accentRed = palette.accentRed,
            )
        } else {
            val ink = Color(0xFF0A0A0A)
            PureMatrixTokens(
                isDark = false,
                canvas = Color(0xFFF5F4F0),
                ink = ink,
                inkSecondary = ink.copy(alpha = 0.62f),
                inkTertiary = ink.copy(alpha = 0.36f),
                inkGhost = ink.copy(alpha = 0.13f),
                hairline = ink.copy(alpha = 0.14f),
                hairlineStrong = ink.copy(alpha = 0.34f),
                invertBg = Color(0xFF0A0A0A),
                invertInk = Color(0xFFF5F4F0),
                sheetBg = Color(0xF7F5F4F0),
                imageOutline = Color(0x1A000000),
                accentRed = palette.accentRed,
            )
        }
    }
}

/**
 * Propuesta 01 — Nothing Pure Matrix (Zero-Box Editorial Canvas).
 * 100% Español · 144 Hz zero-recomposition gesture architecture.
 */
@Composable
internal fun Experience01PureMatrixScreen(bundle: ExperienceBundle) {
    val tokens = rememberPureMatrixTokens()
    val motion = LocalMotionConfig.current
    val az = rememberTrueNiagaraAzController()
    val torch = rememberHardwareTorchController()

    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1_000L)
        }
    }

    var isDotMatrixClock by remember { mutableStateOf(true) }
    var activeInfoTab by remember { mutableStateOf<PureInfoTab?>(null) }
    var expandedNotifPkg by remember { mutableStateOf<String?>(null) }
    var calcOpen by remember { mutableStateOf(false) }
    var mediaDismissed by remember { mutableStateOf(false) }

    LaunchedEffect(bundle.activeMedia?.title, bundle.activeMedia?.artist) {
        mediaDismissed = false
    }
    LaunchedEffect(bundle.activeMedia?.isPlaying) {
        if (bundle.activeMedia?.isPlaying == true) mediaDismissed = false
    }
    LaunchedEffect(bundle.config.homeReturnSignal) {
        if (bundle.config.homeReturnSignal > 0) {
            az.closeDirectory()
            calcOpen = false
            expandedNotifPkg = null
            activeInfoTab = null
        }
    }
    LaunchedEffect(az.directoryOpen) {
        if (az.directoryOpen) {
            calcOpen = false
        }
    }

    BackHandler(enabled = calcOpen || az.directoryOpen || expandedNotifPkg != null || activeInfoTab != null) {
        when {
            calcOpen -> calcOpen = false
            az.directoryOpen -> az.closeDirectory()
            expandedNotifPkg != null -> expandedNotifPkg = null
            activeInfoTab != null -> activeInfoTab = null
        }
    }

    val sortedApps = remember(bundle.allApps) {
        bundle.allApps.sortedBy { it.displayLabel.lowercase(Locale.ROOT) }
    }
    val directoryApps = remember(sortedApps, az.searchQuery) {
        val q = az.searchQuery.trim()
        if (q.isEmpty()) sortedApps else sortedApps.filter { it.displayLabel.contains(q, ignoreCase = true) }
    }
    val unreadCount = remember(bundle.notificationsByPackage) {
        bundle.notificationsByPackage.values.sumOf { it.size }
    }

    PureZeroBoxCanvas(tokens = tokens, torchLevelPct = torch.levelPct) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            PureEditorialHeader(
                tokens = tokens,
                now = now,
                isDotMatrixClock = isDotMatrixClock,
                activeInfoTab = activeInfoTab,
                unreadCount = unreadCount,
                compactMode = az.directoryOpen,
                mediaDismissed = mediaDismissed,
                bundle = bundle,
                onToggleClockFace = { isDotMatrixClock = !isDotMatrixClock },
                onSelectInfoTab = { tab ->
                    activeInfoTab = tab
                    if (tab == PureInfoTab.CLIMA) bundle.callbacks.onRefreshWeather()
                    if (tab == PureInfoTab.ENERGIA) bundle.callbacks.onRefreshBattery()
                },
                onDismissMedia = { mediaDismissed = true },
            )

            PureMainStage(
                tokens = tokens,
                bundle = bundle,
                az = az,
                directoryApps = directoryApps,
                expandedNotifPkg = expandedNotifPkg,
                onToggleNotifDrawer = { pkg ->
                    expandedNotifPkg = if (expandedNotifPkg == pkg) null else pkg
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            )
        }

        PureBottomOverlayLayer(
            bundle = bundle,
            tokens = tokens,
            torch = torch,
            azDirectoryOpen = az.directoryOpen,
            calcOpen = calcOpen,
            hapticsEnabled = motion.hapticsEnabled,
            onToggleCalc = { calcOpen = !calcOpen },
            onCloseCalc = { calcOpen = false },
            onOpenSearch = { az.directoryOpen = true },
        )
    }
}

@Composable
private fun PureZeroBoxCanvas(
    tokens: PureMatrixTokens,
    torchLevelPct: Int,
    content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit,
) {
    val motion = LocalMotionConfig.current
    val torchFrac by animateFloatAsState(
        targetValue = (torchLevelPct.coerceIn(0, 100)) / 100f,
        animationSpec = if (motion.isOff) motion.tweenSpec(0) else tween(180, easing = PureEnterEasing),
        label = "torch_beam",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.canvas)
            .drawWithCache {
                val step = 16.dp.toPx().coerceAtLeast(1f)
                val dotDiameter = 1.75.dp.toPx()
                val maxY = size.height * 0.36f
                val centerX = size.width * 0.5f
                val radialMax = hypot(size.width * 0.65f, maxY).coerceAtLeast(1f)
                val cols = (size.width / step).toInt() + 1
                val rows = (maxY / step).toInt() + 1
                val bands = Array(4) { mutableListOf<Offset>() }

                for (r in 0..rows) {
                    val y = r * step
                    for (c in 0..cols) {
                        val x = c * step
                        val d = hypot(x - centerX, y * 1.15f)
                        val fade = (1f - (d / radialMax)).coerceIn(0f, 1f)
                        val bucket = when {
                            fade > 0.72f -> 0
                            fade > 0.46f -> 1
                            fade > 0.22f -> 2
                            fade > 0.06f -> 3
                            else -> -1
                        }
                        if (bucket >= 0) bands[bucket].add(Offset(x, y))
                    }
                }
                val baseAlpha = if (tokens.isDark) 0.13f else 0.11f
                val alphas = floatArrayOf(baseAlpha, baseAlpha * 0.72f, baseAlpha * 0.44f, baseAlpha * 0.22f)

                onDrawBehind {
                    for (i in bands.indices) {
                        if (bands[i].isNotEmpty()) {
                            drawPoints(
                                points = bands[i],
                                pointMode = PointMode.Points,
                                color = tokens.ink.copy(alpha = alphas[i]),
                                strokeWidth = dotDiameter,
                                cap = StrokeCap.Round,
                            )
                        }
                    }
                }
            },
    ) {
        content()

        if (torchFrac > 0.005f) {
            PureOpticalTorchOverlay(tokens = tokens, torchFrac = torchFrac)
        }
    }
}

@Composable
private fun PureOpticalTorchOverlay(
    tokens: PureMatrixTokens,
    torchFrac: Float,
) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = torchFrac },
    ) {
        val beamRadius = (size.height * 0.62f).coerceAtLeast(1f)
        val beamColors = if (tokens.isDark) {
            listOf(
                Color(0xFFFFFAEC).copy(alpha = 0.42f),
                Color(0xFFFFF4D6).copy(alpha = 0.14f),
                Color.Transparent,
            )
        } else {
            listOf(
                tokens.accentRed.copy(alpha = 0.24f),
                Color(0xFFFFC478).copy(alpha = 0.12f),
                Color.Transparent,
            )
        }
        drawRect(
            brush = Brush.radialGradient(
                colors = beamColors,
                center = Offset(size.width * 0.5f, 0f),
                radius = beamRadius,
            ),
        )
        val barWidth = 170.dp.toPx() * (0.45f + 0.55f * torchFrac)
        val barHeight = 3.dp.toPx()
        val barColor = if (tokens.isDark) Color(0xFFFFFDF7) else tokens.accentRed
        drawLine(
            color = barColor.copy(alpha = 0.35f),
            start = Offset((size.width - barWidth * 1.18f) * 0.5f, barHeight),
            end = Offset((size.width + barWidth * 1.18f) * 0.5f, barHeight),
            strokeWidth = 12.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawLine(
            color = barColor,
            start = Offset((size.width - barWidth) * 0.5f, barHeight * 0.5f),
            end = Offset((size.width + barWidth) * 0.5f, barHeight * 0.5f),
            strokeWidth = barHeight,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun PureEditorialHeader(
    tokens: PureMatrixTokens,
    now: LocalDateTime,
    isDotMatrixClock: Boolean,
    activeInfoTab: PureInfoTab?,
    unreadCount: Int,
    compactMode: Boolean,
    mediaDismissed: Boolean,
    bundle: ExperienceBundle,
    onToggleClockFace: () -> Unit,
    onSelectInfoTab: (PureInfoTab?) -> Unit,
    onDismissMedia: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val motion = LocalMotionConfig.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 26.dp,
                end = 26.dp,
                top = if (compactMode) 4.dp else 8.dp,
            ),
    ) {
        PureMicroStatusRow(
            tokens = tokens,
            profileLabel = bundle.config.activeProfileLabel,
            phonePct = bundle.batteryFleet.phonePct,
            unreadCount = unreadCount,
            onOpenNotifications = bundle.onOpenNotificationCenter,
            onOpenSettings = bundle.callbacks.onOpenSettings,
        )

        Spacer(modifier = Modifier.height(if (compactMode) 6.dp else 12.dp))

        PureHeroClockRow(
            tokens = tokens,
            now = now,
            clockScale = bundle.config.clockScale,
            isDotMatrixClock = isDotMatrixClock,
            onToggle = {
                if (motion.hapticsEnabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onToggleClockFace()
            },
        )

        PureCalibratedBatteryRuler(
            tokens = tokens,
            phonePct = bundle.batteryFleet.phonePct,
            onClick = {
                if (motion.hapticsEnabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onSelectInfoTab(if (activeInfoTab == PureInfoTab.ENERGIA) null else PureInfoTab.ENERGIA)
            },
        )

        PureInlineTelemetryRow(
            tokens = tokens,
            now = now,
            weather = bundle.weather,
            batteryFleet = bundle.batteryFleet,
            activeInfoTab = activeInfoTab,
            onSelectTab = { target ->
                if (motion.hapticsEnabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onSelectInfoTab(if (activeInfoTab == target) null else target)
            },
        )

        PureHairlineInfographicDrawer(
            tokens = tokens,
            activeTab = activeInfoTab,
            now = now,
            weather = bundle.weather,
            batteryFleet = bundle.batteryFleet,
            onSwitchTab = { tab ->
                if (motion.hapticsEnabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onSelectInfoTab(tab)
            },
            onClose = { onSelectInfoTab(null) },
        )

        PureConditionalVinylHairline(
            tokens = tokens,
            media = bundle.activeMedia,
            visible = bundle.activeMedia != null && !mediaDismissed,
            onPlayPause = bundle.callbacks.onMediaPlayPause,
            onNext = bundle.callbacks.onMediaNext,
            onDismiss = onDismissMedia,
        )
    }
}

@Composable
private fun PureMicroStatusRow(
    tokens: PureMatrixTokens,
    profileLabel: String,
    phonePct: Int,
    unreadCount: Int,
    onOpenNotifications: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val monoFont = LocalMonoFontFamily.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(30.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "LIENZO PURO · ${profileLabel.uppercase()} · 144HZ",
            color = tokens.inkSecondary,
            fontFamily = monoFont,
            fontSize = 10.sp,
            letterSpacing = 1.0.sp,
            style = TextStyle(fontFeatureSettings = TABULAR_FEATURE),
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(onClick = onOpenNotifications)
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                if (unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .background(tokens.accentRed, CircleShape),
                    )
                }
                Text(
                    text = if (unreadCount > 0) "$unreadCount NOTIF" else "$phonePct%",
                    color = if (unreadCount > 0) tokens.ink else tokens.inkTertiary,
                    fontFamily = monoFont,
                    fontSize = 10.sp,
                    letterSpacing = 0.9.sp,
                    style = TextStyle(fontFeatureSettings = TABULAR_FEATURE),
                )
            }

            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onOpenSettings),
                contentAlignment = Alignment.Center,
            ) {
                PureGearVectorIcon(color = tokens.inkSecondary)
            }
        }
    }
}

@Composable
private fun PureGearVectorIcon(color: Color) {
    Canvas(modifier = Modifier.size(14.dp)) {
        val strokePx = 1.4.dp.toPx()
        val c = Offset(size.width * 0.5f, size.height * 0.5f)
        val innerR = size.minDimension * 0.20f
        val bodyR = size.minDimension * 0.34f
        val toothOuterR = size.minDimension * 0.47f
        drawCircle(color = color, radius = innerR, center = c, style = Stroke(width = strokePx))
        drawCircle(color = color, radius = bodyR, center = c, style = Stroke(width = strokePx * 0.85f))
        for (i in 0 until 6) {
            val a = (i * 60.0) * (PI / 180.0)
            val cosA = cos(a).toFloat()
            val sinA = sin(a).toFloat()
            drawLine(
                color = color,
                start = Offset(c.x + cosA * bodyR, c.y + sinA * bodyR),
                end = Offset(c.x + cosA * toothOuterR, c.y + sinA * toothOuterR),
                strokeWidth = strokePx,
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun PureHeroClockRow(
    tokens: PureMatrixTokens,
    now: LocalDateTime,
    clockScale: Float,
    isDotMatrixClock: Boolean,
    onToggle: () -> Unit,
) {
    val monoFont = LocalMonoFontFamily.current
    val motion = LocalMotionConfig.current
    val scale = clockScale.coerceIn(0.82f, 1.12f)
    val hh = remember(now.hour) { String.format(Locale.US, "%02d", now.hour) }
    val mm = remember(now.minute) { String.format(Locale.US, "%02d", now.minute) }

    val colonAlpha = if (motion.isOff) {
        1f
    } else {
        val inf = rememberInfiniteTransition(label = "swiss_colon")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "colon_step",
        )
        if (p < 0.56f) 1f else 0.24f
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Box(
            modifier = Modifier
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onToggle,
                )
                .padding(vertical = 2.dp),
        ) {
            AnimatedContent(
                targetState = isDotMatrixClock,
                transitionSpec = {
                    (fadeIn(tween(motion.scaledMs(200), easing = PureEnterEasing)))
                        .togetherWith(fadeOut(tween(motion.scaledMs(130), easing = PureExitEasing)))
                },
                label = "clock_face_morph",
            ) { dotFace ->
                if (dotFace) {
                    DotMatrixText(
                        text = "$hh:$mm",
                        dotSize = (6.0f * scale).dp,
                        dotGap = (2.1f * scale).dp,
                        charGap = (6.5f * scale).dp,
                        color = tokens.ink,
                        morphOnChange = true,
                        accentColor = tokens.accentRed,
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = hh,
                            color = tokens.ink,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Light,
                            fontSize = (58f * scale).sp,
                            lineHeight = (56f * scale).sp,
                            letterSpacing = (-2.6).sp,
                            style = TextStyle(fontFeatureSettings = TABULAR_FEATURE),
                        )
                        Text(
                            text = ":",
                            color = tokens.accentRed.copy(alpha = colonAlpha),
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Light,
                            fontSize = (58f * scale).sp,
                            lineHeight = (56f * scale).sp,
                            modifier = Modifier.padding(horizontal = 1.dp),
                        )
                        Text(
                            text = mm,
                            color = tokens.ink,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Light,
                            fontSize = (58f * scale).sp,
                            lineHeight = (56f * scale).sp,
                            letterSpacing = (-2.6).sp,
                            style = TextStyle(fontFeatureSettings = TABULAR_FEATURE),
                        )
                    }
                }
            }
        }

        Text(
            text = if (isDotMatrixClock) "DOT-MATRIX 3.0" else "SWISS GROTESK FINA",
            color = tokens.inkTertiary,
            fontFamily = monoFont,
            fontSize = 9.5.sp,
            letterSpacing = 1.3.sp,
            modifier = Modifier
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onToggle,
                )
                .padding(bottom = 5.dp),
        )
    }
}

@Composable
private fun PureCalibratedBatteryRuler(
    tokens: PureMatrixTokens,
    phonePct: Int,
    onClick: () -> Unit,
) {
    val motion = LocalMotionConfig.current
    val animFrac by animateFloatAsState(
        targetValue = (phonePct.coerceIn(0, 100)) / 100f,
        animationSpec = if (motion.isOff) motion.tweenSpec(0) else tween(480, easing = PureEnterEasing),
        label = "battery_ruler",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(top = 8.dp, bottom = 6.dp),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp),
        ) {
            val midY = size.height * 0.5f
            val linePx = 1.dp.toPx()
            val tickHalfH = 3.dp.toPx()
            val needleHalfH = 3.5.dp.toPx()
            val needleWidthPx = 2.dp.toPx()

            drawLine(
                color = tokens.hairline,
                start = Offset(0f, midY),
                end = Offset(size.width, midY),
                strokeWidth = linePx,
            )
            for (step in 0..10) {
                val tx = size.width * (step / 10f)
                drawLine(
                    color = tokens.inkGhost,
                    start = Offset(tx, midY - tickHalfH),
                    end = Offset(tx, midY + tickHalfH),
                    strokeWidth = linePx,
                )
            }
            val fillX = (size.width * animFrac).coerceIn(0f, size.width)
            drawLine(
                color = tokens.ink,
                start = Offset(0f, midY),
                end = Offset(fillX, midY),
                strokeWidth = linePx * 1.15f,
            )
            drawLine(
                color = tokens.accentRed,
                start = Offset(fillX, midY - needleHalfH),
                end = Offset(fillX, midY + needleHalfH),
                strokeWidth = needleWidthPx,
                cap = StrokeCap.Square,
            )
        }
    }
}

@Composable
private fun PureInlineTelemetryRow(
    tokens: PureMatrixTokens,
    now: LocalDateTime,
    weather: WeatherState,
    batteryFleet: BatteryFleetState,
    activeInfoTab: PureInfoTab?,
    onSelectTab: (PureInfoTab) -> Unit,
) {
    val monoFont = LocalMonoFontFamily.current
    val dateText = remember(now.dayOfWeek, now.dayOfMonth, now.monthValue) {
        formatSpanishEditorialDate(now)
    }
    val btSummary = remember(batteryFleet.devices, batteryFleet.phonePct) {
        val primaryBt = batteryFleet.devices.firstOrNull()
        if (primaryBt != null) {
            "${primaryBt.name.uppercase().take(10)} ${primaryBt.batteryPct}% / ${batteryFleet.phonePct}%"
        } else {
            "BT / ${batteryFleet.phonePct}%"
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = dateText,
            color = tokens.inkSecondary,
            fontFamily = monoFont,
            fontSize = 10.5.sp,
            letterSpacing = 0.9.sp,
            style = TextStyle(fontFeatureSettings = TABULAR_FEATURE),
        )
        PureTelemetryDot(tokens = tokens)
        PureTelemetryToggleButton(
            text = "${weather.tempC}° ${weather.conditionLabel.uppercase()}",
            selected = activeInfoTab == PureInfoTab.CLIMA,
            tokens = tokens,
            onClick = { onSelectTab(PureInfoTab.CLIMA) },
        )
        PureTelemetryDot(tokens = tokens)
        PureTelemetryToggleButton(
            text = btSummary,
            selected = activeInfoTab == PureInfoTab.ENERGIA,
            tokens = tokens,
            onClick = { onSelectTab(PureInfoTab.ENERGIA) },
        )
    }
}

@Composable
private fun PureTelemetryDot(tokens: PureMatrixTokens) {
    Text(
        text = "  ·  ",
        color = tokens.inkTertiary,
        fontFamily = LocalMonoFontFamily.current,
        fontSize = 10.5.sp,
    )
}

@Composable
private fun PureTelemetryToggleButton(
    text: String,
    selected: Boolean,
    tokens: PureMatrixTokens,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(vertical = 3.dp),
    ) {
        Text(
            text = text,
            color = if (selected) tokens.ink else tokens.inkSecondary,
            fontFamily = LocalMonoFontFamily.current,
            fontSize = 10.5.sp,
            letterSpacing = 0.9.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(fontFeatureSettings = TABULAR_FEATURE),
        )
        Spacer(modifier = Modifier.height(1.dp))
        Box(
            modifier = Modifier
                .height(1.dp)
                .background(if (selected) tokens.accentRed else Color.Transparent),
        )
    }
}

/**
 * In-Place Borderless Infographic Drawer (`animated-infographic` sequenced reveal between two 1.dp hairlines).
 */
@Composable
private fun PureHairlineInfographicDrawer(
    tokens: PureMatrixTokens,
    activeTab: PureInfoTab?,
    now: LocalDateTime,
    weather: WeatherState,
    batteryFleet: BatteryFleetState,
    onSwitchTab: (PureInfoTab) -> Unit,
    onClose: () -> Unit,
) {
    val motion = LocalMotionConfig.current
    val monoFont = LocalMonoFontFamily.current
    val revealClock = remember { Animatable(0f) }

    LaunchedEffect(activeTab) {
        if (activeTab != null) {
            if (motion.isOff) {
                revealClock.snapTo(1f)
            } else {
                revealClock.snapTo(0f)
                revealClock.animateTo(1f, tween(durationMillis = motion.scaledMs(660), easing = LinearEasing))
            }
        }
    }

    AnimatedVisibility(
        visible = activeTab != null,
        enter = expandVertically(tween(motion.scaledMs(320), easing = PureEnterEasing)) +
            fadeIn(tween(motion.scaledMs(220), easing = PureEnterEasing)),
        exit = shrinkVertically(tween(motion.scaledMs(200), easing = PureExitEasing)) +
            fadeOut(tween(motion.scaledMs(140), easing = PureExitEasing)),
    ) {
        val currentTab = activeTab ?: PureInfoTab.CLIMA
        val clockVal = revealClock.value

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
        ) {
            HorizontalDivider(thickness = 1.dp, color = tokens.hairline)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        PureInfographicTabButton(
                            label = "CLIMA",
                            active = currentTab == PureInfoTab.CLIMA,
                            tokens = tokens,
                            onClick = { onSwitchTab(PureInfoTab.CLIMA) },
                        )
                        PureInfographicTabButton(
                            label = "ENERGÍA · ${batteryFleet.phonePct}%",
                            active = currentTab == PureInfoTab.ENERGIA,
                            tokens = tokens,
                            onClick = { onSwitchTab(PureInfoTab.ENERGIA) },
                        )
                    }
                    Text(
                        text = "CERRAR ×",
                        color = tokens.inkTertiary,
                        fontFamily = monoFont,
                        fontSize = 10.sp,
                        letterSpacing = 1.1.sp,
                        modifier = Modifier
                            .clickable(onClick = onClose)
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                    )
                }

                if (currentTab == PureInfoTab.CLIMA) {
                    PureWeatherInfographicPanel(
                        tokens = tokens,
                        weather = weather,
                        nowHour = now.hour,
                        revealProgress = clockVal,
                    )
                } else {
                    PureEnergyInfographicPanel(
                        tokens = tokens,
                        batteryFleet = batteryFleet,
                        revealProgress = clockVal,
                    )
                }
            }

            HorizontalDivider(thickness = 1.dp, color = tokens.hairline)
        }
    }
}

@Composable
private fun PureInfographicTabButton(
    label: String,
    active: Boolean,
    tokens: PureMatrixTokens,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick,
        ),
    ) {
        Text(
            text = label,
            color = if (active) tokens.ink else tokens.inkTertiary,
            fontFamily = LocalMonoFontFamily.current,
            fontSize = 10.sp,
            letterSpacing = 1.3.sp,
            style = TextStyle(fontFeatureSettings = TABULAR_FEATURE),
        )
        Spacer(modifier = Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .width((label.length * 6).dp)
                .height(1.dp)
                .background(if (active) tokens.accentRed else Color.Transparent),
        )
    }
}

@Composable
private fun PureWeatherInfographicPanel(
    tokens: PureMatrixTokens,
    weather: WeatherState,
    nowHour: Int,
    revealProgress: Float,
) {
    val monoFont = LocalMonoFontFamily.current
    val tier1Title = ((revealProgress - 0.00f) / 0.28f).coerceIn(0f, 1f)
    val tier2Icon = PurePopEasing.transform(((revealProgress - 0.06f) / 0.38f).coerceIn(0f, 1f))
    val tier3Count = easeOutCubic(((revealProgress - 0.14f) / 0.52f).coerceIn(0f, 1f))
    val tier4Spline = easeOutCubic(((revealProgress - 0.24f) / 0.72f).coerceIn(0f, 1f))

    val displayedTemp = (weather.tempC * tier3Count).roundToInt()
    val feelsLike = remember(weather.tempC, weather.humidityPct, weather.windKmh) {
        computeFeelsLikeC(weather.tempC, weather.humidityPct, weather.windKmh)
    }
    val displayedFeels = (feelsLike * tier3Count).roundToInt()
    val displayedHumidity = (weather.humidityPct * tier3Count).roundToInt()
    val tip = remember(weather) { buildWeatherContextualTip(weather) }
    val points = remember(weather, nowHour) { buildSevenHourSeries(weather, nowHour) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PureMatrix9x7WeatherGlyph(
                    conditionLabel = weather.conditionLabel,
                    tokens = tokens,
                    modifier = Modifier.graphicsLayer {
                        val s = 0.78f + 0.22f * tier2Icon
                        scaleX = s
                        scaleY = s
                        alpha = tier2Icon.coerceIn(0f, 1f)
                    },
                )
                DotMatrixText(
                    text = "$displayedTemp",
                    dotSize = 2.9.dp,
                    dotGap = 1.1.dp,
                    charGap = 3.5.dp,
                    color = tokens.ink,
                    accentColor = tokens.accentRed,
                )
                Text(
                    text = "°",
                    color = tokens.accentRed,
                    fontFamily = monoFont,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.graphicsLayer {
                    alpha = PureEnterEasing.transform(tier1Title)
                    translationY = (1f - PureEnterEasing.transform(tier1Title)) * 6f
                },
            ) {
                Text(
                    text = tip,
                    color = tokens.ink,
                    fontFamily = monoFont,
                    fontSize = 10.sp,
                    letterSpacing = 0.8.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "SENSACIÓN ${displayedFeels}° · HUM ${displayedHumidity}% · ${weather.windKmh} KM/H",
                    color = tokens.inkSecondary,
                    fontFamily = monoFont,
                    fontSize = 9.5.sp,
                    letterSpacing = 0.6.sp,
                    style = TextStyle(fontFeatureSettings = TABULAR_FEATURE),
                )
            }
        }

        PureSevenHourWeatherSpline(
            points = points,
            tokens = tokens,
            drawProgress = tier4Spline,
        )
    }
}

@Composable
private fun PureMatrix9x7WeatherGlyph(
    conditionLabel: String,
    tokens: PureMatrixTokens,
    modifier: Modifier = Modifier,
) {
    val motion = LocalMotionConfig.current
    val pulse = if (motion.isOff) {
        1f
    } else {
        val inf = rememberInfiniteTransition(label = "weather_glyph")
        val v by inf.animateFloat(
            initialValue = 0.45f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Reverse),
            label = "glyph_twinkle",
        )
        v
    }
    val upper = conditionLabel.uppercase()
    val isRain = "LLUVIA" in upper || "TORMENTA" in upper
    val isClear = "DESPEJADO" in upper

    Canvas(modifier = modifier.size(width = 38.dp, height = 30.dp)) {
        val cols = 9
        val rows = 7
        val stepX = size.width / cols
        val stepY = size.height / rows
        val r = 1.55.dp.toPx()

        val grid = when {
            isRain -> arrayOf(
                intArrayOf(0, 0, 0, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 2, 0, 2, 0, 2, 0, 0),
                intArrayOf(0, 2, 0, 2, 0, 2, 0, 0, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0),
            )
            isClear -> arrayOf(
                intArrayOf(0, 0, 2, 0, 2, 0, 2, 0, 0),
                intArrayOf(0, 0, 0, 1, 1, 1, 0, 0, 0),
                intArrayOf(2, 0, 1, 1, 1, 1, 1, 0, 2),
                intArrayOf(0, 0, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(2, 0, 1, 1, 1, 1, 1, 0, 2),
                intArrayOf(0, 0, 0, 1, 1, 1, 0, 0, 0),
                intArrayOf(0, 0, 2, 0, 2, 0, 2, 0, 0),
            )
            else -> arrayOf(
                intArrayOf(0, 0, 0, 0, 2, 2, 0, 0, 0),
                intArrayOf(0, 0, 1, 1, 1, 2, 2, 0, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 0, 0),
                intArrayOf(1, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 1, 1, 1, 1, 1, 1, 1, 0),
                intArrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0),
                intArrayOf(0, 0, 1, 0, 1, 0, 1, 0, 0),
            )
        }

        for (row in 0 until rows) {
            for (col in 0 until cols) {
                val cell = grid[row][col]
                if (cell != 0) {
                    val color = if (cell == 2) {
                        tokens.accentRed.copy(alpha = if ((row + col) % 2 == 0) pulse else 1f)
                    } else {
                        tokens.ink
                    }
                    drawCircle(
                        color = color,
                        radius = r,
                        center = Offset((col + 0.5f) * stepX, (row + 0.5f) * stepY),
                    )
                }
            }
        }
    }
}

@Composable
private fun PureSevenHourWeatherSpline(
    points: List<HourlyForecastPoint>,
    tokens: PureMatrixTokens,
    drawProgress: Float,
) {
    val monoFont = LocalMonoFontFamily.current
    val splinePath = remember { Path() }
    val peakRainIdx = remember(points) {
        points.indices.maxByOrNull { points[it].rainProbPct } ?: 0
    }
    val minTemp = remember(points) { points.minOfOrNull { it.tempC } ?: 15 }
    val maxTemp = remember(points) { points.maxOfOrNull { it.tempC } ?: 22 }

    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            points.forEachIndexed { idx, pt ->
                val isPeak = idx == peakRainIdx && pt.rainProbPct >= 45
                Text(
                    text = "${pt.tempC}°",
                    color = if (isPeak) tokens.accentRed else tokens.inkSecondary,
                    fontFamily = monoFont,
                    fontSize = 9.sp,
                    textAlign = TextAlign.Center,
                    style = TextStyle(fontFeatureSettings = TABULAR_FEATURE),
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer { alpha = drawProgress.coerceIn(0f, 1f) },
                )
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
        ) {
            val baseY = size.height - 4.dp.toPx()
            val topPad = 7.dp.toPx()
            val chartBottom = baseY - 12.dp.toPx()
            val span = (maxTemp - minTemp).coerceAtLeast(4).toFloat()
            val count = points.size.coerceAtLeast(2)
            val colW = size.width / count

            drawLine(
                color = tokens.hairline,
                start = Offset(0f, baseY),
                end = Offset(size.width, baseY),
                strokeWidth = 1.dp.toPx(),
            )

            val coords = Array(count) { i ->
                val cx = colW * (i + 0.5f)
                val norm = (points[i].tempC - minTemp) / span
                val cy = chartBottom - norm * (chartBottom - topPad)
                Offset(cx, cy)
            }

            val dotR = 1.6.dp.toPx()
            val dotStep = 4.6.dp.toPx()
            for (i in 0 until count) {
                val colAppear = ((drawProgress * 1.35f) - i * 0.07f).coerceIn(0f, 1f)
                if (colAppear <= 0.01f) continue
                val rainPct = points[i].rainProbPct
                val litDots = ((rainPct + 14) / 25).coerceIn(0, 4)
                val cx = coords[i].x
                if (litDots == 0) {
                    drawCircle(
                        color = tokens.inkGhost.copy(alpha = tokens.inkGhost.alpha * colAppear),
                        radius = dotR * 0.72f,
                        center = Offset(cx, baseY - dotStep),
                    )
                } else {
                    for (d in 0 until litDots) {
                        drawCircle(
                            color = tokens.accentRed.copy(alpha = colAppear),
                            radius = dotR,
                            center = Offset(cx, baseY - (d + 1) * dotStep),
                        )
                    }
                }
            }

            // Dense cubic Bezier draw-on spline (zero native allocation)
            val totalSubSteps = (count - 1) * 10
            val activeSteps = (totalSubSteps * drawProgress.coerceIn(0f, 1f)).toInt()
            if (activeSteps > 0) {
                splinePath.reset()
                splinePath.moveTo(coords[0].x, coords[0].y)
                for (s in 1..activeSteps) {
                    val segIdx = ((s - 1) / 10).coerceIn(0, count - 2)
                    val localT = ((s - segIdx * 10) / 10f).coerceIn(0f, 1f)
                    val p0 = coords[segIdx]
                    val p1 = coords[segIdx + 1]
                    val midX = (p0.x + p1.x) * 0.5f
                    val pt = evalCubicBezier(p0, Offset(midX, p0.y), Offset(midX, p1.y), p1, localT)
                    splinePath.lineTo(pt.x, pt.y)
                }
                drawPath(
                    path = splinePath,
                    color = tokens.ink,
                    style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }

            for (i in 0 until count) {
                val nodeThreshold = i.toFloat() / (count - 1).coerceAtLeast(1)
                if (drawProgress >= nodeThreshold) {
                    val isPeak = i == peakRainIdx && points[i].rainProbPct >= 45
                    drawCircle(
                        color = if (isPeak) tokens.accentRed else tokens.ink,
                        radius = if (isPeak) 2.7.dp.toPx() else 2.1.dp.toPx(),
                        center = coords[i],
                    )
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            points.forEachIndexed { idx, pt ->
                val isPeak = idx == peakRainIdx && pt.rainProbPct >= 45
                Text(
                    text = if (isPeak) "${pt.hourLabel}·${pt.rainProbPct}%" else pt.hourLabel,
                    color = if (isPeak) tokens.accentRed else tokens.inkTertiary,
                    fontFamily = monoFont,
                    fontSize = 8.5.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    style = TextStyle(fontFeatureSettings = TABULAR_FEATURE),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun PureEnergyInfographicPanel(
    tokens: PureMatrixTokens,
    batteryFleet: BatteryFleetState,
    revealProgress: Float,
) {
    val eased = easeOutCubic(((revealProgress - 0.08f) / 0.62f).coerceIn(0f, 1f))
    val animPhonePct = (batteryFleet.phonePct * eased).roundToInt()
    val tempFormatted = remember(batteryFleet.tempC) {
        String.format(Locale.US, "%.1f°C", batteryFleet.tempC)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        PureEnergyTelemetryColumn(
            title = if (batteryFleet.isCharging) "TELÉFONO · CARGA" else "TELÉFONO",
            valueText = "$animPhonePct%",
            meterPct = animPhonePct,
            highlightTipRed = batteryFleet.phonePct <= 20 || batteryFleet.isCharging,
            subCaption = "${batteryFleet.estimatedHoursText.uppercase()} · $tempFormatted",
            tokens = tokens,
            modifier = Modifier.weight(1f),
        )

        if (batteryFleet.devices.isNotEmpty()) {
            batteryFleet.devices.take(2).forEach { bt ->
                val animBt = (bt.batteryPct * eased).roundToInt()
                PureEnergyTelemetryColumn(
                    title = bt.name.uppercase().take(12),
                    valueText = "$animBt%",
                    meterPct = animBt,
                    highlightTipRed = true,
                    subCaption = btKindSpanishLabel(bt),
                    tokens = tokens,
                    modifier = Modifier.weight(1f),
                )
            }
            if (batteryFleet.devices.size == 1) {
                PureEnergyTelemetryColumn(
                    title = "TÉRMICA CELDA",
                    valueText = "${(batteryFleet.tempC * eased).roundToInt()}°C",
                    meterPct = ((batteryFleet.tempC / 45f) * 100f * eased).roundToInt().coerceIn(10, 100),
                    highlightTipRed = batteryFleet.tempC >= 39f,
                    subCaption = if (batteryFleet.tempC < 38f) "RANGO ÓPTIMO" else "ALTA CARGA",
                    tokens = tokens,
                    modifier = Modifier.weight(1f),
                )
            }
        } else {
            PureEnergyTelemetryColumn(
                title = "TÉRMICA CELDA",
                valueText = "${(batteryFleet.tempC * eased).roundToInt()}°C",
                meterPct = ((batteryFleet.tempC / 45f) * 100f * eased).roundToInt().coerceIn(10, 100),
                highlightTipRed = batteryFleet.tempC >= 39f,
                subCaption = if (batteryFleet.tempC < 38f) "RANGO ÓPTIMO" else "TEMPERATURA ALTA",
                tokens = tokens,
                modifier = Modifier.weight(1f),
            )
            PureEnergyTelemetryColumn(
                title = "AUDIO / BT",
                valueText = "--%",
                meterPct = 0,
                highlightTipRed = false,
                subCaption = "SIN PERIFÉRICOS",
                tokens = tokens,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun PureEnergyTelemetryColumn(
    title: String,
    valueText: String,
    meterPct: Int,
    highlightTipRed: Boolean,
    subCaption: String,
    tokens: PureMatrixTokens,
    modifier: Modifier = Modifier,
) {
    val monoFont = LocalMonoFontFamily.current

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            text = title,
            color = tokens.inkTertiary,
            fontFamily = monoFont,
            fontSize = 9.sp,
            letterSpacing = 1.0.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        DotMatrixText(
            text = valueText,
            dotSize = 2.1.dp,
            dotGap = 0.85.dp,
            charGap = 2.6.dp,
            color = tokens.ink,
            accentColor = tokens.accentRed,
        )
        PureSegmentedDotMeter(
            pct = meterPct,
            highlightTipRed = highlightTipRed,
            tokens = tokens,
        )
        Text(
            text = subCaption,
            color = tokens.inkSecondary,
            fontFamily = monoFont,
            fontSize = 9.sp,
            letterSpacing = 0.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(fontFeatureSettings = TABULAR_FEATURE),
        )
    }
}

@Composable
private fun PureSegmentedDotMeter(
    pct: Int,
    highlightTipRed: Boolean,
    tokens: PureMatrixTokens,
) {
    val litCount = ((pct.coerceIn(0, 100) + 5) / 10).coerceIn(0, 10)
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp),
    ) {
        val r = 2.dp.toPx()
        val gap = 3.2.dp.toPx()
        val step = r * 2f + gap
        for (i in 0 until 10) {
            val isLit = i < litCount
            val isTip = isLit && i == litCount - 1 && highlightTipRed
            val dotColor = when {
                isTip -> tokens.accentRed
                isLit -> tokens.ink
                else -> tokens.inkGhost
            }
            drawCircle(
                color = dotColor,
                radius = r,
                center = Offset(r + i * step, size.height * 0.5f),
            )
        }
    }
}

/**
 * 0.dp Conditional Minimal Vinyl Hairline (collapses completely to 0.dp when hidden/dismissed).
 */
@Composable
private fun PureConditionalVinylHairline(
    tokens: PureMatrixTokens,
    media: ActiveMediaState?,
    visible: Boolean,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onDismiss: () -> Unit,
) {
    val motion = LocalMotionConfig.current
    val monoFont = LocalMonoFontFamily.current
    val bodyFont = LocalBodyFontFamily.current

    AnimatedVisibility(
        visible = visible && media != null,
        enter = expandVertically(tween(motion.scaledMs(280), easing = PureEnterEasing)) +
            fadeIn(tween(motion.scaledMs(180))),
        exit = shrinkVertically(tween(motion.scaledMs(220), easing = PureExitEasing)) +
            fadeOut(tween(motion.scaledMs(140))),
    ) {
        val current = media ?: return@AnimatedVisibility
        val spinAngle = if (current.isPlaying && !motion.isOff) {
            val inf = rememberInfiniteTransition(label = "vinyl_spin")
            val deg by inf.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(tween(5500, easing = LinearEasing), RepeatMode.Restart),
                label = "disc_deg",
            )
            deg
        } else {
            0f
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 11.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PureMicroVinylDisc(
                        tokens = tokens,
                        modifier = Modifier.graphicsLayer { rotationZ = spinAngle },
                    )
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = tokens.ink)) {
                                append(current.title)
                            }
                            if (current.artist.isNotBlank()) {
                                withStyle(SpanStyle(color = tokens.inkSecondary)) {
                                    append(" — ${current.artist}")
                                }
                            }
                        },
                        fontFamily = bodyFont,
                        fontSize = 12.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (current.durationMs > 0L) {
                        Text(
                            text = formatMediaElapsed(current.positionMs),
                            color = tokens.inkTertiary,
                            fontFamily = monoFont,
                            fontSize = 10.sp,
                            style = TextStyle(fontFeatureSettings = TABULAR_FEATURE),
                        )
                    }
                    PureVinylControlButton(
                        kind = if (current.isPlaying) "PAUSE" else "PLAY",
                        color = tokens.inkSecondary,
                        onClick = onPlayPause,
                    )
                    PureVinylControlButton(
                        kind = "NEXT",
                        color = tokens.inkSecondary,
                        onClick = onNext,
                    )
                    if (!current.isPlaying) {
                        PureVinylControlButton(
                            kind = "CLOSE",
                            color = tokens.inkTertiary,
                            onClick = onDismiss,
                        )
                    }
                }
            }

            PureVinylProgressHairline(
                progress = current.progressFraction,
                tokens = tokens,
            )
        }
    }
}

@Composable
private fun PureMicroVinylDisc(
    tokens: PureMatrixTokens,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(18.dp)) {
        val c = Offset(size.width * 0.5f, size.height * 0.5f)
        val outerR = size.minDimension * 0.46f
        val grooveR = size.minDimension * 0.28f
        drawCircle(
            color = tokens.ink,
            radius = outerR,
            center = c,
            style = Stroke(width = 1.25.dp.toPx()),
        )
        drawCircle(
            color = tokens.inkTertiary,
            radius = grooveR,
            center = c,
            style = Stroke(
                width = 0.9.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 3f), 0f),
            ),
        )
        drawCircle(
            color = tokens.accentRed,
            radius = 2.4.dp.toPx(),
            center = c,
        )
    }
}

@Composable
private fun PureVinylControlButton(
    kind: String,
    color: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(13.dp)) {
            val s = 1.6.dp.toPx()
            when (kind) {
                "PAUSE" -> {
                    drawLine(color, Offset(size.width * 0.32f, size.height * 0.2f), Offset(size.width * 0.32f, size.height * 0.8f), s, StrokeCap.Round)
                    drawLine(color, Offset(size.width * 0.68f, size.height * 0.2f), Offset(size.width * 0.68f, size.height * 0.8f), s, StrokeCap.Round)
                }
                "PLAY" -> {
                    // Optically nudged +0.8.dp toward triangle apex per better-ui
                    val nudge = 0.8.dp.toPx()
                    val p = Path().apply {
                        moveTo(size.width * 0.26f + nudge, size.height * 0.18f)
                        lineTo(size.width * 0.80f + nudge, size.height * 0.50f)
                        lineTo(size.width * 0.26f + nudge, size.height * 0.82f)
                        close()
                    }
                    drawPath(p, color = color, style = Stroke(width = s, join = StrokeJoin.Round))
                }
                "NEXT" -> {
                    val p = Path().apply {
                        moveTo(size.width * 0.18f, size.height * 0.22f)
                        lineTo(size.width * 0.66f, size.height * 0.50f)
                        lineTo(size.width * 0.18f, size.height * 0.78f)
                    }
                    drawPath(p, color = color, style = Stroke(width = s, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    drawLine(color, Offset(size.width * 0.80f, size.height * 0.22f), Offset(size.width * 0.80f, size.height * 0.78f), s, StrokeCap.Round)
                }
                else -> {
                    drawLine(color, Offset(size.width * 0.24f, size.height * 0.24f), Offset(size.width * 0.76f, size.height * 0.76f), s, StrokeCap.Round)
                    drawLine(color, Offset(size.width * 0.76f, size.height * 0.24f), Offset(size.width * 0.24f, size.height * 0.76f), s, StrokeCap.Round)
                }
            }
        }
    }
}

@Composable
private fun PureVinylProgressHairline(
    progress: Float,
    tokens: PureMatrixTokens,
) {
    val clamped = progress.coerceIn(0f, 1f)
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(5.dp),
    ) {
        val midY = size.height * 0.5f
        val linePx = 1.dp.toPx()
        val tipX = size.width * clamped
        drawLine(tokens.hairline, Offset(0f, midY), Offset(size.width, midY), linePx)
        drawLine(tokens.inkSecondary, Offset(0f, midY), Offset(tipX, midY), linePx)
        drawCircle(tokens.accentRed, radius = 2.dp.toPx(), center = Offset(tipX, midY))
    }
}

/**
 * Main Center Stage: In-Place Crossfade between Favorites Stream and Borderless A–Z Directory,
 * flanked by the 144 Hz Curved Gaussian A–Z Thumb Rail.
 */
@Composable
private fun PureMainStage(
    tokens: PureMatrixTokens,
    bundle: ExperienceBundle,
    az: TrueNiagaraAzController,
    directoryApps: List<AppEntry>,
    expandedNotifPkg: String?,
    onToggleNotifDrawer: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val motion = LocalMotionConfig.current
    val leftHanded = bundle.config.leftHanded
    val favAlpha by animateFloatAsState(
        targetValue = if (az.directoryOpen) 0f else 1f,
        animationSpec = if (motion.isOff) motion.tweenSpec(0) else tween(200, easing = PureEnterEasing),
        label = "fav_crossfade",
    )

    Box(modifier = modifier) {
        if (favAlpha > 0.01f) {
            PureFavoritesStream(
                tokens = tokens,
                bundle = bundle,
                expandedNotifPkg = expandedNotifPkg,
                onToggleNotifDrawer = onToggleNotifDrawer,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = favAlpha
                        translationX = (1f - favAlpha) * (if (leftHanded) 22f else -22f)
                    },
            )
        }

        if (az.directoryOpen || favAlpha < 0.99f) {
            PureInPlaceAzDirectory(
                tokens = tokens,
                bundle = bundle,
                az = az,
                directoryApps = directoryApps,
                visibilityFraction = 1f - favAlpha,
                modifier = Modifier.fillMaxSize(),
            )
        }

        PureFloatingLetterBeacon(
            tokens = tokens,
            az = az,
            leftHanded = leftHanded,
        )

        PureCurvedGaussianAzRail(
            tokens = tokens,
            az = az,
            directoryApps = directoryApps,
            leftHanded = leftHanded,
            hapticsEnabled = motion.hapticsEnabled,
            waveIntensity = motion.waveIntensity,
            motionOff = motion.isOff,
            onLaunchApp = { app -> bundle.onTriggerLaunch(app, null) },
            modifier = Modifier.align(if (leftHanded) Alignment.CenterStart else Alignment.CenterEnd),
        )
    }
}

@Composable
private fun PureFavoritesStream(
    tokens: PureMatrixTokens,
    bundle: ExperienceBundle,
    expandedNotifPkg: String?,
    onToggleNotifDrawer: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val monoFont = LocalMonoFontFamily.current
    val leftHanded = bundle.config.leftHanded
    val essentials = remember(bundle.favoriteApps, bundle.allApps) {
        bundle.favoriteApps.ifEmpty { bundle.allApps.take(7) }
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = if (leftHanded) 54.dp else 26.dp,
            end = if (leftHanded) 26.dp else 54.dp,
            top = 18.dp,
            bottom = 92.dp,
        ),
        verticalArrangement = Arrangement.Center,
    ) {
        item(key = "essentials_kicker") {
            Text(
                text = "ESENCIALES",
                color = tokens.inkTertiary,
                fontFamily = monoFont,
                fontSize = 9.5.sp,
                letterSpacing = 1.6.sp,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }

        itemsIndexed(
            items = essentials,
            key = { _, app -> "fav:${app.packageName}:${app.activityName}" },
        ) { _, app ->
            val appNotifs = bundle.notificationsByPackage[app.packageName].orEmpty()
            val drawerVisible = expandedNotifPkg == app.packageName && appNotifs.isNotEmpty()

            PureFavoriteAppRow(
                app = app,
                showIcon = bundle.config.showHomeIcons,
                textScale = bundle.config.appTextScale,
                hasUnread = appNotifs.isNotEmpty(),
                tokens = tokens,
                onLaunch = { bundle.onTriggerLaunch(app, null) },
                onLongPress = { bundle.onOpenContextMenu(app, true) },
                onToggleNotif = { onToggleNotifDrawer(app.packageName) },
            )

            if (appNotifs.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = if (bundle.config.showHomeIcons) 40.dp else 12.dp),
                ) {
                    SharedInlineNotificationDrawer(
                        visible = drawerVisible,
                        notifications = appNotifs,
                        accentColor = tokens.accentRed,
                        surfaceColor = Color.Transparent,
                        borderColor = tokens.hairline,
                        textPrimary = tokens.ink,
                        textSecondary = tokens.inkSecondary,
                        cornerRadiusDp = 4,
                        onOpen = bundle.callbacks.onOpenNotification,
                        onDismiss = bundle.callbacks.onDismissNotification,
                        onQuickAction = bundle.callbacks.onNotificationQuickAction,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PureFavoriteAppRow(
    app: AppEntry,
    showIcon: Boolean,
    textScale: Float,
    hasUnread: Boolean,
    tokens: PureMatrixTokens,
    onLaunch: () -> Unit,
    onLongPress: () -> Unit,
    onToggleNotif: () -> Unit,
) {
    val bodyFont = LocalBodyFontFamily.current
    val haptics = LocalHapticFeedback.current
    val motion = LocalMotionConfig.current
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = if (motion.isOff) motion.tweenSpec(0) else spring(dampingRatio = 0.76f, stiffness = 620f),
        label = "fav_press",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .combinedClickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = onLaunch,
                    onLongClick = {
                        if (motion.hapticsEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        onLongPress()
                    },
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (showIcon) {
                PureMatrixThemeIcon(
                    app = app,
                    inkColor = tokens.ink,
                    accentColor = tokens.accentRed,
                    size = 26.dp,
                )
            }
            Text(
                text = app.displayLabel,
                color = tokens.ink,
                fontFamily = bodyFont,
                fontSize = (18f * textScale.coerceIn(0.85f, 1.25f)).sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = (-0.25).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (hasUnread) {
            PurePulsingNotificationPip(
                tokens = tokens,
                onClick = {
                    if (motion.hapticsEnabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onToggleNotif()
                },
            )
        }
    }
}

@Composable
private fun PurePulsingNotificationPip(
    tokens: PureMatrixTokens,
    onClick: () -> Unit,
) {
    val motion = LocalMotionConfig.current
    val pulseProgress = if (motion.isOff) {
        0f
    } else {
        val inf = rememberInfiniteTransition(label = "notif_pip")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(2400, easing = PureEnterEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "pip_ring",
        )
        p
    }

    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(18.dp)) {
            val c = Offset(size.width * 0.5f, size.height * 0.5f)
            val coreR = 2.5.dp.toPx()
            if (pulseProgress > 0.01f && pulseProgress < 0.85f) {
                val ringScale = 1f + 1.4f * (pulseProgress / 0.85f)
                val ringAlpha = (1f - (pulseProgress / 0.85f)) * 0.72f
                drawCircle(
                    color = tokens.accentRed.copy(alpha = ringAlpha),
                    radius = coreR * ringScale,
                    center = c,
                    style = Stroke(width = 1.dp.toPx()),
                )
            }
            drawCircle(color = tokens.accentRed, radius = coreR, center = c)
        }
    }
}

/**
 * In-Place Borderless A–Z Directory Stream (1:1 item mapping with directoryApps for accurate Slide-Left-to-Launch).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PureInPlaceAzDirectory(
    tokens: PureMatrixTokens,
    bundle: ExperienceBundle,
    az: TrueNiagaraAzController,
    directoryApps: List<AppEntry>,
    visibilityFraction: Float,
    modifier: Modifier = Modifier,
) {
    val monoFont = LocalMonoFontFamily.current
    val bodyFont = LocalBodyFontFamily.current
    val haptics = LocalHapticFeedback.current
    val motion = LocalMotionConfig.current
    val leftHanded = bundle.config.leftHanded
    val inlineMath = remember(az.searchQuery) { evaluateMathOrNull(az.searchQuery) }

    Column(
        modifier = modifier
            .padding(
                start = if (leftHanded) 54.dp else 26.dp,
                end = if (leftHanded) 26.dp else 54.dp,
                top = 8.dp,
            )
            .graphicsLayer {
                alpha = visibilityFraction
                translationX = (1f - visibilityFraction) * (if (leftHanded) -18f else 18f)
            },
    ) {
        PureAzDirectoryHeader(
            tokens = tokens,
            query = az.searchQuery,
            inlineMathResult = inlineMath,
            isAiming = az.isSlideLaunchArmed,
            leftHanded = leftHanded,
            onQueryChange = { az.searchQuery = it },
            onBackHome = { az.closeDirectory() },
        )

        LazyColumn(
            state = az.listState,
            contentPadding = PaddingValues(top = 4.dp, bottom = 92.dp),
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { coords ->
                    az.listTopWindowY = coords.positionInWindow().y
                },
        ) {
            itemsIndexed(
                items = directoryApps,
                key = { _, app -> "${app.packageName}:${app.activityName}" },
            ) { index, app ->
                val isFirstOfLetter = index == 0 || directoryApps[index - 1].sortKey != app.sortKey
                val isTargeted = az.isSlideLaunchArmed && az.targetedPackage == app.packageName
                val rowBg = if (isTargeted) tokens.invertBg else Color.Transparent
                val rowText = if (isTargeted) tokens.invertInk else tokens.ink

                Column(modifier = Modifier.fillMaxWidth()) {
                    if (isFirstOfLetter && index > 0) {
                        HorizontalDivider(thickness = 1.dp, color = tokens.hairline)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(rowBg)
                            .combinedClickable(
                                onClick = {
                                    az.closeDirectory()
                                    bundle.onTriggerLaunch(app, null)
                                },
                                onLongClick = {
                                    if (motion.hapticsEnabled) {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                    bundle.onOpenContextMenu(app, false)
                                },
                            )
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (isFirstOfLetter) app.sortKey.toString() else "",
                                color = tokens.accentRed,
                                fontFamily = monoFont,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(22.dp),
                            )
                            if (bundle.config.showDrawerIcons) {
                                PureMatrixThemeIcon(
                                    app = app,
                                    inkColor = rowText,
                                    accentColor = tokens.accentRed,
                                    size = 22.dp,
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(if (isTargeted) 5.dp else 3.5.dp)
                                        .background(
                                            if (isTargeted) tokens.accentRed else tokens.inkTertiary,
                                            CircleShape,
                                        ),
                                )
                            }
                            Spacer(modifier = Modifier.width(11.dp))
                            Text(
                                text = app.displayLabel,
                                color = rowText,
                                fontFamily = bodyFont,
                                fontSize = (16.5f * bundle.config.appTextScale.coerceIn(0.85f, 1.2f)).sp,
                                fontWeight = if (isTargeted) FontWeight.Medium else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        if (isTargeted) {
                            Text(
                                text = "SOLTAR · ABRIR",
                                color = tokens.accentRed,
                                fontFamily = monoFont,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.0.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PureAzDirectoryHeader(
    tokens: PureMatrixTokens,
    query: String,
    inlineMathResult: String?,
    isAiming: Boolean,
    leftHanded: Boolean,
    onQueryChange: (String) -> Unit,
    onBackHome: () -> Unit,
) {
    val monoFont = LocalMonoFontFamily.current

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "← INICIO",
                color = tokens.ink,
                fontFamily = monoFont,
                fontSize = 10.5.sp,
                letterSpacing = 1.2.sp,
                modifier = Modifier
                    .clickable(onClick = onBackHome)
                    .padding(vertical = 4.dp, horizontal = 2.dp),
            )

            Text(
                text = when {
                    isAiming -> "SOLTAR · ABRIR EN 1 GESTO"
                    leftHanded -> "DESLIZA → PARA LANZAR"
                    else -> "DESLIZA ← PARA LANZAR"
                },
                color = if (isAiming) tokens.accentRed else tokens.inkTertiary,
                fontFamily = monoFont,
                fontSize = 9.5.sp,
                letterSpacing = 1.0.sp,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = "FILTRAR O CALCULAR...",
                        color = tokens.inkTertiary,
                        fontFamily = monoFont,
                        fontSize = 10.5.sp,
                        letterSpacing = 0.9.sp,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = tokens.ink,
                        fontFamily = monoFont,
                        fontSize = 11.5.sp,
                        letterSpacing = 0.6.sp,
                    ),
                    cursorBrush = SolidColor(tokens.accentRed),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (inlineMathResult != null) {
                Text(
                    text = "= $inlineMathResult",
                    color = tokens.accentRed,
                    fontFamily = monoFont,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(fontFeatureSettings = TABULAR_FEATURE),
                )
            } else if (query.isNotEmpty()) {
                Text(
                    text = "LIMPIAR ×",
                    color = tokens.inkSecondary,
                    fontFamily = monoFont,
                    fontSize = 9.5.sp,
                    modifier = Modifier.clickable { onQueryChange("") },
                )
            }
        }
        HorizontalDivider(thickness = 1.dp, color = tokens.hairline)
    }
}

/**
 * 144 Hz Edge A–Z Rail with -46.dp Gaussian Thumb Arc (zero recomposition during scrub).
 */
@Composable
private fun PureCurvedGaussianAzRail(
    tokens: PureMatrixTokens,
    az: TrueNiagaraAzController,
    directoryApps: List<AppEntry>,
    leftHanded: Boolean,
    hapticsEnabled: Boolean,
    waveIntensity: Float,
    motionOff: Boolean,
    onLaunchApp: (AppEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val monoFont = LocalMonoFontFamily.current
    val density = LocalDensity.current
    val peakDisplacementPx = with(density) {
        val dir = if (leftHanded) 1f else -1f
        (46.dp.toPx() * dir * waveIntensity.coerceIn(0.45f, 1.35f))
    }
    val sigmaPx = with(density) { 44.dp.toPx() }
    val scrubbing = az.isScrubbing
    val activeIdx = az.activeLetterIndex

    Column(
        modifier = modifier
            .padding(top = 10.dp, bottom = 84.dp)
            .width(48.dp)
            .fillMaxHeight()
            .onGloballyPositioned { coords ->
                az.railTopWindowY = coords.positionInWindow().y
                az.railHeightPx = coords.size.height.coerceAtLeast(1)
            }
            .trueNiagaraAzRailGesture(
                controller = az,
                apps = directoryApps,
                leftHanded = leftHanded,
                hapticsEnabled = hapticsEnabled,
                onLaunchApp = onLaunchApp,
            ),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        FULL_SPANISH_ALPHABET.forEachIndexed { idx, letter ->
            val isAnchor = letter in RAIL_ANCHORS
            val isActive = scrubbing && idx == activeIdx

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .graphicsLayer {
                        val dragY = az.dragYState.floatValue
                        if (dragY >= 0f && !motionOff) {
                            val h = az.railHeightPx.coerceAtLeast(1).toFloat()
                            val centerY = ((idx + 0.5f) / FULL_SPANISH_ALPHABET.size) * h
                            val dy = centerY - dragY
                            val g = exp(-(dy * dy) / (2f * sigmaPx * sigmaPx))
                            translationX = peakDisplacementPx * g
                            val s = 1f + 0.34f * g
                            scaleX = s
                            scaleY = s
                            alpha = 0.28f + 0.72f * g
                        } else {
                            translationX = 0f
                            scaleX = 1f
                            scaleY = 1f
                            alpha = 1f
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                if (scrubbing || isAnchor) {
                    Text(
                        text = letter.toString(),
                        color = if (isActive) tokens.accentRed else tokens.inkTertiary,
                        fontFamily = monoFont,
                        fontSize = 9.5.sp,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(2.5.dp)
                            .background(tokens.inkGhost, CircleShape),
                    )
                }
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.BoxScope.PureFloatingLetterBeacon(
    tokens: PureMatrixTokens,
    az: TrueNiagaraAzController,
    leftHanded: Boolean,
) {
    if (!az.isScrubbing) return
    val density = LocalDensity.current
    val inwardShiftPx = with(density) { (if (leftHanded) 14.dp else (-14).dp).toPx() }
    val topOffsetPx = with(density) { 10.dp.toPx() }
    val halfHeightPx = with(density) { 18.dp.toPx() }

    Row(
        modifier = Modifier
            .align(if (leftHanded) Alignment.TopStart else Alignment.TopEnd)
            .padding(
                start = if (leftHanded) 82.dp else 0.dp,
                end = if (leftHanded) 0.dp else 82.dp,
            )
            .graphicsLayer {
                val dragY = az.dragYState.floatValue.coerceAtLeast(0f)
                translationY = topOffsetPx + dragY - halfHeightPx
                translationX = if (az.isSlideLaunchArmed) inwardShiftPx else 0f
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (leftHanded) {
            Box(
                modifier = Modifier
                    .width(if (az.isSlideLaunchArmed) 32.dp else 18.dp)
                    .height(1.dp)
                    .background(tokens.accentRed),
            )
        }
        DotMatrixText(
            text = az.activeLetter.toString(),
            dotSize = 4.0.dp,
            dotGap = 1.4.dp,
            color = if (az.isSlideLaunchArmed) tokens.accentRed else tokens.ink,
            accentColor = tokens.accentRed,
        )
        if (!leftHanded) {
            Box(
                modifier = Modifier
                    .width(if (az.isSlideLaunchArmed) 32.dp else 18.dp)
                    .height(1.dp)
                    .background(tokens.accentRed),
            )
        }
    }
}

/**
 * Bottom Floating Layer: Dot-Matrix Calculator Sheet + Ergonomic 3-Slot Dock.
 */
@Composable
private fun androidx.compose.foundation.layout.BoxScope.PureBottomOverlayLayer(
    bundle: ExperienceBundle,
    tokens: PureMatrixTokens,
    torch: HardwareTorchController,
    azDirectoryOpen: Boolean,
    calcOpen: Boolean,
    hapticsEnabled: Boolean,
    onToggleCalc: () -> Unit,
    onCloseCalc: () -> Unit,
    onOpenSearch: () -> Unit,
) {
    val motion = LocalMotionConfig.current

    Column(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AnimatedVisibility(
            visible = calcOpen,
            enter = slideInVertically(tween(motion.scaledMs(300), easing = PureEnterEasing)) { it / 2 } +
                fadeIn(tween(motion.scaledMs(200))),
            exit = slideOutVertically(tween(motion.scaledMs(200), easing = PureExitEasing)) { it / 2 } +
                fadeOut(tween(motion.scaledMs(140))),
        ) {
            PureMatrixCalculatorSheet(
                tokens = tokens,
                hapticsEnabled = hapticsEnabled,
                onClose = onCloseCalc,
            )
        }

        ErgonomicThreeSlotDock(
            slots = bundle.config.dockSlots,
            activeAiProviderId = bundle.config.selectedAiProvider,
            allApps = bundle.allApps,
            torch = torch,
            azDirectoryOpen = azDirectoryOpen,
            dockSurfaceColor = tokens.sheetBg,
            slotElevatedColor = if (tokens.isDark) Color(0xFF141414) else Color(0xFFEAE8E2),
            borderColor = tokens.hairlineStrong,
            topHighlightColor = tokens.hairlineStrong,
            textPrimary = tokens.ink,
            textSecondary = tokens.inkSecondary,
            accentColor = tokens.accentRed,
            cornerRadiusDp = 32,
            onSelectAiProvider = bundle.callbacks.onSelectAiProvider,
            onSetDockSlot = bundle.callbacks.onSetDockSlot,
            onToggleCalc = onToggleCalc,
            onOpenSearch = onOpenSearch,
        )
    }
}

/**
 * Pure Matrix Dot-Matrix Calculator Sheet powered by [evaluateMathOrNull].
 */
@Composable
private fun PureMatrixCalculatorSheet(
    tokens: PureMatrixTokens,
    hapticsEnabled: Boolean,
    onClose: () -> Unit,
) {
    val monoFont = LocalMonoFontFamily.current
    val haptics = LocalHapticFeedback.current
    var expr by remember { mutableStateOf("") }
    var lastCommitted by remember { mutableStateOf("0") }

    val normalized = remember(expr) {
        expr.replace('×', '*').replace('÷', '/').replace('−', '-')
    }
    val liveEval = remember(normalized) { evaluateMathOrNull(normalized) }
    val matrixReadout = remember(expr, liveEval, lastCommitted) {
        val raw = liveEval ?: expr.takeIf { it.isNotBlank() && it.all { c -> c.isDigit() || c == '.' || c == '-' } } ?: lastCommitted
        raw.uppercase().filter { it in "0123456789.-+%" }.takeLast(11).ifEmpty { "0" }
    }

    val rows = remember {
        listOf(
            listOf("C", "( )", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "−"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "⌫", "="),
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(tokens.sheetBg)
            .padding(horizontal = 26.dp, vertical = 14.dp),
    ) {
        HorizontalDivider(thickness = 1.dp, color = tokens.hairlineStrong)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .background(tokens.accentRed, CircleShape),
                )
                Text(
                    text = "CALCULADORA MATRICIAL",
                    color = tokens.inkSecondary,
                    fontFamily = monoFont,
                    fontSize = 10.sp,
                    letterSpacing = 1.4.sp,
                )
            }
            Text(
                text = "CERRAR ×",
                color = tokens.inkTertiary,
                fontFamily = monoFont,
                fontSize = 10.sp,
                letterSpacing = 1.0.sp,
                modifier = Modifier
                    .clickable(onClick = onClose)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = expr.ifBlank { "0" },
                color = tokens.inkTertiary,
                fontFamily = monoFont,
                fontSize = 11.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(fontFeatureSettings = TABULAR_FEATURE),
            )
            DotMatrixText(
                text = matrixReadout,
                dotSize = 3.2.dp,
                dotGap = 1.15.dp,
                charGap = 4.dp,
                color = tokens.ink,
                accentColor = tokens.accentRed,
            )
        }

        PureHairlineCalcKeypad(
            rows = rows,
            tokens = tokens,
            onKeyClick = { key ->
                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                val nextState = reduceCalculatorInput(expr, lastCommitted, liveEval, key)
                expr = nextState.first
                lastCommitted = nextState.second
            },
        )
    }
}

@Composable
private fun PureHairlineCalcKeypad(
    rows: List<List<String>>,
    tokens: PureMatrixTokens,
    onKeyClick: (String) -> Unit,
) {
    val monoFont = LocalMonoFontFamily.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, tokens.hairline),
    ) {
        rows.forEachIndexed { rIdx, rowKeys ->
            if (rIdx > 0) {
                HorizontalDivider(thickness = 1.dp, color = tokens.hairline)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp),
            ) {
                rowKeys.forEachIndexed { cIdx, key ->
                    val interaction = remember { MutableInteractionSource() }
                    val pressed by interaction.collectIsPressedAsState()
                    val isEquals = key == "="
                    val isOperator = key in setOf("C", "( )", "%", "÷", "×", "−", "+", "⌫")
                    val keyBg = if (pressed) tokens.invertBg else Color.Transparent
                    val keyColor = when {
                        pressed -> tokens.invertInk
                        isEquals -> tokens.accentRed
                        isOperator -> tokens.inkSecondary
                        else -> tokens.ink
                    }

                    if (cIdx > 0) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .fillMaxHeight()
                                .background(tokens.hairline),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(keyBg)
                            .clickable(
                                interactionSource = interaction,
                                indication = null,
                                onClick = { onKeyClick(key) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = key,
                            color = keyColor,
                            fontFamily = monoFont,
                            fontSize = 14.sp,
                            fontWeight = if (isEquals) FontWeight.Bold else FontWeight.Normal,
                            style = TextStyle(fontFeatureSettings = TABULAR_FEATURE),
                        )
                    }
                }
            }
        }
    }
}

// ============================================================================
// PURE DETERMINISTIC HELPERS (< 40 lines each)
// ============================================================================

private fun reduceCalculatorInput(
    expr: String,
    lastCommitted: String,
    liveEval: String?,
    key: String,
): Pair<String, String> = when (key) {
    "C" -> "" to "0"
    "⌫" -> expr.dropLast(1) to lastCommitted
    "=" -> {
        val res = liveEval ?: evaluateMathOrNull(
            expr.replace('×', '*').replace('÷', '/').replace('−', '-'),
        )
        if (res != null) res to res else expr to lastCommitted
    }
    "%" -> {
        val base = expr.ifBlank { lastCommitted }
        val pctEval = evaluateMathOrNull("($base)/100"
            .replace('×', '*').replace('÷', '/').replace('−', '-'))
        if (pctEval != null) pctEval to pctEval else "$base*0.01" to lastCommitted
    }
    "( )" -> {
        val openCount = expr.count { it == '(' }
        val closeCount = expr.count { it == ')' }
        val nextParen = if (openCount > closeCount && expr.lastOrNull()?.let { it.isDigit() || it == ')' } == true) ")" else "("
        (expr + nextParen) to lastCommitted
    }
    else -> {
        val isOp = key in setOf("+", "−", "×", "÷")
        val seed = if (expr.isEmpty() && isOp && lastCommitted != "0") lastCommitted else expr
        (seed + key) to lastCommitted
    }
}

private fun easeOutCubic(t: Float): Float {
    val clamped = t.coerceIn(0f, 1f)
    return 1f - (1f - clamped).pow(3)
}

private fun evalCubicBezier(p0: Offset, p1: Offset, p2: Offset, p3: Offset, t: Float): Offset {
    val u = 1f - t
    val tt = t * t
    val uu = u * u
    val uuu = uu * u
    val ttt = tt * t
    return Offset(
        x = uuu * p0.x + 3f * uu * t * p1.x + 3f * u * tt * p2.x + ttt * p3.x,
        y = uuu * p0.y + 3f * uu * t * p1.y + 3f * u * tt * p2.y + ttt * p3.y,
    )
}

private fun formatSpanishEditorialDate(dt: LocalDateTime): String {
    val dow = when (dt.dayOfWeek) {
        DayOfWeek.MONDAY -> "LUN"
        DayOfWeek.TUESDAY -> "MAR"
        DayOfWeek.WEDNESDAY -> "MIÉ"
        DayOfWeek.THURSDAY -> "JUE"
        DayOfWeek.FRIDAY -> "VIE"
        DayOfWeek.SATURDAY -> "SÁB"
        DayOfWeek.SUNDAY -> "DOM"
    }
    val month = when (dt.monthValue) {
        1 -> "ENE"
        2 -> "FEB"
        3 -> "MAR"
        4 -> "ABR"
        5 -> "MAY"
        6 -> "JUN"
        7 -> "JUL"
        8 -> "AGO"
        9 -> "SEP"
        10 -> "OCT"
        11 -> "NOV"
        else -> "DIC"
    }
    return "$dow ${dt.dayOfMonth} $month"
}

private fun computeFeelsLikeC(tempC: Int, humidityPct: Int, windKmh: Int): Int {
    val humidDelta = if (tempC >= 24 && humidityPct > 60) ((humidityPct - 60) / 14) else 0
    val windChill = if (tempC <= 18 && windKmh >= 14) ((windKmh - 10) / 10).coerceAtMost(3) else 0
    return tempC + humidDelta - windChill
}

private fun buildWeatherContextualTip(weather: WeatherState): String {
    val upper = weather.conditionLabel.uppercase()
    return when {
        "TORMENTA" in upper -> "TORMENTA ACTIVA · RESGUARDO SUGERIDO"
        "LLUVIA" in upper || weather.rainProbPct >= 55 -> "LLUVIA ${weather.rainProbPct}% · LLEVA PARAGUAS"
        weather.windKmh >= 28 -> "VIENTO ${weather.windKmh} KM/H · CAPA CORTAVIENTO"
        weather.tempC >= 29 -> "CALOR INTENSO · HIDRATACIÓN ACTIVA"
        weather.tempC <= 10 -> "AMBIENTE FRÍO · ABRIGO TÉRMICO"
        else -> "CIELO ESTABLE · VENTANA ÓPTIMA"
    }
}

private fun buildSevenHourSeries(weather: WeatherState, nowHour: Int): List<HourlyForecastPoint> {
    val real = weather.hourly
    if (real.size >= 7) return real.take(7)
    return List(7) { idx ->
        val existing = real.getOrNull(idx)
        if (existing != null) {
            existing.copy(hourLabel = existing.hourLabel.uppercase())
        } else {
            val h = (nowHour + idx) % 24
            val label = if (idx == 0) "AHORA" else String.format(Locale.US, "%02dH", h)
            val anchorTemp = real.lastOrNull()?.tempC ?: weather.tempC
            val anchorRain = real.lastOrNull()?.rainProbPct ?: weather.rainProbPct
            val offsetSteps = idx - (real.size - 1).coerceAtLeast(0)
            val drift = if (h in 11..17) (offsetSteps + 1) / 2 else -((offsetSteps + 1) / 2)
            val simRain = (anchorRain - offsetSteps * 8).coerceIn(0, 100)
            HourlyForecastPoint(
                hourLabel = label,
                tempC = anchorTemp + drift.coerceIn(-3, 3),
                rainProbPct = simRain,
                isRainy = simRain >= 45,
            )
        }
    }
}

private fun btKindSpanishLabel(bt: BtDeviceBattery): String = when (bt.kind.uppercase()) {
    "BUDS" -> "AUDIO BT · ACTIVO"
    "WATCH" -> "RELOJ BT · ACTIVO"
    else -> "BLUETOOTH · CONECTADO"
}

private fun formatMediaElapsed(positionMs: Long): String {
    val totalSec = (positionMs / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}

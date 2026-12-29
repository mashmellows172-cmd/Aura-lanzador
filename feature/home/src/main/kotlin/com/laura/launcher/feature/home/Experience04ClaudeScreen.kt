package com.laura.launcher.feature.home

import android.graphics.Rect
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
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
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.laura.launcher.core.data.battery.BatteryFleetState
import com.laura.launcher.core.data.battery.BtDeviceBattery
import com.laura.launcher.core.data.model.AppEntry
import com.laura.launcher.core.data.weather.HourlyForecastPoint
import com.laura.launcher.core.data.weather.WeatherState
import com.laura.launcher.core.designsystem.motion.CalmSharpEasing
import com.laura.launcher.core.designsystem.theme.IbmPlexMonoFontFamily
import com.laura.launcher.core.designsystem.theme.InstrumentSansFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMotionConfig
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import com.laura.launcher.core.designsystem.theme.NewsreaderFontFamily
import com.laura.launcher.feature.notifications.ActiveMediaState
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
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

private val AtelierEnterEasing = CubicBezierEasing(0.18f, 1f, 0.3f, 1f)
private val AtelierExitEasing = CubicBezierEasing(0.7f, 0f, 0.84f, 0f)
private val AtelierLocaleEs: Locale = Locale.forLanguageTag("es-ES")
private const val ATELIER_TABULAR = "tnum"
private val ATELIER_RAIL_ANCHORS = setOf('A', 'D', 'G', 'J', 'M', 'P', 'S', 'V', 'Z')

private enum class AtelierArtifactTab { CLIMA, ENERGIA }

@Immutable
private data class ClaudeAtelierTokens(
    val isDark: Boolean,
    val ground: Color,
    val card: Color,
    val sandPill: Color,
    val border: Color,
    val borderStrong: Color,
    val ink: Color,
    val inkSecondary: Color,
    val inkTertiary: Color,
    val terracotta: Color,
    val terracottaSoft: Color,
    val dockBg: Color,
    val sheetBg: Color,
)

@Composable
private fun rememberClaudeAtelierTokens(isDark: Boolean): ClaudeAtelierTokens {
    val motion = LocalMotionConfig.current
    val rampSpec = if (motion.isOff) {
        snap<Color>()
    } else {
        tween(durationMillis = motion.scaledMs(360), easing = CalmSharpEasing)
    }
    val ground by animateColorAsState(if (isDark) Color(0xFF191816) else Color(0xFFF4F3EE), rampSpec, label = "ground")
    val card by animateColorAsState(if (isDark) Color(0xFF23221F) else Color(0xFFFAF9F5), rampSpec, label = "card")
    val sandPill by animateColorAsState(if (isDark) Color(0xFF2D2B27) else Color(0xFFEBE8DF), rampSpec, label = "sandPill")
    val border by animateColorAsState(if (isDark) Color(0xFF3A3732) else Color(0xFFDEDAD0), rampSpec, label = "border")
    val borderStrong by animateColorAsState(if (isDark) Color(0xFF4D4841) else Color(0xFFC8C2B5), rampSpec, label = "borderStrong")
    val ink by animateColorAsState(if (isDark) Color(0xFFF2EFE9) else Color(0xFF141413), rampSpec, label = "ink")
    val inkSecondary by animateColorAsState(if (isDark) Color(0xFFA8A39A) else Color(0xFF66645E), rampSpec, label = "inkSec")
    val inkTertiary by animateColorAsState(if (isDark) Color(0xFF6D685F) else Color(0xFF9C988E), rampSpec, label = "inkTer")
    val terracotta by animateColorAsState(if (isDark) Color(0xFFDE7C5A) else Color(0xFFD97757), rampSpec, label = "terracotta")
    val dockBg by animateColorAsState(if (isDark) Color(0xF523221F) else Color(0xF7FAF9F5), rampSpec, label = "dockBg")
    val sheetBg by animateColorAsState(if (isDark) Color(0xFA23221F) else Color(0xFCFAF9F5), rampSpec, label = "sheetBg")

    return ClaudeAtelierTokens(
        isDark = isDark,
        ground = ground,
        card = card,
        sandPill = sandPill,
        border = border,
        borderStrong = borderStrong,
        ink = ink,
        inkSecondary = inkSecondary,
        inkTertiary = inkTertiary,
        terracotta = terracotta,
        terracottaSoft = terracotta.copy(alpha = if (isDark) 0.16f else 0.13f),
        dockBg = dockBg,
        sheetBg = sheetBg,
    )
}

/**
 * Propuesta 04 — Claude Editorial Atelier (Anthropic Parchment & Espresso Nocturne).
 * 100% Español · 144 Hz compositor-only motion · Bundled Newsreader + Instrument Sans + IBM Plex Mono.
 */
@Composable
internal fun Experience04ClaudeScreen(bundle: ExperienceBundle) {
    val systemPalette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val haptics = LocalHapticFeedback.current
    val az = rememberTrueNiagaraAzController()
    val torch = rememberHardwareTorchController()

    var isNocturne by remember(systemPalette.isDark) { mutableStateOf(systemPalette.isDark) }
    var themeSwitchCounter by remember { mutableIntStateOf(0) }
    var clockTapCounter by remember { mutableIntStateOf(0) }
    var irisChipWindowCenter by remember { mutableStateOf(Offset.Zero) }
    val tokens = rememberClaudeAtelierTokens(isDark = isNocturne)

    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1_000L)
        }
    }

    var clockFace by remember { mutableIntStateOf(0) }
    var artifactExpanded by remember { mutableStateOf(false) }
    var activeArtifactTab by remember { mutableStateOf(AtelierArtifactTab.CLIMA) }
    var expandedNotifPkg by remember { mutableStateOf<String?>(null) }
    var calcOpen by remember { mutableStateOf(false) }
    var mediaDismissed by remember { mutableStateOf(false) }

    LaunchedEffect(bundle.activeMedia?.title, bundle.activeMedia?.artist) { mediaDismissed = false }
    LaunchedEffect(bundle.activeMedia?.isPlaying) { if (bundle.activeMedia?.isPlaying == true) mediaDismissed = false }
    LaunchedEffect(bundle.config.homeReturnSignal) {
        if (bundle.config.homeReturnSignal > 0) {
            az.closeDirectory()
            calcOpen = false
            expandedNotifPkg = null
            artifactExpanded = false
        }
    }
    LaunchedEffect(az.directoryOpen) {
        if (az.directoryOpen) {
            calcOpen = false
        }
    }

    BackHandler(enabled = calcOpen || az.directoryOpen || expandedNotifPkg != null || artifactExpanded) {
        when {
            calcOpen -> calcOpen = false
            az.directoryOpen -> az.closeDirectory()
            expandedNotifPkg != null -> expandedNotifPkg = null
            artifactExpanded -> artifactExpanded = false
        }
    }

    val sortedApps = remember(bundle.allApps) {
        bundle.allApps.sortedBy { it.displayLabel.lowercase(AtelierLocaleEs) }
    }
    val directoryApps = remember(sortedApps, az.searchQuery) {
        val q = az.searchQuery.trim()
        if (q.isEmpty()) sortedApps else sortedApps.filter { it.displayLabel.contains(q, ignoreCase = true) }
    }
    val unreadCount = remember(bundle.notificationsByPackage) {
        bundle.notificationsByPackage.values.sumOf { it.size }
    }

    ClaudePaperCanvas(
        tokens = tokens,
        torchLevelPct = torch.levelPct,
        themeSwitchCounter = themeSwitchCounter,
        irisChipWindowCenter = irisChipWindowCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            ClaudeBookFolioHeader(
                tokens = tokens,
                now = now,
                clockFace = clockFace,
                themeSwitchCounter = themeSwitchCounter,
                clockTapCounter = clockTapCounter,
                unreadCount = unreadCount,
                compactMode = az.directoryOpen,
                artifactExpanded = artifactExpanded,
                activeTab = activeArtifactTab,
                mediaDismissed = mediaDismissed,
                bundle = bundle,
                onChipPositioned = { irisChipWindowCenter = it },
                onToggleFolioTheme = {
                    isNocturne = !isNocturne
                    themeSwitchCounter++
                },
                onCycleClockFace = {
                    clockFace = (clockFace + 1) % 3
                    clockTapCounter++
                },
                onToggleArtifact = {
                    artifactExpanded = !artifactExpanded
                    if (artifactExpanded) {
                        if (activeArtifactTab == AtelierArtifactTab.CLIMA) bundle.callbacks.onRefreshWeather()
                        else bundle.callbacks.onRefreshBattery()
                    }
                },
                onSelectArtifactTab = { tab ->
                    activeArtifactTab = tab
                    artifactExpanded = true
                    if (tab == AtelierArtifactTab.CLIMA) bundle.callbacks.onRefreshWeather()
                    else bundle.callbacks.onRefreshBattery()
                },
                onDismissMedia = { mediaDismissed = true },
                onOpenMediaApp = {
                    val pkg = bundle.activeMedia?.packageName ?: return@ClaudeBookFolioHeader
                    bundle.allApps.firstOrNull { it.packageName == pkg }?.let { bundle.onTriggerLaunch(it, null) }
                },
            )

            ClaudeAtelierMainStage(
                tokens = tokens,
                bundle = bundle,
                az = az,
                directoryApps = directoryApps,
                expandedNotifPkg = expandedNotifPkg,
                onToggleNotifDrawer = { pkg -> expandedNotifPkg = if (expandedNotifPkg == pkg) null else pkg },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            )
        }

        ClaudeComposerBottomLayer(
            tokens = tokens,
            bundle = bundle,
            az = az,
            torch = torch,
            calcOpen = calcOpen,
            hapticsEnabled = motion.hapticsEnabled,
            onToggleCalc = {
                if (motion.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                calcOpen = !calcOpen
            },
            onCloseCalc = { calcOpen = false },
        )
    }
}

@Composable
private fun ClaudePaperCanvas(
    tokens: ClaudeAtelierTokens,
    torchLevelPct: Int,
    themeSwitchCounter: Int,
    irisChipWindowCenter: Offset,
    content: @Composable BoxScope.() -> Unit,
) {
    val motion = LocalMotionConfig.current
    var rootOriginInWindow by remember { mutableStateOf(Offset.Zero) }
    val torchFracState = animateFloatAsState(
        targetValue = (torchLevelPct.coerceIn(0, 100)) / 100f,
        animationSpec = if (motion.isOff) motion.tweenSpec(0) else tween(180, easing = AtelierEnterEasing),
        label = "claude_torch_beam",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.ground)
            .onGloballyPositioned { rootOriginInWindow = it.positionInWindow() }
            .drawWithCache {
                val step = 14.dp.toPx().coerceAtLeast(1f)
                val dotRadius = 1.15.dp.toPx()
                val maxY = size.height * 0.38f
                val cx = size.width * 0.5f
                val maxR = hypot(size.width * 0.65f, maxY).coerceAtLeast(1f)
                val cols = (size.width / step).toInt() + 1
                val rows = (maxY / step).toInt() + 1
                val bands = Array(3) { mutableListOf<Offset>() }

                for (r in 0..rows) {
                    val y = r * step
                    val rowOffset = if (r % 2 == 1) step * 0.5f else 0f
                    for (c in 0..cols) {
                        val x = c * step + rowOffset
                        val d = hypot(x - cx, y * 1.1f)
                        val fade = (1f - (d / maxR)).coerceIn(0f, 1f)
                        val bucket = when {
                            fade > 0.62f -> 0
                            fade > 0.32f -> 1
                            fade > 0.08f -> 2
                            else -> -1
                        }
                        if (bucket >= 0) bands[bucket].add(Offset(x, y))
                    }
                }
                val baseAlpha = if (tokens.isDark) 0.07f else 0.065f
                val alphas = floatArrayOf(baseAlpha, baseAlpha * 0.62f, baseAlpha * 0.30f)

                onDrawBehind {
                    for (i in bands.indices) {
                        if (bands[i].isNotEmpty()) {
                            drawPoints(
                                points = bands[i],
                                pointMode = PointMode.Points,
                                color = tokens.ink.copy(alpha = alphas[i]),
                                strokeWidth = dotRadius,
                                cap = StrokeCap.Round,
                            )
                        }
                    }
                }
            },
    ) {
        ClaudeSunbeamDustAmbientLayer(tokens = tokens, motionOff = motion.isOff)
        content()
        if (torchFracState.value > 0.005f) {
            ClaudeAmberTorchOverlay(tokens = tokens, torchFracState = torchFracState)
        }
        ClaudeInkWashIrisOverlay(
            tokens = tokens,
            themeSwitchCounter = themeSwitchCounter,
            irisChipWindowCenter = irisChipWindowCenter,
            rootOriginInWindow = rootOriginInWindow,
        )
    }
}

@Composable
private fun ClaudeSunbeamDustAmbientLayer(
    tokens: ClaudeAtelierTokens,
    motionOff: Boolean,
) {
    val phaseState: State<Float> = if (motionOff) {
        remember { mutableFloatStateOf(0.25f) }
    } else {
        val inf = rememberInfiniteTransition(label = "claude_sunbeam_dust")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 26_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "sunbeam_phase",
        )
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val phase = phaseState.value
        val twoPi = (PI * 2.0).toFloat()
        val beamCx = size.width * (0.26f + 0.48f * (0.5f + 0.5f * sin(phase * twoPi)))
        val beamCy = size.height * (0.10f + 0.07f * cos(phase * twoPi))
        val beamRadius = (size.width * 0.85f).coerceAtLeast(1f)
        val sunColor = if (tokens.isDark) {
            tokens.terracotta.copy(alpha = 0.075f)
        } else {
            Color(0xFFFFD8A6).copy(alpha = 0.16f)
        }
        val warmHalo = tokens.terracotta.copy(alpha = if (tokens.isDark) 0.03f else 0.045f)

        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(sunColor, warmHalo, Color.Transparent),
                center = Offset(beamCx, beamCy),
                radius = beamRadius,
            ),
        )

        if (motionOff) return@Canvas

        for (i in 0 until 12) {
            val seed = (i * 0.6180339f) % 1f
            val baseX = ((i * 73 + 29) % 100) / 100f
            val baseY = 0.05f + (((i * 41 + 17) % 100) / 100f) * 0.37f
            val driftAngle = phase * twoPi + seed * twoPi
            val mx = size.width * (baseX + 0.045f * sin(driftAngle))
            val my = size.height * (baseY + 0.028f * cos(driftAngle * 0.8f + i))
            val breath = 0.5f + 0.5f * sin(driftAngle * 2f + i * 1.1f)
            val moteAlpha = if (tokens.isDark) 0.06f + 0.12f * breath else 0.08f + 0.13f * breath
            val moteColor = if (i % 3 == 0) tokens.terracotta else tokens.ink
            val moteRadius = (1.1f + (i % 3) * 0.45f).dp.toPx()
            drawCircle(
                color = moteColor.copy(alpha = moteAlpha),
                radius = moteRadius,
                center = Offset(mx, my),
            )
        }
    }
}

@Composable
private fun ClaudeInkWashIrisOverlay(
    tokens: ClaudeAtelierTokens,
    themeSwitchCounter: Int,
    irisChipWindowCenter: Offset,
    rootOriginInWindow: Offset,
) {
    val motion = LocalMotionConfig.current
    val irisProgress = remember { Animatable(0f) }

    LaunchedEffect(themeSwitchCounter) {
        if (themeSwitchCounter > 0 && !motion.isOff) {
            irisProgress.snapTo(0f)
            irisProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = motion.scaledMs(480), easing = CalmSharpEasing),
            )
        } else {
            irisProgress.snapTo(0f)
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val p = irisProgress.value
        if (p <= 0.001f || p >= 0.999f) return@Canvas

        val origin = if (irisChipWindowCenter != Offset.Zero) {
            irisChipWindowCenter - rootOriginInWindow
        } else {
            Offset(size.width * 0.52f, 52.dp.toPx())
        }
        val maxR = hypot(size.width, size.height).coerceAtLeast(1f)
        val eased = easeOutAtelierCubic(p)
        val radius = maxR * eased
        val fade = (1f - p).coerceIn(0f, 1f)

        drawCircle(
            color = tokens.terracotta.copy(alpha = fade * 0.24f),
            radius = radius,
            center = origin,
            style = Stroke(width = (34.dp.toPx() * (1f - p * 0.62f)).coerceAtLeast(2.dp.toPx())),
        )
        drawCircle(
            color = tokens.card.copy(alpha = fade * 0.34f),
            radius = (radius * 0.92f).coerceAtLeast(1f),
            center = origin,
            style = Stroke(width = 2.dp.toPx()),
        )
    }
}

@Composable
private fun ClaudeAmberTorchOverlay(
    tokens: ClaudeAtelierTokens,
    torchFracState: State<Float>,
) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = torchFracState.value },
    ) {
        val frac = torchFracState.value
        val beamRadius = (size.height * 0.64f).coerceAtLeast(1f)
        val beamColors = if (tokens.isDark) {
            listOf(
                Color(0xFFFFE5C2).copy(alpha = 0.36f),
                tokens.terracotta.copy(alpha = 0.14f),
                Color.Transparent,
            )
        } else {
            listOf(
                tokens.terracotta.copy(alpha = 0.24f),
                Color(0xFFFFD8A8).copy(alpha = 0.14f),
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
        val barWidth = 156.dp.toPx() * (0.45f + 0.55f * frac)
        drawLine(
            color = tokens.terracotta.copy(alpha = 0.38f),
            start = Offset((size.width - barWidth * 1.15f) * 0.5f, 2.dp.toPx()),
            end = Offset((size.width + barWidth * 1.15f) * 0.5f, 2.dp.toPx()),
            strokeWidth = 10.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawLine(
            color = if (tokens.isDark) Color(0xFFFFF4E3) else tokens.terracotta,
            start = Offset((size.width - barWidth) * 0.5f, 1.5.dp.toPx()),
            end = Offset((size.width + barWidth) * 0.5f, 1.5.dp.toPx()),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun ClaudeBookFolioHeader(
    tokens: ClaudeAtelierTokens,
    now: LocalDateTime,
    clockFace: Int,
    themeSwitchCounter: Int,
    clockTapCounter: Int,
    unreadCount: Int,
    compactMode: Boolean,
    artifactExpanded: Boolean,
    activeTab: AtelierArtifactTab,
    mediaDismissed: Boolean,
    bundle: ExperienceBundle,
    onChipPositioned: (Offset) -> Unit,
    onToggleFolioTheme: () -> Unit,
    onCycleClockFace: () -> Unit,
    onToggleArtifact: () -> Unit,
    onSelectArtifactTab: (AtelierArtifactTab) -> Unit,
    onDismissMedia: () -> Unit,
    onOpenMediaApp: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val motion = LocalMotionConfig.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 22.dp,
                end = 22.dp,
                top = if (compactMode) 4.dp else 10.dp,
            ),
    ) {
        ClaudeFolioTopBar(
            tokens = tokens,
            now = now,
            unreadCount = unreadCount,
            themeSwitchCounter = themeSwitchCounter,
            clockTapCounter = clockTapCounter,
            onChipPositioned = onChipPositioned,
            onToggleFolioTheme = {
                if (motion.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onToggleFolioTheme()
            },
            onOpenNotifications = bundle.onOpenNotificationCenter,
            onOpenSettings = bundle.callbacks.onOpenSettings,
        )

        if (!compactMode) {
            Spacer(modifier = Modifier.height(10.dp))

            ClaudeLiterarySerifClock(
                tokens = tokens,
                now = now,
                clockFace = clockFace,
                clockTapCounter = clockTapCounter,
                clockScale = bundle.config.clockScale,
                onCycleFace = {
                    if (motion.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCycleClockFace()
                },
            )

            Spacer(modifier = Modifier.height(12.dp))

            ClaudeArtifactTelemetryCard(
                tokens = tokens,
                now = now,
                weather = bundle.weather,
                batteryFleet = bundle.batteryFleet,
                expanded = artifactExpanded,
                activeTab = activeTab,
                onToggle = {
                    if (motion.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleArtifact()
                },
                onSelectTab = onSelectArtifactTab,
            )

            ClaudeAudioManuscriptStrip(
                tokens = tokens,
                media = bundle.activeMedia,
                visible = bundle.activeMedia != null && !mediaDismissed,
                onOpenApp = onOpenMediaApp,
                onPlayPause = bundle.callbacks.onMediaPlayPause,
                onNext = bundle.callbacks.onMediaNext,
                onDismiss = onDismissMedia,
            )
        }
    }
}

@Composable
private fun ClaudeFolioTopBar(
    tokens: ClaudeAtelierTokens,
    now: LocalDateTime,
    unreadCount: Int,
    themeSwitchCounter: Int,
    clockTapCounter: Int,
    onChipPositioned: (Offset) -> Unit,
    onToggleFolioTheme: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val motion = LocalMotionConfig.current
    val starburstRotState: State<Float> = if (motion.isOff) {
        remember { mutableFloatStateOf(0f) }
    } else {
        val inf = rememberInfiniteTransition(label = "claude_starburst_rot")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 28_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "starburst_deg",
        )
    }

    val starburstBurst = remember { Animatable(0f) }
    var prevThemeCount by remember { mutableIntStateOf(themeSwitchCounter) }
    var prevClockCount by remember { mutableIntStateOf(clockTapCounter) }

    LaunchedEffect(themeSwitchCounter, clockTapCounter) {
        val dTheme = (themeSwitchCounter - prevThemeCount).coerceAtLeast(0)
        val dClock = (clockTapCounter - prevClockCount).coerceAtLeast(0)
        prevThemeCount = themeSwitchCounter
        prevClockCount = clockTapCounter
        val delta = dTheme * 180f + dClock * 120f
        if (delta > 0f && !motion.isOff) {
            starburstBurst.animateTo(
                targetValue = starburstBurst.targetValue + delta,
                animationSpec = spring(dampingRatio = 0.68f, stiffness = 320f),
            )
        }
    }

    val greeting = remember(now.hour) {
        when (now.hour) {
            in 5..12 -> "BUENOS DÍAS"
            in 13..19 -> "BUENAS TARDES"
            else -> "BUENAS NOCHES"
        }
    }
    val dateLabel = remember(now.dayOfWeek, now.dayOfMonth, now.monthValue) {
        formatAtelierSpanishDate(now)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Canvas(modifier = Modifier.size(18.dp)) {
                drawClaudeStarburstSymbol(
                    center = Offset(size.width * 0.5f, size.height * 0.5f),
                    radius = size.minDimension * 0.48f,
                    color = tokens.terracotta,
                    rotationDeg = starburstRotState.value + starburstBurst.value,
                )
            }
            Text(
                text = greeting,
                color = tokens.inkSecondary,
                fontFamily = IbmPlexMonoFontFamily,
                fontSize = 9.5.sp,
                letterSpacing = 0.9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            ClaudeFolioThemeChip(
                tokens = tokens,
                onPositioned = onChipPositioned,
                onClick = onToggleFolioTheme,
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = dateLabel,
                color = tokens.inkSecondary,
                fontFamily = IbmPlexMonoFontFamily,
                fontSize = 9.5.sp,
                letterSpacing = 0.6.sp,
                maxLines = 1,
                style = TextStyle(fontFeatureSettings = ATELIER_TABULAR),
            )
            if (unreadCount > 0) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(tokens.terracotta)
                        .clickable(onClick = onOpenNotifications)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = unreadCount.toString(),
                        color = Color.White,
                        fontFamily = IbmPlexMonoFontFamily,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        style = TextStyle(fontFeatureSettings = ATELIER_TABULAR),
                    )
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(tokens.sandPill)
                    .border(1.dp, tokens.border, RoundedCornerShape(999.dp))
                    .clickable(onClick = onOpenSettings)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "AJUSTES",
                    color = tokens.ink,
                    fontFamily = IbmPlexMonoFontFamily,
                    fontSize = 8.5.sp,
                    letterSpacing = 0.8.sp,
                )
            }
        }
    }
}

@Composable
private fun ClaudeFolioThemeChip(
    tokens: ClaudeAtelierTokens,
    onPositioned: (Offset) -> Unit,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(999.dp)
    Row(
        modifier = Modifier
            .onGloballyPositioned { coords ->
                onPositioned(coords.boundsInWindow().center)
            }
            .clip(shape)
            .background(tokens.sandPill, shape)
            .border(1.dp, tokens.border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Canvas(modifier = Modifier.size(9.dp)) {
            val c = Offset(size.width * 0.5f, size.height * 0.5f)
            if (tokens.isDark) {
                drawCircle(tokens.terracotta, radius = size.minDimension * 0.44f, center = c)
                drawCircle(
                    tokens.sandPill,
                    radius = size.minDimension * 0.32f,
                    center = Offset(c.x + size.width * 0.2f, c.y - size.height * 0.14f),
                )
            } else {
                drawCircle(tokens.terracotta, radius = size.minDimension * 0.36f, center = c)
            }
        }
        Text(
            text = if (tokens.isDark) "NOCTURNO" else "PAPIRO",
            color = tokens.inkSecondary,
            fontFamily = IbmPlexMonoFontFamily,
            fontSize = 8.5.sp,
            letterSpacing = 0.7.sp,
        )
    }
}

@Composable
private fun ClaudeLiterarySerifClock(
    tokens: ClaudeAtelierTokens,
    now: LocalDateTime,
    clockFace: Int,
    clockTapCounter: Int,
    clockScale: Float,
    onCycleFace: () -> Unit,
) {
    val motion = LocalMotionConfig.current
    val scale = clockScale.coerceIn(0.85f, 1.15f)
    val heroSize = (62f * scale).sp
    val hh = remember(now.hour) { String.format(AtelierLocaleEs, "%02d", now.hour) }
    val mm = remember(now.minute) { String.format(AtelierLocaleEs, "%02d", now.minute) }
    val ss = remember(now.second) { String.format(AtelierLocaleEs, "%02d", now.second) }

    val clockPulse = remember { Animatable(1f) }
    val inlineStarburstRot = remember { Animatable(15f) }
    LaunchedEffect(clockTapCounter) {
        if (clockTapCounter > 0 && !motion.isOff) {
            coroutineScope {
                launch {
                    clockPulse.snapTo(0.955f)
                    clockPulse.animateTo(1f, spring(dampingRatio = 0.56f, stiffness = 420f))
                }
                launch {
                    inlineStarburstRot.animateTo(
                        targetValue = inlineStarburstRot.targetValue + 180f,
                        animationSpec = spring(dampingRatio = 0.68f, stiffness = 320f),
                    )
                }
            }
        }
    }

    AnimatedContent(
        targetState = clockFace,
        transitionSpec = {
            if (motion.isOff) {
                EnterTransition.None togetherWith ExitTransition.None
            } else {
                (fadeIn(tween(motion.scaledMs(220), easing = CalmSharpEasing)) +
                    slideInVertically(tween(motion.scaledMs(240), easing = CalmSharpEasing)) { it / 6 }) togetherWith
                    fadeOut(tween(motion.scaledMs(140), easing = AtelierExitEasing))
            }
        },
        label = "claude_clock_face",
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = clockPulse.value
                scaleY = clockPulse.value
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onCycleFace,
            ),
    ) { face ->
        when (face) {
            1 -> Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ClaudeClockPair(digits = hh, color = tokens.ink, fontSize = heroSize, motionOff = motion.isOff)
                Canvas(modifier = Modifier.size(18.dp)) {
                    drawClaudeStarburstSymbol(
                        center = Offset(size.width * 0.5f, size.height * 0.5f),
                        radius = size.minDimension * 0.48f,
                        color = tokens.terracotta,
                        rotationDeg = inlineStarburstRot.value,
                    )
                }
                ClaudeClockPair(digits = mm, color = tokens.ink, fontSize = heroSize, motionOff = motion.isOff)
            }

            2 -> Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ClaudeClockPair(digits = hh, color = tokens.ink, fontSize = heroSize, motionOff = motion.isOff)
                    ClaudeClockColon(color = tokens.ink, fontSize = heroSize)
                    ClaudeClockPair(digits = mm, color = tokens.ink, fontSize = heroSize, motionOff = motion.isOff)
                }
                Text(
                    text = ":$ss",
                    color = tokens.terracotta,
                    fontFamily = IbmPlexMonoFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = (20f * scale).sp,
                    style = TextStyle(fontFeatureSettings = ATELIER_TABULAR),
                    modifier = Modifier.padding(bottom = 10.dp),
                )
            }

            else -> Row(verticalAlignment = Alignment.CenterVertically) {
                ClaudeClockPair(digits = hh, color = tokens.ink, fontSize = heroSize, motionOff = motion.isOff)
                ClaudeClockColon(color = tokens.ink, fontSize = heroSize)
                ClaudeClockPair(digits = mm, color = tokens.ink, fontSize = heroSize, motionOff = motion.isOff)
            }
        }
    }
}

@Composable
private fun ClaudeClockPair(
    digits: String,
    color: Color,
    fontSize: TextUnit,
    motionOff: Boolean,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        ClaudeFlapDigit(digit = digits[0], color = color, fontSize = fontSize, motionOff = motionOff)
        ClaudeFlapDigit(digit = digits[1], color = color, fontSize = fontSize, motionOff = motionOff)
    }
}

@Composable
private fun ClaudeClockColon(
    color: Color,
    fontSize: TextUnit,
) {
    Text(
        text = ":",
        color = color,
        fontFamily = NewsreaderFontFamily,
        fontWeight = FontWeight.Light,
        fontSize = fontSize,
        letterSpacing = (-1.5).sp,
    )
}

@Composable
private fun ClaudeFlapDigit(
    digit: Char,
    color: Color,
    fontSize: TextUnit,
    motionOff: Boolean,
) {
    val motion = LocalMotionConfig.current
    AnimatedContent(
        targetState = digit,
        transitionSpec = {
            if (motionOff) {
                EnterTransition.None togetherWith ExitTransition.None
            } else {
                (slideInVertically(tween(motion.scaledMs(260), easing = CalmSharpEasing)) { it / 2 } +
                    fadeIn(tween(motion.scaledMs(220), easing = CalmSharpEasing))) togetherWith
                    (slideOutVertically(tween(motion.scaledMs(180), easing = AtelierExitEasing)) { -it / 2 } +
                        fadeOut(tween(motion.scaledMs(140))))
            }
        },
        label = "claude_flap_digit",
    ) { ch ->
        Text(
            text = ch.toString(),
            color = color,
            fontFamily = NewsreaderFontFamily,
            fontWeight = FontWeight.Light,
            fontSize = fontSize,
            letterSpacing = (-1.5).sp,
            style = TextStyle(fontFeatureSettings = ATELIER_TABULAR),
        )
    }
}

/**
 * Claude Artifact Card Unified Telemetry Folio (22dp outer / 10dp pad / 12dp inner).
 */
@Composable
private fun ClaudeArtifactTelemetryCard(
    tokens: ClaudeAtelierTokens,
    now: LocalDateTime,
    weather: WeatherState,
    batteryFleet: BatteryFleetState,
    expanded: Boolean,
    activeTab: AtelierArtifactTab,
    onToggle: () -> Unit,
    onSelectTab: (AtelierArtifactTab) -> Unit,
) {
    val motion = LocalMotionConfig.current
    val outerShape = RoundedCornerShape(22.dp)
    val innerShape = RoundedCornerShape(12.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(outerShape)
            .background(tokens.card, outerShape)
            .border(1.dp, tokens.border, outerShape)
            .padding(10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(innerShape)
                .clickable(onClick = onToggle)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "${weather.tempC}°",
                        color = tokens.ink,
                        fontFamily = NewsreaderFontFamily,
                        fontWeight = FontWeight.Light,
                        fontSize = 26.sp,
                        style = TextStyle(fontFeatureSettings = ATELIER_TABULAR),
                    )
                    Text(
                        text = formatConditionSpanish(weather.conditionLabel),
                        color = tokens.inkSecondary,
                        fontFamily = InstrumentSansFontFamily,
                        fontSize = 12.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(bottom = 3.dp),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .padding(horizontal = 10.dp)
                    .width(1.dp)
                    .height(28.dp)
                    .background(tokens.border),
            )

            Column(modifier = Modifier.weight(1f)) {
                val primaryBt = batteryFleet.devices.firstOrNull()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Text(
                        text = "${batteryFleet.phonePct}%",
                        color = tokens.ink,
                        fontFamily = NewsreaderFontFamily,
                        fontWeight = FontWeight.Light,
                        fontSize = 26.sp,
                        style = TextStyle(fontFeatureSettings = ATELIER_TABULAR),
                    )
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = primaryBt?.let { "${it.name.take(10)} ${it.batteryPct}%" } ?: batteryFleet.estimatedHoursText,
                            color = tokens.inkSecondary,
                            fontFamily = IbmPlexMonoFontFamily,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(fontFeatureSettings = ATELIER_TABULAR),
                        )
                        Text(
                            text = if (expanded) "CERRAR −" else "ARTEFACTO +",
                            color = tokens.terracotta,
                            fontFamily = IbmPlexMonoFontFamily,
                            fontSize = 9.sp,
                            letterSpacing = 0.7.sp,
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(motion.scaledMs(280), easing = CalmSharpEasing)) +
                fadeIn(tween(motion.scaledMs(200), easing = CalmSharpEasing)),
            exit = shrinkVertically(tween(motion.scaledMs(180), easing = AtelierExitEasing)) +
                fadeOut(tween(motion.scaledMs(130), easing = AtelierExitEasing)),
        ) {
            ClaudeArtifactExpandedSheet(
                tokens = tokens,
                now = now,
                weather = weather,
                batteryFleet = batteryFleet,
                activeTab = activeTab,
                onSelectTab = onSelectTab,
            )
        }
    }
}

@Composable
private fun ClaudeArtifactExpandedSheet(
    tokens: ClaudeAtelierTokens,
    now: LocalDateTime,
    weather: WeatherState,
    batteryFleet: BatteryFleetState,
    activeTab: AtelierArtifactTab,
    onSelectTab: (AtelierArtifactTab) -> Unit,
) {
    val motion = LocalMotionConfig.current
    val innerShape = RoundedCornerShape(12.dp)
    val revealProgress = remember { Animatable(0f) }

    LaunchedEffect(activeTab, motion.isOff) {
        if (motion.isOff) {
            revealProgress.snapTo(1f)
        } else {
            revealProgress.snapTo(0f)
            revealProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = motion.scaledMs(540), easing = CalmSharpEasing),
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        HorizontalDivider(thickness = 1.dp, color = tokens.border)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(innerShape)
                .background(tokens.sandPill, innerShape)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            listOf(
                AtelierArtifactTab.CLIMA to "Clima",
                AtelierArtifactTab.ENERGIA to "Energía",
            ).forEach { (tab, label) ->
                val selected = activeTab == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (selected) tokens.card else Color.Transparent)
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        color = if (selected) tokens.ink else tokens.inkSecondary,
                        fontFamily = InstrumentSansFontFamily,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
            }
        }

        if (activeTab == AtelierArtifactTab.CLIMA) {
            ClaudeWeatherArtifactBody(
                tokens = tokens,
                now = now,
                weather = weather,
                revealState = revealProgress.asState(),
            )
        } else {
            ClaudeEnergyArtifactBody(
                tokens = tokens,
                batteryFleet = batteryFleet,
                revealState = revealProgress.asState(),
            )
        }
    }
}

@Composable
private fun ClaudeWeatherArtifactBody(
    tokens: ClaudeAtelierTokens,
    now: LocalDateTime,
    weather: WeatherState,
    revealState: State<Float>,
) {
    val hourly = remember(weather.hourly, now.hour) {
        buildAtelierSevenHourSeries(weather, now.hour)
    }
    val feelsLike = remember(weather.tempC, weather.humidityPct, weather.windKmh) {
        computeAtelierFeelsLike(weather.tempC, weather.humidityPct, weather.windKmh)
    }
    val counterEase = easeOutAtelierCubic(((revealState.value - 0.15f) / 0.60f).coerceIn(0f, 1f))
    val feelsDisplay = (feelsLike * counterEase).roundToInt()
    val humidDisplay = (weather.humidityPct * counterEase).roundToInt()
    val windDisplay = (weather.windKmh * counterEase).roundToInt()

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ClaudeSevenHourSplineChart(tokens = tokens, points = hourly, revealState = revealState)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ClaudeFolioMetricCell(
                label = "SENSACIÓN",
                value = "${feelsDisplay}°",
                tokens = tokens,
                revealState = revealState,
                staggerOffset = 0.10f,
                modifier = Modifier.weight(1f),
            )
            ClaudeFolioMetricCell(
                label = "HUMEDAD",
                value = "${humidDisplay}%",
                tokens = tokens,
                revealState = revealState,
                staggerOffset = 0.16f,
                modifier = Modifier.weight(1f),
            )
            ClaudeFolioMetricCell(
                label = "VIENTO",
                value = "$windDisplay km/h",
                tokens = tokens,
                revealState = revealState,
                staggerOffset = 0.22f,
                modifier = Modifier.weight(1f),
            )
        }

        Text(
            text = buildAtelierLiteraryWeatherNote(weather),
            color = tokens.inkSecondary,
            fontFamily = NewsreaderFontFamily,
            fontStyle = FontStyle.Italic,
            fontSize = 12.5.sp,
            lineHeight = 17.sp,
            modifier = Modifier
                .padding(horizontal = 4.dp, vertical = 2.dp)
                .graphicsLayer {
                    val noteT = ((revealState.value - 0.52f) / 0.48f).coerceIn(0f, 1f)
                    val noteEase = easeOutAtelierCubic(noteT)
                    alpha = noteEase
                    translationY = (1f - noteEase) * 8.dp.toPx()
                },
        )
    }
}

@Composable
private fun ClaudeSevenHourSplineChart(
    tokens: ClaudeAtelierTokens,
    points: List<HourlyForecastPoint>,
    revealState: State<Float>,
) {
    val minT = remember(points) { (points.minOfOrNull { it.tempC } ?: 15) - 1 }
    val maxT = remember(points) { (points.maxOfOrNull { it.tempC } ?: 28) + 1 }
    val span = (maxT - minT).coerceAtLeast(3).toFloat()
    val pathMeasure = remember { PathMeasure() }
    val fullLinePath = remember { Path() }
    val partialLinePath = remember { Path() }
    val fullFillPath = remember { Path() }

    val counterEase = easeOutAtelierCubic(((revealState.value - 0.12f) / 0.58f).coerceIn(0f, 1f))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(tokens.sandPill.copy(alpha = 0.52f))
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            points.forEach { pt ->
                val shownTemp = (pt.tempC * counterEase).roundToInt()
                Text(
                    text = "${shownTemp}°",
                    color = tokens.ink,
                    fontFamily = IbmPlexMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    style = TextStyle(fontFeatureSettings = ATELIER_TABULAR),
                )
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(vertical = 6.dp),
        ) {
            if (points.size < 2) return@Canvas
            val p = revealState.value
            val splineFrac = CalmSharpEasing.transform((p / 0.58f).coerceIn(0f, 1f))
            val padX = 8.dp.toPx()
            val w = (size.width - padX * 2f).coerceAtLeast(1f)
            val h = size.height.coerceAtLeast(1f)
            val coords = points.mapIndexed { idx, pt ->
                val x = padX + w * (idx.toFloat() / (points.size - 1))
                val normY = ((pt.tempC - minT) / span).coerceIn(0f, 1f)
                Offset(x, h * (0.86f - normY * 0.72f))
            }

            fullLinePath.reset()
            fullLinePath.moveTo(coords.first().x, coords.first().y)
            for (i in 0 until coords.lastIndex) {
                val p0 = coords[i]
                val p1 = coords[i + 1]
                val midX = (p0.x + p1.x) * 0.5f
                fullLinePath.cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
            }

            fullFillPath.reset()
            fullFillPath.addPath(fullLinePath)
            fullFillPath.lineTo(coords.last().x, h)
            fullFillPath.lineTo(coords.first().x, h)
            fullFillPath.close()

            val revealRight = coords.first().x + (coords.last().x - coords.first().x) * splineFrac
            clipRect(left = 0f, top = 0f, right = revealRight, bottom = h) {
                drawPath(
                    path = fullFillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(tokens.terracotta.copy(alpha = 0.24f), Color.Transparent),
                    ),
                )
            }

            pathMeasure.setPath(fullLinePath, false)
            partialLinePath.reset()
            val drawLen = pathMeasure.length * splineFrac
            if (drawLen > 0.5f) {
                pathMeasure.getSegment(0f, drawLen, partialLinePath, true)
                drawPath(
                    path = partialLinePath,
                    color = tokens.terracotta,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }

            coords.forEachIndexed { idx, c ->
                val nodeStart = 0.14f + idx * 0.08f
                val nodeT = ((p - nodeStart) / 0.20f).coerceIn(0f, 1f)
                if (nodeT > 0.01f) {
                    val popScale = overshootPop(nodeT)
                    val baseR = if (idx == 0) 4.dp.toPx() else 2.8.dp.toPx()
                    val r = baseR * popScale
                    drawCircle(tokens.card, radius = r + 1.5.dp.toPx(), center = c)
                    drawCircle(tokens.terracotta, radius = r, center = c)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            points.forEachIndexed { idx, pt ->
                Text(
                    text = pt.hourLabel,
                    color = if (idx == 0) tokens.terracotta else tokens.inkTertiary,
                    fontFamily = IbmPlexMonoFontFamily,
                    fontSize = 9.sp,
                    style = TextStyle(fontFeatureSettings = ATELIER_TABULAR),
                )
            }
        }
    }
}

@Composable
private fun ClaudeFolioMetricCell(
    label: String,
    value: String,
    tokens: ClaudeAtelierTokens,
    revealState: State<Float>,
    staggerOffset: Float,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .graphicsLayer {
                val cellT = ((revealState.value - staggerOffset) / 0.40f).coerceIn(0f, 1f)
                val eased = easeOutAtelierCubic(cellT)
                alpha = eased
                translationY = (1f - eased) * 6.dp.toPx()
            }
            .clip(RoundedCornerShape(12.dp))
            .background(tokens.sandPill.copy(alpha = 0.65f))
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            color = tokens.inkTertiary,
            fontFamily = IbmPlexMonoFontFamily,
            fontSize = 8.5.sp,
            letterSpacing = 0.8.sp,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            color = tokens.ink,
            fontFamily = NewsreaderFontFamily,
            fontSize = 15.5.sp,
            style = TextStyle(fontFeatureSettings = ATELIER_TABULAR),
        )
    }
}

@Composable
private fun ClaudeEnergyArtifactBody(
    tokens: ClaudeAtelierTokens,
    batteryFleet: BatteryFleetState,
    revealState: State<Float>,
) {
    val counterEase = easeOutAtelierCubic(((revealState.value - 0.10f) / 0.65f).coerceIn(0f, 1f))
    val phonePctShown = (batteryFleet.phonePct * counterEase).roundToInt().coerceIn(0, 100)
    val barFrac = ((batteryFleet.phonePct.coerceIn(0, 100)) / 100f) * counterEase
    val formattedTemp = remember(batteryFleet.tempC) {
        String.format(AtelierLocaleEs, "%.1f °C", batteryFleet.tempC)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(tokens.sandPill.copy(alpha = 0.55f))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (batteryFleet.isCharging) "TELÉFONO · CARGANDO" else "TELÉFONO · AUTONOMÍA",
                color = tokens.inkSecondary,
                fontFamily = IbmPlexMonoFontFamily,
                fontSize = 9.5.sp,
                letterSpacing = 0.8.sp,
            )
            Text(
                text = "$phonePctShown% · $formattedTemp · ${batteryFleet.estimatedHoursText}",
                color = tokens.ink,
                fontFamily = IbmPlexMonoFontFamily,
                fontSize = 9.5.sp,
                style = TextStyle(fontFeatureSettings = ATELIER_TABULAR),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(tokens.border),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(barFrac.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(999.dp))
                    .background(tokens.terracotta),
            )
        }

        if (batteryFleet.devices.isNotEmpty()) {
            HorizontalDivider(thickness = 1.dp, color = tokens.border)
            batteryFleet.devices.take(3).forEachIndexed { idx, device ->
                ClaudeBtDeviceBarRow(
                    device = device,
                    tokens = tokens,
                    revealState = revealState,
                    staggerIndex = idx,
                )
            }
        } else {
            Text(
                text = "Sin periféricos Bluetooth con nivel de batería reportado.",
                color = tokens.inkTertiary,
                fontFamily = NewsreaderFontFamily,
                fontStyle = FontStyle.Italic,
                fontSize = 12.sp,
                modifier = Modifier.graphicsLayer {
                    val t = ((revealState.value - 0.45f) / 0.55f).coerceIn(0f, 1f)
                    alpha = easeOutAtelierCubic(t)
                },
            )
        }
    }
}

@Composable
private fun ClaudeBtDeviceBarRow(
    device: BtDeviceBattery,
    tokens: ClaudeAtelierTokens,
    revealState: State<Float>,
    staggerIndex: Int,
) {
    val segments = 10
    val rowT = easeOutAtelierCubic(((revealState.value - (0.28f + staggerIndex * 0.12f)) / 0.45f).coerceIn(0f, 1f))
    val filledSegments = ((device.batteryPct / 100f) * segments * rowT).roundToInt().coerceIn(0, segments)
    val pctShown = (device.batteryPct * rowT).roundToInt()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = (0.35f + 0.65f * rowT) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = device.name.take(14),
            color = tokens.ink,
            fontFamily = InstrumentSansFontFamily,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            repeat(segments) { idx ->
                Box(
                    modifier = Modifier
                        .width(7.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (idx < filledSegments) tokens.terracotta else tokens.border),
                )
            }
        }
        Text(
            text = "$pctShown%",
            color = tokens.inkSecondary,
            fontFamily = IbmPlexMonoFontFamily,
            fontSize = 9.5.sp,
            style = TextStyle(fontFeatureSettings = ATELIER_TABULAR),
        )
    }
}

/**
 * 0.dp Conditional Audio Manuscript Strip when media is active.
 */
@Composable
private fun ClaudeAudioManuscriptStrip(
    tokens: ClaudeAtelierTokens,
    media: ActiveMediaState?,
    visible: Boolean,
    onOpenApp: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onDismiss: () -> Unit,
) {
    val motion = LocalMotionConfig.current

    AnimatedVisibility(
        visible = visible && media != null,
        enter = expandVertically(tween(motion.scaledMs(240), easing = CalmSharpEasing)) + fadeIn(tween(180)),
        exit = shrinkVertically(tween(motion.scaledMs(180), easing = AtelierExitEasing)) + fadeOut(tween(120)),
    ) {
        val active = media ?: return@AnimatedVisibility
        val vinylRotState: State<Float> = if (active.isPlaying && !motion.isOff) {
            val inf = rememberInfiniteTransition(label = "claude_vinyl_spin")
            inf.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
                label = "vinyl_deg",
            )
        } else {
            remember { mutableFloatStateOf(0f) }
        }

        val stripShape = RoundedCornerShape(16.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .clip(stripShape)
                .background(tokens.card, stripShape)
                .border(1.dp, tokens.border, stripShape)
                .clickable(onClick = onOpenApp)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Canvas(
                modifier = Modifier
                    .size(34.dp)
                    .graphicsLayer { rotationZ = vinylRotState.value },
            ) {
                val c = Offset(size.width * 0.5f, size.height * 0.5f)
                val r = size.minDimension * 0.48f
                drawCircle(Color(0xFF1F1D1B), radius = r, center = c)
                drawCircle(Color(0xFF3A3632), radius = r * 0.72f, center = c, style = Stroke(0.8.dp.toPx()))
                drawCircle(tokens.terracotta, radius = r * 0.38f, center = c)
                drawCircle(tokens.card, radius = r * 0.12f, center = c)
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = active.title,
                    color = tokens.ink,
                    fontFamily = NewsreaderFontFamily,
                    fontStyle = FontStyle.Italic,
                    fontSize = 14.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (active.artist.isNotBlank()) {
                    Text(
                        text = active.artist,
                        color = tokens.inkSecondary,
                        fontFamily = InstrumentSansFontFamily,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Text(
                text = if (active.isPlaying) "PAUSA" else "REPRO",
                color = tokens.terracotta,
                fontFamily = IbmPlexMonoFontFamily,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(tokens.terracottaSoft)
                    .clickable(onClick = onPlayPause)
                    .padding(horizontal = 9.dp, vertical = 5.dp),
            )

            Text(
                text = "SIG ›",
                color = tokens.inkSecondary,
                fontFamily = IbmPlexMonoFontFamily,
                fontSize = 9.5.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(onClick = onNext)
                    .padding(horizontal = 6.dp, vertical = 5.dp),
            )

            if (!active.isPlaying) {
                Text(
                    text = "×",
                    color = tokens.inkTertiary,
                    fontFamily = IbmPlexMonoFontFamily,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 5.dp, vertical = 2.dp),
                )
            }
        }
    }
}

@Composable
private fun ClaudeAtelierMainStage(
    tokens: ClaudeAtelierTokens,
    bundle: ExperienceBundle,
    az: TrueNiagaraAzController,
    directoryApps: List<AppEntry>,
    expandedNotifPkg: String?,
    onToggleNotifDrawer: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val motion = LocalMotionConfig.current
    val leftHanded = bundle.config.leftHanded
    val favAlphaState = animateFloatAsState(
        targetValue = if (az.directoryOpen) 0f else 1f,
        animationSpec = if (motion.isOff) motion.tweenSpec(0) else tween(motion.scaledMs(220), easing = CalmSharpEasing),
        label = "claude_fav_crossfade",
    )

    Box(modifier = modifier) {
        if (favAlphaState.value > 0.01f) {
            ClaudeFavoritesStream(
                tokens = tokens,
                bundle = bundle,
                azOpen = az.directoryOpen,
                expandedNotifPkg = expandedNotifPkg,
                onToggleNotifDrawer = onToggleNotifDrawer,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val a = favAlphaState.value
                        alpha = a
                        translationX = (1f - a) * (if (leftHanded) 20f else -20f)
                    },
            )
        }

        if (az.directoryOpen || favAlphaState.value < 0.99f) {
            ClaudeInPlaceAzDirectory(
                tokens = tokens,
                bundle = bundle,
                az = az,
                directoryApps = directoryApps,
                visibilityFractionState = favAlphaState,
                modifier = Modifier.fillMaxSize(),
            )
        }

        ClaudeVellumFolioLoupe(
            tokens = tokens,
            az = az,
            leftHanded = leftHanded,
        )

        ClaudeCurvedGaussianAzRail(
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
private fun ClaudeFavoritesStream(
    tokens: ClaudeAtelierTokens,
    bundle: ExperienceBundle,
    azOpen: Boolean,
    expandedNotifPkg: String?,
    onToggleNotifDrawer: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val motion = LocalMotionConfig.current
    val leftHanded = bundle.config.leftHanded
    val essentials = remember(bundle.favoriteApps, bundle.allApps) {
        bundle.favoriteApps.ifEmpty { bundle.allApps.take(7) }
    }

    var cascadeTrigger by remember { mutableIntStateOf(0) }
    LaunchedEffect(azOpen) {
        if (!azOpen) cascadeTrigger++
    }

    val scrollTiltTarget = remember { mutableFloatStateOf(0f) }
    var scrollEventTick by remember { mutableIntStateOf(0) }
    LaunchedEffect(scrollEventTick) {
        if (scrollEventTick > 0) {
            delay(85L)
            scrollTiltTarget.floatValue = 0f
        }
    }
    val smoothTiltState = animateFloatAsState(
        targetValue = if (motion.isOff) 0f else scrollTiltTarget.floatValue,
        animationSpec = spring(dampingRatio = 0.76f, stiffness = 260f),
        label = "claude_scroll_tilt",
    )

    val nestedScrollConn = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                val impulse = consumed.y + available.y * 0.45f
                scrollTiltTarget.floatValue = (impulse * 0.06f).coerceIn(-2.5f, 2.5f)
                scrollEventTick++
                return Offset.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                scrollTiltTarget.floatValue = 0f
                return Velocity.Zero
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .nestedScroll(nestedScrollConn)
            .graphicsLayer {
                rotationX = smoothTiltState.value
                cameraDistance = 14f * density
            },
        contentPadding = PaddingValues(
            start = if (leftHanded) 54.dp else 22.dp,
            end = if (leftHanded) 22.dp else 54.dp,
            top = 14.dp,
            bottom = 104.dp,
        ),
        verticalArrangement = Arrangement.Center,
    ) {
        item(key = "atelier_kicker") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(bottom = 6.dp),
            ) {
                Text(
                    text = "ESENCIALES",
                    color = tokens.inkTertiary,
                    fontFamily = IbmPlexMonoFontFamily,
                    fontSize = 9.5.sp,
                    letterSpacing = 1.5.sp,
                )
                Text(
                    text = "· folio diario",
                    color = tokens.inkTertiary,
                    fontFamily = NewsreaderFontFamily,
                    fontStyle = FontStyle.Italic,
                    fontSize = 11.sp,
                )
            }
        }

        itemsIndexed(
            items = essentials,
            key = { _, app -> "claude_fav:${app.packageName}:${app.activityName}" },
        ) { index, app ->
            val appNotifs = bundle.notificationsByPackage[app.packageName].orEmpty()
            val drawerVisible = expandedNotifPkg == app.packageName && appNotifs.isNotEmpty()

            ClaudeFavoriteAppRow(
                app = app,
                index = index,
                cascadeTrigger = cascadeTrigger,
                showIcon = bundle.config.showHomeIcons,
                textScale = bundle.config.appTextScale,
                unreadCount = appNotifs.size,
                tokens = tokens,
                onLaunch = { rect -> bundle.onTriggerLaunch(app, rect) },
                onLongPress = { bundle.onOpenContextMenu(app, true) },
                onToggleNotif = { onToggleNotifDrawer(app.packageName) },
            )

            if (appNotifs.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = if (bundle.config.showHomeIcons) 46.dp else 8.dp),
                ) {
                    SharedInlineNotificationDrawer(
                        visible = drawerVisible,
                        notifications = appNotifs,
                        accentColor = tokens.terracotta,
                        surfaceColor = tokens.card,
                        borderColor = tokens.border,
                        textPrimary = tokens.ink,
                        textSecondary = tokens.inkSecondary,
                        cornerRadiusDp = 14,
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
private fun ClaudeFavoriteAppRow(
    app: AppEntry,
    index: Int,
    cascadeTrigger: Int,
    showIcon: Boolean,
    textScale: Float,
    unreadCount: Int,
    tokens: ClaudeAtelierTokens,
    onLaunch: (Rect?) -> Unit,
    onLongPress: () -> Unit,
    onToggleNotif: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val motion = LocalMotionConfig.current
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()

    val iconPop = remember { Animatable(if (motion.isOff) 1f else 0.82f) }
    val rowSlide = remember { Animatable(if (motion.isOff) 0f else 1f) }
    LaunchedEffect(cascadeTrigger, motion.isOff) {
        if (motion.isOff) {
            iconPop.snapTo(1f)
            rowSlide.snapTo(0f)
        } else {
            iconPop.snapTo(0.82f)
            rowSlide.snapTo(1f)
            delay(index.coerceAtMost(8) * 42L)
            coroutineScope {
                launch {
                    iconPop.animateTo(1f, spring(dampingRatio = 0.64f, stiffness = 420f))
                }
                launch {
                    delay(24L)
                    rowSlide.animateTo(0f, spring(dampingRatio = 0.74f, stiffness = 380f))
                }
            }
        }
    }

    val pressScaleState = animateFloatAsState(
        targetValue = if (isPressed) 0.962f else 1f,
        animationSpec = if (motion.isOff) motion.tweenSpec(0) else spring(dampingRatio = 0.72f, stiffness = 620f),
        label = "claude_fav_press",
    )
    val inkWashState = animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = if (motion.isOff) motion.tweenSpec(0) else tween(motion.scaledMs(180), easing = CalmSharpEasing),
        label = "claude_fav_ink_wash",
    )
    var rowCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .onGloballyPositioned { rowCoords = it }
            .drawBehind {
                val wash = inkWashState.value
                if (wash > 0.01f) {
                    drawRoundRect(
                        color = tokens.terracottaSoft.copy(alpha = tokens.terracottaSoft.alpha * 1.45f * wash),
                        topLeft = Offset.Zero,
                        size = Size(size.width * wash, size.height),
                        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                    )
                }
            }
            .graphicsLayer {
                val s = pressScaleState.value
                scaleX = s
                scaleY = s
                val slideFrac = rowSlide.value
                translationY = slideFrac * 14.dp.toPx()
                alpha = (1f - slideFrac * 0.92f).coerceIn(0f, 1f)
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
                    onClick = {
                        val rect = rowCoords?.takeIf { it.isAttached }?.boundsInWindow()?.let { b ->
                            Rect(b.left.toInt(), b.top.toInt(), b.right.toInt(), b.bottom.toInt())
                        }
                        onLaunch(rect)
                    },
                    onLongClick = {
                        if (motion.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongPress()
                    },
                )
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (showIcon) {
                ClaudeAtelierThemeIcon(
                    app = app,
                    isDark = tokens.isDark,
                    inkColor = tokens.ink,
                    terracotta = tokens.terracotta,
                    size = 36.dp,
                    modifier = Modifier.graphicsLayer {
                        val p = iconPop.value
                        scaleX = p
                        scaleY = p
                    },
                )
            }
            Text(
                text = app.displayLabel,
                color = tokens.ink,
                fontFamily = InstrumentSansFontFamily,
                fontSize = (17.5f * textScale.coerceIn(0.85f, 1.25f)).sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = (-0.2).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (unreadCount > 0) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(tokens.terracotta)
                    .clickable {
                        if (motion.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleNotif()
                    }
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = unreadCount.toString(),
                    color = Color.White,
                    fontFamily = IbmPlexMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    style = TextStyle(fontFeatureSettings = ATELIER_TABULAR),
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ClaudeInPlaceAzDirectory(
    tokens: ClaudeAtelierTokens,
    bundle: ExperienceBundle,
    az: TrueNiagaraAzController,
    directoryApps: List<AppEntry>,
    visibilityFractionState: State<Float>,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val motion = LocalMotionConfig.current
    val leftHanded = bundle.config.leftHanded
    val inlineMath = remember(az.searchQuery) { evaluateMathOrNull(az.searchQuery) }

    Column(
        modifier = modifier
            .padding(
                start = if (leftHanded) 54.dp else 22.dp,
                end = if (leftHanded) 22.dp else 54.dp,
                top = 8.dp,
            )
            .graphicsLayer {
                val v = 1f - visibilityFractionState.value
                alpha = v
                translationX = (1f - v) * (if (leftHanded) -16f else 16f)
            },
    ) {
        ClaudeAzHeader(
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
            contentPadding = PaddingValues(top = 6.dp, bottom = 104.dp),
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { coords -> az.listTopWindowY = coords.positionInWindow().y },
        ) {
            itemsIndexed(
                items = directoryApps,
                key = { _, app -> "claude_az:${app.packageName}:${app.activityName}" },
            ) { index, app ->
                val isFirstOfLetter = index == 0 || directoryApps[index - 1].sortKey != app.sortKey
                val isTargeted = az.isSlideLaunchArmed && az.targetedPackage == app.packageName
                ClaudeAzDirectoryRow(
                    app = app,
                    isFirstOfLetter = isFirstOfLetter,
                    showDivider = isFirstOfLetter && index > 0,
                    isTargeted = isTargeted,
                    showDrawerIcons = bundle.config.showDrawerIcons,
                    textScale = bundle.config.appTextScale,
                    tokens = tokens,
                    onLaunch = { rect ->
                        az.closeDirectory()
                        bundle.onTriggerLaunch(app, rect)
                    },
                    onLongPress = {
                        if (motion.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        bundle.onOpenContextMenu(app, false)
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ClaudeAzDirectoryRow(
    app: AppEntry,
    isFirstOfLetter: Boolean,
    showDivider: Boolean,
    isTargeted: Boolean,
    showDrawerIcons: Boolean,
    textScale: Float,
    tokens: ClaudeAtelierTokens,
    onLaunch: (Rect?) -> Unit,
    onLongPress: () -> Unit,
) {
    var rowCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

    Column(modifier = Modifier.fillMaxWidth()) {
        if (showDivider) {
            HorizontalDivider(thickness = 1.dp, color = tokens.border.copy(alpha = 0.65f))
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .onGloballyPositioned { rowCoords = it }
                .clip(RoundedCornerShape(14.dp))
                .background(if (isTargeted) tokens.terracottaSoft else Color.Transparent)
                .combinedClickable(
                    onClick = {
                        val rect = rowCoords?.takeIf { it.isAttached }?.boundsInWindow()?.let { b ->
                            Rect(b.left.toInt(), b.top.toInt(), b.right.toInt(), b.bottom.toInt())
                        }
                        onLaunch(rect)
                    },
                    onLongClick = onLongPress,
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
                    color = tokens.terracotta,
                    fontFamily = NewsreaderFontFamily,
                    fontStyle = FontStyle.Italic,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.width(24.dp),
                )
                if (showDrawerIcons) {
                    ClaudeAtelierThemeIcon(
                        app = app,
                        isDark = tokens.isDark,
                        inkColor = tokens.ink,
                        terracotta = tokens.terracotta,
                        size = 32.dp,
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(if (isTargeted) 6.dp else 4.dp)
                            .background(if (isTargeted) tokens.terracotta else tokens.inkTertiary, CircleShape),
                    )
                }
                Spacer(modifier = Modifier.width(11.dp))
                Text(
                    text = app.displayLabel,
                    color = tokens.ink,
                    fontFamily = InstrumentSansFontFamily,
                    fontSize = (16.5f * textScale.coerceIn(0.85f, 1.2f)).sp,
                    fontWeight = if (isTargeted) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (isTargeted) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(tokens.terracotta)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "Soltar · Abrir",
                        color = Color.White,
                        fontFamily = IbmPlexMonoFontFamily,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun ClaudeAzHeader(
    tokens: ClaudeAtelierTokens,
    query: String,
    inlineMathResult: String?,
    isAiming: Boolean,
    leftHanded: Boolean,
    onQueryChange: (String) -> Unit,
    onBackHome: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "← Inicio",
                color = tokens.ink,
                fontFamily = NewsreaderFontFamily,
                fontSize = 14.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(tokens.sandPill)
                    .clickable(onClick = onBackHome)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
            Text(
                text = when {
                    isAiming -> "SOLTAR · ABRIR"
                    leftHanded -> "DESLIZA → PARA ABRIR"
                    else -> "DESLIZA ← PARA ABRIR"
                },
                color = if (isAiming) tokens.terracotta else tokens.inkTertiary,
                fontFamily = IbmPlexMonoFontFamily,
                fontSize = 9.5.sp,
                letterSpacing = 0.8.sp,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 8.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(tokens.card)
                .border(1.dp, tokens.border, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = "Buscar aplicación o calcular...",
                        color = tokens.inkTertiary,
                        fontFamily = InstrumentSansFontFamily,
                        fontSize = 13.sp,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = tokens.ink,
                        fontFamily = InstrumentSansFontFamily,
                        fontSize = 13.sp,
                    ),
                    cursorBrush = SolidColor(tokens.terracotta),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (inlineMathResult != null) {
                Text(
                    text = "= $inlineMathResult",
                    color = tokens.terracotta,
                    fontFamily = NewsreaderFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    style = TextStyle(fontFeatureSettings = ATELIER_TABULAR),
                )
            } else if (query.isNotEmpty()) {
                Text(
                    text = "Limpiar ×",
                    color = tokens.inkSecondary,
                    fontFamily = IbmPlexMonoFontFamily,
                    fontSize = 9.5.sp,
                    modifier = Modifier.clickable { onQueryChange("") },
                )
            }
        }
    }
}

@Composable
private fun ClaudeCurvedGaussianAzRail(
    tokens: ClaudeAtelierTokens,
    az: TrueNiagaraAzController,
    directoryApps: List<AppEntry>,
    leftHanded: Boolean,
    hapticsEnabled: Boolean,
    waveIntensity: Float,
    motionOff: Boolean,
    onLaunchApp: (AppEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val intensity = waveIntensity.coerceIn(0.45f, 1.35f)
    val peakDisplacementPx = with(density) {
        val dir = if (leftHanded) 1f else -1f
        44.dp.toPx() * dir * intensity
    }
    val sigmaPx = with(density) { 44.dp.toPx() }
    val scrubbing = az.isScrubbing
    val activeIdx = az.activeLetterIndex
    val dirSign = if (leftHanded) -1f else 1f

    Column(
        modifier = modifier
            .padding(top = 12.dp, bottom = 94.dp)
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
            val isAnchor = letter in ATELIER_RAIL_ANCHORS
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
                            rotationZ = ((dy / sigmaPx) * g * 18f * dirSign * intensity).coerceIn(-18f, 18f)
                            val s = 1f + 0.34f * g
                            scaleX = s
                            scaleY = s
                            alpha = 0.30f + 0.70f * g
                        } else {
                            translationX = 0f
                            rotationZ = 0f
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
                        color = if (isActive) tokens.terracotta else tokens.inkTertiary,
                        fontFamily = if (isActive) NewsreaderFontFamily else IbmPlexMonoFontFamily,
                        fontSize = if (isActive) 11.5.sp else 9.5.sp,
                        fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(2.5.dp)
                            .background(tokens.borderStrong, CircleShape),
                    )
                }
            }
        }
    }
}

@Composable
private fun BoxScope.ClaudeVellumFolioLoupe(
    tokens: ClaudeAtelierTokens,
    az: TrueNiagaraAzController,
    leftHanded: Boolean,
) {
    if (!az.isScrubbing) return
    val motion = LocalMotionConfig.current
    val density = LocalDensity.current
    val inwardShiftPx = with(density) { (if (leftHanded) 12.dp else (-12).dp).toPx() }
    val topOffsetPx = with(density) { 12.dp.toPx() }
    val halfLoupePx = with(density) { 25.dp.toPx() }
    val armed = az.isSlideLaunchArmed

    val loupePop = remember { Animatable(1f) }
    LaunchedEffect(az.activeLetter, az.isScrubbing) {
        if (az.isScrubbing && !motion.isOff) {
            loupePop.snapTo(1.16f)
            loupePop.animateTo(1f, spring(dampingRatio = 0.52f, stiffness = 480f))
        } else {
            loupePop.snapTo(1f)
        }
    }

    Box(
        modifier = Modifier
            .align(if (leftHanded) Alignment.TopStart else Alignment.TopEnd)
            .padding(
                start = if (leftHanded) 78.dp else 0.dp,
                end = if (leftHanded) 0.dp else 78.dp,
            )
            .graphicsLayer {
                val dragY = az.dragYState.floatValue.coerceAtLeast(0f)
                translationY = topOffsetPx + dragY - halfLoupePx
                translationX = if (armed) inwardShiftPx else 0f
                val s = loupePop.value * (if (armed) 1.04f else 1f)
                scaleX = s
                scaleY = s
            }
            .size(50.dp)
            .shadow(elevation = 8.dp, shape = CircleShape, clip = false)
            .clip(CircleShape)
            .background(if (armed) tokens.terracotta else tokens.card)
            .border(1.2.dp, if (armed) tokens.terracotta else tokens.borderStrong, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = az.activeLetter.toString(),
            color = if (armed) Color.White else tokens.terracotta,
            fontFamily = NewsreaderFontFamily,
            fontSize = 26.sp,
            fontWeight = FontWeight.Normal,
        )
    }
}

/**
 * Floating Ergonomic 3-Slot Bottom Pill + Artifact Calculator.
 */
@Composable
private fun BoxScope.ClaudeComposerBottomLayer(
    tokens: ClaudeAtelierTokens,
    bundle: ExperienceBundle,
    az: TrueNiagaraAzController,
    torch: HardwareTorchController,
    calcOpen: Boolean,
    hapticsEnabled: Boolean,
    onToggleCalc: () -> Unit,
    onCloseCalc: () -> Unit,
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
            enter = slideInVertically(tween(motion.scaledMs(280), easing = CalmSharpEasing)) { it / 2 } +
                fadeIn(tween(motion.scaledMs(200))),
            exit = slideOutVertically(tween(motion.scaledMs(180), easing = AtelierExitEasing)) { it / 2 } +
                fadeOut(tween(motion.scaledMs(130))),
        ) {
            ClaudeArtifactCalculatorSheet(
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
            azDirectoryOpen = az.directoryOpen,
            dockSurfaceColor = tokens.card,
            slotElevatedColor = tokens.sandPill,
            borderColor = tokens.border,
            topHighlightColor = if (tokens.isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.72f),
            textPrimary = tokens.ink,
            textSecondary = tokens.inkSecondary,
            accentColor = tokens.terracotta,
            cornerRadiusDp = 30,
            onSelectAiProvider = bundle.callbacks.onSelectAiProvider,
            onSetDockSlot = bundle.callbacks.onSetDockSlot,
            onToggleCalc = onToggleCalc,
            onOpenSearch = { az.directoryOpen = true },
        )
    }
}

@Composable
private fun ClaudeArtifactCalculatorSheet(
    tokens: ClaudeAtelierTokens,
    hapticsEnabled: Boolean,
    onClose: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    var expr by remember { mutableStateOf("") }
    var lastCommitted by remember { mutableStateOf("0") }

    val normalized = remember(expr) { expr.replace('×', '*').replace('÷', '/').replace('−', '-') }
    val liveEval = remember(normalized) { evaluateMathOrNull(normalized) }
    val readout = remember(expr, liveEval, lastCommitted) {
        liveEval ?: expr.takeIf { it.isNotBlank() } ?: lastCommitted
    }

    val outerShape = RoundedCornerShape(22.dp)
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
            .padding(horizontal = 18.dp, vertical = 4.dp)
            .shadow(elevation = 14.dp, shape = outerShape, clip = false)
            .clip(outerShape)
            .background(tokens.sheetBg, outerShape)
            .border(1.dp, tokens.border, outerShape)
            .padding(10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Canvas(modifier = Modifier.size(13.dp)) {
                    drawClaudeStarburstSymbol(
                        center = Offset(size.width * 0.5f, size.height * 0.5f),
                        radius = size.minDimension * 0.48f,
                        color = tokens.terracotta,
                    )
                }
                Text(
                    text = "ARTEFACTO · CÁLCULO",
                    color = tokens.inkSecondary,
                    fontFamily = IbmPlexMonoFontFamily,
                    fontSize = 9.5.sp,
                    letterSpacing = 1.1.sp,
                )
            }
            Text(
                text = "Cerrar ×",
                color = tokens.inkTertiary,
                fontFamily = InstrumentSansFontFamily,
                fontSize = 11.5.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(onClick = onClose)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.End,
        ) {
            Text(
                text = expr.ifBlank { "0" },
                color = tokens.inkTertiary,
                fontFamily = IbmPlexMonoFontFamily,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(fontFeatureSettings = ATELIER_TABULAR),
            )
            Text(
                text = readout,
                color = tokens.ink,
                fontFamily = NewsreaderFontFamily,
                fontWeight = FontWeight.Light,
                fontSize = 36.sp,
                letterSpacing = (-0.8).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(fontFeatureSettings = ATELIER_TABULAR),
            )
        }

        ClaudeCalcKeypad(
            rows = rows,
            tokens = tokens,
            onKeyClick = { key ->
                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                val next = reduceAtelierCalcInput(expr, lastCommitted, liveEval, key)
                expr = next.first
                lastCommitted = next.second
            },
        )
    }
}

@Composable
private fun ClaudeCalcKeypad(
    rows: List<List<String>>,
    tokens: ClaudeAtelierTokens,
    onKeyClick: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        rows.forEach { rowKeys ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                rowKeys.forEach { key ->
                    ClaudeCalcKeyButton(
                        key = key,
                        tokens = tokens,
                        onClick = { onKeyClick(key) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun ClaudeCalcKeyButton(
    key: String,
    tokens: ClaudeAtelierTokens,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val motion = LocalMotionConfig.current
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    val scaleState = animateFloatAsState(
        targetValue = if (isPressed) 0.91f else 1f,
        animationSpec = if (motion.isOff) motion.tweenSpec(0) else spring(dampingRatio = 0.54f, stiffness = 540f),
        label = "calc_key_bounce",
    )

    val isEquals = key == "="
    val isOperator = key in setOf("C", "( )", "%", "÷", "×", "−", "+", "⌫")
    val keyBg = when {
        isEquals -> tokens.terracotta
        isOperator -> tokens.sandPill
        else -> tokens.ground
    }
    val keyColor = when {
        isEquals -> Color.White
        isOperator -> tokens.inkSecondary
        else -> tokens.ink
    }

    Box(
        modifier = modifier
            .height(40.dp)
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .clip(RoundedCornerShape(12.dp))
            .background(keyBg)
            .border(0.75.dp, tokens.border.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = key,
            color = keyColor,
            fontFamily = if (isOperator && !isEquals) IbmPlexMonoFontFamily else InstrumentSansFontFamily,
            fontSize = 15.sp,
            fontWeight = if (isEquals) FontWeight.Bold else FontWeight.Medium,
            style = TextStyle(fontFeatureSettings = ATELIER_TABULAR),
        )
    }
}

// ============================================================================
// DETERMINISTIC HELPERS
// ============================================================================

private fun reduceAtelierCalcInput(
    expr: String,
    lastCommitted: String,
    liveEval: String?,
    key: String,
): Pair<String, String> = when (key) {
    "C" -> "" to "0"
    "⌫" -> expr.dropLast(1) to lastCommitted
    "=" -> {
        val res = liveEval ?: evaluateMathOrNull(expr.replace('×', '*').replace('÷', '/').replace('−', '-'))
        if (res != null) res to res else expr to lastCommitted
    }
    "%" -> {
        val base = expr.ifBlank { lastCommitted }
        val pctEval = evaluateMathOrNull("($base)/100".replace('×', '*').replace('÷', '/').replace('−', '-'))
        if (pctEval != null) pctEval to pctEval else "$base*0.01" to lastCommitted
    }
    "( )" -> {
        val openCount = expr.count { it == '(' }
        val closeCount = expr.count { it == ')' }
        val paren = if (openCount > closeCount && expr.lastOrNull()?.let { it.isDigit() || it == ')' } == true) ")" else "("
        (expr + paren) to lastCommitted
    }
    else -> {
        val isOp = key in setOf("+", "−", "×", "÷")
        val seed = if (expr.isEmpty() && isOp && lastCommitted != "0") lastCommitted else expr
        (seed + key) to lastCommitted
    }
}

private fun easeOutAtelierCubic(t: Float): Float {
    val c = t.coerceIn(0f, 1f)
    return 1f - (1f - c).pow(3)
}

private fun overshootPop(t: Float): Float {
    val c = t.coerceIn(0f, 1f)
    val c1 = 1.70158f
    val c3 = c1 + 1f
    val x = c - 1f
    return (1f + c3 * x * x * x + c1 * x * x).coerceAtLeast(0f)
}

private fun formatAtelierSpanishDate(dt: LocalDateTime): String {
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

private fun formatConditionSpanish(raw: String): String = when (raw.uppercase(AtelierLocaleEs)) {
    "DESPEJADO" -> "Despejado"
    "NUBLADO" -> "Nublado"
    "NIEBLA" -> "Niebla"
    "LLUVIA" -> "Lluvia"
    "NIEVE" -> "Nieve"
    "TORMENTA" -> "Tormenta"
    else -> raw.lowercase(AtelierLocaleEs).replaceFirstChar { it.titlecase(AtelierLocaleEs) }
}

private fun computeAtelierFeelsLike(tempC: Int, humidityPct: Int, windKmh: Int): Int {
    val humidDelta = if (tempC >= 24 && humidityPct > 60) (humidityPct - 60) / 14 else 0
    val windChill = if (tempC <= 18 && windKmh >= 14) ((windKmh - 10) / 10).coerceAtMost(3) else 0
    return tempC + humidDelta - windChill
}

private fun buildAtelierLiteraryWeatherNote(weather: WeatherState): String {
    val upper = weather.conditionLabel.uppercase(AtelierLocaleEs)
    return when {
        "TORMENTA" in upper -> "Tarde eléctrica; conviene permanecer bajo techo y resguardar trayectos."
        "LLUVIA" in upper || weather.rainProbPct >= 55 -> "Probabilidad de lluvia del ${weather.rainProbPct}%; lleva paraguas antes de salir."
        weather.windKmh >= 28 -> "Ráfagas de ${weather.windKmh} km/h; una capa ligera cortaviento hará más cómodo el paseo."
        weather.tempC >= 29 -> "Calor sostenido de ${weather.tempC}°; prioriza sombra e hidratación constante."
        weather.tempC <= 10 -> "Aire frío (${weather.tempC}°); buen momento para abrigo térmico al salir."
        else -> "Atmósfera tranquila y luz amable; condiciones equilibradas para caminar sin prisa."
    }
}

private fun buildAtelierSevenHourSeries(weather: WeatherState, nowHour: Int): List<HourlyForecastPoint> {
    val real = weather.hourly
    if (real.size >= 7) return real.take(7)
    return List(7) { idx ->
        val existing = real.getOrNull(idx)
        if (existing != null) {
            existing.copy(hourLabel = existing.hourLabel.lowercase(AtelierLocaleEs).replaceFirstChar {
                if (existing.hourLabel.equals("AHORA", ignoreCase = true)) 'A' else it
            })
        } else {
            val h = (nowHour + idx) % 24
            val label = if (idx == 0) "Ahora" else String.format(AtelierLocaleEs, "%02dh", h)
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

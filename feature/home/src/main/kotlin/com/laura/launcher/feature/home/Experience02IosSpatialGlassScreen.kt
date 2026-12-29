package com.laura.launcher.feature.home

import android.graphics.Rect
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.laura.launcher.core.data.battery.BatteryFleetState
import com.laura.launcher.core.data.model.AppEntry
import com.laura.launcher.core.data.weather.HourlyForecastPoint
import com.laura.launcher.core.data.weather.WeatherState
import com.laura.launcher.core.designsystem.components.DotMatrixText
import com.laura.launcher.core.designsystem.theme.LocalBodyFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMonoFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMotionConfig
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import com.laura.launcher.feature.notifications.ActiveMediaState
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

private val SpatialSpringEnter = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
private val SpatialExitEasing = CubicBezierEasing(0.7f, 0f, 0.84f, 0f)
private val SpanishDateFormatter = DateTimeFormatter.ofPattern("EEEE d 'DE' MMMM", Locale("es", "ES"))

private enum class SpatialSheetType {
    NONE,
    WEATHER,
    ENERGY_MEDIA,
    CALCULATOR,
}

@Immutable
private data class SpatialGlassColors(
    val isDark: Boolean,
    val wallpaperBase: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkTertiary: Color,
    val solidAccent: Color,
    val inkOnSolid: Color,
    val accentRed: Color,
    val glassFill: Color,
    val glassElevatedFill: Color,
    val glassRimTop: Color,
    val glassRimBottom: Color,
    val ringTrack: Color,
    val hairline: Color,
    val scrim: Color,
    val imageOutline: Color,
)

@Composable
private fun rememberSpatialGlassColors(isDark: Boolean, accentRed: Color): SpatialGlassColors =
    remember(isDark, accentRed) {
        if (isDark) {
            SpatialGlassColors(
                isDark = true,
                wallpaperBase = Color(0xFF07080C),
                inkPrimary = Color(0xF5FFFFFF),
                inkSecondary = Color(0xA3FFFFFF),
                inkTertiary = Color(0x66FFFFFF),
                solidAccent = Color(0xFFF5F6FA),
                inkOnSolid = Color(0xFF090A0E),
                accentRed = accentRed,
                glassFill = Color.White.copy(alpha = 0.075f),
                glassElevatedFill = Color.White.copy(alpha = 0.125f),
                glassRimTop = Color.White.copy(alpha = 0.30f),
                glassRimBottom = Color.White.copy(alpha = 0.07f),
                ringTrack = Color.White.copy(alpha = 0.13f),
                hairline = Color.White.copy(alpha = 0.09f),
                scrim = Color(0x8C040509),
                imageOutline = Color.White.copy(alpha = 0.10f),
            )
        } else {
            SpatialGlassColors(
                isDark = false,
                wallpaperBase = Color(0xFFECEEF3),
                inkPrimary = Color(0xF00F1218),
                inkSecondary = Color(0x990F1218),
                inkTertiary = Color(0x610F1218),
                solidAccent = Color(0xFF14171F),
                inkOnSolid = Color(0xFFF7F8FA),
                accentRed = accentRed,
                glassFill = Color.White.copy(alpha = 0.72f),
                glassElevatedFill = Color.White.copy(alpha = 0.84f),
                glassRimTop = Color.White.copy(alpha = 0.96f),
                glassRimBottom = Color(0xFF0F1218).copy(alpha = 0.10f),
                ringTrack = Color(0xFF0F1218).copy(alpha = 0.10f),
                hairline = Color(0xFF0F1218).copy(alpha = 0.08f),
                scrim = Color(0x7AD7DCE8),
                imageOutline = Color.Black.copy(alpha = 0.10f),
            )
        }
    }

/**
 * Multi-layer iOS 18 Optical Liquid Glass modifier:
 * 1. Base translucent optical glass fill (zero flat #111111 opaque boxes)
 * 2. Top inner specular sheen gradient (White 22% -> Transparent)
 * 3. 0.75.dp directional refractive rim highlight
 */
private fun Modifier.spatialLiquidGlass(
    cornerRadius: Dp,
    isDark: Boolean,
    elevated: Boolean = false,
    sheetLayer: Boolean = false,
): Modifier = this
    .clip(RoundedCornerShape(cornerRadius))
    .drawWithCache {
        val rPx = cornerRadius.toPx().coerceAtMost(size.minDimension * 0.5f)
        val cr = CornerRadius(rPx, rPx)
        val strokePx = 0.75.dp.toPx()
        val halfStroke = strokePx * 0.5f

        val baseFill = when {
            sheetLayer && isDark -> Color(0xFF131722).copy(alpha = 0.82f)
            sheetLayer && !isDark -> Color(0xFFF5F7FC).copy(alpha = 0.90f)
            elevated && isDark -> Color.White.copy(alpha = 0.125f)
            elevated && !isDark -> Color.White.copy(alpha = 0.84f)
            isDark -> Color.White.copy(alpha = 0.075f)
            else -> Color.White.copy(alpha = 0.72f)
        }

        val sheenAlpha = if (isDark) 0.22f else 0.62f
        val sheenBrush = Brush.verticalGradient(
            colors = listOf(Color.White.copy(alpha = sheenAlpha), Color.Transparent),
            startY = 0f,
            endY = (size.height * 0.46f).coerceAtLeast(1f),
        )

        val rimBrush = Brush.linearGradient(
            colors = if (isDark) {
                listOf(
                    Color.White.copy(alpha = if (elevated || sheetLayer) 0.36f else 0.26f),
                    Color.White.copy(alpha = 0.10f),
                    Color.White.copy(alpha = 0.16f),
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.96f),
                    Color(0xFF0F1218).copy(alpha = 0.07f),
                    Color(0xFF0F1218).copy(alpha = 0.12f),
                )
            },
            start = Offset.Zero,
            end = Offset(size.width, size.height),
        )

        onDrawBehind {
            drawRoundRect(color = baseFill, cornerRadius = cr)
            drawRoundRect(brush = sheenBrush, cornerRadius = cr)
            drawRoundRect(
                brush = rimBrush,
                topLeft = Offset(halfStroke, halfStroke),
                size = Size(
                    (size.width - strokePx).coerceAtLeast(0f),
                    (size.height - strokePx).coerceAtLeast(0f),
                ),
                cornerRadius = CornerRadius((rPx - halfStroke).coerceAtLeast(0f)),
                style = Stroke(width = strokePx),
            )
        }
    }

@Composable
internal fun Experience02IosSpatialGlassScreen(bundle: ExperienceBundle) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val haptics = LocalHapticFeedback.current
    val colors = rememberSpatialGlassColors(palette.isDark, palette.accentRed)

    val az = rememberTrueNiagaraAzController()
    val torch = rememberHardwareTorchController()
    var activeSheet by remember { mutableStateOf(SpatialSheetType.NONE) }
    var clockFaceIndex by remember { mutableIntStateOf(0) }
    var expandedNotifPackage by remember { mutableStateOf<String?>(null) }
    var now by remember { mutableStateOf(LocalDateTime.now()) }

    LaunchedEffect(clockFaceIndex) {
        val tickMs = if (clockFaceIndex == 2) 1_000L else 10_000L
        while (true) {
            now = LocalDateTime.now()
            delay(tickMs)
        }
    }

    LaunchedEffect(bundle.config.homeReturnSignal) {
        if (bundle.config.homeReturnSignal > 0) {
            activeSheet = SpatialSheetType.NONE
            az.closeDirectory()
        }
    }
    LaunchedEffect(az.directoryOpen) {
        if (az.directoryOpen && activeSheet == SpatialSheetType.CALCULATOR) {
            activeSheet = SpatialSheetType.NONE
        }
    }

    BackHandler(enabled = activeSheet != SpatialSheetType.NONE || az.directoryOpen) {
        when {
            activeSheet != SpatialSheetType.NONE -> activeSheet = SpatialSheetType.NONE
            else -> az.closeDirectory()
        }
    }

    val homeStageProgress by animateFloatAsState(
        targetValue = if (az.directoryOpen) 1f else 0f,
        animationSpec = motion.springSpec(),
        label = "home_az_depth",
    )

    Box(modifier = Modifier.fillMaxSize().background(colors.wallpaperBase)) {
        LivingSpatialCausticWallpaper(isDark = colors.isDark, isMotionOff = motion.isOff)
        TorchOpticalBeamOverlay(levelPct = torch.levelPct, isDark = colors.isDark)

        SpatialHomeStage(
            bundle = bundle,
            colors = colors,
            now = now,
            clockFaceIndex = clockFaceIndex,
            expandedNotifPackage = expandedNotifPackage,
            azOpen = az.directoryOpen,
            depthProgress = homeStageProgress,
            onCycleClockFace = {
                clockFaceIndex = (clockFaceIndex + 1) % 3
                if (!motion.isOff) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            },
            onOpenWeatherSheet = {
                bundle.callbacks.onRefreshWeather()
                activeSheet = SpatialSheetType.WEATHER
            },
            onOpenEnergyMediaSheet = {
                bundle.callbacks.onRefreshBattery()
                activeSheet = SpatialSheetType.ENERGY_MEDIA
            },
            onToggleNotifications = { pkg ->
                expandedNotifPackage = if (expandedNotifPackage == pkg) null else pkg
                if (!motion.isOff) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            },
        )

        SpatialAzTranslucentStream(
            bundle = bundle,
            az = az,
            colors = colors,
            openProgress = homeStageProgress,
        )

        SpatialOpticalAzScrubberAndLoupe(
            bundle = bundle,
            az = az,
            colors = colors,
            isMotionOff = motion.isOff,
        )

        ErgonomicThreeSlotDock(
            slots = bundle.config.dockSlots,
            activeAiProviderId = bundle.config.selectedAiProvider,
            allApps = bundle.allApps,
            torch = torch,
            azDirectoryOpen = az.directoryOpen,
            dockSurfaceColor = colors.glassFill,
            slotElevatedColor = colors.glassElevatedFill,
            borderColor = colors.glassRimBottom,
            topHighlightColor = colors.glassRimTop,
            textPrimary = colors.inkPrimary,
            textSecondary = colors.inkSecondary,
            accentColor = colors.accentRed,
            cornerRadiusDp = 32,
            onSelectAiProvider = bundle.callbacks.onSelectAiProvider,
            onSetDockSlot = bundle.callbacks.onSetDockSlot,
            onToggleCalc = {
                if (!motion.isOff) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                activeSheet = if (activeSheet == SpatialSheetType.CALCULATOR) {
                    SpatialSheetType.NONE
                } else {
                    SpatialSheetType.CALCULATOR
                }
            },
            onOpenSearch = { az.directoryOpen = true },
            modifier = Modifier.align(Alignment.BottomCenter),
        )

        SpatialModalSheetHost(
            sheetType = activeSheet,
            bundle = bundle,
            colors = colors,
            isMotionOff = motion.isOff,
            onDismiss = { activeSheet = SpatialSheetType.NONE },
        )
    }
}

@Composable
private fun LivingSpatialCausticWallpaper(
    isDark: Boolean,
    isMotionOff: Boolean,
) {
    val phaseState = if (isMotionOff) {
        remember { mutableStateOf(0.85f) }
    } else {
        val inf = rememberInfiniteTransition(label = "spatial_caustics")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 18_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "caustic_phase",
        )
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val t = phaseState.value
        val w = size.width
        val h = size.height

        val cx1 = w * (0.32f + 0.22f * sin(t))
        val cy1 = h * (0.24f + 0.14f * cos(t))
        val cx2 = w * (0.72f + 0.20f * cos(t))
        val cy2 = h * (0.64f + 0.16f * sin(t))
        val cx3 = w * (0.38f + 0.16f * sin(t + 1.8f))
        val cy3 = h * (0.86f + 0.08f * cos(t + 1.1f))

        val r1 = w * 0.62f
        val r2 = w * 0.68f
        val r3 = w * 0.56f

        if (isDark) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x38DCE6FF), Color(0x1494A6CF), Color.Transparent),
                    center = Offset(cx1, cy1),
                    radius = r1,
                ),
                radius = r1,
                center = Offset(cx1, cy1),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x2B9AAACE), Color(0x106B7B9E), Color.Transparent),
                    center = Offset(cx2, cy2),
                    radius = r2,
                ),
                radius = r2,
                center = Offset(cx2, cy2),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x24C6D2EC), Color.Transparent),
                    center = Offset(cx3, cy3),
                    radius = r3,
                ),
                radius = r3,
                center = Offset(cx3, cy3),
            )
        } else {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.92f), Color(0x52B8C6DF), Color.Transparent),
                    center = Offset(cx1, cy1),
                    radius = r1,
                ),
                radius = r1,
                center = Offset(cx1, cy1),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x70A5B4D0), Color.Transparent),
                    center = Offset(cx2, cy2),
                    radius = r2,
                ),
                radius = r2,
                center = Offset(cx2, cy2),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.85f), Color.Transparent),
                    center = Offset(cx3, cy3),
                    radius = r3,
                ),
                radius = r3,
                center = Offset(cx3, cy3),
            )
        }

        val stepPx = 20.dp.toPx()
        val dotBaseColor = if (isDark) Color(0xFFF2F6FF) else Color(0xFF161C2A)
        var y = 24.dp.toPx()
        while (y < h - 16.dp.toPx()) {
            var x = 18.dp.toPx()
            while (x < w - 14.dp.toPx()) {
                val d1 = hypot(x - cx1, y - cy1)
                val d2 = hypot(x - cx2, y - cy2)
                val wave = sin(d1 * 0.012f - t * 2f) * 0.5f + cos(d2 * 0.010f - t) * 0.5f
                val norm = ((wave + 1f) * 0.5f).coerceIn(0f, 1f)
                val curved = norm.pow(2.3f)
                val alpha = (if (isDark) 0.032f else 0.038f) + curved * 0.19f
                val radius = (0.75.dp.toPx()) + curved * (1.15.dp.toPx())
                drawCircle(
                    color = dotBaseColor.copy(alpha = alpha),
                    radius = radius,
                    center = Offset(x, y),
                )
                x += stepPx
            }
            y += stepPx
        }
    }
}

@Composable
private fun TorchOpticalBeamOverlay(
    levelPct: Int,
    isDark: Boolean,
) {
    val animatedBeam by animateFloatAsState(
        targetValue = (levelPct.coerceIn(0, 100) / 100f),
        animationSpec = tween(durationMillis = 130),
        label = "torch_beam",
    )
    if (animatedBeam <= 0.005f) return

    Canvas(modifier = Modifier.fillMaxSize()) {
        val beamCenter = Offset(size.width * 0.5f, size.height * 0.94f)
        val beamRadius = size.height * 0.68f
        val coreColor = if (isDark) {
            Color(0xFFFFFCF0).copy(alpha = 0.62f * animatedBeam)
        } else {
            Color(0xFFFFF4C8).copy(alpha = 0.78f * animatedBeam)
        }
        val midColor = if (isDark) {
            Color.White.copy(alpha = 0.16f * animatedBeam)
        } else {
            Color(0xFFFFFAEB).copy(alpha = 0.34f * animatedBeam)
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(coreColor, midColor, Color.Transparent),
                center = beamCenter,
                radius = beamRadius,
            ),
            radius = beamRadius,
            center = beamCenter,
        )
    }
}

@Composable
private fun SpatialHomeStage(
    bundle: ExperienceBundle,
    colors: SpatialGlassColors,
    now: LocalDateTime,
    clockFaceIndex: Int,
    expandedNotifPackage: String?,
    azOpen: Boolean,
    depthProgress: Float,
    onCycleClockFace: () -> Unit,
    onOpenWeatherSheet: () -> Unit,
    onOpenEnergyMediaSheet: () -> Unit,
    onToggleNotifications: (String) -> Unit,
) {
    val motion = LocalMotionConfig.current
    val favorites = remember(bundle.favoriteApps, bundle.allApps) {
        bundle.favoriteApps.ifEmpty { bundle.allApps.take(6) }
    }
    val leftHanded = bundle.config.leftHanded
    val railClearStart = if (leftHanded) 34.dp else 20.dp
    val railClearEnd = if (leftHanded) 20.dp else 34.dp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(if (azOpen && !motion.isOff) Modifier.blur(16.dp) else Modifier)
            .graphicsLayer {
                val s = 1f - 0.04f * depthProgress
                scaleX = s
                scaleY = s
                alpha = (1f - 0.80f * depthProgress).coerceIn(0f, 1f)
            }
            .statusBarsPadding()
            .padding(top = 8.dp),
    ) {
        AnimatedVisibility(
            visible = bundle.activeMedia != null,
            enter = fadeIn(tween(220)) + scaleIn(tween(280, easing = SpatialSpringEnter), initialScale = 0.88f),
            exit = fadeOut(tween(180)) + scaleOut(tween(180), targetScale = 0.88f),
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            bundle.activeMedia?.let { media ->
                DynamicIslandAudioPill(
                    media = media,
                    colors = colors,
                    isMotionOff = motion.isOff,
                    onClick = onOpenEnergyMediaSheet,
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = railClearStart,
                end = railClearEnd,
                top = 6.dp,
                bottom = 112.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            item(key = "spatial_clock_header") {
                SpatialClockHeader(
                    now = now,
                    clockFace = clockFaceIndex,
                    clockScale = bundle.config.clockScale,
                    colors = colors,
                    isMotionOff = motion.isOff,
                    onCycleFace = onCycleClockFace,
                    onOpenSettings = bundle.callbacks.onOpenSettings,
                )
            }

            item(key = "spatial_bento_squircles") {
                SpatialBentoSquirclesRow(
                    weather = bundle.weather,
                    batteryFleet = bundle.batteryFleet,
                    activeMedia = bundle.activeMedia,
                    colors = colors,
                    isMotionOff = motion.isOff,
                    onOpenWeather = onOpenWeatherSheet,
                    onOpenEnergyMedia = onOpenEnergyMediaSheet,
                    onPlayPause = bundle.callbacks.onMediaPlayPause,
                )
            }

            item(key = "favorites_spacer") {
                Spacer(modifier = Modifier.height(6.dp))
            }

            items(
                items = favorites,
                key = { app -> "fav:${app.packageName}:${app.activityName}" },
            ) { app ->
                val appNotifs = bundle.notificationsByPackage[app.packageName].orEmpty()
                Column(modifier = Modifier.fillMaxWidth()) {
                    SpatialFavoriteAppRow(
                        app = app,
                        notifCount = appNotifs.size,
                        showIcons = bundle.config.showHomeIcons,
                        monochrome = bundle.config.showMonochromeIcons,
                        textScale = bundle.config.appTextScale,
                        colors = colors,
                        onLaunch = { rect -> bundle.onTriggerLaunch(app, rect) },
                        onLongPress = { bundle.onOpenContextMenu(app, true) },
                        onToggleNotif = { onToggleNotifications(app.packageName) },
                    )
                    SharedInlineNotificationDrawer(
                        visible = expandedNotifPackage == app.packageName,
                        notifications = appNotifs,
                        accentColor = colors.accentRed,
                        surfaceColor = colors.glassElevatedFill,
                        borderColor = colors.glassRimTop,
                        textPrimary = colors.inkPrimary,
                        textSecondary = colors.inkSecondary,
                        cornerRadiusDp = 18,
                        onOpen = bundle.callbacks.onOpenNotification,
                        onDismiss = bundle.callbacks.onDismissNotification,
                        onQuickAction = bundle.callbacks.onNotificationQuickAction,
                    )
                }
            }
        }
    }
}

@Composable
private fun DynamicIslandAudioPill(
    media: ActiveMediaState,
    colors: SpatialGlassColors,
    isMotionOff: Boolean,
    onClick: () -> Unit,
) {
    val bodyFont = LocalBodyFontFamily.current
    val eqPhaseState = if (media.isPlaying && !isMotionOff) {
        val inf = rememberInfiniteTransition(label = "island_eq")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1050, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "eq_phase",
        )
    } else {
        remember { mutableStateOf(0f) }
    }

    Row(
        modifier = Modifier
            .padding(bottom = 4.dp)
            .widthIn(min = 142.dp, max = 276.dp)
            .height(34.dp)
            .spatialLiquidGlass(999.dp, colors.isDark, elevated = true)
            .clickable(onClick = onClick)
            .padding(start = 11.dp, end = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Canvas(modifier = Modifier.size(width = 14.dp, height = 13.dp)) {
            val phase = eqPhaseState.value
            val barW = 2.1.dp.toPx()
            val gap = (size.width - barW * 4f) / 3f
            val offsets = floatArrayOf(0f, 1.3f, 2.5f, 0.8f)
            for (i in 0 until 4) {
                val frac = if (media.isPlaying) {
                    0.32f + 0.68f * ((sin(phase + offsets[i]) + 1f) * 0.5f)
                } else {
                    0.28f
                }
                val barH = (size.height * frac).coerceAtLeast(barW)
                val x = i * (barW + gap)
                val y = (size.height - barH) * 0.5f
                val barColor = if (i == 1 && media.isPlaying) colors.accentRed else colors.inkPrimary
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(x, y),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(barW, barW),
                )
            }
        }

        val subtitle = if (media.artist.isNotBlank()) "${media.title} · ${media.artist}" else media.title
        Text(
            text = subtitle,
            color = colors.inkPrimary,
            fontFamily = bodyFont,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )

        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (media.isPlaying) colors.accentRed else colors.inkTertiary),
        )
    }
}

@Composable
private fun SpatialClockHeader(
    now: LocalDateTime,
    clockFace: Int,
    clockScale: Float,
    colors: SpatialGlassColors,
    isMotionOff: Boolean,
    onCycleFace: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    val dateText = remember(now.dayOfYear, now.year) {
        now.format(SpanishDateFormatter).uppercase(Locale("es", "ES"))
    }
    val hh = remember(now.hour) { "%02d".format(now.hour) }
    val mm = remember(now.minute) { "%02d".format(now.minute) }
    val ss = remember(now.second) { ":%02d".format(now.second) }

    val colonAlphaState = if (!isMotionOff && clockFace != 1) {
        val inf = rememberInfiniteTransition(label = "spatial_colon")
        inf.animateFloat(
            initialValue = 0.35f,
            targetValue = 0.96f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1000),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "colon_breathe",
        )
    } else {
        remember { mutableStateOf(0.95f) }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 6.dp, start = 4.dp, end = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onCycleFace)
                .padding(vertical = 2.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(colors.accentRed),
                )
                Text(
                    text = dateText,
                    color = colors.inkSecondary,
                    fontFamily = monoFont,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.2.sp,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (clockFace == 1) {
                Box(modifier = Modifier.padding(vertical = 8.dp)) {
                    DotMatrixText(
                        text = "$hh:$mm",
                        dotSize = (4.4f * clockScale).dp,
                        dotGap = (1.8f * clockScale).dp,
                        charGap = (6.5f * clockScale).dp,
                        color = colors.inkPrimary,
                        morphOnChange = true,
                        accentColor = colors.accentRed,
                    )
                }
            } else {
                val clockSp = (64f * clockScale).sp
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = hh,
                        color = colors.inkPrimary,
                        fontFamily = bodyFont,
                        fontSize = clockSp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-2.4).sp,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                    Text(
                        text = ":",
                        color = colors.inkPrimary,
                        fontFamily = bodyFont,
                        fontSize = clockSp,
                        fontWeight = FontWeight.Light,
                        modifier = Modifier.graphicsLayer { alpha = colonAlphaState.value },
                    )
                    Text(
                        text = mm,
                        color = colors.inkPrimary,
                        fontFamily = bodyFont,
                        fontSize = clockSp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-2.4).sp,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                    if (clockFace == 2) {
                        Text(
                            text = ss,
                            color = colors.accentRed,
                            fontFamily = monoFont,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                            modifier = Modifier.padding(start = 6.dp, bottom = 12.dp),
                        )
                    }
                }
            }
        }

        FrostedSettingsButton(colors = colors, onClick = onOpenSettings)
    }
}

@Composable
private fun FrostedSettingsButton(
    colors: SpatialGlassColors,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.91f else 1f,
        label = "settings_press",
    )

    Box(
        modifier = Modifier
            .padding(top = 4.dp)
            .size(38.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .spatialLiquidGlass(999.dp, colors.isDark)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(17.dp)) {
            val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
            val c = Offset(size.width * 0.5f, size.height * 0.5f)
            val innerR = size.minDimension * 0.20f
            val outerR = size.minDimension * 0.37f
            drawCircle(color = colors.inkPrimary, radius = innerR, center = c, style = stroke)
            for (i in 0 until 6) {
                val angle = (i * 60.0) * (PI / 180.0)
                val cosA = cos(angle).toFloat()
                val sinA = sin(angle).toFloat()
                drawLine(
                    color = colors.inkPrimary,
                    start = Offset(c.x + cosA * (outerR * 0.76f), c.y + sinA * (outerR * 0.76f)),
                    end = Offset(c.x + cosA * (outerR * 1.16f), c.y + sinA * (outerR * 1.16f)),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

/**
 * 2 Symmetric Concentric Glass Squircles:
 * Outer radius = 24.dp, padding = 14.dp, inner element radius = 10.dp (24 - 14 = 10), gap = 10.dp.
 */
@Composable
private fun SpatialBentoSquirclesRow(
    weather: WeatherState,
    batteryFleet: BatteryFleetState,
    activeMedia: ActiveMediaState?,
    colors: SpatialGlassColors,
    isMotionOff: Boolean,
    onOpenWeather: () -> Unit,
    onOpenEnergyMedia: () -> Unit,
    onPlayPause: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        WeatherGlassSquircle(
            weather = weather,
            colors = colors,
            isMotionOff = isMotionOff,
            onClick = onOpenWeather,
            modifier = Modifier.weight(1f),
        )
        EnergyAudioGlassSquircle(
            batteryFleet = batteryFleet,
            activeMedia = activeMedia,
            colors = colors,
            onClick = onOpenEnergyMedia,
            onPlayPause = onPlayPause,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun WeatherGlassSquircle(
    weather: WeatherState,
    colors: SpatialGlassColors,
    isMotionOff: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.968f else 1f,
        label = "weather_squircle_scale",
    )

    val secondaryText = remember(weather) {
        if (weather.hourly.size >= 2) {
            val maxT = weather.hourly.maxOf { it.tempC }
            val minT = weather.hourly.minOf { it.tempC }
            "MÁX ${maxT}° · MÍN ${minT}° · ${weather.humidityPct}%"
        } else {
            "LLUVIA ${weather.rainProbPct}% · HUM ${weather.humidityPct}%"
        }
    }

    Column(
        modifier = modifier
            .height(144.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .spatialLiquidGlass(24.dp, colors.isDark)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                text = "${weather.tempC}°",
                color = colors.inkPrimary,
                fontFamily = bodyFont,
                fontSize = 36.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = (-1.4).sp,
                style = TextStyle(fontFeatureSettings = "tnum"),
            )

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .spatialLiquidGlass(10.dp, colors.isDark, elevated = true),
                contentAlignment = Alignment.Center,
            ) {
                WeatherAnimatedGlyph(
                    isRainy = weather.rainProbPct >= 25 || weather.conditionLabel.contains("LLUV", ignoreCase = true),
                    colors = colors,
                    isMotionOff = isMotionOff,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = weather.conditionLabel.lowercase(Locale("es", "ES"))
                    .replaceFirstChar { it.titlecase(Locale("es", "ES")) },
                color = colors.inkPrimary,
                fontFamily = bodyFont,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = secondaryText,
                color = colors.inkSecondary,
                fontFamily = monoFont,
                fontSize = 10.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun WeatherAnimatedGlyph(
    isRainy: Boolean,
    colors: SpatialGlassColors,
    isMotionOff: Boolean,
) {
    val phaseState = if (isMotionOff) {
        remember { mutableStateOf(0.35f) }
    } else {
        val inf = rememberInfiniteTransition(label = "weather_glyph")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "cloud_rain_phase",
        )
    }

    Canvas(modifier = Modifier.size(22.dp)) {
        val p = phaseState.value
        val driftX = sin(p * 2f * PI.toFloat()) * 1.4.dp.toPx()
        val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = size.width
        val h = size.height

        translate(left = driftX) {
            val cloud = Path().apply {
                moveTo(w * 0.26f, h * 0.62f)
                lineTo(w * 0.72f, h * 0.62f)
                cubicTo(w * 0.86f, h * 0.62f, w * 0.88f, h * 0.38f, w * 0.73f, h * 0.35f)
                cubicTo(w * 0.70f, h * 0.16f, w * 0.38f, h * 0.15f, w * 0.32f, h * 0.34f)
                cubicTo(w * 0.16f, h * 0.35f, w * 0.15f, h * 0.62f, w * 0.26f, h * 0.62f)
            }
            drawPath(path = cloud, color = colors.inkPrimary, style = stroke)
        }

        val drops = floatArrayOf(0.33f, 0.52f, 0.70f)
        val delays = floatArrayOf(0f, 0.33f, 0.66f)
        for (i in drops.indices) {
            val dp = (p + delays[i]) % 1f
            val alpha = if (isRainy) sin(dp * PI.toFloat()).coerceIn(0.15f, 0.95f) else 0.35f * sin(dp * PI.toFloat())
            val startX = w * drops[i] - dp * 1.8.dp.toPx()
            val startY = h * 0.71f + dp * 3.2.dp.toPx()
            drawLine(
                color = (if (isRainy && i == 1) colors.accentRed else colors.inkPrimary).copy(alpha = alpha),
                start = Offset(startX, startY),
                end = Offset(startX - 1.1.dp.toPx(), startY + 2.4.dp.toPx()),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun EnergyAudioGlassSquircle(
    batteryFleet: BatteryFleetState,
    activeMedia: ActiveMediaState?,
    colors: SpatialGlassColors,
    onClick: () -> Unit,
    onPlayPause: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.968f else 1f,
        label = "energy_squircle_scale",
    )
    val isPlaying = activeMedia?.isPlaying == true
    val firstBt = batteryFleet.devices.firstOrNull()

    val headline = when {
        activeMedia != null -> activeMedia.title
        firstBt != null -> "${firstBt.name} · ${firstBt.batteryPct}%"
        else -> "Energía · ${batteryFleet.estimatedHoursText}"
    }
    val subline = when {
        activeMedia != null -> {
            val btTag = firstBt?.let { "${it.name.uppercase()} ${it.batteryPct}% · " }.orEmpty()
            "$btTag${if (isPlaying) "REPRODUCIENDO" else "EN PAUSA"}"
        }
        firstBt != null -> "AUDIO LISTO · ${batteryFleet.tempC.roundToInt()} °C"
        batteryFleet.isCharging -> "CARGA ACTIVA · ${batteryFleet.tempC.roundToInt()} °C"
        else -> "AUTONOMÍA ${batteryFleet.estimatedHoursText.uppercase()} · ${batteryFleet.tempC.roundToInt()} °C"
    }

    Column(
        modifier = modifier
            .height(144.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .spatialLiquidGlass(24.dp, colors.isDark)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.size(46.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeW = 3.2.dp.toPx()
                    val inset = strokeW * 0.5f + 1.dp.toPx()
                    val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                    drawArc(
                        color = colors.ringTrack,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeW),
                    )
                    val pctSweep = 360f * (batteryFleet.phonePct.coerceIn(0, 100) / 100f)
                    drawArc(
                        color = if (batteryFleet.phonePct <= 18) colors.accentRed else colors.inkPrimary,
                        startAngle = -90f,
                        sweepAngle = pctSweep,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round),
                    )
                }
                Text(
                    text = "${batteryFleet.phonePct}%",
                    color = colors.inkPrimary,
                    fontFamily = monoFont,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
            }

            OpticalPlayPauseCircleButton(
                isPlaying = isPlaying,
                sizeDp = 34.dp,
                solidActive = isPlaying,
                colors = colors,
                onClick = onPlayPause,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(if (isPlaying || batteryFleet.isCharging) colors.accentRed else colors.inkSecondary),
                )
                Text(
                    text = headline,
                    color = colors.inkPrimary,
                    fontFamily = bodyFont,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = subline,
                color = colors.inkSecondary,
                fontFamily = monoFont,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Circular Play/Pause button applying better-ui optical alignment (+1.5.dp horizontal nudge on Play triangle).
 */
@Composable
private fun OpticalPlayPauseCircleButton(
    isPlaying: Boolean,
    sizeDp: Dp,
    solidActive: Boolean,
    colors: SpatialGlassColors,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        label = "play_btn_scale",
    )
    val glyphColor = if (solidActive) colors.inkOnSolid else colors.inkPrimary

    Box(
        modifier = Modifier
            .size(sizeDp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (solidActive) {
                    Modifier.clip(CircleShape).background(colors.solidAccent, CircleShape)
                } else {
                    Modifier.spatialLiquidGlass(999.dp, colors.isDark, elevated = true)
                },
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(sizeDp * 0.42f)) {
            if (isPlaying) {
                val barW = size.width * 0.24f
                val barH = size.height * 0.72f
                val topY = (size.height - barH) * 0.5f
                val r = CornerRadius(barW * 0.45f, barW * 0.45f)
                drawRoundRect(
                    color = glyphColor,
                    topLeft = Offset(size.width * 0.18f, topY),
                    size = Size(barW, barH),
                    cornerRadius = r,
                )
                drawRoundRect(
                    color = glyphColor,
                    topLeft = Offset(size.width * 0.58f, topY),
                    size = Size(barW, barH),
                    cornerRadius = r,
                )
            } else {
                // better-ui optical alignment: shift play triangle +1.5.dp toward its point
                translate(left = 1.5.dp.toPx()) {
                    val tri = Path().apply {
                        moveTo(size.width * 0.20f, size.height * 0.14f)
                        lineTo(size.width * 0.86f, size.height * 0.50f)
                        lineTo(size.width * 0.20f, size.height * 0.86f)
                        close()
                    }
                    drawPath(path = tri, color = glyphColor)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SpatialFavoriteAppRow(
    app: AppEntry,
    notifCount: Int,
    showIcons: Boolean,
    monochrome: Boolean,
    textScale: Float,
    colors: SpatialGlassColors,
    onLaunch: (Rect?) -> Unit,
    onLongPress: () -> Unit,
    onToggleNotif: () -> Unit,
) {
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.965f else 1f,
        label = "fav_press_scale",
    )
    var itemBounds by remember { mutableStateOf<Rect?>(null) }

    // Concentric row: 11.4.dp inner squircle radius + 6.dp padding ≈ 18.dp outer radius
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                val b = coords.boundsInWindow()
                itemBounds = Rect(b.left.roundToInt(), b.top.roundToInt(), b.right.roundToInt(), b.bottom.roundToInt())
            }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(18.dp))
            .then(
                if (pressed) Modifier.spatialLiquidGlass(18.dp, colors.isDark) else Modifier,
            )
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                onClick = { onLaunch(itemBounds) },
                onLongClick = onLongPress,
            )
            .padding(start = 6.dp, top = 6.dp, bottom = 6.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp),
        ) {
            if (showIcons) {
                IosSpatialGlassThemeIcon(
                    app = app,
                    isDark = colors.isDark,
                    inkColor = colors.inkPrimary,
                    accentColor = if (monochrome) colors.inkPrimary else colors.accentRed,
                    size = 38.dp,
                )
            }
            Text(
                text = app.displayLabel,
                color = colors.inkPrimary,
                fontFamily = bodyFont,
                fontSize = (17f * textScale).sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = (-0.25).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (notifCount > 0) {
            Row(
                modifier = Modifier
                    .height(24.dp)
                    .spatialLiquidGlass(999.dp, colors.isDark, elevated = true)
                    .clickable(onClick = onToggleNotif)
                    .padding(horizontal = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.5.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(4.5.dp)
                        .clip(CircleShape)
                        .background(colors.accentRed),
                )
                Text(
                    text = notifCount.toString(),
                    color = colors.inkPrimary,
                    fontFamily = monoFont,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
            }
        }
    }
}

@Composable
private fun SpatialAzTranslucentStream(
    bundle: ExperienceBundle,
    az: TrueNiagaraAzController,
    colors: SpatialGlassColors,
    openProgress: Float,
) {
    if (!az.directoryOpen && openProgress <= 0.01f) return

    val filteredApps = remember(bundle.allApps, az.searchQuery) {
        val q = az.searchQuery.trim()
        if (q.isEmpty()) {
            bundle.allApps
        } else {
            bundle.allApps.filter { it.displayLabel.contains(q, ignoreCase = true) }
        }
    }
    val mathResult = remember(az.searchQuery) { evaluateMathOrNull(az.searchQuery) }
    val targetedAppLabel = remember(az.targetedPackage, bundle.allApps) {
        az.targetedPackage?.let { pkg ->
            bundle.allApps.firstOrNull { it.packageName == pkg }?.displayLabel
        }
    }
    val leftHanded = bundle.config.leftHanded
    val startPad = if (leftHanded) 54.dp else 18.dp
    val endPad = if (leftHanded) 18.dp else 54.dp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = openProgress.coerceIn(0f, 1f)
                val s = 1.02f - 0.02f * openProgress
                scaleX = s
                scaleY = s
            }
            .statusBarsPadding()
            .padding(top = 8.dp, bottom = 92.dp),
    ) {
        SpatialAzTopBar(
            az = az,
            colors = colors,
            leftHanded = leftHanded,
            targetedAppLabel = targetedAppLabel,
            mathResult = mathResult,
            startPad = startPad,
            endPad = endPad,
        )

        LazyColumn(
            state = az.listState,
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { coords ->
                    az.listTopWindowY = coords.positionInWindow().y
                },
            contentPadding = PaddingValues(
                start = startPad,
                end = endPad,
                top = 6.dp,
                bottom = 48.dp,
            ),
        ) {
            // 1:1 item index alignment with filteredApps for TrueNiagaraAzController!
            itemsIndexed(
                items = filteredApps,
                key = { _, app -> "${app.packageName}:${app.activityName}" },
            ) { idx, app ->
                val showHeader = idx == 0 || filteredApps[idx - 1].sortKey != app.sortKey
                val isTargeted = az.isSlideLaunchArmed && az.targetedPackage == app.packageName
                SpatialAzAppRow(
                    app = app,
                    sectionHeader = if (showHeader) app.sortKey.toString() else null,
                    isTargeted = isTargeted,
                    showIcons = bundle.config.showDrawerIcons,
                    monochrome = bundle.config.showMonochromeIcons,
                    textScale = bundle.config.appTextScale,
                    leftHanded = leftHanded,
                    colors = colors,
                    onLaunch = { rect ->
                        az.closeDirectory()
                        bundle.onTriggerLaunch(app, rect)
                    },
                    onLongPress = {
                        bundle.onOpenContextMenu(app, app.packageName in bundle.favoritePackages)
                    },
                )
            }
        }
    }
}

@Composable
private fun SpatialAzTopBar(
    az: TrueNiagaraAzController,
    colors: SpatialGlassColors,
    leftHanded: Boolean,
    targetedAppLabel: String?,
    mathResult: String?,
    startPad: Dp,
    endPad: Dp,
) {
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    val clipboard = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = startPad, end = endPad, bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Leading icon button: 2.dp tighter padding on icon side (12.dp start vs 14.dp end)
            Row(
                modifier = Modifier
                    .spatialLiquidGlass(999.dp, colors.isDark, elevated = true)
                    .clickable { az.closeDirectory() }
                    .padding(start = 12.dp, end = 14.dp, top = 7.dp, bottom = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Canvas(modifier = Modifier.size(13.dp)) {
                    val path = Path().apply {
                        moveTo(size.width * 0.66f, size.height * 0.20f)
                        lineTo(size.width * 0.32f, size.height * 0.50f)
                        lineTo(size.width * 0.66f, size.height * 0.80f)
                    }
                    drawPath(
                        path = path,
                        color = colors.inkPrimary,
                        style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                }
                Text(
                    text = "Inicio",
                    color = colors.inkPrimary,
                    fontFamily = bodyFont,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
            }

            val armed = az.isSlideLaunchArmed && targetedAppLabel != null
            val arrow = if (leftHanded) "→" else "←"
            val statusText = when {
                armed -> "SOLTAR · ${targetedAppLabel!!.uppercase()}"
                az.isScrubbing -> "${az.activeLetter} · DESLIZA $arrow PARA ABRIR"
                else -> "FIJADO EN ${az.activeLetter} · TOCA UNA APP"
            }

            Box(
                modifier = Modifier
                    .then(
                        if (armed) {
                            Modifier.clip(RoundedCornerShape(999.dp)).background(colors.solidAccent)
                        } else {
                            Modifier.spatialLiquidGlass(999.dp, colors.isDark)
                        },
                    )
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text(
                    text = statusText,
                    color = if (armed) colors.inkOnSolid else colors.inkSecondary,
                    fontFamily = monoFont,
                    fontSize = 10.sp,
                    fontWeight = if (armed) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .spatialLiquidGlass(999.dp, colors.isDark)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (az.searchQuery.isEmpty()) {
                    Text(
                        text = "Buscar app o calcular...",
                        color = colors.inkTertiary,
                        fontFamily = bodyFont,
                        fontSize = 13.sp,
                    )
                }
                BasicTextField(
                    value = az.searchQuery,
                    onValueChange = { az.searchQuery = it },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = colors.inkPrimary,
                        fontFamily = bodyFont,
                        fontSize = 13.sp,
                    ),
                    cursorBrush = SolidColor(colors.accentRed),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (mathResult != null) {
                Text(
                    text = "= ${mathResult.replace('.', ',')}",
                    color = colors.inkOnSolid,
                    fontFamily = monoFont,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(colors.solidAccent)
                        .clickable { clipboard.setText(AnnotatedString(mathResult)) }
                        .padding(horizontal = 9.dp, vertical = 3.dp),
                )
            } else if (az.searchQuery.isNotEmpty()) {
                Text(
                    text = "LIMPIAR",
                    color = colors.accentRed,
                    fontFamily = monoFont,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { az.searchQuery = "" },
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SpatialAzAppRow(
    app: AppEntry,
    sectionHeader: String?,
    isTargeted: Boolean,
    showIcons: Boolean,
    monochrome: Boolean,
    textScale: Float,
    leftHanded: Boolean,
    colors: SpatialGlassColors,
    onLaunch: (Rect?) -> Unit,
    onLongPress: () -> Unit,
) {
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    var rowBounds by remember { mutableStateOf<Rect?>(null) }
    val targetProgress by animateFloatAsState(
        targetValue = if (isTargeted) 1f else 0f,
        animationSpec = tween(durationMillis = 110),
        label = "az_row_target",
    )
    val shiftSign = if (leftHanded) -1f else 1f

    Column(modifier = Modifier.fillMaxWidth()) {
        if (sectionHeader != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 6.dp, top = 10.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = sectionHeader,
                    color = colors.inkTertiary,
                    fontFamily = monoFont,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.3.sp,
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(0.5.dp)
                        .background(colors.hairline),
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coords ->
                    val b = coords.boundsInWindow()
                    rowBounds = Rect(b.left.roundToInt(), b.top.roundToInt(), b.right.roundToInt(), b.bottom.roundToInt())
                }
                .graphicsLayer {
                    translationX = shiftSign * 4.dp.toPx() * targetProgress
                    val s = 1f + 0.02f * targetProgress
                    scaleX = s
                    scaleY = s
                }
                .then(
                    if (isTargeted) {
                        Modifier.spatialLiquidGlass(999.dp, colors.isDark, elevated = true)
                    } else {
                        Modifier.clip(RoundedCornerShape(999.dp))
                    },
                )
                .combinedClickable(
                    onClick = { onLaunch(rowBounds) },
                    onLongClick = onLongPress,
                )
                .padding(start = 8.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (showIcons) {
                    IosSpatialGlassThemeIcon(
                        app = app,
                        isDark = colors.isDark,
                        inkColor = colors.inkPrimary,
                        accentColor = if (monochrome) colors.inkPrimary else colors.accentRed,
                        size = 34.dp,
                    )
                }
                Text(
                    text = app.displayLabel,
                    color = colors.inkPrimary,
                    fontFamily = bodyFont,
                    fontSize = (15.5f * textScale).sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (isTargeted) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(colors.solidAccent)
                        .padding(horizontal = 9.dp, vertical = 3.5.dp),
                ) {
                    Text(
                        text = "SOLTAR · ABRIR",
                        color = colors.inkOnSolid,
                        fontFamily = monoFont,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp,
                    )
                }
            }
        }
    }
}

/**
 * Edge Slim Translucent iOS Pill Scrubber + 144 Hz Curved Gaussian Wave (graphicsLayer only!)
 * + 52.dp Frosted Magnifying Loupe.
 */
@Composable
private fun BoxScope.SpatialOpticalAzScrubberAndLoupe(
    bundle: ExperienceBundle,
    az: TrueNiagaraAzController,
    colors: SpatialGlassColors,
    isMotionOff: Boolean,
) {
    val monoFont = LocalMonoFontFamily.current
    val bodyFont = LocalBodyFontFamily.current
    val leftHanded = bundle.config.leftHanded
    val filteredApps = remember(bundle.allApps, az.searchQuery) {
        val q = az.searchQuery.trim()
        if (q.isEmpty()) bundle.allApps else bundle.allApps.filter { it.displayLabel.contains(q, ignoreCase = true) }
    }
    val letterCounts = remember(filteredApps) {
        filteredApps.groupingBy { it.sortKey }.eachCount()
    }

    val waveDir = if (leftHanded) 1f else -1f
    val railAlignment = if (leftHanded) Alignment.CenterStart else Alignment.CenterEnd

    val loupeVisibility by animateFloatAsState(
        targetValue = if (az.isScrubbing) 1f else 0f,
        animationSpec = tween(durationMillis = if (isMotionOff) 0 else 150),
        label = "loupe_alpha",
    )

    // 52.dp Frosted Magnifying Loupe positioned purely in graphicsLayer
    Box(
        modifier = Modifier
            .align(if (leftHanded) Alignment.TopStart else Alignment.TopEnd)
            .padding(
                start = if (leftHanded) 82.dp else 0.dp,
                end = if (leftHanded) 0.dp else 82.dp,
            )
            .graphicsLayer {
                alpha = loupeVisibility
                val dragY = az.dragYState.floatValue.coerceAtLeast(0f)
                val targetWindowY = (az.railTopWindowY + dragY - 26.dp.toPx()).coerceAtLeast(72.dp.toPx())
                translationY = targetWindowY
                translationX = if (az.isSlideLaunchArmed) waveDir * 6.dp.toPx() else 0f
                val baseScale = 0.76f + 0.24f * loupeVisibility
                val armedScale = if (az.isSlideLaunchArmed) 0.92f else 1f
                scaleX = baseScale * armedScale
                scaleY = baseScale * armedScale
            }
            .size(52.dp)
            .spatialLiquidGlass(999.dp, colors.isDark, elevated = true),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = az.activeLetter.toString(),
                color = colors.inkPrimary,
                fontFamily = bodyFont,
                fontSize = 23.sp,
                fontWeight = FontWeight.Light,
            )
            val count = letterCounts[az.activeLetter] ?: 0
            Text(
                text = "$count ${if (count == 1) "app" else "apps"}",
                color = colors.inkSecondary,
                fontFamily = monoFont,
                fontSize = 8.5.sp,
            )
        }
    }

    // Slim Edge Translucent Pill Track
    Box(
        modifier = Modifier
            .align(railAlignment)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(top = 112.dp, bottom = 96.dp)
            .width(44.dp)
            .fillMaxHeight()
            .onGloballyPositioned { coords ->
                az.railTopWindowY = coords.positionInWindow().y
                az.railHeightPx = coords.size.height.coerceAtLeast(1)
            }
            .trueNiagaraAzRailGesture(
                controller = az,
                apps = filteredApps,
                leftHanded = leftHanded,
                hapticsEnabled = !isMotionOff,
                onLaunchApp = { app -> bundle.onTriggerLaunch(app, null) },
            )
            .padding(
                start = if (leftHanded) 6.dp else 0.dp,
                end = if (leftHanded) 0.dp else 6.dp,
            ),
        contentAlignment = if (leftHanded) Alignment.CenterStart else Alignment.CenterEnd,
    ) {
        val pillWidth = if (az.isScrubbing) 22.dp else 18.dp
        Column(
            modifier = Modifier
                .width(pillWidth)
                .fillMaxHeight()
                .spatialLiquidGlass(999.dp, colors.isDark, elevated = az.isScrubbing)
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            FULL_SPANISH_ALPHABET.forEachIndexed { idx, letter ->
                val isSelected = az.directoryOpen && az.activeLetterIndex == idx
                Box(
                    modifier = Modifier.graphicsLayer {
                        val dragY = az.dragYState.floatValue
                        if (az.isScrubbing && dragY >= 0f && !isMotionOff) {
                            val h = az.railHeightPx.coerceAtLeast(1).toFloat()
                            val exactIdx = (dragY / h).coerceIn(0f, 1f) * (FULL_SPANISH_ALPHABET.size - 1)
                            val dist = abs(idx - exactIdx)
                            val sigma = 2.55f
                            val bell = exp(-(dist * dist) / (2f * sigma * sigma))
                            translationX = waveDir * bell * 44.dp.toPx()
                            val s = 1f + bell * 0.58f
                            scaleX = s
                            scaleY = s
                        } else {
                            translationX = 0f
                            scaleX = 1f
                            scaleY = 1f
                        }
                    },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = letter.toString(),
                        color = if (isSelected) colors.inkPrimary else colors.inkTertiary,
                        fontFamily = monoFont,
                        fontSize = 9.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    )
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .align(if (leftHanded) Alignment.CenterStart else Alignment.CenterEnd)
                                .graphicsLayer {
                                    translationX = if (leftHanded) -4.dp.toPx() else 4.dp.toPx()
                                }
                                .size(3.5.dp)
                                .clip(CircleShape)
                                .background(colors.accentRed),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Spatial Frosted Modal Sheet Host (Concentric: 32.dp outer - 14.dp padding = 18.dp inner cards).
 */
@Composable
private fun SpatialModalSheetHost(
    sheetType: SpatialSheetType,
    bundle: ExperienceBundle,
    colors: SpatialGlassColors,
    isMotionOff: Boolean,
    onDismiss: () -> Unit,
) {
    var retainedSheet by remember { mutableStateOf(SpatialSheetType.WEATHER) }
    if (sheetType != SpatialSheetType.NONE) {
        retainedSheet = sheetType
    }

    AnimatedVisibility(
        visible = sheetType != SpatialSheetType.NONE,
        enter = fadeIn(tween(if (isMotionOff) 0 else 240)),
        exit = fadeOut(tween(if (isMotionOff) 0 else 180, easing = SpatialExitEasing)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.scrim)
                .pointerInput(Unit) { detectTapGestures { onDismiss() } }
                .navigationBarsPadding()
                .padding(14.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 580.dp)
                    .animateEnterExit(
                        enter = slideInVertically(
                            animationSpec = tween(if (isMotionOff) 0 else 360, easing = SpatialSpringEnter),
                            initialOffsetY = { it / 4 },
                        ) + scaleIn(
                            animationSpec = tween(if (isMotionOff) 0 else 360, easing = SpatialSpringEnter),
                            initialScale = 0.95f,
                        ),
                        exit = slideOutVertically(
                            animationSpec = tween(if (isMotionOff) 0 else 200, easing = SpatialExitEasing),
                            targetOffsetY = { it / 5 },
                        ),
                    )
                    .spatialLiquidGlass(32.dp, colors.isDark, elevated = true, sheetLayer = true)
                    .pointerInput(Unit) { detectTapGestures { /* Consume taps inside sheet */ } }
                    .padding(14.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .width(38.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(colors.inkTertiary)
                        .align(Alignment.CenterHorizontally),
                )

                when (retainedSheet) {
                    SpatialSheetType.WEATHER -> FrostedWeatherSpatialSheet(
                        weather = bundle.weather,
                        colors = colors,
                        isMotionOff = isMotionOff,
                        onClose = onDismiss,
                    )
                    SpatialSheetType.ENERGY_MEDIA -> FrostedEnergyMediaSheet(
                        batteryFleet = bundle.batteryFleet,
                        activeMedia = bundle.activeMedia,
                        colors = colors,
                        onPlayPause = bundle.callbacks.onMediaPlayPause,
                        onPrev = bundle.callbacks.onMediaPrev,
                        onNext = bundle.callbacks.onMediaNext,
                        onClose = onDismiss,
                    )
                    SpatialSheetType.CALCULATOR -> FrostedCalculatorSpatialSheet(
                        colors = colors,
                        hapticsEnabled = !isMotionOff,
                        onClose = onDismiss,
                    )
                    SpatialSheetType.NONE -> Unit
                }
            }
        }
    }
}

@Composable
private fun SpatialSheetHeader(
    eyebrow: String,
    title: String,
    colors: SpatialGlassColors,
    onClose: () -> Unit,
) {
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = eyebrow,
                color = colors.inkSecondary,
                fontFamily = monoFont,
                fontSize = 10.sp,
                letterSpacing = 1.0.sp,
            )
            Text(
                text = title,
                color = colors.inkPrimary,
                fontFamily = bodyFont,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = (-0.4).sp,
            )
        }

        Box(
            modifier = Modifier
                .size(32.dp)
                .spatialLiquidGlass(999.dp, colors.isDark, elevated = true)
                .clickable(onClick = onClose),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(12.dp)) {
                val s = 1.7.dp.toPx()
                drawLine(colors.inkSecondary, Offset(0f, 0f), Offset(size.width, size.height), s, StrokeCap.Round)
                drawLine(colors.inkSecondary, Offset(size.width, 0f), Offset(0f, size.height), s, StrokeCap.Round)
            }
        }
    }
}

@Composable
private fun FrostedWeatherSpatialSheet(
    weather: WeatherState,
    colors: SpatialGlassColors,
    isMotionOff: Boolean,
    onClose: () -> Unit,
) {
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current

    val feelsLike = remember(weather.tempC, weather.humidityPct, weather.windKmh) {
        val windCool = (weather.windKmh / 12)
        val humidWarm = if (weather.humidityPct > 70 && weather.tempC >= 20) 1 else 0
        weather.tempC - windCool + humidWarm
    }

    val points = remember(weather.hourly, weather.tempC, weather.rainProbPct) {
        weather.hourly.take(5).takeIf { it.size >= 3 } ?: listOf(
            HourlyForecastPoint("AHORA", weather.tempC, weather.rainProbPct, weather.rainProbPct >= 45),
            HourlyForecastPoint("+2h", weather.tempC + 2, (weather.rainProbPct - 5).coerceAtLeast(0), false),
            HourlyForecastPoint("+4h", weather.tempC + 1, (weather.rainProbPct + 15).coerceAtMost(100), weather.rainProbPct >= 30),
            HourlyForecastPoint("+6h", weather.tempC - 1, weather.rainProbPct, weather.rainProbPct >= 45),
            HourlyForecastPoint("+8h", weather.tempC - 3, (weather.rainProbPct - 10).coerceAtLeast(0), false),
        )
    }

    val tipText = remember(weather) {
        when {
            weather.rainProbPct >= 55 -> "Probabilidad alta de precipitación (${weather.rainProbPct}%). Lleva paraguas o prenda impermeable si sales en las próximas horas."
            weather.tempC >= 28 -> "Ambiente cálido (${weather.tempC} °C) con ${weather.humidityPct}% de humedad. Prioriza hidratación y sombra en exteriores."
            weather.tempC <= 11 -> "Ambiente fresco (${weather.tempC} °C, sensación de ${feelsLike} °C). Recomendable abrigo térmico ligero."
            weather.windKmh >= 24 -> "Ráfagas moderadas de ${weather.windKmh} km/h. Sensación térmica ligeramente inferior (${feelsLike} °C)."
            else -> "Condiciones estables (${weather.conditionLabel.lowercase(Locale("es", "ES"))}) con humedad al ${weather.humidityPct}%. Ventana óptima para desplazamientos."
        }
    }

    SpatialSheetHeader(
        eyebrow = "ATMOSFERA EN TIEMPO REAL · LLUVIA ${weather.rainProbPct}%",
        title = "Pronóstico Espacial",
        colors = colors,
        onClose = onClose,
    )

    // Concentric inner card: 32.dp sheet - 14.dp padding = 18.dp inner radius
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .spatialLiquidGlass(18.dp, colors.isDark)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = "${weather.tempC}°",
                color = colors.inkPrimary,
                fontFamily = bodyFont,
                fontSize = 50.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = (-2.0).sp,
                style = TextStyle(fontFeatureSettings = "tnum"),
            )
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = weather.conditionLabel.lowercase(Locale("es", "ES"))
                        .replaceFirstChar { it.titlecase(Locale("es", "ES")) },
                    color = colors.inkPrimary,
                    fontFamily = bodyFont,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = "SENSACIÓN ${feelsLike}° · VIENTO ${weather.windKmh} KM/H",
                    color = colors.inkSecondary,
                    fontFamily = monoFont,
                    fontSize = 10.5.sp,
                )
            }
        }

        HourlyTemperatureSplineCanvas(
            points = points,
            colors = colors,
            isMotionOff = isMotionOff,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            points.forEach { pt ->
                val highlight = pt.isRainy
                Text(
                    text = "${pt.hourLabel} · ${pt.tempC}°",
                    color = if (highlight) colors.accentRed else colors.inkSecondary,
                    fontFamily = monoFont,
                    fontSize = 10.sp,
                    fontWeight = if (highlight) FontWeight.SemiBold else FontWeight.Normal,
                )
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        WeatherMetricCard("Humedad", "${weather.humidityPct}%", colors, Modifier.weight(1f))
        WeatherMetricCard("Sensación", "${feelsLike}°C", colors, Modifier.weight(1f))
        WeatherMetricCard("Lluvia", "${weather.rainProbPct}%", colors, Modifier.weight(1f))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .spatialLiquidGlass(18.dp, colors.isDark)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = "CONSEJO CONTEXTUAL AURA",
            color = colors.inkSecondary,
            fontFamily = monoFont,
            fontSize = 9.5.sp,
            letterSpacing = 0.8.sp,
        )
        Text(
            text = tipText,
            color = colors.inkPrimary,
            fontFamily = bodyFont,
            fontSize = 12.5.sp,
            lineHeight = 18.sp,
        )
    }
}

@Composable
private fun WeatherMetricCard(
    label: String,
    value: String,
    colors: SpatialGlassColors,
    modifier: Modifier = Modifier,
) {
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    Column(
        modifier = modifier
            .spatialLiquidGlass(18.dp, colors.isDark)
            .padding(horizontal = 10.dp, vertical = 11.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(
            text = label.uppercase(Locale("es", "ES")),
            color = colors.inkSecondary,
            fontFamily = monoFont,
            fontSize = 9.5.sp,
            letterSpacing = 0.6.sp,
        )
        Text(
            text = value,
            color = colors.inkPrimary,
            fontFamily = bodyFont,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            style = TextStyle(fontFeatureSettings = "tnum"),
        )
    }
}

@Composable
private fun HourlyTemperatureSplineCanvas(
    points: List<HourlyForecastPoint>,
    colors: SpatialGlassColors,
    isMotionOff: Boolean,
) {
    val reveal = remember { Animatable(if (isMotionOff) 1f else 0f) }
    LaunchedEffect(isMotionOff) {
        if (!isMotionOff) {
            reveal.animateTo(1f, tween(durationMillis = 480, easing = SpatialSpringEnter))
        } else {
            reveal.snapTo(1f)
        }
    }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(82.dp),
    ) {
        if (points.size < 2) return@Canvas
        val pReveal = reveal.value
        val minT = points.minOf { it.tempC }.toFloat()
        val maxT = (points.maxOf { it.tempC }.toFloat()).coerceAtLeast(minT + 1f)
        val padX = 10.dp.toPx()
        val topPad = 14.dp.toPx()
        val botPad = 14.dp.toPx()
        val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
        val usableH = (size.height - topPad - botPad).coerceAtLeast(1f)

        val coords = points.mapIndexed { idx, pt ->
            val x = padX + (idx.toFloat() / (points.size - 1)) * usableW
            val norm = (pt.tempC - minT) / (maxT - minT)
            val targetY = topPad + (1f - norm) * usableH
            val midY = topPad + usableH * 0.5f
            Offset(x, midY + (targetY - midY) * pReveal)
        }

        val curvePath = Path().apply {
            moveTo(coords.first().x, coords.first().y)
            for (i in 0 until coords.lastIndex) {
                val a = coords[i]
                val b = coords[i + 1]
                val midX = (a.x + b.x) * 0.5f
                cubicTo(midX, a.y, midX, b.y, b.x, b.y)
            }
        }

        val fillPath = Path().apply {
            addPath(curvePath)
            lineTo(coords.last().x, size.height)
            lineTo(coords.first().x, size.height)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(colors.inkPrimary.copy(alpha = 0.22f * pReveal), Color.Transparent),
                startY = 0f,
                endY = size.height,
            ),
        )
        drawPath(
            path = curvePath,
            color = colors.inkPrimary,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
        )

        coords.forEachIndexed { idx, ptOffset ->
            val rainy = points[idx].isRainy
            drawCircle(
                color = if (rainy) colors.accentRed else colors.inkPrimary,
                radius = if (rainy) 4.dp.toPx() else 3.dp.toPx(),
                center = ptOffset,
            )
        }
    }
}

@Composable
private fun FrostedEnergyMediaSheet(
    batteryFleet: BatteryFleetState,
    activeMedia: ActiveMediaState?,
    colors: SpatialGlassColors,
    onPlayPause: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onClose: () -> Unit,
) {
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    val isPlaying = activeMedia?.isPlaying == true

    SpatialSheetHeader(
        eyebrow = "ECOSISTEMA BLUETOOTH & ENERGÍA",
        title = "Audio & Batería",
        colors = colors,
        onClose = onClose,
    )

    // 18.dp concentric Media Transport Card
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .spatialLiquidGlass(18.dp, colors.isDark)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val artBitmap = remember(activeMedia?.artwork) { activeMedia?.artwork?.asImageBitmap() }
            if (artBitmap != null) {
                Image(
                    bitmap = artBitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, colors.imageOutline, RoundedCornerShape(10.dp)),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .spatialLiquidGlass(10.dp, colors.isDark, elevated = true),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "♫",
                        color = colors.inkPrimary,
                        fontSize = 18.sp,
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = activeMedia?.title?.ifBlank { "Sin reproducción activa" } ?: "Sin reproducción activa",
                    color = colors.inkPrimary,
                    fontFamily = bodyFont,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = activeMedia?.artist?.ifBlank { "AUDIO ESPACIAL LISTO" }?.uppercase() ?: "CONECTA TUS AURICULARES O APP",
                    color = colors.inkSecondary,
                    fontFamily = monoFont,
                    fontSize = 10.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Text(
                text = if (isPlaying) "● EN VIVO" else "EN ESPERA",
                color = if (isPlaying) colors.accentRed else colors.inkTertiary,
                fontFamily = monoFont,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }

        if (activeMedia != null && activeMedia.durationMs > 0L) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(colors.ringTrack),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(activeMedia.progressFraction)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(colors.inkPrimary),
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MediaSkipCircleButton(isNext = false, colors = colors, onClick = onPrev)
            OpticalPlayPauseCircleButton(
                isPlaying = isPlaying,
                sizeDp = 54.dp,
                solidActive = true,
                colors = colors,
                onClick = onPlayPause,
            )
            MediaSkipCircleButton(isNext = true, colors = colors, onClick = onNext)
        }
    }

    // 18.dp concentric Battery Fleet Telemetry Card
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .spatialLiquidGlass(18.dp, colors.isDark)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Text(
            text = "NIVELES REALES DE ENERGÍA",
            color = colors.inkSecondary,
            fontFamily = monoFont,
            fontSize = 9.5.sp,
            letterSpacing = 0.8.sp,
        )

        val phoneLabel = "Teléfono · ${batteryFleet.tempC.roundToInt()} °C (${batteryFleet.estimatedHoursText})"
        BatteryTelemetryBarRow(
            name = phoneLabel,
            pct = batteryFleet.phonePct,
            highlightRed = batteryFleet.phonePct <= 18,
            colors = colors,
        )

        if (batteryFleet.devices.isEmpty()) {
            Text(
                text = "Sin periféricos Bluetooth con telemetría activa.",
                color = colors.inkSecondary,
                fontFamily = bodyFont,
                fontSize = 12.5.sp,
            )
        } else {
            batteryFleet.devices.forEach { bt ->
                BatteryTelemetryBarRow(
                    name = bt.name,
                    pct = bt.batteryPct,
                    highlightRed = bt.batteryPct <= 15,
                    colors = colors,
                )
            }
        }
    }
}

@Composable
private fun MediaSkipCircleButton(
    isNext: Boolean,
    colors: SpatialGlassColors,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .spatialLiquidGlass(999.dp, colors.isDark, elevated = true)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(15.dp)) {
            val w = size.width
            val h = size.height
            if (isNext) {
                val tri = Path().apply {
                    moveTo(w * 0.16f, h * 0.20f)
                    lineTo(w * 0.68f, h * 0.50f)
                    lineTo(w * 0.16f, h * 0.80f)
                    close()
                }
                drawPath(tri, colors.inkPrimary)
                drawRoundRect(
                    color = colors.inkPrimary,
                    topLeft = Offset(w * 0.74f, h * 0.20f),
                    size = Size(w * 0.12f, h * 0.60f),
                    cornerRadius = CornerRadius(2f, 2f),
                )
            } else {
                drawRoundRect(
                    color = colors.inkPrimary,
                    topLeft = Offset(w * 0.14f, h * 0.20f),
                    size = Size(w * 0.12f, h * 0.60f),
                    cornerRadius = CornerRadius(2f, 2f),
                )
                val tri = Path().apply {
                    moveTo(w * 0.84f, h * 0.20f)
                    lineTo(w * 0.32f, h * 0.50f)
                    lineTo(w * 0.84f, h * 0.80f)
                    close()
                }
                drawPath(tri, colors.inkPrimary)
            }
        }
    }
}

@Composable
private fun BatteryTelemetryBarRow(
    name: String,
    pct: Int,
    highlightRed: Boolean,
    colors: SpatialGlassColors,
) {
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    val clamped = pct.coerceIn(0, 100)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = name,
            color = colors.inkPrimary,
            fontFamily = bodyFont,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(82.dp)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(colors.ringTrack),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(clamped / 100f)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(if (highlightRed) colors.accentRed else colors.inkPrimary),
                )
            }
            Text(
                text = "$clamped%",
                color = colors.inkPrimary,
                fontFamily = monoFont,
                fontSize = 11.5.sp,
                style = TextStyle(fontFeatureSettings = "tnum"),
                modifier = Modifier.width(34.dp),
                textAlign = TextAlign.End,
            )
        }
    }
}

/**
 * Frosted iOS × Nothing Calculator Sheet powered by [evaluateMathOrNull].
 * Concentric 18.dp display & keycaps inside 32.dp sheet (14.dp padding).
 */
@Composable
private fun FrostedCalculatorSpatialSheet(
    colors: SpatialGlassColors,
    hapticsEnabled: Boolean,
    onClose: () -> Unit,
) {
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    val haptics = LocalHapticFeedback.current
    val clipboard = LocalClipboardManager.current

    var expression by remember { mutableStateOf("") }
    var displayVal by remember { mutableStateOf("0") }
    var resetOnDigit by remember { mutableStateOf(false) }

    fun onKey(key: String) {
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        val next = applyCalculatorToken(expression, displayVal, resetOnDigit, key)
        expression = next.first
        displayVal = next.second
        resetOnDigit = next.third
    }

    SpatialSheetHeader(
        eyebrow = "PRECISIÓN ÓPTICA · TOCA EL RESULTADO PARA COPIAR",
        title = "Calculadora",
        colors = colors,
        onClose = onClose,
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .spatialLiquidGlass(18.dp, colors.isDark)
            .clickable {
                clipboard.setText(AnnotatedString(displayVal))
                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = expression.replace('.', ','),
            color = colors.inkSecondary,
            fontFamily = monoFont,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = displayVal.replace('.', ','),
            color = colors.inkPrimary,
            fontFamily = bodyFont,
            fontSize = 36.sp,
            fontWeight = FontWeight.Light,
            letterSpacing = (-1.0).sp,
            style = TextStyle(fontFeatureSettings = "tnum"),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }

    val rows = remember {
        listOf(
            listOf("AC", "±", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "−"),
            listOf("1", "2", "3", "+"),
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { rowKeys ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rowKeys.forEach { k ->
                    val isOp = k in setOf("AC", "±", "%", "÷", "×", "−", "+")
                    CalculatorKeyButton(
                        label = k,
                        isOperator = isOp,
                        isEquals = false,
                        colors = colors,
                        onClick = { onKey(k) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CalculatorKeyButton("0", false, false, colors, { onKey("0") }, Modifier.weight(2f))
            CalculatorKeyButton(",", false, false, colors, { onKey(",") }, Modifier.weight(1f))
            CalculatorKeyButton("=", false, true, colors, { onKey("=") }, Modifier.weight(1f))
        }
    }
}

private fun applyCalculatorToken(
    expr: String,
    current: String,
    resetOnDigit: Boolean,
    key: String,
): Triple<String, String, Boolean> {
    if (key == "AC") return Triple("", "0", false)
    if (key.length == 1 && key[0].isDigit()) {
        val nextCur = if (current == "0" || current == "Indefinido" || resetOnDigit) {
            key
        } else if (current.length < 12) {
            current + key
        } else {
            current
        }
        val nextExpr = if (resetOnDigit && expr.endsWith("=")) "" else expr
        return Triple(nextExpr, nextCur, false)
    }
    if (key == ",") {
        if (resetOnDigit || current == "Indefinido") return Triple(if (expr.endsWith("=")) "" else expr, "0.", false)
        return if ('.' in current) Triple(expr, current, false) else Triple(expr, "$current.", false)
    }
    if (key == "±") {
        val v = current.toDoubleOrNull() ?: return Triple(expr, current, resetOnDigit)
        val flipped = if (v == 0.0) "0" else if (current.startsWith("-")) current.drop(1) else "-$current"
        return Triple(expr, flipped, false)
    }
    if (key == "%") {
        val res = evaluateMathOrNull("$current/100") ?: "0"
        return Triple(expr, res, true)
    }
    if (key in setOf("+", "−", "×", "÷")) {
        val safeCur = if (current == "Indefinido") "0" else current
        val base = if (expr.isNotEmpty() && !expr.endsWith("=")) {
            val pendingAscii = (expr + safeCur).replace('×', '*').replace('÷', '/').replace('−', '-')
            evaluateMathOrNull(pendingAscii) ?: safeCur
        } else {
            safeCur
        }
        return Triple("$base$key", base, true)
    }
    if (key == "=") {
        if (expr.isEmpty() || expr.endsWith("=")) return Triple(expr, current, true)
        val fullDisplay = "$expr$current"
        val ascii = fullDisplay.replace('×', '*').replace('÷', '/').replace('−', '-')
        val evaluated = evaluateMathOrNull(ascii) ?: "Indefinido"
        return Triple("$fullDisplay=", evaluated, true)
    }
    return Triple(expr, current, resetOnDigit)
}

@Composable
private fun CalculatorKeyButton(
    label: String,
    isOperator: Boolean,
    isEquals: Boolean,
    colors: SpatialGlassColors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bodyFont = LocalBodyFontFamily.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        label = "calc_key_scale",
    )

    Box(
        modifier = modifier
            .height(48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (isEquals) {
                    Modifier.clip(RoundedCornerShape(18.dp)).background(colors.solidAccent)
                } else {
                    Modifier.spatialLiquidGlass(18.dp, colors.isDark, elevated = isOperator)
                },
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (isEquals) colors.inkOnSolid else colors.inkPrimary,
            fontFamily = bodyFont,
            fontSize = 18.sp,
            fontWeight = when {
                isEquals -> FontWeight.SemiBold
                isOperator -> FontWeight.Medium
                else -> FontWeight.Normal
            },
        )
    }
}

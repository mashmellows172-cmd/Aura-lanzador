package com.laura.launcher.feature.home

import android.content.Intent
import android.graphics.Rect
import android.provider.AlarmClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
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
import com.laura.launcher.core.designsystem.motion.CalmSharpEasing
import com.laura.launcher.core.designsystem.theme.LocalBodyFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMonoFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMotionConfig
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import com.laura.launcher.feature.notifications.ActiveMediaState
import com.laura.launcher.feature.notifications.LauncherNotification
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.time.LocalDateTime
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

private val CmfEaseOutCubic = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val CmfExitEasing = CubicBezierEasing(0.7f, 0f, 0.84f, 0f)
private val CmfInternationalOrange = Color(0xFFFF4D00)
private val SpanishLocale = Locale("es", "ES")

@Immutable
private data class CmfHardwareTokens(
    val isDark: Boolean,
    val finishName: String,
    val chassisBg: Color,
    val panelBg: Color,
    val keycapBg: Color,
    val keycapActive: Color,
    val wellBg: Color,
    val lcdBg: Color,
    val ink1: Color,
    val ink2: Color,
    val ink3: Color,
    val hairline: Color,
    val hairlineStrong: Color,
    val keycapTopBevel: Color,
    val keycapRing: Color,
    val imageOutline: Color,
    val dialPlate: Color,
    val knurlLine: Color,
    val accent: Color,
    val accentSoft: Color,
    val accentRing: Color,
)

private fun resolveCmfHardwareTokens(isDark: Boolean): CmfHardwareTokens =
    if (!isDark) {
        CmfHardwareTokens(
            isDark = false,
            finishName = "CERÁMICA",
            chassisBg = Color(0xFFECE9E2),
            panelBg = Color(0xFFF3F0E9),
            keycapBg = Color(0xFFF7F5F0),
            keycapActive = Color(0xFFEFECE4),
            wellBg = Color(0xFFE1DDD4),
            lcdBg = Color(0xFFE4E1D7),
            ink1 = Color(0xFF141413),
            ink2 = Color(0xFF57544E),
            ink3 = Color(0xFF8C877E),
            hairline = Color(0x17000000),
            hairlineStrong = Color(0x29000000),
            keycapTopBevel = Color(0xD9FFFFFF),
            keycapRing = Color(0x14000000),
            imageOutline = Color(0x1A000000),
            dialPlate = Color(0xF2F7F5F0),
            knurlLine = Color(0x2E141413),
            accent = CmfInternationalOrange,
            accentSoft = Color(0x1CFF4D00),
            accentRing = Color(0x47FF4D00),
        )
    } else {
        CmfHardwareTokens(
            isDark = true,
            finishName = "CARBÓN",
            chassisBg = Color(0xFF0E0F12),
            panelBg = Color(0xFF121418),
            keycapBg = Color(0xFF17191E),
            keycapActive = Color(0xFF1E2128),
            wellBg = Color(0xFF090A0C),
            lcdBg = Color(0xFF121418),
            ink1 = Color(0xFFF4F4F6),
            ink2 = Color(0xFF9A9EA8),
            ink3 = Color(0xFF5E626E),
            hairline = Color(0x14FFFFFF),
            hairlineStrong = Color(0x29FFFFFF),
            keycapTopBevel = Color(0x14FFFFFF),
            keycapRing = Color(0x17FFFFFF),
            imageOutline = Color(0x1AFFFFFF),
            dialPlate = Color(0xF517191E),
            knurlLine = Color(0x38F4F4F6),
            accent = CmfInternationalOrange,
            accentSoft = Color(0x26FF4D00),
            accentRing = Color(0x66FF4D00),
        )
    }

private fun Modifier.cmfTactileKeycap(
    tokens: CmfHardwareTokens,
    radius: Dp,
    pressed: Boolean = false,
    lit: Boolean = false,
    fillOverride: Color? = null,
): Modifier {
    val shape = RoundedCornerShape(radius)
    val fill = fillOverride ?: if (pressed) tokens.keycapActive else tokens.keycapBg
    val borderColor = if (lit) tokens.accent else tokens.keycapRing
    val borderWidth = if (lit) 1.5.dp else 1.dp
    val elevation = when {
        tokens.isDark -> 0.dp
        pressed -> 0.5.dp
        else -> 2.5.dp
    }
    return this
        .graphicsLayer {
            translationY = if (pressed) 1.5.dp.toPx() else 0f
        }
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = 0.16f),
            spotColor = Color.Black.copy(alpha = 0.18f),
        )
        .clip(shape)
        .background(fill, shape)
        .drawWithContent {
            drawContent()
            if (!pressed && fillOverride == null) {
                drawLine(
                    color = tokens.keycapTopBevel,
                    start = Offset(radius.toPx() * 0.55f, 1.dp.toPx()),
                    end = Offset(size.width - radius.toPx() * 0.55f, 1.dp.toPx()),
                    strokeWidth = 1.dp.toPx(),
                )
            }
        }
        .border(borderWidth, borderColor, shape)
}

private fun Modifier.cmfRecessedWell(
    tokens: CmfHardwareTokens,
    radius: Dp,
): Modifier {
    val shape = RoundedCornerShape(radius)
    val innerShadowAlpha = if (tokens.isDark) 0.42f else 0.08f
    return this
        .clip(shape)
        .background(tokens.wellBg, shape)
        .drawWithContent {
            drawContent()
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Black.copy(alpha = innerShadowAlpha), Color.Transparent),
                    startY = 0f,
                    endY = 7.dp.toPx(),
                ),
            )
        }
        .border(1.dp, tokens.hairline, shape)
}

/**
 * Propuesta 03: CMF × Teenage Engineering Tactile Instrument.
 * Industrial hardware launcher in Braun Ceramic Light & Anodized Carbon Dark.
 */
@Composable
internal fun Experience03CmfInstrumentScreen(bundle: ExperienceBundle) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val haptics = LocalHapticFeedback.current

    var finishOverride by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(palette.isDark) { finishOverride = null }
    val isDarkFinish = finishOverride ?: palette.isDark
    val baseTokens = remember(isDarkFinish) { resolveCmfHardwareTokens(isDarkFinish) }
    val animChassisBg by animateColorAsState(
        targetValue = baseTokens.chassisBg,
        animationSpec = tween(320, easing = CalmSharpEasing),
        label = "cmfChassisBg",
    )
    val tokens = remember(baseTokens, animChassisBg) { baseTokens.copy(chassisBg = animChassisBg) }

    val az = rememberTrueNiagaraAzController()
    val torch = rememberHardwareTorchController()

    var calcOpen by remember { mutableStateOf(false) }
    var expandedNotifPkg by remember { mutableStateOf<String?>(null) }
    var mediaDismissedKey by remember { mutableStateOf<String?>(null) }
    var rootTopWindowY by remember { mutableFloatStateOf(0f) }
    var rootHeightPx by remember { mutableIntStateOf(1) }

    LaunchedEffect(bundle.activeMedia?.packageName, bundle.activeMedia?.title, bundle.activeMedia?.isPlaying) {
        if (bundle.activeMedia?.isPlaying == true) {
            mediaDismissedKey = null
        }
    }
    LaunchedEffect(az.isScrubbing) {
        if (az.isScrubbing) {
            calcOpen = false
            if (az.searchQuery.isNotEmpty()) az.searchQuery = ""
        }
    }
    LaunchedEffect(az.directoryOpen) {
        if (az.directoryOpen) {
            calcOpen = false
        }
    }
    LaunchedEffect(bundle.config.homeReturnSignal) {
        if (bundle.config.homeReturnSignal > 0) {
            az.closeDirectory()
            calcOpen = false
            expandedNotifPkg = null
        }
    }

    BackHandler(enabled = calcOpen || az.directoryOpen || expandedNotifPkg != null) {
        when {
            calcOpen -> calcOpen = false
            az.directoryOpen -> az.closeDirectory()
            expandedNotifPkg != null -> expandedNotifPkg = null
        }
    }

    val directoryApps = remember(bundle.allApps, az.searchQuery) {
        val q = az.searchQuery.trim()
        if (q.isEmpty()) {
            bundle.allApps
        } else {
            bundle.allApps.filter { it.displayLabel.contains(q, ignoreCase = true) }
        }
    }
    val leftHanded = bundle.config.leftHanded
    val contentStartPad = if (leftHanded) 42.dp else 18.dp
    val contentEndPad = if (leftHanded) 18.dp else 42.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.chassisBg)
            .onGloballyPositioned { coords ->
                rootTopWindowY = coords.positionInWindow().y
                rootHeightPx = coords.size.height.coerceAtLeast(1)
            },
    ) {
        CmfArchitecturalGridBackdrop(tokens = tokens)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            CmfTopMachinedHeader(
                tokens = tokens,
                clockScale = bundle.config.clockScale,
                onToggleFinish = {
                    if (motion.hapticsEnabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    finishOverride = !isDarkFinish
                },
                onOpenSettings = bundle.callbacks.onOpenSettings,
                modifier = Modifier.padding(
                    start = contentStartPad,
                    end = contentEndPad,
                    top = 10.dp,
                    bottom = 8.dp,
                ),
            )

            CmfRecessedLcdTelemetry(
                weather = bundle.weather,
                batteryFleet = bundle.batteryFleet,
                hapticsEnabled = motion.hapticsEnabled,
                tokens = tokens,
                onRefreshTelemetry = {
                    bundle.callbacks.onRefreshWeather()
                    bundle.callbacks.onRefreshBattery()
                },
                modifier = Modifier.padding(
                    start = contentStartPad,
                    end = contentEndPad,
                    bottom = 8.dp,
                ),
            )

            val mediaKey = bundle.activeMedia?.let { "${it.packageName}:${it.title}" }
            val showVinyl = bundle.activeMedia != null &&
                (bundle.activeMedia.isPlaying || mediaDismissedKey != mediaKey)

            CmfGroovedVinylStrip(
                visible = showVinyl,
                media = bundle.activeMedia,
                batteryFleet = bundle.batteryFleet,
                tokens = tokens,
                onPlayPause = bundle.callbacks.onMediaPlayPause,
                onNext = bundle.callbacks.onMediaNext,
                onDismissPaused = { mediaDismissedKey = mediaKey },
                onOpenPlayer = {
                    val pkg = bundle.activeMedia?.packageName ?: return@CmfGroovedVinylStrip
                    val target = bundle.allApps.firstOrNull { it.packageName == pkg }
                    if (target != null) bundle.onTriggerLaunch(target, null)
                },
                modifier = Modifier.padding(start = contentStartPad, end = contentEndPad),
            )

            CmfCenterViewport(
                bundle = bundle,
                az = az,
                directoryApps = directoryApps,
                expandedNotifPkg = expandedNotifPkg,
                onToggleNotifPkg = { pkg ->
                    expandedNotifPkg = if (expandedNotifPkg == pkg) null else pkg
                },
                tokens = tokens,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(
                        start = contentStartPad,
                        end = contentEndPad,
                        top = 2.dp,
                        bottom = 8.dp,
                    ),
            )
        }

        CmfKnurledThumbWheel(
            az = az,
            apps = directoryApps,
            leftHanded = leftHanded,
            hapticsEnabled = motion.hapticsEnabled,
            tokens = tokens,
            onLaunchApp = { app -> bundle.onTriggerLaunch(app, null) },
            modifier = Modifier
                .align(if (leftHanded) Alignment.CenterStart else Alignment.CenterEnd)
                .padding(
                    top = 152.dp,
                    bottom = 96.dp,
                    start = if (leftHanded) 4.dp else 0.dp,
                    end = if (leftHanded) 0.dp else 4.dp,
                ),
        )

        CmfRotaryDialArcOverlay(
            az = az,
            leftHanded = leftHanded,
            rootTopWindowY = rootTopWindowY,
            rootHeightPx = rootHeightPx,
            tokens = tokens,
            modifier = Modifier.align(if (leftHanded) Alignment.TopStart else Alignment.TopEnd),
        )

        CmfInstrumentBottomLayer(
            bundle = bundle,
            az = az,
            torch = torch,
            calcOpen = calcOpen,
            hapticsEnabled = motion.hapticsEnabled,
            tokens = tokens,
            onToggleCalc = {
                if (motion.hapticsEnabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                calcOpen = !calcOpen
            },
            onCloseCalc = { calcOpen = false },
        )

        CmfChassisScrewAccent(
            tokens = tokens,
            leftHanded = leftHanded,
            modifier = Modifier
                .align(if (leftHanded) Alignment.BottomEnd else Alignment.BottomStart)
                .navigationBarsPadding()
                .padding(bottom = 26.dp, start = 3.dp, end = 3.dp),
        )

        CmfTorchBeamOverlay(levelPct = torch.levelPct)
    }
}

@Composable
private fun BoxScope.CmfInstrumentBottomLayer(
    bundle: ExperienceBundle,
    az: TrueNiagaraAzController,
    torch: HardwareTorchController,
    calcOpen: Boolean,
    hapticsEnabled: Boolean,
    tokens: CmfHardwareTokens,
    onToggleCalc: () -> Unit,
    onCloseCalc: () -> Unit,
) {
    Column(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CmfBraunCalculatorDrawer(
            visible = calcOpen,
            hapticsEnabled = hapticsEnabled,
            tokens = tokens,
            onClose = onCloseCalc,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 6.dp),
        )

        ErgonomicThreeSlotDock(
            slots = bundle.config.dockSlots,
            activeAiProviderId = bundle.config.selectedAiProvider,
            allApps = bundle.allApps,
            torch = torch,
            azDirectoryOpen = az.directoryOpen,
            dockSurfaceColor = tokens.panelBg,
            slotElevatedColor = tokens.keycapBg,
            borderColor = tokens.hairlineStrong,
            topHighlightColor = tokens.keycapTopBevel,
            textPrimary = tokens.ink1,
            textSecondary = tokens.ink2,
            accentColor = tokens.accent,
            cornerRadiusDp = 28,
            onSelectAiProvider = bundle.callbacks.onSelectAiProvider,
            onSetDockSlot = bundle.callbacks.onSetDockSlot,
            onToggleCalc = onToggleCalc,
            onOpenSearch = { az.directoryOpen = true },
        )
    }
}

@Composable
private fun CmfArchitecturalGridBackdrop(tokens: CmfHardwareTokens) {
    val gridColor = if (tokens.isDark) {
        Color.White.copy(alpha = 0.025f)
    } else {
        Color(0xFF141413).copy(alpha = 0.038f)
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        val step = 24.dp.toPx()
        var x = step
        while (x < size.width) {
            drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
            x += step
        }
        var y = step
        while (y < size.height) {
            drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
            y += step
        }
    }
}

@Composable
private fun CmfChassisScrewAccent(
    tokens: CmfHardwareTokens,
    leftHanded: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .width(4.dp)
            .height(16.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(tokens.accent.copy(alpha = if (leftHanded) 0.78f else 0.85f)),
    )
}

@Composable
private fun CmfTorchBeamOverlay(levelPct: Int) {
    val targetAlpha = when {
        levelPct <= 0 -> 0f
        levelPct <= 45 -> 0.42f
        levelPct <= 85 -> 0.70f
        else -> 0.96f
    }
    val beamAlpha by animateFloatAsState(
        targetValue = targetAlpha,
        animationSpec = tween(180, easing = CmfEaseOutCubic),
        label = "cmfTorchBeam",
    )
    if (beamAlpha > 0.005f) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp),
        ) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFECBE).copy(alpha = 0.52f * beamAlpha),
                        CmfInternationalOrange.copy(alpha = 0.12f * beamAlpha),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.5f, 0f),
                    radius = size.width * 0.72f,
                ),
            )
        }
    }
}

@Composable
private fun CmfTopMachinedHeader(
    tokens: CmfHardwareTokens,
    clockScale: Float,
    onToggleFinish: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current

    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            val delayMs = (1000L - (System.currentTimeMillis() % 1000L)).coerceIn(80L, 1000L)
            delay(delayMs)
        }
    }

    val hh = remember(now.hour) { String.format(Locale.US, "%02d", now.hour) }
    val mm = remember(now.minute) { String.format(Locale.US, "%02d", now.minute) }
    val ss = now.second
    val spanishDate = remember(now.dayOfWeek, now.dayOfMonth, now.monthValue) {
        val days = arrayOf("LUN", "MAR", "MIÉ", "JUE", "VIE", "SÁB", "DOM")
        val months = arrayOf("ENE", "FEB", "MAR", "ABR", "MAY", "JUN", "JUL", "AGO", "SEP", "OCT", "NOV", "DIC")
        val d = days[(now.dayOfWeek.value - 1).coerceIn(0, 6)]
        val m = months[(now.monthValue - 1).coerceIn(0, 11)]
        "$d · ${String.format(Locale.US, "%02d", now.dayOfMonth)} $m"
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(RoundedCornerShape(1.5.dp))
                        .background(tokens.accent),
                )
                Text(
                    text = spanishDate,
                    color = tokens.ink2,
                    fontFamily = monoFont,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
                CmfFinishSwitchPill(tokens = tokens, onClick = onToggleFinish)
            }
            Spacer(modifier = Modifier.height(3.dp))
            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.clickable {
                    runCatching {
                        context.startActivity(
                            Intent(AlarmClock.ACTION_SHOW_ALARMS)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                        )
                    }
                },
            ) {
                val clockSize = (50f * clockScale.coerceIn(0.8f, 1.25f)).sp
                Text(
                    text = hh,
                    color = tokens.ink1,
                    fontFamily = bodyFont,
                    fontSize = clockSize,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-2.0).sp,
                    lineHeight = clockSize,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
                Text(
                    text = ":",
                    color = tokens.accent.copy(alpha = if (ss % 2 == 0) 1f else 0.45f),
                    fontFamily = bodyFont,
                    fontSize = clockSize,
                    fontWeight = FontWeight.Bold,
                    lineHeight = clockSize,
                    modifier = Modifier.padding(horizontal = 2.dp),
                )
                Text(
                    text = mm,
                    color = tokens.ink1,
                    fontFamily = bodyFont,
                    fontSize = clockSize,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-2.0).sp,
                    lineHeight = clockSize,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CmfSixtyTickMicroDial(seconds = ss, tokens = tokens)
            CmfSettingsGearButton(tokens = tokens, onClick = onOpenSettings)
        }
    }
}

@Composable
private fun CmfFinishSwitchPill(
    tokens: CmfHardwareTokens,
    onClick: () -> Unit,
) {
    val monoFont = LocalMonoFontFamily.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .cmfTactileKeycap(tokens = tokens, radius = 6.dp, pressed = pressed)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(start = 6.dp, end = 7.dp, top = 2.5.dp, bottom = 2.5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (tokens.isDark) Color(0xFFF4F4F6) else Color(0xFF141413))
                .border(0.75.dp, tokens.hairlineStrong, CircleShape),
        )
        Text(
            text = tokens.finishName,
            color = tokens.ink2,
            fontFamily = monoFont,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.6.sp,
        )
    }
}

@Composable
private fun CmfSixtyTickMicroDial(
    seconds: Int,
    tokens: CmfHardwareTokens,
) {
    val monoFont = LocalMonoFontFamily.current
    val secLabel = remember(seconds) { String.format(Locale.US, "%02d", seconds) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(66.dp)
            .clip(CircleShape)
            .background(tokens.wellBg, CircleShape)
            .border(1.dp, tokens.hairline, CircleShape),
    ) {
        Canvas(modifier = Modifier.size(60.dp)) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.5f
            val rOuter = size.minDimension * 0.46f
            for (i in 0 until 60) {
                val rad = ((i * 6f) - 90f) * (PI.toFloat() / 180f)
                val isMajor = i % 5 == 0
                val isCurrent = i == seconds
                val rInner = when {
                    isCurrent -> rOuter * 0.72f
                    isMajor -> rOuter * 0.79f
                    else -> rOuter * 0.87f
                }
                val tickColor = when {
                    isCurrent -> tokens.accent
                    i < seconds -> tokens.ink1.copy(alpha = 0.68f)
                    else -> tokens.ink3.copy(alpha = 0.28f)
                }
                val strokePx = when {
                    isCurrent -> 2.2.dp.toPx()
                    isMajor -> 1.4.dp.toPx()
                    else -> 1.dp.toPx()
                }
                drawLine(
                    color = tickColor,
                    start = Offset(cx + cos(rad) * rInner, cy + sin(rad) * rInner),
                    end = Offset(cx + cos(rad) * rOuter, cy + sin(rad) * rOuter),
                    strokeWidth = strokePx,
                    cap = StrokeCap.Round,
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = secLabel,
                color = tokens.ink1,
                fontFamily = monoFont,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 13.sp,
                style = TextStyle(fontFeatureSettings = "tnum"),
            )
            Text(
                text = "SEG",
                color = tokens.ink3,
                fontFamily = monoFont,
                fontSize = 7.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.7.sp,
            )
        }
    }
}

@Composable
private fun CmfSettingsGearButton(
    tokens: CmfHardwareTokens,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(34.dp)
            .cmfTactileKeycap(tokens = tokens, radius = 11.dp, pressed = pressed)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
    ) {
        Canvas(modifier = Modifier.size(16.dp)) {
            val c = Offset(size.width * 0.5f, size.height * 0.5f)
            val stroke = 1.6.dp.toPx()
            val rBody = size.minDimension * 0.30f
            val rToothOuter = size.minDimension * 0.46f
            for (k in 0 until 8) {
                val rad = (k * 45f) * (PI.toFloat() / 180f)
                drawLine(
                    color = tokens.ink1,
                    start = Offset(c.x + cos(rad) * rBody, c.y + sin(rad) * rBody),
                    end = Offset(c.x + cos(rad) * rToothOuter, c.y + sin(rad) * rToothOuter),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
            }
            drawCircle(
                color = tokens.keycapBg,
                radius = rBody,
                center = c,
            )
            drawCircle(
                color = tokens.ink1,
                radius = rBody,
                center = c,
                style = Stroke(width = stroke),
            )
            drawCircle(
                color = tokens.accent,
                radius = 1.6.dp.toPx(),
                center = c,
            )
        }
    }
}

/**
 * Recessed LCD Telemetry Window (18.dp housing / 5.dp pad / 13.dp inner window)
 * with 3D mechanical rotationX flip and deterministic chart value interpolation.
 */
@Composable
private fun CmfRecessedLcdTelemetry(
    weather: WeatherState,
    batteryFleet: BatteryFleetState,
    hapticsEnabled: Boolean,
    tokens: CmfHardwareTokens,
    onRefreshTelemetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val monoFont = LocalMonoFontFamily.current
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current.density

    var showEnergyFace by remember { mutableStateOf(false) }
    val flipDegrees by animateFloatAsState(
        targetValue = if (showEnergyFace) 180f else 0f,
        animationSpec = tween(durationMillis = 360, easing = CmfEaseOutCubic),
        label = "cmfLcdFlip3D",
    )
    val chartProgress = remember { Animatable(1f) }
    LaunchedEffect(showEnergyFace) {
        chartProgress.snapTo(0.12f)
        chartProgress.animateTo(1f, tween(durationMillis = 380, easing = CmfEaseOutCubic))
    }

    val btHeadline = remember(batteryFleet.devices) {
        val first = batteryFleet.devices.firstOrNull()
        if (first != null) {
            "${first.name.uppercase(SpanishLocale).take(8)} ${first.batteryPct}%"
        } else {
            "BT LISTO"
        }
    }
    val summaryText = "${weather.tempC}° ${weather.conditionLabel} · ${batteryFleet.phonePct}% BAT · $btHeadline"
    val showingBack = flipDegrees > 90f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .cmfRecessedWell(tokens = tokens, radius = 18.dp)
            .clickable {
                if (hapticsEnabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                showEnergyFace = !showEnergyFace
                onRefreshTelemetry()
            }
            .padding(5.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(13.dp))
                .background(tokens.lcdBg, RoundedCornerShape(13.dp))
                .border(1.dp, tokens.hairline, RoundedCornerShape(13.dp))
                .padding(horizontal = 12.dp, vertical = 9.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = summaryText,
                    color = tokens.ink1,
                    fontFamily = monoFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.4.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(tokens.keycapBg, RoundedCornerShape(5.dp))
                        .border(1.dp, tokens.hairline, RoundedCornerShape(5.dp))
                        .padding(start = 5.dp, end = 7.dp, top = 2.dp, bottom = 2.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(tokens.accent),
                    )
                    Text(
                        text = if (showingBack) "02/02 · ENERGÍA" else "01/02 · CLIMA",
                        color = tokens.ink2,
                        fontFamily = monoFont,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .height(1.dp),
            ) {
                drawLine(
                    color = tokens.hairlineStrong,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()), 0f),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .graphicsLayer {
                        rotationX = flipDegrees
                        cameraDistance = 14f * density
                        if (flipDegrees > 90f) {
                            scaleY = -1f
                        }
                    },
            ) {
                if (!showingBack) {
                    CmfWeatherCurvePane(
                        weather = weather,
                        progress = chartProgress.value,
                        tokens = tokens,
                    )
                } else {
                    CmfEnergySegmentedPane(
                        batteryFleet = batteryFleet,
                        progress = chartProgress.value,
                        tokens = tokens,
                    )
                }
            }
        }
    }
}

@Composable
private fun CmfWeatherCurvePane(
    weather: WeatherState,
    progress: Float,
    tokens: CmfHardwareTokens,
) {
    val monoFont = LocalMonoFontFamily.current
    val points = remember(weather.tempC, weather.hourly) {
        if (weather.hourly.size >= 3) {
            weather.hourly.take(5)
        } else {
            val base = weather.tempC
            listOf(
                HourlyForecastPoint("AHORA", base, weather.rainProbPct, false),
                HourlyForecastPoint("+3H", base + 2, weather.rainProbPct, false),
                HourlyForecastPoint("+6H", base + 1, weather.rainProbPct, false),
                HourlyForecastPoint("+9H", base - 2, weather.rainProbPct, false),
                HourlyForecastPoint("+12H", base - 3, weather.rainProbPct, false),
            )
        }
    }
    val peakIdx = remember(points) {
        points.indices.maxByOrNull { points[it].tempC } ?: 0
    }
    val eased = remember(progress) { 1f - (1f - progress.coerceIn(0f, 1f)).pow(3) }
    val tip = remember(weather.tempC, weather.rainProbPct, weather.windKmh) {
        when {
            weather.rainProbPct >= 45 -> "LLUVIA ${weather.rainProbPct}% · PARAGUAS"
            weather.tempC >= 28 -> "CALOR · HIDRATACIÓN"
            weather.tempC <= 11 -> "FRÍO · ABRIGO LIGERO"
            weather.windKmh >= 24 -> "VIENTO ${weather.windKmh} KM/H"
            else -> "MÁX ${points[peakIdx].tempC}° · CONFORT"
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp),
        ) {
            val padX = 14.dp.toPx()
            val topPad = 5.dp.toPx()
            val botPad = 5.dp.toPx()
            val minT = (points.minOf { it.tempC } - 2).toFloat()
            val maxT = (points.maxOf { it.tempC } + 2).coerceAtLeast((minT + 4f).toInt()).toFloat()

            val coords = points.mapIndexed { idx, pt ->
                val x = padX + (idx.toFloat() / (points.size - 1).coerceAtLeast(1)) * (size.width - padX * 2f)
                val interpTemp = minT + (pt.tempC - minT) * eased
                val norm = ((interpTemp - minT) / (maxT - minT)).coerceIn(0f, 1f)
                val y = (size.height - botPad) - norm * (size.height - topPad - botPad)
                Offset(x, y)
            }

            if (coords.size >= 2) {
                val curvePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 0 until coords.lastIndex) {
                        val p0 = coords[i]
                        val p1 = coords[i + 1]
                        val midX = (p0.x + p1.x) * 0.5f
                        cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                    }
                }
                val fillPath = Path().apply {
                    addPath(curvePath)
                    lineTo(coords.last().x, size.height)
                    lineTo(coords.first().x, size.height)
                    close()
                }
                drawPath(path = fillPath, color = tokens.accentSoft)
                drawPath(
                    path = curvePath,
                    color = tokens.ink1,
                    style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }

            coords.forEachIndexed { idx, pt ->
                val isPeak = idx == peakIdx
                drawCircle(
                    color = if (isPeak) tokens.accent else tokens.keycapBg,
                    radius = if (isPeak) 3.6.dp.toPx() else 2.3.dp.toPx(),
                    center = pt,
                )
                drawCircle(
                    color = if (isPeak) tokens.accent else tokens.ink1,
                    radius = if (isPeak) 3.6.dp.toPx() else 2.3.dp.toPx(),
                    center = pt,
                    style = Stroke(width = 1.3.dp.toPx()),
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            points.forEachIndexed { idx, pt ->
                val shownTemp = (pt.tempC * eased).roundToInt()
                Text(
                    text = "${pt.hourLabel.uppercase(SpanishLocale)} ${shownTemp}°",
                    color = if (idx == peakIdx) tokens.accent else tokens.ink3,
                    fontFamily = monoFont,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.SemiBold,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "${weather.conditionLabel} · HUM ${weather.humidityPct}%",
                color = tokens.ink2,
                fontFamily = monoFont,
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                style = TextStyle(fontFeatureSettings = "tnum"),
            )
            Text(
                text = tip,
                color = tokens.ink2,
                fontFamily = monoFont,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                style = TextStyle(fontFeatureSettings = "tnum"),
            )
        }
    }
}

@Composable
private fun CmfEnergySegmentedPane(
    batteryFleet: BatteryFleetState,
    progress: Float,
    tokens: CmfHardwareTokens,
) {
    val monoFont = LocalMonoFontFamily.current
    val eased = remember(progress) { 1f - (1f - progress.coerceIn(0f, 1f)).pow(3) }
    val shownPhonePct = (batteryFleet.phonePct * eased).roundToInt()
    val primaryBt = batteryFleet.devices.firstOrNull()
    val btPct = primaryBt?.batteryPct ?: 0
    val shownBtPct = (btPct * eased).roundToInt()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = if (batteryFleet.isCharging) "CARGANDO" else "BATERÍA",
                color = tokens.ink2,
                fontFamily = monoFont,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.width(68.dp),
            )
            CmfTwelveSegmentBar(
                pct = batteryFleet.phonePct,
                progress = eased,
                activeColor = tokens.ink1,
                tokens = tokens,
                modifier = Modifier
                    .weight(1f)
                    .height(10.dp),
            )
            Text(
                text = "$shownPhonePct%",
                color = tokens.ink1,
                fontFamily = monoFont,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                style = TextStyle(fontFeatureSettings = "tnum"),
                modifier = Modifier.width(38.dp),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = primaryBt?.name?.uppercase(SpanishLocale)?.take(9) ?: "AUDIO BT",
                color = tokens.ink2,
                fontFamily = monoFont,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(68.dp),
            )
            CmfTwelveSegmentBar(
                pct = btPct,
                progress = eased,
                activeColor = tokens.accent,
                tokens = tokens,
                modifier = Modifier
                    .weight(1f)
                    .height(10.dp),
            )
            Text(
                text = if (primaryBt != null) "$shownBtPct%" else "LISTO",
                color = if (primaryBt != null) tokens.accent else tokens.ink3,
                fontFamily = monoFont,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                style = TextStyle(fontFeatureSettings = "tnum"),
                modifier = Modifier.width(38.dp),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "AUTONOMÍA ${batteryFleet.estimatedHoursText.uppercase(SpanishLocale)}",
                color = tokens.ink2,
                fontFamily = monoFont,
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                style = TextStyle(fontFeatureSettings = "tnum"),
            )
            val extraBt = if (batteryFleet.devices.size > 1) {
                " · +${batteryFleet.devices.size - 1} BT"
            } else {
                ""
            }
            Text(
                text = "TEMP ${String.format(SpanishLocale, "%.1f", batteryFleet.tempC)} °C$extraBt",
                color = tokens.ink2,
                fontFamily = monoFont,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                style = TextStyle(fontFeatureSettings = "tnum"),
            )
        }
    }
}

@Composable
private fun CmfTwelveSegmentBar(
    pct: Int,
    progress: Float,
    activeColor: Color,
    tokens: CmfHardwareTokens,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val segments = 12
        val gap = 2.dp.toPx()
        val segWidth = ((size.width - gap * (segments - 1)) / segments).coerceAtLeast(2f)
        val litFloat = ((pct.coerceIn(0, 100) / 100f) * segments) * progress
        for (i in 0 until segments) {
            val left = i * (segWidth + gap)
            val fillStrength = (litFloat - i).coerceIn(0f, 1f)
            drawRoundRect(
                color = tokens.wellBg,
                topLeft = Offset(left, 0f),
                size = Size(segWidth, size.height),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            )
            if (fillStrength > 0.05f) {
                drawRoundRect(
                    color = activeColor.copy(alpha = 0.25f + 0.75f * fillStrength),
                    topLeft = Offset(left, 0f),
                    size = Size(segWidth, size.height),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                )
            }
        }
    }
}

/**
 * Zero-Dead-Space Grooved Platter Vinyl Strip:
 * Occupies 0dp when idle; unfolds cleanly when activeMedia != null && !mediaDismissed.
 */
@Composable
private fun CmfGroovedVinylStrip(
    visible: Boolean,
    media: ActiveMediaState?,
    batteryFleet: BatteryFleetState,
    tokens: CmfHardwareTokens,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onDismissPaused: () -> Unit,
    onOpenPlayer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current

    AnimatedVisibility(
        visible = visible && media != null,
        enter = fadeIn(tween(180, easing = CmfEaseOutCubic)) +
            expandVertically(tween(260, easing = CmfEaseOutCubic)),
        exit = fadeOut(tween(140, easing = CmfExitEasing)) +
            shrinkVertically(tween(220, easing = CmfExitEasing)),
    ) {
        val currentMedia = media ?: return@AnimatedVisibility
        val btTag = remember(batteryFleet.devices, currentMedia.artist) {
            val buds = batteryFleet.devices.firstOrNull()
            if (buds != null) {
                "${buds.name.uppercase(SpanishLocale).take(9)} ${buds.batteryPct}%"
            } else {
                currentMedia.artist.ifBlank { "VINILO ACTIVO" }.uppercase(SpanishLocale)
            }
        }
        val timeTag = remember(currentMedia.positionMs, currentMedia.durationMs, currentMedia.isPlaying) {
            if (currentMedia.durationMs > 0L) {
                "${formatMillisMmSs(currentMedia.positionMs)} / ${formatMillisMmSs(currentMedia.durationMs)}"
            } else if (currentMedia.isPlaying) {
                "EN REPRODUCCIÓN"
            } else {
                "EN PAUSA"
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = modifier
                .padding(bottom = 8.dp)
                .fillMaxWidth()
                .height(60.dp)
                .cmfTactileKeycap(tokens = tokens, radius = 16.dp)
                .clickable(onClick = onOpenPlayer)
                .padding(start = 8.dp, end = 10.dp, top = 7.dp, bottom = 7.dp),
        ) {
            CmfVinylPlatterCanvas(isPlaying = currentMedia.isPlaying, tokens = tokens)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                val trackLine = if (currentMedia.artist.isNotBlank()) {
                    "${currentMedia.artist} — ${currentMedia.title}"
                } else {
                    currentMedia.title
                }
                Text(
                    text = trackLine,
                    color = tokens.ink1,
                    fontFamily = bodyFont,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = btTag,
                        color = tokens.accent,
                        fontFamily = monoFont,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                    Text(text = "·", color = tokens.ink3, fontFamily = monoFont, fontSize = 9.5.sp)
                    Text(
                        text = timeTag,
                        color = tokens.ink2,
                        fontFamily = monoFont,
                        fontSize = 9.5.sp,
                        maxLines = 1,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                }
            }

            CmfVinylTransportButton(tokens = tokens, onClick = onNext) {
                Canvas(modifier = Modifier.size(14.dp)) {
                    val path = Path().apply {
                        moveTo(size.width * 0.18f, size.height * 0.20f)
                        lineTo(size.width * 0.66f, size.height * 0.50f)
                        lineTo(size.width * 0.18f, size.height * 0.80f)
                        close()
                    }
                    drawPath(path = path, color = tokens.ink1)
                    drawLine(
                        color = tokens.ink1,
                        start = Offset(size.width * 0.80f, size.height * 0.20f),
                        end = Offset(size.width * 0.80f, size.height * 0.80f),
                        strokeWidth = 1.8.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }

            CmfVinylTransportButton(tokens = tokens, onClick = onPlayPause) {
                Canvas(modifier = Modifier.size(14.dp)) {
                    if (currentMedia.isPlaying) {
                        val barW = 3.2.dp.toPx()
                        val barH = size.height * 0.64f
                        val topY = (size.height - barH) * 0.5f
                        drawRoundRect(
                            color = tokens.ink1,
                            topLeft = Offset(size.width * 0.22f, topY),
                            size = Size(barW, barH),
                            cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx()),
                        )
                        drawRoundRect(
                            color = tokens.ink1,
                            topLeft = Offset(size.width * 0.78f - barW, topY),
                            size = Size(barW, barH),
                            cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx()),
                        )
                    } else {
                        // better-ui optical alignment: shift play triangle +1.5.dp toward apex
                        val opticalNudge = 1.5.dp.toPx()
                        val playPath = Path().apply {
                            moveTo(size.width * 0.22f + opticalNudge, size.height * 0.16f)
                            lineTo(size.width * 0.82f + opticalNudge, size.height * 0.50f)
                            lineTo(size.width * 0.22f + opticalNudge, size.height * 0.84f)
                            close()
                        }
                        drawPath(path = playPath, color = tokens.accent)
                    }
                }
            }

            if (!currentMedia.isPlaying) {
                CmfVinylTransportButton(tokens = tokens, onClick = onDismissPaused) {
                    Text(
                        text = "×",
                        color = tokens.ink2,
                        fontFamily = monoFont,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun CmfVinylTransportButton(
    tokens: CmfHardwareTokens,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(34.dp)
            .cmfRecessedWell(tokens = tokens, radius = 10.dp)
            .clickable(onClick = onClick),
    ) {
        content()
    }
}

@Composable
private fun CmfVinylPlatterCanvas(
    isPlaying: Boolean,
    tokens: CmfHardwareTokens,
) {
    val infinite = rememberInfiniteTransition(label = "cmfVinylSpin")
    val spinDeg by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "cmfPlatterDeg",
    )

    Canvas(
        modifier = Modifier
            .size(44.dp)
            .graphicsLayer {
                rotationZ = if (isPlaying) spinDeg else 0f
            },
    ) {
        val center = Offset(size.width * 0.5f, size.height * 0.5f)
        val outerR = size.minDimension * 0.5f
        drawCircle(color = Color(0xFF141413), radius = outerR, center = center)
        for (g in 1..4) {
            drawCircle(
                color = Color.White.copy(alpha = 0.11f),
                radius = outerR * (0.46f + g * 0.115f),
                center = center,
                style = Stroke(width = 0.9.dp.toPx()),
            )
        }
        drawLine(
            color = Color.White.copy(alpha = 0.22f),
            start = Offset(center.x, center.y - outerR * 0.92f),
            end = Offset(center.x, center.y - outerR * 0.44f),
            strokeWidth = 1.4.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawCircle(color = tokens.accent, radius = 8.dp.toPx(), center = center)
        drawCircle(color = Color(0xFFF7F5F0), radius = 2.dp.toPx(), center = center)
    }
}

private fun formatMillisMmSs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}

/**
 * Center Stage: Seamless in-place transition between Tactile Keycap Favorites (01..0N)
 * and the synchronized A–Z Hardware Directory.
 */
@Composable
private fun CmfCenterViewport(
    bundle: ExperienceBundle,
    az: TrueNiagaraAzController,
    directoryApps: List<AppEntry>,
    expandedNotifPkg: String?,
    onToggleNotifPkg: (String) -> Unit,
    tokens: CmfHardwareTokens,
    modifier: Modifier = Modifier,
) {
    val monoFont = LocalMonoFontFamily.current
    val displayFavorites = remember(bundle.favoriteApps, bundle.allApps) {
        bundle.favoriteApps.ifEmpty { bundle.allApps.take(6) }
    }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            val headerText = if (az.directoryOpen) {
                "DIRECTORIO A–Z · ÍNDICE [${az.activeLetter}]"
            } else {
                val endIdx = String.format(Locale.US, "%02d", displayFavorites.size.coerceAtLeast(1))
                "FAVORITOS · 01—$endIdx"
            }
            Text(
                text = headerText,
                color = tokens.ink3,
                fontFamily = monoFont,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp,
                style = TextStyle(fontFeatureSettings = "tnum"),
            )

            if (az.directoryOpen) {
                val interaction = remember { MutableInteractionSource() }
                val pressed by interaction.collectIsPressedAsState()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .cmfTactileKeycap(tokens = tokens, radius = 7.dp, pressed = pressed)
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            onClick = { az.closeDirectory() },
                        )
                        // better-ui: 2dp less padding on leading icon side
                        .padding(start = 7.dp, end = 9.dp, top = 3.dp, bottom = 3.dp),
                ) {
                    Text(
                        text = "‹",
                        color = tokens.accent,
                        fontFamily = monoFont,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "INICIO",
                        color = tokens.ink1,
                        fontFamily = monoFont,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        AnimatedContent(
            targetState = az.directoryOpen,
            transitionSpec = {
                fadeIn(tween(170, easing = CmfEaseOutCubic)) togetherWith
                    fadeOut(tween(130, easing = CmfExitEasing))
            },
            label = "cmfStageCrossfade",
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) { isDirectory ->
            if (!isDirectory) {
                CmfFavoritesList(
                    favorites = displayFavorites,
                    bundle = bundle,
                    expandedNotifPkg = expandedNotifPkg,
                    onToggleNotifPkg = onToggleNotifPkg,
                    tokens = tokens,
                )
            } else {
                CmfInPlaceAzDirectory(
                    az = az,
                    apps = directoryApps,
                    bundle = bundle,
                    tokens = tokens,
                )
            }
        }
    }
}

@Composable
private fun CmfFavoritesList(
    favorites: List<AppEntry>,
    bundle: ExperienceBundle,
    expandedNotifPkg: String?,
    onToggleNotifPkg: (String) -> Unit,
    tokens: CmfHardwareTokens,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(7.dp),
        contentPadding = PaddingValues(top = 2.dp, bottom = 104.dp),
    ) {
        itemsIndexed(
            items = favorites,
            key = { _, app -> "fav:${app.packageName}:${app.activityName}" },
        ) { index, app ->
            val pkgNotifs = bundle.notificationsByPackage[app.packageName].orEmpty()
            CmfFavoriteKeycapRow(
                index = index,
                app = app,
                notifications = pkgNotifs,
                expanded = expandedNotifPkg == app.packageName && pkgNotifs.isNotEmpty(),
                textScale = bundle.config.appTextScale,
                showIcons = bundle.config.showHomeIcons,
                usageCount = bundle.config.appUsageCounts[app.packageName] ?: 0,
                tokens = tokens,
                onLaunch = { rect -> bundle.onTriggerLaunch(app, rect) },
                onLongPress = { bundle.onOpenContextMenu(app, app.packageName in bundle.favoritePackages) },
                onToggleNotif = { onToggleNotifPkg(app.packageName) },
                onOpenNotif = bundle.callbacks.onOpenNotification,
                onDismissNotif = bundle.callbacks.onDismissNotification,
                onQuickActionNotif = bundle.callbacks.onNotificationQuickAction,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CmfFavoriteKeycapRow(
    index: Int,
    app: AppEntry,
    notifications: List<LauncherNotification>,
    expanded: Boolean,
    textScale: Float,
    showIcons: Boolean,
    usageCount: Int,
    tokens: CmfHardwareTokens,
    onLaunch: (Rect?) -> Unit,
    onLongPress: () -> Unit,
    onToggleNotif: () -> Unit,
    onOpenNotif: (LauncherNotification) -> Unit,
    onDismissNotif: (LauncherNotification) -> Unit,
    onQuickActionNotif: (LauncherNotification, com.laura.launcher.feature.notifications.NotificationQuickAction, String?) -> Unit,
) {
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    var itemBounds by remember { mutableStateOf<Rect?>(null) }

    val idxLabel = remember(index) { String.format(Locale.US, "%02d", index + 1) }
    val subtitle = remember(notifications, usageCount, app.packageName) {
        val latest = notifications.firstOrNull()
        when {
            latest != null -> {
                val title = latest.title.ifBlank { "MENSAJE" }.uppercase(SpanishLocale)
                val body = latest.text.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()
                "$title$body"
            }
            usageCount > 0 -> "ACCESO DIRECTO · ${usageCount} USOS"
            else -> spanishCategoryForPackage(app.packageName)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                val b = coords.boundsInWindow()
                itemBounds = Rect(
                    b.left.roundToInt(),
                    b.top.roundToInt(),
                    b.right.roundToInt(),
                    b.bottom.roundToInt(),
                )
            }
            .cmfTactileKeycap(tokens = tokens, radius = 16.dp, pressed = pressed),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp),
                modifier = Modifier
                    .weight(1f)
                    .combinedClickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = { onLaunch(itemBounds) },
                        onLongClick = onLongPress,
                    )
                    .padding(start = 12.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
            ) {
                Text(
                    text = idxLabel,
                    color = tokens.ink3,
                    fontFamily = monoFont,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                    modifier = Modifier.width(19.dp),
                )
                if (showIcons) {
                    CmfInstrumentThemeIcon(
                        app = app,
                        isDark = tokens.isDark,
                        inkColor = tokens.ink1,
                        orangeAccent = tokens.accent,
                        size = 36.dp,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.displayLabel,
                        color = tokens.ink1,
                        fontFamily = bodyFont,
                        fontSize = (14f * textScale.coerceIn(0.85f, 1.25f)).sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        color = if (notifications.isNotEmpty()) tokens.accent else tokens.ink2,
                        fontFamily = monoFont,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (notifications.isNotEmpty()) {
                // Concentric radius: 16.dp card - 5.dp inset = 11.dp notification tab
                val tabFill = if (expanded) tokens.accent else tokens.accentSoft
                val tabInk = if (expanded) Color.White else tokens.accent
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .padding(top = 5.dp, bottom = 5.dp, end = 5.dp)
                        .width(42.dp)
                        .height(44.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(tabFill, RoundedCornerShape(11.dp))
                        .border(
                            width = 1.dp,
                            color = if (expanded) Color.Transparent else tokens.accentRing,
                            shape = RoundedCornerShape(11.dp),
                        )
                        .clickable(onClick = onToggleNotif),
                ) {
                    Box(
                        modifier = Modifier
                            .width(12.dp)
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(tabInk),
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = String.format(Locale.US, "%02d", notifications.size),
                        color = tabInk,
                        fontFamily = monoFont,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                }
            }
        }

        if (notifications.isNotEmpty()) {
            Box(modifier = Modifier.padding(horizontal = 4.dp)) {
                // Concentric radius: 16.dp card - 4.dp inset = 12.dp inline drawer
                SharedInlineNotificationDrawer(
                    visible = expanded,
                    notifications = notifications,
                    accentColor = tokens.accent,
                    surfaceColor = tokens.wellBg,
                    borderColor = tokens.hairlineStrong,
                    textPrimary = tokens.ink1,
                    textSecondary = tokens.ink2,
                    cornerRadiusDp = 12,
                    onOpen = onOpenNotif,
                    onDismiss = onDismissNotif,
                    onQuickAction = onQuickActionNotif,
                )
            }
        }
    }
}

private fun spanishCategoryForPackage(pkg: String): String {
    val p = pkg.lowercase(Locale.ROOT)
    return when {
        "whatsapp" in p || "telegram" in p || "signal" in p || "messaging" in p -> "COMUNICACIÓN · MENSAJES"
        "camera" in p || "photo" in p || "gallery" in p -> "ÓPTICA & FOTOGRAFÍA"
        "mail" in p || "gm" in p || "proton" in p || "outlook" in p -> "BANDEJA DE CORREO"
        "maps" in p || "uber" in p || "earth" in p || "transit" in p -> "NAVEGACIÓN & MAPAS"
        "spotify" in p || "music" in p || "youtube" in p || "audio" in p -> "AUDIO & MULTIMEDIA"
        "chrome" in p || "firefox" in p || "browser" in p || "brave" in p -> "NAVEGADOR WEB"
        "calendar" in p || "keep" in p || "notes" in p || "docs" in p -> "PRODUCTIVIDAD"
        "settings" in p || "vending" in p || "launcher" in p -> "SISTEMA ANDROID"
        else -> "MÓDULO APLICACIÓN"
    }
}

/**
 * In-Place A–Z Directory synchronized 1:1 with TrueNiagaraAzController.listState.
 */
@Composable
private fun CmfInPlaceAzDirectory(
    az: TrueNiagaraAzController,
    apps: List<AppEntry>,
    bundle: ExperienceBundle,
    tokens: CmfHardwareTokens,
) {
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    val inlineMath = remember(az.searchQuery) { evaluateMathOrNull(az.searchQuery) }
    val letterCount = remember(apps, az.activeLetter, az.searchQuery) {
        if (az.searchQuery.isNotBlank()) apps.size else apps.count { it.sortKey == az.activeLetter }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .cmfRecessedWell(tokens = tokens, radius = 16.dp)
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    Text(
                        text = az.activeLetter.toString(),
                        color = tokens.accent,
                        fontFamily = bodyFont,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 30.sp,
                    )
                    val unitWord = if (letterCount == 1) "APLICACIÓN" else "APLICACIONES"
                    Text(
                        text = "${String.format(Locale.US, "%02d", letterCount)} $unitWord",
                        color = tokens.ink2,
                        fontFamily = monoFont,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        modifier = Modifier.padding(bottom = 3.dp),
                    )
                }

                val armed = az.isSlideLaunchArmed
                val hintText = when {
                    armed -> "SOLTAR · EJECUTAR"
                    bundle.config.leftHanded -> "DESLIZA → ABRIR"
                    else -> "← DESLIZA ABRIR"
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (armed) tokens.accent else tokens.keycapBg)
                        .border(
                            width = 1.dp,
                            color = if (armed) Color.Transparent else tokens.hairline,
                            shape = RoundedCornerShape(6.dp),
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = hintText,
                        color = if (armed) Color.White else tokens.ink2,
                        fontFamily = monoFont,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(9.dp))
                    .background(tokens.lcdBg, RoundedCornerShape(9.dp))
                    .border(1.dp, tokens.hairline, RoundedCornerShape(9.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Text(
                    text = "BUSCAR",
                    color = tokens.ink3,
                    fontFamily = monoFont,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Box(modifier = Modifier.weight(1f)) {
                    if (az.searchQuery.isEmpty()) {
                        Text(
                            text = "App o cálculo (ej. 144*12)...",
                            color = tokens.ink3,
                            fontFamily = bodyFont,
                            fontSize = 11.5.sp,
                        )
                    }
                    BasicTextField(
                        value = az.searchQuery,
                        onValueChange = { az.searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = tokens.ink1,
                            fontFamily = bodyFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        cursorBrush = SolidColor(tokens.accent),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (inlineMath != null) {
                    Text(
                        text = "= $inlineMath",
                        color = tokens.accent,
                        fontFamily = monoFont,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                } else if (az.searchQuery.isNotEmpty()) {
                    Text(
                        text = "✕",
                        color = tokens.ink2,
                        fontFamily = monoFont,
                        fontSize = 11.sp,
                        modifier = Modifier.clickable { az.searchQuery = "" },
                    )
                }
            }
        }

        LazyColumn(
            state = az.listState,
            verticalArrangement = Arrangement.spacedBy(7.dp),
            contentPadding = PaddingValues(vertical = 2.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .onGloballyPositioned { coords ->
                    az.listTopWindowY = coords.positionInWindow().y
                },
        ) {
            itemsIndexed(
                items = apps,
                key = { _, app -> "${app.packageName}:${app.activityName}" },
            ) { idx, app ->
                val isTargeted = az.targetedPackage == app.packageName
                val isArmed = isTargeted && az.isSlideLaunchArmed
                CmfAzDirectoryRow(
                    index = idx,
                    app = app,
                    notifCount = bundle.notificationsByPackage[app.packageName]?.size ?: 0,
                    isTargeted = isTargeted,
                    isSlideArmed = isArmed,
                    showIcons = bundle.config.showDrawerIcons,
                    textScale = bundle.config.appTextScale,
                    leftHanded = bundle.config.leftHanded,
                    tokens = tokens,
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

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .cmfRecessedWell(tokens = tokens, radius = 11.dp)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FULL_SPANISH_ALPHABET.forEachIndexed { lIdx, ch ->
                val isCurrent = ch == az.activeLetter
                Text(
                    text = ch.toString(),
                    color = if (isCurrent) tokens.accent else tokens.ink3,
                    fontFamily = monoFont,
                    fontSize = 8.5.sp,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            az.activeLetter = ch
                            az.activeLetterIndex = lIdx
                            val targetIdx = apps.indexOfFirst { it.sortKey >= ch }.takeIf { it >= 0 } ?: 0
                            az.listState.requestScrollToItem(targetIdx, 0)
                        },
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CmfAzDirectoryRow(
    index: Int,
    app: AppEntry,
    notifCount: Int,
    isTargeted: Boolean,
    isSlideArmed: Boolean,
    showIcons: Boolean,
    textScale: Float,
    leftHanded: Boolean,
    tokens: CmfHardwareTokens,
    onLaunch: (Rect?) -> Unit,
    onLongPress: () -> Unit,
) {
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    var rowBounds by remember { mutableStateOf<Rect?>(null) }

    val primaryText = if (isSlideArmed) Color.White else tokens.ink1
    val secondaryText = if (isSlideArmed) Color.White.copy(alpha = 0.86f) else tokens.ink2

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp),
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                val b = coords.boundsInWindow()
                rowBounds = Rect(
                    b.left.roundToInt(),
                    b.top.roundToInt(),
                    b.right.roundToInt(),
                    b.bottom.roundToInt(),
                )
            }
            .graphicsLayer {
                translationX = when {
                    !isSlideArmed -> 0f
                    leftHanded -> 3.dp.toPx()
                    else -> -3.dp.toPx()
                }
            }
            .cmfTactileKeycap(
                tokens = tokens,
                radius = 15.dp,
                pressed = pressed,
                lit = isTargeted && !isSlideArmed,
                fillOverride = if (isSlideArmed) tokens.accent else null,
            )
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = { onLaunch(rowBounds) },
                onLongClick = onLongPress,
            )
            .padding(horizontal = 11.dp, vertical = 9.dp),
    ) {
        if (isTargeted || isSlideArmed) {
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .height(28.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (isSlideArmed) Color.White else tokens.accent),
            )
        }

        if (showIcons) {
            CmfInstrumentThemeIcon(
                app = app,
                isDark = tokens.isDark,
                inkColor = tokens.ink1,
                orangeAccent = tokens.accent,
                size = 36.dp,
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = app.displayLabel,
                color = primaryText,
                fontFamily = bodyFont,
                fontSize = (13.5f * textScale.coerceIn(0.85f, 1.25f)).sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (notifCount > 0) {
                    "$notifCount NOTIFICACIONES ACTIVAS"
                } else {
                    spanishCategoryForPackage(app.packageName)
                },
                color = if (notifCount > 0 && !isSlideArmed) tokens.accent else secondaryText,
                fontFamily = monoFont,
                fontSize = 9.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        val badgeLabel = if (isSlideArmed) {
            "SOLTAR · EJECUTAR"
        } else {
            "${app.sortKey}·${String.format(Locale.US, "%02d", (index % 99) + 1)}"
        }
        Text(
            text = badgeLabel,
            color = if (isSlideArmed) Color.White else tokens.ink3,
            fontFamily = monoFont,
            fontSize = 9.sp,
            fontWeight = if (isSlideArmed) FontWeight.Bold else FontWeight.SemiBold,
            style = TextStyle(fontFeatureSettings = "tnum"),
        )
    }
}

/**
 * Right/left edge knurled CMF thumb wheel strip (Canvas horizontal micro-grooves)
 * driven by Modifier.trueNiagaraAzRailGesture at 144 Hz without recompositions.
 */
@Composable
private fun CmfKnurledThumbWheel(
    az: TrueNiagaraAzController,
    apps: List<AppEntry>,
    leftHanded: Boolean,
    hapticsEnabled: Boolean,
    tokens: CmfHardwareTokens,
    onLaunchApp: (AppEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val monoFont = LocalMonoFontFamily.current

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .width(32.dp)
            .fillMaxHeight()
            .onGloballyPositioned { coords ->
                az.railTopWindowY = coords.positionInWindow().y
                az.railHeightPx = coords.size.height.coerceAtLeast(1)
            }
            .trueNiagaraAzRailGesture(
                controller = az,
                apps = apps,
                leftHanded = leftHanded,
                hapticsEnabled = hapticsEnabled,
                onLaunchApp = onLaunchApp,
            ),
    ) {
        Box(
            modifier = Modifier
                .width(22.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(11.dp))
                .background(tokens.wellBg, RoundedCornerShape(11.dp))
                .border(
                    width = if (az.isScrubbing) 1.5.dp else 1.dp,
                    color = if (az.isScrubbing) tokens.accent else tokens.hairline,
                    shape = RoundedCornerShape(11.dp),
                ),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 5.5.dp.toPx()
                val grooveStroke = 1.4.dp.toPx()
                var y = 26.dp.toPx()
                val endY = size.height - 26.dp.toPx()
                while (y <= endY) {
                    drawLine(
                        color = tokens.knurlLine,
                        start = Offset(3.dp.toPx(), y),
                        end = Offset(size.width - 3.dp.toPx(), y),
                        strokeWidth = grooveStroke,
                        cap = StrokeCap.Round,
                    )
                    y += step
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp)
                    .size(16.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(tokens.keycapBg, RoundedCornerShape(5.dp))
                    .border(1.dp, tokens.hairline, RoundedCornerShape(5.dp)),
            ) {
                Text(
                    text = "A",
                    color = tokens.ink2,
                    fontFamily = monoFont,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .graphicsLayer {
                        val railH = az.railHeightPx.coerceAtLeast(1).toFloat()
                        val minTop = 26.dp.toPx()
                        val maxTop = (railH - 54.dp.toPx()).coerceAtLeast(minTop)
                        val rawY = az.dragYState.floatValue
                        val norm = if (rawY >= 0f) {
                            (rawY / railH).coerceIn(0f, 1f)
                        } else if (az.directoryOpen) {
                            az.activeLetterIndex / 25f
                        } else {
                            0.5f
                        }
                        translationY = minTop + norm * (maxTop - minTop)
                    }
                    .width(20.dp)
                    .height(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(tokens.accent, RoundedCornerShape(8.dp)),
            ) {
                Text(
                    text = if (az.isScrubbing || az.directoryOpen) az.activeLetter.toString() else "A–Z",
                    color = Color.White,
                    fontFamily = monoFont,
                    fontSize = if (az.isScrubbing || az.directoryOpen) 10.5.sp else 7.5.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 6.dp)
                    .size(16.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(tokens.keycapBg, RoundedCornerShape(5.dp))
                    .border(1.dp, tokens.hairline, RoundedCornerShape(5.dp)),
            ) {
                Text(
                    text = "Z",
                    color = tokens.ink2,
                    fontFamily = monoFont,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

/**
 * Signature Curved Rotary Semicircular Dial Arc (radius = 88.dp) projecting inward
 * around the user's thumb Y coordinate with 144 Hz compositor-only letter placement.
 */
@Composable
private fun CmfRotaryDialArcOverlay(
    az: TrueNiagaraAzController,
    leftHanded: Boolean,
    rootTopWindowY: Float,
    rootHeightPx: Int,
    tokens: CmfHardwareTokens,
    modifier: Modifier = Modifier,
) {
    val dialAlpha by animateFloatAsState(
        targetValue = if (az.isScrubbing) 1f else 0f,
        animationSpec = tween(durationMillis = 150, easing = CmfEaseOutCubic),
        label = "cmfRotaryArcAlpha",
    )
    if (dialAlpha <= 0.01f) return

    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    val stepDeg = 17f

    Box(
        modifier = modifier
            .padding(
                start = if (leftHanded) 22.dp else 0.dp,
                end = if (leftHanded) 0.dp else 22.dp,
            )
            .size(220.dp)
            .graphicsLayer {
                alpha = dialAlpha
                val scale = 0.92f + 0.08f * dialAlpha
                scaleX = scale
                scaleY = scale
                val railH = az.railHeightPx.coerceAtLeast(1).toFloat()
                val rawDragY = az.dragYState.floatValue.let { if (it >= 0f) it else railH * 0.5f }
                val thumbRootY = (az.railTopWindowY - rootTopWindowY) + rawDragY
                val margin = 124.dp.toPx()
                val clampedThumbY = thumbRootY.coerceIn(margin, (rootHeightPx - margin).coerceAtLeast(margin))
                translationY = clampedThumbY - 110.dp.toPx()
                translationX = (1f - dialAlpha) * (if (leftHanded) -14.dp.toPx() else 14.dp.toPx())
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val rTrack = 88.dp.toPx()
            val rOuter = rTrack + 20.dp.toPx()
            val rInner = rTrack - 20.dp.toPx()
            val cx = if (leftHanded) 8.dp.toPx() else size.width - 8.dp.toPx()
            val cy = size.height * 0.5f

            val railH = az.railHeightPx.coerceAtLeast(1).toFloat()
            val clampedY = az.dragYState.floatValue.coerceIn(0f, railH)
            val contIdx = if (az.isSlideLaunchArmed) {
                az.activeLetterIndex.toFloat()
            } else {
                (clampedY / railH) * FULL_SPANISH_ALPHABET.lastIndex
            }
            val frac = contIdx - contIdx.roundToInt()

            val startAngle = if (leftHanded) -84f else 96f
            val sweepAngle = 168f
            val outerRect = androidx.compose.ui.geometry.Rect(cx - rOuter, cy - rOuter, cx + rOuter, cy + rOuter)
            val innerRect = androidx.compose.ui.geometry.Rect(cx - rInner, cy - rInner, cx + rInner, cy + rInner)
            val trackRect = androidx.compose.ui.geometry.Rect(cx - rTrack, cy - rTrack, cx + rTrack, cy + rTrack)

            val platePath = Path().apply {
                arcTo(outerRect, startAngle, sweepAngle, forceMoveTo = true)
                arcTo(innerRect, startAngle + sweepAngle, -sweepAngle, forceMoveTo = false)
                close()
            }
            drawPath(path = platePath, color = tokens.dialPlate)
            drawPath(
                path = platePath,
                color = tokens.hairlineStrong,
                style = Stroke(width = 1.dp.toPx()),
            )
            drawArc(
                color = tokens.hairlineStrong,
                startAngle = startAngle + 4f,
                sweepAngle = sweepAngle - 8f,
                useCenter = false,
                topLeft = trackRect.topLeft,
                size = trackRect.size,
                style = Stroke(
                    width = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.5.dp.toPx(), 3.dp.toPx()), 0f),
                ),
            )

            val apexDeg = if (leftHanded) 0f else 180f
            for (k in -8..8) {
                val deg = if (leftHanded) {
                    apexDeg + (k - frac) * (stepDeg * 0.5f)
                } else {
                    apexDeg - (k - frac) * (stepDeg * 0.5f)
                }
                val rel = abs(deg - apexDeg)
                if (rel > 80f) continue
                val rad = deg * (PI.toFloat() / 180f)
                val isMajorTick = k % 2 == 0
                val tIn = rOuter - (if (isMajorTick) 5.5.dp.toPx() else 3.2.dp.toPx())
                val tOut = rOuter - 1.2.dp.toPx()
                drawLine(
                    color = tokens.ink3.copy(alpha = 0.62f),
                    start = Offset(cx + cos(rad) * tIn, cy + sin(rad) * tIn),
                    end = Offset(cx + cos(rad) * tOut, cy + sin(rad) * tOut),
                    strokeWidth = if (isMajorTick) 1.3.dp.toPx() else 1.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }

            val armed = az.isSlideLaunchArmed
            val needleStartX = if (leftHanded) cx + rOuter + 3.dp.toPx() else cx - rOuter - 3.dp.toPx()
            val needleEndX = when {
                armed && leftHanded -> size.width - 14.dp.toPx()
                armed -> 14.dp.toPx()
                leftHanded -> cx + rTrack + 20.dp.toPx()
                else -> cx - rTrack - 20.dp.toPx()
            }
            drawLine(
                color = tokens.accent,
                start = Offset(needleStartX, cy),
                end = Offset(needleEndX, cy),
                strokeWidth = if (armed) 2.2.dp.toPx() else 1.4.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = if (armed) null else PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 2.5.dp.toPx()), 0f),
            )
        }

        FULL_SPANISH_ALPHABET.forEachIndexed { idx, ch ->
            val isApex = idx == az.activeLetterIndex
            val nodeSize = if (isApex) 32.dp else 26.dp
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(nodeSize)
                    .graphicsLayer {
                        val railH = az.railHeightPx.coerceAtLeast(1).toFloat()
                        val clampedY = az.dragYState.floatValue.coerceIn(0f, railH)
                        val contIdx = if (az.isSlideLaunchArmed) {
                            az.activeLetterIndex.toFloat()
                        } else {
                            (clampedY / railH) * FULL_SPANISH_ALPHABET.lastIndex
                        }
                        val delta = idx - contIdx
                        val absDelta = abs(delta)
                        if (absDelta > 4.45f) {
                            alpha = 0f
                        } else {
                            val rTrack = 88.dp.toPx()
                            val cx = if (leftHanded) 8.dp.toPx() else 220.dp.toPx() - 8.dp.toPx()
                            val cy = 110.dp.toPx()
                            val deg = if (leftHanded) 0f + delta * stepDeg else 180f - delta * stepDeg
                            val rad = deg * (PI.toFloat() / 180f)
                            val x = cx + cos(rad) * rTrack
                            val y = cy + sin(rad) * rTrack
                            val half = nodeSize.toPx() * 0.5f
                            translationX = x - half
                            translationY = y - half
                            val normDist = (absDelta / 4.45f).coerceIn(0f, 1f)
                            alpha = if (isApex) 1f else (1f - normDist * 0.80f)
                            val sc = if (isApex) {
                                if (az.isSlideLaunchArmed) 1.10f else 1.02f
                            } else {
                                0.94f - normDist * 0.22f
                            }
                            scaleX = sc
                            scaleY = sc
                        }
                    }
                    .then(
                        if (isApex) {
                            Modifier
                                .shadow(6.dp, RoundedCornerShape(10.dp), spotColor = tokens.accent)
                                .clip(RoundedCornerShape(10.dp))
                                .background(tokens.accent, RoundedCornerShape(10.dp))
                        } else {
                            Modifier
                        },
                    ),
            ) {
                Text(
                    text = ch.toString(),
                    color = if (isApex) Color.White else tokens.ink1,
                    fontFamily = if (isApex) bodyFont else monoFont,
                    fontSize = if (isApex) 15.sp else 12.sp,
                    fontWeight = if (isApex) FontWeight.Bold else FontWeight.SemiBold,
                )
            }
        }
    }
}

/**
 * Tactile Braun ET-66 Inline Calculator Sheet powered by evaluateMathOrNull.
 */
@Composable
private fun CmfBraunCalculatorDrawer(
    visible: Boolean,
    hapticsEnabled: Boolean,
    tokens: CmfHardwareTokens,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    val haptics = LocalHapticFeedback.current
    val clipboard = LocalClipboardManager.current

    var rawExpr by remember { mutableStateOf("144*12") }
    var lastHistory by remember { mutableStateOf("144 × 12") }
    var justEvaluated by remember { mutableStateOf(true) }
    var copiedFlag by remember { mutableStateOf(false) }

    val displayResult = remember(rawExpr) {
        val trimmed = rawExpr.trimEnd('+', '-', '*', '/', '.')
        val evaluated = evaluateMathOrNull(trimmed) ?: trimmed.ifBlank { "0" }
        formatSpanishCalcNumber(evaluated)
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180, easing = CmfEaseOutCubic)) +
            slideInVertically(tween(220, easing = CmfEaseOutCubic)) { it / 5 },
        exit = fadeOut(tween(130, easing = CmfExitEasing)) +
            slideOutVertically(tween(170, easing = CmfExitEasing)) { it / 5 },
        modifier = modifier,
    ) {
        val drawerShape = RoundedCornerShape(22.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(18.dp, drawerShape)
                .clip(drawerShape)
                .background(tokens.panelBg, drawerShape)
                .border(1.dp, tokens.hairlineStrong, drawerShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(RoundedCornerShape(1.5.dp))
                            .background(tokens.accent),
                    )
                    Text(
                        text = "CALCULADORA TÁCTIL ET-66",
                        color = tokens.ink2,
                        fontFamily = monoFont,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp,
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(26.dp)
                        .cmfRecessedWell(tokens = tokens, radius = 8.dp)
                        .clickable(onClick = onClose),
                ) {
                    Text(text = "✕", color = tokens.ink1, fontFamily = monoFont, fontSize = 11.sp)
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(tokens.lcdBg, RoundedCornerShape(12.dp))
                    .border(1.dp, tokens.hairlineStrong, RoundedCornerShape(12.dp))
                    .clickable {
                        clipboard.setText(AnnotatedString(displayResult))
                        copiedFlag = true
                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
            ) {
                val topLine = when {
                    copiedFlag -> "RESULTADO COPIADO AL PORTAPAPELES"
                    justEvaluated -> lastHistory
                    else -> prettifyCalcExpression(rawExpr)
                }
                Text(
                    text = topLine,
                    color = if (copiedFlag) tokens.accent else tokens.ink3,
                    fontFamily = monoFont,
                    fontSize = 10.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
                Text(
                    text = displayResult,
                    color = tokens.ink1,
                    fontFamily = bodyFont,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
            }

            CmfEt66KeypadGrid(
                tokens = tokens,
                onKey = { key ->
                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    copiedFlag = false
                    val next = reduceEt66Key(rawExpr, lastHistory, justEvaluated, key)
                    rawExpr = next.first
                    lastHistory = next.second
                    justEvaluated = next.third
                },
            )
        }
    }
}

@Composable
private fun CmfEt66KeypadGrid(
    tokens: CmfHardwareTokens,
    onKey: (String) -> Unit,
) {
    val rows = remember {
        listOf(
            listOf("C", "⌫", "%", "/"),
            listOf("7", "8", "9", "*"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "="),
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        rows.forEach { rowKeys ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                rowKeys.forEach { k ->
                    val weight = if (k == "0") 2f else 1f
                    CmfEt66KeyButton(
                        rawKey = k,
                        tokens = tokens,
                        onClick = { onKey(k) },
                        modifier = Modifier.weight(weight),
                    )
                }
            }
        }
    }
}

@Composable
private fun CmfEt66KeyButton(
    rawKey: String,
    tokens: CmfHardwareTokens,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val monoFont = LocalMonoFontFamily.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val isEq = rawKey == "="
    val isOp = rawKey in setOf("/", "*", "-", "+", "%")
    val label = when (rawKey) {
        "/" -> "÷"
        "*" -> "×"
        "-" -> "−"
        "." -> ","
        else -> rawKey
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(40.dp)
            .cmfTactileKeycap(
                tokens = tokens,
                radius = 11.dp,
                pressed = pressed,
                fillOverride = if (isEq) tokens.accent else null,
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
    ) {
        Text(
            text = label,
            color = when {
                isEq -> Color.White
                isOp -> tokens.accent
                else -> tokens.ink1
            },
            fontFamily = monoFont,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            style = TextStyle(fontFeatureSettings = "tnum"),
        )
    }
}

private fun reduceEt66Key(
    currentExpr: String,
    currentHistory: String,
    wasEvaluated: Boolean,
    key: String,
): Triple<String, String, Boolean> {
    val currentVal = evaluateMathOrNull(currentExpr.trimEnd('+', '-', '*', '/', '.')) ?: currentExpr
    return when (key) {
        "C" -> Triple("0", "MEMORIA LIMPIA", false)
        "⌫" -> {
            val base = if (wasEvaluated) currentVal else currentExpr
            val next = base.dropLast(1).ifEmpty { "0" }
            Triple(next, currentHistory, false)
        }
        "%" -> {
            val base = if (wasEvaluated) currentVal else currentExpr.trimEnd('+', '-', '*', '/')
            val pctVal = evaluateMathOrNull("$base/100") ?: "0"
            Triple(pctVal, "${prettifyCalcExpression(base)} % =", true)
        }
        "+", "-", "*", "/" -> {
            val seed = if (wasEvaluated) currentVal else currentExpr
            val cleanSeed = seed.trimEnd('+', '-', '*', '/')
            Triple("${cleanSeed.ifEmpty { "0" }}$key", currentHistory, false)
        }
        "." -> {
            if (wasEvaluated) {
                Triple("0.", currentHistory, false)
            } else {
                val lastSegment = currentExpr.split('+', '-', '*', '/').lastOrNull().orEmpty()
                if ("." in lastSegment) {
                    Triple(currentExpr, currentHistory, false)
                } else {
                    val prefix = if (lastSegment.isEmpty()) "${currentExpr}0" else currentExpr
                    Triple("$prefix.", currentHistory, false)
                }
            }
        }
        "=" -> {
            val clean = currentExpr.trimEnd('+', '-', '*', '/', '.')
            val res = evaluateMathOrNull(clean) ?: clean.ifEmpty { "0" }
            Triple(res, "${prettifyCalcExpression(clean)} =", true)
        }
        else -> {
            if (wasEvaluated || currentExpr == "0") {
                Triple(key, currentHistory, false)
            } else if (currentExpr.length >= 18) {
                Triple(currentExpr, currentHistory, false)
            } else {
                Triple(currentExpr + key, currentHistory, false)
            }
        }
    }
}

private fun prettifyCalcExpression(expr: String): String =
    expr
        .replace("*", " × ")
        .replace("/", " ÷ ")
        .replace("+", " + ")
        .replace("-", " − ")
        .replace(".", ",")

private fun formatSpanishCalcNumber(raw: String): String {
    val num = raw.toDoubleOrNull() ?: return "ERROR"
    if (num.isNaN() || num.isInfinite()) return "ERROR"
    val fmt = NumberFormat.getNumberInstance(SpanishLocale).apply {
        maximumFractionDigits = 6
    }
    return fmt.format(num)
}

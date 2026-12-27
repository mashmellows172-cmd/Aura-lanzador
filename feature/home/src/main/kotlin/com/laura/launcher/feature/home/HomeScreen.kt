package com.laura.launcher.feature.home

import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.graphics.drawable.Drawable
import android.provider.AlarmClock
import android.provider.CalendarContract
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.Brush
import com.laura.launcher.core.designsystem.motion.WaveAnimationStyle
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.graphics.drawable.toBitmap
import com.laura.launcher.core.data.battery.BatteryFleetState
import com.laura.launcher.core.data.model.AppEntry
import com.laura.launcher.core.data.model.AppFolder
import com.laura.launcher.core.data.weather.WeatherState
import com.laura.launcher.core.designsystem.components.DotMatrixSparkle
import com.laura.launcher.core.designsystem.components.DotMatrixMonogramIcon
import com.laura.launcher.core.designsystem.components.DotMatrixText
import com.laura.launcher.core.designsystem.theme.LocalBodyFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMonoFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMotionConfig
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import com.laura.launcher.feature.notifications.ActiveMediaState
import com.laura.launcher.feature.notifications.LauncherNotification
import com.laura.launcher.feature.notifications.NotificationQuickAction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

private val ALPHABET = ('A'..'Z').toList()

@androidx.compose.runtime.Immutable
data class HomeConfig(
    val leftHanded: Boolean = false,
    val showDrawerIcons: Boolean = true,
    val showHomeIcons: Boolean = true,
    val showWidgetIcons: Boolean = true,
    val appTextScale: Float = 1.0f,
    val clockScale: Float = 1.0f,
    val showMonochromeIcons: Boolean = false,
    val showDotMatrixIcons: Boolean = false,
    val dockPillStyle: String = "GLYPH_CAPSULE",
    val dockRightTool: String = "CALC",
    val swipeDownAction: String = "BUSQUEDA",
    val swipeUpAction: String = "GEMINI",
    val doubleTapAction: String = "NADA",
    val torchHoldOnly: Boolean = false,
    val oledNightGuardEnabled: Boolean = true,
    val appUsageCounts: Map<String, Int> = emptyMap(),
    val azRailHeightFraction: Float = 0.62f,
    val azRailBottomOffsetDp: Int = 92,
    val activeProfileLabel: String = "AUTO",
    val homeReturnSignal: Int = 0,
)

@androidx.compose.runtime.Immutable
data class HomeCallbacks(
    val onCycleProfile: () -> Unit = {},
    val getIcon: (String) -> Drawable? = { null },
    val getShortcuts: (AppEntry) -> List<ShortcutInfo> = { emptyList() },
    val onLaunchShortcut: (ShortcutInfo) -> Unit = {},
    val onToggleFavorite: (AppEntry) -> Unit = {},
    val onMoveFavorite: (String, Int) -> Unit = { _, _ -> },
    val onHideApp: (AppEntry) -> Unit = {},
    val onRenameApp: (AppEntry, String) -> Unit = { _, _ -> },
    val onAddToFolder: (String, String) -> Unit = { _, _ -> },
    val onRemoveFromFolder: (String, String) -> Unit = { _, _ -> },
    val onDeleteFolder: (String) -> Unit = {},
    val onAppInfo: (AppEntry) -> Unit = {},
    val onRefreshWeather: () -> Unit = {},
    val onRefreshBattery: () -> Unit = {},
    val onResizeWidget: (id: String, heightDp: Int, widthFraction: Float) -> Unit = { _, _, _ -> },
    val onMoveWidget: (id: String, direction: Int) -> Unit = { _, _ -> },
    val onHideWidget: (id: String) -> Unit = {},
    val onMediaPlayPause: () -> Unit = {},
    val onMediaPrev: () -> Unit = {},
    val onMediaNext: () -> Unit = {},
    val onLaunchApp: (AppEntry, android.graphics.Rect?) -> Unit = { _, _ -> },
    val onOpenGemini: () -> Unit = {},
    val onOpenGeminiWithPrompt: (String) -> Unit = {},
    val onOpenGeminiVoice: () -> Unit = {},
    val onOpenOfficialGemini: () -> Unit = {},
    val onSelectDockRightTool: (String) -> Unit = {},
    val onOpenSettings: () -> Unit = {},
    val onOpenNotification: (LauncherNotification) -> Unit = {},
    val onDismissNotification: (LauncherNotification) -> Unit = {},
    val onDismissAllForPackage: (String) -> Unit = {},
    val onDismissAllNotifications: () -> Unit = {},
    val onNotificationQuickAction: (LauncherNotification, NotificationQuickAction, String?) -> Unit = { _, _, _ -> },
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    allApps: List<AppEntry>,
    favoriteApps: List<AppEntry>,
    folders: List<AppFolder> = emptyList(),
    favoritePackages: Set<String>,
    tempNotificationApps: List<AppEntry>,
    notificationsByPackage: Map<String, List<LauncherNotification>>,
    activeMedia: ActiveMediaState?,
    weather: WeatherState,
    batteryFleet: BatteryFleetState = BatteryFleetState(),
    widgetSpecs: List<HomeWidgetSpec> = defaultHomeWidgetSpecs(),
    config: HomeConfig = HomeConfig(),
    callbacks: HomeCallbacks = HomeCallbacks(),
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    var now by remember { mutableStateOf(LocalDateTime.now()) }
    var rotationTick by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(4_000L)
            rotationTick++
        }
    }

    var expandedPackage by remember { mutableStateOf<String?>(null) }
    var notificationCenterOpen by remember { mutableStateOf(false) }
    var clockFaceIndex by remember { mutableIntStateOf(0) } // 0: Dot-Matrix, 1: Stacked OS 3.0, 2: Editorial + Seconds, 3: Mono Compact, 4: Orbital Seconds
    LaunchedEffect(palette.isCmfCeramic) {
        if (palette.isCmfCeramic) clockFaceIndex = 4
    }
    LaunchedEffect(clockFaceIndex) {
        if (clockFaceIndex == 4) {
            while (true) {
                now = LocalDateTime.now()
                delay(1_000L)
            }
        }
    }
    var focusModeActive by remember { mutableStateOf(false) }
    var focusRunning by remember { mutableStateOf(true) }
    var focusSecondsLeft by remember { mutableIntStateOf(25 * 60) }
    LaunchedEffect(focusModeActive, focusRunning) {
        while (focusModeActive && focusRunning && focusSecondsLeft > 0) {
            delay(1_000L)
            focusSecondsLeft--
        }
    }
    var renameTarget by remember { mutableStateOf<AppEntry?>(null) }
    var activeFolder by remember { mutableStateOf<AppFolder?>(null) }
    var expandedFolderId by remember { mutableStateOf<String?>(null) }
    var folderPickApp by remember { mutableStateOf<AppEntry?>(null) }
    var contextMenuTarget by remember { mutableStateOf<Pair<AppEntry, Boolean>?>(null) }
    var editingWidgetId by remember { mutableStateOf<String?>(null) }
    var reorderingFavorites by remember { mutableStateOf(false) }

    // Continuous 1-finger Niagara A-Z overlay state (exact match to m1_niagara_pure.html)
    var azOpen by remember { mutableStateOf(false) }
    var universalSearchOpen by remember { mutableStateOf(false) }
    var azDragging by remember { mutableStateOf(false) }
    var azTapBubbleActive by remember { mutableStateOf(false) }
    var azTapBubbleJob by remember { mutableStateOf<Job?>(null) }
    val waveActiveState = animateFloatAsState(
        targetValue = if (azDragging) 1f else 0f,
        animationSpec = if (motion.isOff) motion.tweenSpec(0) else spring(dampingRatio = 0.80f, stiffness = 950f),
        label = "wave_env",
    )
    var azLetter by remember { mutableStateOf('A') }
    val azDragYState = remember { mutableFloatStateOf(-1f) }
    var railHeightPx by remember { mutableIntStateOf(1) }
    var azQuery by remember { mutableStateOf("") }
    val azListState = rememberLazyListState()

    LaunchedEffect(config.homeReturnSignal) {
        if (config.homeReturnSignal > 0) {
            expandedPackage = null
            notificationCenterOpen = false
            expandedFolderId = null
            contextMenuTarget = null
            editingWidgetId = null
            reorderingFavorites = false
            focusModeActive = false
            universalSearchOpen = false
            azOpen = false
            azDragging = false
            azTapBubbleJob?.cancel()
            azTapBubbleActive = false
            azQuery = ""
            azDragYState.floatValue = -1f
        }
    }

    BackHandler(
        enabled = contextMenuTarget != null ||
            editingWidgetId != null ||
            reorderingFavorites ||
            focusModeActive ||
            universalSearchOpen ||
            azOpen ||
            expandedPackage != null ||
            expandedFolderId != null ||
            notificationCenterOpen,
    ) {
        when {
            contextMenuTarget != null -> contextMenuTarget = null
            editingWidgetId != null -> editingWidgetId = null
            reorderingFavorites -> reorderingFavorites = false
            focusModeActive -> focusModeActive = false
            universalSearchOpen -> universalSearchOpen = false
            notificationCenterOpen -> notificationCenterOpen = false
            azOpen -> {
                azOpen = false
                azDragging = false
                azTapBubbleJob?.cancel()
                azTapBubbleActive = false
                azQuery = ""
                azDragYState.floatValue = -1f
            }
            expandedPackage != null -> expandedPackage = null
            expandedFolderId != null -> expandedFolderId = null
        }
    }
    var azScrollJob by remember { mutableStateOf<Job?>(null) }
    val launchRippleProgress = remember { Animatable(1f) }
    var launchRippleOrigin by remember { mutableStateOf<Offset?>(null) }
    var launchRippleJob by remember { mutableStateOf<Job?>(null) }

    fun triggerLaunch(app: AppEntry, rect: android.graphics.Rect?) {
        if (!motion.launchRippleEnabled || motion.isOff) {
            callbacks.onLaunchApp(app, rect)
            return
        }
        if (motion.hapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        launchRippleOrigin = rect?.let { Offset(it.exactCenterX(), it.exactCenterY()) }
        launchRippleJob?.cancel()
        launchRippleJob = scope.launch {
            launchRippleProgress.snapTo(0f)
            launch {
                launchRippleProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = motion.tweenSpec(320),
                )
            }
            delay(75L)
            callbacks.onLaunchApp(app, rect)
        }
    }
    var lastScrollTargetIdx by remember { mutableIntStateOf(-1) }
    var lastScrollOffsetPx by remember { mutableIntStateOf(-1) }
    val targetFloatIdxState = remember { mutableFloatStateOf(0f) }
    val smoothFloatIdxState = remember { mutableFloatStateOf(0f) }

    val grayscaleFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    }

    // Pre-decode all app icons off the main thread so 144 Hz A-Z scrubbing never stutters
    val iconCache = remember { androidx.compose.runtime.mutableStateMapOf<String, androidx.compose.ui.graphics.ImageBitmap>() }
    LaunchedEffect(allApps) {
        val missing = allApps.map { it.packageName }.distinct().filterNot { iconCache.containsKey(it) }
        if (missing.isNotEmpty()) {
            val decoded = withContext(Dispatchers.Default) {
                buildMap<String, androidx.compose.ui.graphics.ImageBitmap> {
                    for (pkg in missing) {
                        runCatching {
                            callbacks.getIcon(pkg)?.toBitmap(96, 96)?.asImageBitmap()
                        }.getOrNull()?.let { put(pkg, it) }
                    }
                }
            }
            iconCache.putAll(decoded)
        }
    }

    val azFiltered = remember(allApps, azQuery) {
        if (azQuery.isBlank()) allApps
        else allApps.filter { it.label.contains(azQuery, ignoreCase = true) }
    }

    LaunchedEffect(azDragging, azFiltered.size) {
        if (!azDragging || azFiltered.isEmpty()) return@LaunchedEffect
        val rowHeightPx = with(density) { 76.dp.toPx() }
        val maxIdx = (azFiltered.size - 1).coerceAtLeast(0).toFloat()
        var lastNanos = 0L
        while (azDragging) {
            withFrameNanos { nanos ->
                val dt = if (lastNanos == 0L) 0.007f else ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.033f)
                lastNanos = nanos
                val target = targetFloatIdxState.floatValue.coerceIn(0f, maxIdx)
                val cur = smoothFloatIdxState.floatValue
                val diff = target - cur
                val next = if (kotlin.math.abs(diff) < 0.005f) {
                    target
                } else {
                    val alpha = if (motion.isOff) 1f else (1f - exp(-24f * dt))
                    cur + diff * alpha
                }
                smoothFloatIdxState.floatValue = next
                val sIdx = next.toInt().coerceIn(0, (azFiltered.size - 1).coerceAtLeast(0))
                val sOff = ((next - sIdx) * rowHeightPx).toInt().coerceAtLeast(0)
                if (sIdx != lastScrollTargetIdx || kotlin.math.abs(sOff - lastScrollOffsetPx) >= 2) {
                    lastScrollTargetIdx = sIdx
                    lastScrollOffsetPx = sOff
                    azListState.requestScrollToItem(sIdx, sOff)
                }
            }
        }
    }

    val letterIndexMap = remember(azFiltered) {
        buildMap {
            azFiltered.forEachIndexed { idx, entry ->
                putIfAbsent(entry.sortKey, idx)
            }
        }
    }

    val activeAlphabet = remember(azFiltered) {
        ALPHABET.filter { ch -> azFiltered.any { it.sortKey == ch } }.ifEmpty { ALPHABET }
    }

    fun selectLetterAt(yPx: Float, isTap: Boolean = false, animate: Boolean = false) {
        val h = railHeightPx.coerceAtLeast(1).toFloat()
        val clamped = yPx.coerceIn(0f, h)
        azDragYState.floatValue = clamped
        val exactPos = (clamped / h) * activeAlphabet.size
        val idx = exactPos.toInt().coerceIn(0, activeAlphabet.lastIndex)
        val letter = activeAlphabet[idx]
        val wasClosed = !azOpen
        if (wasClosed) azOpen = true
        val letterChanged = letter != azLetter
        if (wasClosed || letterChanged) {
            azLetter = letter
            if ((wasClosed || letterChanged) && motion.hapticsEnabled) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }
        val queryCleared = isTap && azQuery.isNotBlank()
        if (queryCleared) {
            azQuery = ""
        }
        val targetIdx = if (queryCleared) {
            allApps.indexOfFirst { it.sortKey >= letter }.takeIf { it >= 0 }
        } else {
            letterIndexMap[letter]
                ?: azFiltered.indexOfFirst { it.sortKey >= letter }.takeIf { it >= 0 }
        }
        if (targetIdx != null) {
            if (isTap) {
                azTapBubbleActive = true
                azTapBubbleJob?.cancel()
                azTapBubbleJob = scope.launch {
                    delay(420L)
                    azTapBubbleActive = false
                    if (!azDragging) {
                        azDragYState.floatValue = -1f
                    }
                }
                targetFloatIdxState.floatValue = targetIdx.toFloat()
                smoothFloatIdxState.floatValue = targetIdx.toFloat()
                lastScrollTargetIdx = targetIdx
                lastScrollOffsetPx = 0
                azScrollJob?.cancel()
                azScrollJob = scope.launch {
                    if (wasClosed || azListState.layoutInfo.totalItemsCount == 0 || (queryCleared && azListState.layoutInfo.totalItemsCount < allApps.size)) {
                        snapshotFlow { azListState.layoutInfo.totalItemsCount }
                            .first { count ->
                                if (queryCleared) count >= allApps.size && count > 0 else count > 0
                            }
                        withFrameNanos {}
                    }
                    if (animate && !wasClosed && !queryCleared && !motion.isOff && abs(azListState.firstVisibleItemIndex - targetIdx) <= 16) {
                        azListState.animateScrollToItem(targetIdx, 0)
                    } else {
                        azListState.scrollToItem(targetIdx, 0)
                    }
                }
                return
            }
            val rowHeightPx = with(density) { 76.dp.toPx() }
            val nextIdx = if (idx < activeAlphabet.lastIndex) {
                letterIndexMap[activeAlphabet[idx + 1]] ?: azFiltered.size
            } else {
                azFiltered.size
            }
            val groupCount = (nextIdx - targetIdx).coerceAtLeast(1)
            val fracWithinLetter = (exactPos - idx).coerceIn(0f, 0.999f)
            val exactFloatIdx = targetIdx + fracWithinLetter * groupCount
            val desiredTopOffsetPx = (clamped - rowHeightPx * 0.5f).coerceAtLeast(0f)
            val rawFloatIdx = (exactFloatIdx - (desiredTopOffsetPx / rowHeightPx)).coerceIn(0f, (azFiltered.size - 1).coerceAtLeast(0).toFloat())
            targetFloatIdxState.floatValue = rawFloatIdx
            if (wasClosed || !azDragging) {
                smoothFloatIdxState.floatValue = rawFloatIdx
                val scrollIdx = rawFloatIdx.toInt().coerceIn(0, (azFiltered.size - 1).coerceAtLeast(0))
                val scrollOffsetPx = ((rawFloatIdx - scrollIdx) * rowHeightPx).toInt().coerceAtLeast(0)
                lastScrollTargetIdx = scrollIdx
                lastScrollOffsetPx = scrollOffsetPx
                azScrollJob?.cancel()
                azScrollJob = scope.launch {
                    if (wasClosed || azListState.layoutInfo.totalItemsCount == 0) {
                        snapshotFlow { azListState.layoutInfo.totalItemsCount }.first { it > 0 }
                        withFrameNanos {}
                    }
                    if (animate && !wasClosed && !motion.isOff) {
                        azListState.animateScrollToItem(scrollIdx, scrollOffsetPx)
                    } else {
                        azListState.scrollToItem(scrollIdx, scrollOffsetPx)
                    }
                }
            }
        }
    }

    val timeStr = remember(now) { now.format(DateTimeFormatter.ofPattern("HH:mm")) }
    val dateStr = remember(now) {
        now.format(DateTimeFormatter.ofPattern("EEE d MMM", Locale.forLanguageTag("es-ES"))).uppercase()
    }
    val totalNotifs = remember(notificationsByPackage) {
        notificationsByPackage.values.sumOf { it.size }
    }
    val appLabelsByPackage = remember(allApps) {
        allApps.associate { it.packageName to it.label }
    }

    fun runGestureAction(action: String) {
        when (action) {
            "NOTIFICACIONES" -> expandSystemNotifications(context)
            "BUSQUEDA" -> {
                azOpen = false
                azDragging = false
                universalSearchOpen = true
            }
            "GEMINI" -> callbacks.onOpenGemini()
            "AJUSTES" -> callbacks.onOpenSettings()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(azOpen, universalSearchOpen, config.doubleTapAction) {
                if (!azOpen && !universalSearchOpen && config.doubleTapAction != "NADA") {
                    detectTapGestures(onDoubleTap = { runGestureAction(config.doubleTapAction) })
                }
            }
            .pointerInput(azOpen, universalSearchOpen, config.swipeUpAction, config.swipeDownAction) {
                if (!azOpen && !universalSearchOpen) {
                    var totalDragY = 0f
                    detectVerticalDragGestures(
                        onDragStart = { totalDragY = 0f },
                        onVerticalDrag = { _, dragAmount -> totalDragY += dragAmount },
                        onDragEnd = {
                            if (totalDragY < -90f) runGestureAction(config.swipeUpAction)
                            else if (totalDragY > 90f) runGestureAction(config.swipeDownAction)
                        },
                    )
                }
            },
    ) {
        // === SCREEN 1: HOME (NIAGARA PURE) ===
        val overlayActive = azOpen || universalSearchOpen
        val homeScale by animateFloatAsState(
            targetValue = if (overlayActive && !motion.isOff) 0.94f else 1f,
            animationSpec = motion.springSpec(),
            label = "home_scale",
        )
        val homeAlpha by animateFloatAsState(
            targetValue = if (overlayActive) 0.28f else 1f,
            animationSpec = motion.tweenSpec(200),
            label = "home_alpha",
        )
        val homeBlur by androidx.compose.animation.core.animateDpAsState(
            targetValue = if (overlayActive && !motion.isOff) 12.dp else 0.dp,
            animationSpec = motion.tweenSpec(160),
            label = "home_blur",
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (expandedPackage != null) {
                        Modifier.pointerInput(expandedPackage) {
                            detectTapGestures { expandedPackage = null }
                        }
                    } else {
                        Modifier
                    },
                )
                .then(if (homeBlur > 0.5.dp) Modifier.blur(homeBlur) else Modifier)
                .graphicsLayer {
                    scaleX = homeScale
                    scaleY = homeScale
                    alpha = homeAlpha
                }
                .navigationBarsPadding()
                .padding(
                    start = if (config.leftHanded) 38.dp else 24.dp,
                    end = if (config.leftHanded) 24.dp else 38.dp,
                    top = 56.dp,
                    bottom = 16.dp,
                ),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Interactive 4-Face Nothing OS Clock (long-press to switch face, tap for alarms)
            val isNightOledGuardActive = config.oledNightGuardEnabled && (now.hour >= 22 || now.hour < 7)
            val oledShiftX = if (isNightOledGuardActive) ((rotationTick % 3) - 1) * 1.5f else 0f
            val oledShiftY = if (isNightOledGuardActive) (((rotationTick / 3) % 3) - 1) * 1.5f else 0f
            val hourStr = remember(now) { now.format(DateTimeFormatter.ofPattern("HH")) }
            val minStr = remember(now) { now.format(DateTimeFormatter.ofPattern("mm")) }
            val secStr = remember(now) { now.format(DateTimeFormatter.ofPattern("ss")) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        translationX = oledShiftX
                        translationY = oledShiftY
                        alpha = if (isNightOledGuardActive) 0.86f else 1f
                    }
                    .padding(top = 6.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                if (!focusModeActive) {
                                    transformOrigin = TransformOrigin(0f, 0.5f)
                                    val s = config.clockScale.coerceIn(0.75f, 1.30f)
                                    scaleX = s
                                    scaleY = s
                                }
                            }
                            .combinedClickable(
                            onClick = {
                                if (!focusModeActive) {
                                    runCatching {
                                        context.startActivity(
                                            Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                        )
                                    }
                                }
                            },
                            onDoubleClick = {
                                focusModeActive = !focusModeActive
                                if (focusModeActive) {
                                    if (focusSecondsLeft <= 0) focusSecondsLeft = 25 * 60
                                    focusRunning = true
                                }
                                if (motion.hapticsEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            },
                            onLongClick = {
                                if (!focusModeActive) {
                                    clockFaceIndex = (clockFaceIndex + 1) % 5
                                    if (motion.hapticsEnabled) {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                }
                            },
                        ),
                    ) {
                        AnimatedContent(
                            targetState = if (focusModeActive) -1 else clockFaceIndex,
                            transitionSpec = { fadeIn(motion.tweenSpec(180)) togetherWith fadeOut(motion.tweenSpec(140)) },
                            label = "clock_face",
                        ) { face ->
                            when (face) {
                                -1 -> {
                                    val mins = (focusSecondsLeft / 60).toString().padStart(2, '0')
                                    val secs = (focusSecondsLeft % 60).toString().padStart(2, '0')
                                    val litDots = ((focusSecondsLeft / (25f * 60f)) * 20f).roundToInt().coerceIn(0, 20)
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth(0.86f)
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(palette.surface)
                                            .border(1.dp, palette.accentRed.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = if (focusRunning) "ENFOQUE // ACTIVO" else "ENFOQUE // PAUSA",
                                                color = palette.accentRed,
                                                fontFamily = monoFont,
                                                fontSize = 9.sp,
                                                letterSpacing = 1.sp,
                                            )
                                            Text(
                                                text = "$mins:$secs",
                                                color = palette.textPrimary,
                                                fontFamily = monoFont,
                                                fontSize = 24.sp,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                                        ) {
                                            repeat(20) { idx ->
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(4.dp)
                                                        .clip(CircleShape)
                                                        .background(if (idx < litDots) palette.accentRed else palette.dotGrid),
                                                )
                                            }
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                text = if (focusRunning) "PAUSAR" else "REANUDAR",
                                                color = palette.background,
                                                fontFamily = monoFont,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(999.dp))
                                                    .background(palette.accentRed)
                                                    .clickable { focusRunning = !focusRunning }
                                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                            )
                                            Text(
                                                text = "REINICIAR",
                                                color = palette.textPrimary,
                                                fontFamily = monoFont,
                                                fontSize = 9.sp,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(999.dp))
                                                    .background(palette.surfaceElevated)
                                                    .border(1.dp, palette.border, RoundedCornerShape(999.dp))
                                                    .clickable { focusSecondsLeft = 25 * 60 }
                                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                            )
                                            Text(
                                                text = "SALIR",
                                                color = palette.textSecondary,
                                                fontFamily = monoFont,
                                                fontSize = 9.sp,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(999.dp))
                                                    .border(1.dp, palette.border, RoundedCornerShape(999.dp))
                                                    .clickable { focusModeActive = false }
                                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                            )
                                        }
                                    }
                                }
                                1 -> Column(verticalArrangement = Arrangement.spacedBy((-6).dp)) {
                                    Text(
                                        text = hourStr,
                                        color = palette.textPrimary,
                                        fontFamily = bodyFont,
                                        fontSize = 44.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = (-1.5).sp,
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(palette.accentRed))
                                        Text(
                                            text = minStr,
                                            color = palette.textPrimary,
                                            fontFamily = bodyFont,
                                            fontSize = 44.sp,
                                            fontWeight = FontWeight.Light,
                                            letterSpacing = (-1.5).sp,
                                        )
                                    }
                                }
                                2 -> Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = timeStr,
                                        color = palette.textPrimary,
                                        fontFamily = bodyFont,
                                        fontSize = 48.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = (-1.5).sp,
                                    )
                                    Text(
                                        text = ":$secStr",
                                        color = palette.accentRed,
                                        fontFamily = monoFont,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(bottom = 8.dp),
                                    )
                                }
                                3 -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(palette.accentRed))
                                    Text(
                                        text = timeStr,
                                        color = palette.textPrimary,
                                        fontFamily = monoFont,
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 2.sp,
                                    )
                                }
                                4 -> OrbitalSecondsClockFace(
                                    timeStr = timeStr,
                                    seconds = now.second,
                                )
                                else -> DotMatrixText(
                                    text = timeStr,
                                    dotSize = 6.2.dp,
                                    dotGap = 1.8.dp,
                                    charGap = 8.dp,
                                    color = palette.textPrimary,
                                    inactiveDotColor = palette.textPrimary.copy(alpha = 0.08f),
                                    morphOnChange = true,
                                    accentColor = palette.accentRed,
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    EditorialStatusRibbon(
                        dateStr = dateStr,
                        totalNotifs = totalNotifs,
                        activeProfileLabel = config.activeProfileLabel,
                        is144Hz = motion.lock144Hz,
                        onCycleProfile = {
                            if (motion.hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            callbacks.onCycleProfile()
                        },
                        onNotifChipClick = {
                            if (totalNotifs > 0) {
                                expandedPackage = null
                                notificationCenterOpen = true
                            } else {
                                expandSystemNotifications(context)
                            }
                        },
                    )
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(palette.surface)
                        .border(1.dp, palette.border, CircleShape)
                        .clickable { callbacks.onOpenSettings() },
                    contentAlignment = Alignment.Center,
                ) {
                    GearGlyphIcon(color = palette.textSecondary)
                }
            }

            // CMF Widgets A & B rendered below the clock with Pixel Edit Mode support
            val playingMedia = activeMedia?.takeIf { it.isPlaying }
            var forceExpandWidgetsWithMedia by remember { mutableStateOf(false) }
            LaunchedEffect(playingMedia == null) {
                if (playingMedia == null) forceExpandWidgetsWithMedia = false
            }

            val enabledWidgets = remember(widgetSpecs) { widgetSpecs.filter { it.enabled } }
            if (enabledWidgets.isNotEmpty()) {
                if (playingMedia != null && !forceExpandWidgetsWithMedia) {
                    val barShape = RoundedCornerShape(14.dp)
                    val pillShape = RoundedCornerShape(9.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .height(36.dp)
                            .clip(barShape)
                            .background(palette.surface)
                            .border(1.dp, palette.border, barShape),
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.White.copy(alpha = 0.16f),
                                            Color.Transparent,
                                        ),
                                    ),
                                ),
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${weather.tempC}° ${weather.conditionLabel}  ·  ${batteryFleet.phonePct}% BT",
                                color = palette.textPrimary,
                                fontFamily = monoFont,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp),
                            )
                            Box(
                                modifier = Modifier
                                    .clip(pillShape)
                                    .background(palette.surfaceElevated)
                                    .border(1.dp, palette.border, pillShape)
                                    .clickable { forceExpandWidgetsWithMedia = true }
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "EXPANDIR ▾",
                                    color = palette.textSecondary,
                                    fontFamily = monoFont,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp,
                                )
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        enabledWidgets.forEachIndexed { idx, spec ->
                            PixelResizableWidgetContainer(
                                spec = spec,
                                editing = editingWidgetId == spec.id,
                                canMoveUp = idx > 0,
                                canMoveDown = idx < enabledWidgets.lastIndex,
                                onEnterEditMode = { editingWidgetId = spec.id },
                                onExitEditMode = { editingWidgetId = null },
                                onResize = { hDp, wFrac -> callbacks.onResizeWidget(spec.id, hDp, wFrac) },
                                onMoveUp = { callbacks.onMoveWidget(spec.id, -1) },
                                onMoveDown = { callbacks.onMoveWidget(spec.id, 1) },
                                onHide = {
                                    if (editingWidgetId == spec.id) editingWidgetId = null
                                    callbacks.onHideWidget(spec.id)
                                },
                            ) {
                                when (spec.id) {
                                    WIDGET_ID_KINETIC_ACCORDION -> NothingKineticAccordionWidget(
                                        weather = weather,
                                        batteryFleet = batteryFleet,
                                        isAzDragging = azDragging,
                                        showIcons = config.showWidgetIcons,
                                        onRefreshWeather = callbacks.onRefreshWeather,
                                        onRefreshBattery = callbacks.onRefreshBattery,
                                    )
                                    WIDGET_ID_CMF_DOCK -> CmfTelemetryDockWidget(
                                        weather = weather,
                                        batteryFleet = batteryFleet,
                                        onRefreshWeather = callbacks.onRefreshWeather,
                                        onRefreshBattery = callbacks.onRefreshBattery,
                                    )
                                    WIDGET_ID_CMF_SPLIT -> CmfKineticSplitWidget(
                                        weather = weather,
                                        batteryFleet = batteryFleet,
                                        onRefreshWeather = callbacks.onRefreshWeather,
                                        onRefreshBattery = callbacks.onRefreshBattery,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Niagara Favorites + Dynamic Media Player (only occupies space when actively playing)
            val homeListState = rememberLazyListState()
            val homeScrollTilt = remember { Animatable(0f) }
            LaunchedEffect(homeListState.isScrollInProgress) {
                if (!homeListState.isScrollInProgress && kotlin.math.abs(homeScrollTilt.value) > 0.01f) {
                    homeScrollTilt.animateTo(0f, motion.springSpec())
                }
            }
            val tiltNestedScroll = remember(motion.isOff) {
                object : androidx.compose.ui.input.nestedscroll.NestedScrollConnection {
                    override fun onPreScroll(
                        available: androidx.compose.ui.geometry.Offset,
                        source: androidx.compose.ui.input.nestedscroll.NestedScrollSource,
                    ): androidx.compose.ui.geometry.Offset {
                        if (!motion.isOff && kotlin.math.abs(available.y) > 0.5f) {
                            val target = (available.y * 0.22f).coerceIn(-11f, 11f)
                            scope.launch { homeScrollTilt.snapTo(target) }
                        }
                        return androidx.compose.ui.geometry.Offset.Zero
                    }

                    override suspend fun onPostFling(
                        consumed: androidx.compose.ui.unit.Velocity,
                        available: androidx.compose.ui.unit.Velocity,
                    ): androidx.compose.ui.unit.Velocity {
                        homeScrollTilt.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = 420f))
                        return androidx.compose.ui.unit.Velocity.Zero
                    }
                }
            }
            LazyColumn(
                state = homeListState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .nestedScroll(tiltNestedScroll),
                contentPadding = PaddingValues(top = 6.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.Top),
            ) {
                if (playingMedia != null) {
                    item(key = "media_inline") {
                        VinylMediaCapsuleWidget(
                            media = playingMedia,
                            batteryFleet = batteryFleet,
                            onPlayPause = callbacks.onMediaPlayPause,
                            onPrev = callbacks.onMediaPrev,
                            onNext = callbacks.onMediaNext,
                            onOpenMediaApp = {
                                allApps.firstOrNull { it.packageName == playingMedia.packageName }
                                    ?.let { triggerLaunch(it, null) }
                            },
                        )
                    }
                }

                if (favoriteApps.isEmpty() && tempNotificationApps.isEmpty() && folders.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(palette.surface)
                                .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                                .clickable { azOpen = true }
                                .padding(16.dp),
                        ) {
                            Text(
                                text = "SIN FAVORITOS AÚN",
                                color = palette.accentRed,
                                fontFamily = monoFont,
                                fontSize = 10.sp,
                                letterSpacing = 1.2.sp,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Desliza el índice A–Z del borde derecho y mantén pulsada cualquier app para añadirla aquí.",
                                color = palette.textSecondary,
                                fontFamily = bodyFont,
                                fontSize = 13.sp,
                            )
                        }
                    }
                }

                itemsIndexed(tempNotificationApps, key = { _, it -> "tmp:${it.packageName}" }) { idx, app ->
                    val notifs = notificationsByPackage[app.packageName].orEmpty()
                    NiagaraAppRow(
                        index = idx,
                        app = app,
                        notifications = notifs,
                        rotationTick = rotationTick,
                        isTemp = true,
                        showHomeIcon = config.showHomeIcons,
                        appTextScale = config.appTextScale,
                        expanded = expandedPackage == app.packageName,
                        dimmed = expandedPackage != null && expandedPackage != app.packageName,
                        showMonochromeIcons = config.showMonochromeIcons,
                        showDotMatrixIcons = config.showDotMatrixIcons,
                        cachedIcon = iconCache[app.packageName],
                        getIcon = callbacks.getIcon,
                        scrollTiltState = homeScrollTilt.asState(),
                        modifier = Modifier.animateItem(),
                        onLongClick = {
                            contextMenuTarget = app to favoritePackages.contains(app.packageName)
                        },
                        onToggleExpand = {
                            expandedPackage = if (expandedPackage == app.packageName) null else app.packageName
                        },
                        onCollapseExpanded = { expandedPackage = null },
                        onLaunch = { rect -> triggerLaunch(app, rect) },
                        onOpenNotification = callbacks.onOpenNotification,
                        onDismissNotification = callbacks.onDismissNotification,
                        onDismissAll = { callbacks.onDismissAllForPackage(app.packageName) },
                        onNotificationQuickAction = callbacks.onNotificationQuickAction,
                    )
                }

                if (reorderingFavorites && favoriteApps.isNotEmpty()) {
                    item(key = "fav_reorder_banner") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.accentRed.copy(alpha = 0.14f))
                                .border(1.dp, palette.accentRed.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "ARRASTRA O USA ↑↓ PARA ORDENAR",
                                color = palette.accentRed,
                                fontFamily = monoFont,
                                fontSize = 9.sp,
                                letterSpacing = 0.8.sp,
                            )
                            Text(
                                text = "LISTO",
                                color = palette.background,
                                fontFamily = monoFont,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(palette.accentRed)
                                    .clickable { reorderingFavorites = false }
                                    .padding(horizontal = 10.dp, vertical = 3.dp),
                            )
                        }
                    }
                }

                itemsIndexed(favoriteApps, key = { _, it -> "fav:${it.packageName}" }) { idx, app ->
                    val notifs = notificationsByPackage[app.packageName].orEmpty()
                    if (reorderingFavorites) {
                        var dragAccumPx by remember(app.packageName) { mutableFloatStateOf(0f) }
                        val swapThresholdPx = with(density) { 44.dp.toPx() }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem()
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.surface)
                                .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                                .pointerInput(app.packageName, reorderingFavorites) {
                                    detectVerticalDragGestures(
                                        onDragStart = { dragAccumPx = 0f },
                                        onVerticalDrag = { _, dragAmount ->
                                            dragAccumPx += dragAmount
                                            if (dragAccumPx > swapThresholdPx) {
                                                dragAccumPx = 0f
                                                callbacks.onMoveFavorite(app.packageName, 1)
                                                if (motion.hapticsEnabled) {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                            } else if (dragAccumPx < -swapThresholdPx) {
                                                dragAccumPx = 0f
                                                callbacks.onMoveFavorite(app.packageName, -1)
                                                if (motion.hapticsEnabled) {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                            }
                                        },
                                    )
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(
                                    text = "≡",
                                    color = palette.accentRed,
                                    fontFamily = monoFont,
                                    fontSize = 14.sp,
                                )
                                Text(
                                    text = app.label,
                                    color = palette.textPrimary,
                                    fontFamily = bodyFont,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "↑",
                                    color = if (idx > 0) palette.textPrimary else palette.textSecondary.copy(alpha = 0.4f),
                                    fontFamily = monoFont,
                                    fontSize = 12.sp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(palette.surfaceElevated)
                                        .border(1.dp, palette.border, RoundedCornerShape(8.dp))
                                        .clickable(enabled = idx > 0) {
                                            callbacks.onMoveFavorite(app.packageName, -1)
                                            if (motion.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        .padding(horizontal = 9.dp, vertical = 4.dp),
                                )
                                Text(
                                    text = "↓",
                                    color = if (idx < favoriteApps.lastIndex) palette.textPrimary else palette.textSecondary.copy(alpha = 0.4f),
                                    fontFamily = monoFont,
                                    fontSize = 12.sp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(palette.surfaceElevated)
                                        .border(1.dp, palette.border, RoundedCornerShape(8.dp))
                                        .clickable(enabled = idx < favoriteApps.lastIndex) {
                                            callbacks.onMoveFavorite(app.packageName, 1)
                                            if (motion.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        .padding(horizontal = 9.dp, vertical = 4.dp),
                                )
                            }
                        }
                    } else {
                        NiagaraAppRow(
                            index = tempNotificationApps.size + idx,
                            app = app,
                            notifications = notifs,
                            rotationTick = rotationTick,
                            isTemp = false,
                            showHomeIcon = config.showHomeIcons,
                            appTextScale = config.appTextScale,
                            launchCount = config.appUsageCounts[app.packageName] ?: 0,
                            expanded = expandedPackage == app.packageName,
                            dimmed = (expandedPackage != null && expandedPackage != app.packageName) ||
                                (focusModeActive && focusRunning && isDistractionApp(app)),
                            showMonochromeIcons = config.showMonochromeIcons,
                            showDotMatrixIcons = config.showDotMatrixIcons,
                            cachedIcon = iconCache[app.packageName],
                            getIcon = callbacks.getIcon,
                            scrollTiltState = homeScrollTilt.asState(),
                            modifier = Modifier.animateItem(),
                            onLongClick = {
                                contextMenuTarget = app to true
                            },
                            onToggleExpand = {
                                expandedPackage = if (expandedPackage == app.packageName) null else app.packageName
                            },
                            onCollapseExpanded = { expandedPackage = null },
                            onLaunch = { rect -> triggerLaunch(app, rect) },
                            onOpenNotification = callbacks.onOpenNotification,
                            onDismissNotification = callbacks.onDismissNotification,
                            onDismissAll = { callbacks.onDismissAllForPackage(app.packageName) },
                            onNotificationQuickAction = callbacks.onNotificationQuickAction,
                        )
                    }
                }

                itemsIndexed(folders, key = { _, it -> "fld:${it.id}" }) { _, folder ->
                    val folderHasNotif = folder.packages.any { pkg ->
                        notificationsByPackage[pkg].orEmpty().isNotEmpty()
                    }
                    val folderApps = remember(folder.packages, allApps) {
                        val byPkg = allApps.associateBy { it.packageName }
                        folder.packages.mapNotNull { byPkg[it] }
                    }
                    TactileFolderCapsule(
                        folder = folder,
                        folderApps = folderApps,
                        hasNotification = folderHasNotif,
                        expanded = expandedFolderId == folder.id,
                        showHomeIcons = config.showHomeIcons,
                        showMonochromeIcons = config.showMonochromeIcons,
                        showDotMatrixIcons = config.showDotMatrixIcons,
                        appTextScale = config.appTextScale,
                        iconCache = iconCache,
                        grayscaleFilter = grayscaleFilter,
                        onToggleExpand = {
                            expandedFolderId = if (expandedFolderId == folder.id) null else folder.id
                        },
                        onManageFolder = { activeFolder = folder },
                        onLaunchApp = { app, rect -> triggerLaunch(app, rect) },
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                }
            }

            // Proposal 2: Broadcast Lower-Third Notification Deck (deduplicated: non-favorite apps only)
            val latestBroadcastNotif = remember(notificationsByPackage, favoritePackages, expandedPackage, notificationCenterOpen) {
                if (expandedPackage != null || notificationCenterOpen) {
                    null
                } else {
                    notificationsByPackage.entries
                        .asSequence()
                        .filter { (pkg, _) -> !favoritePackages.contains(pkg) }
                        .flatMap { it.value.asSequence() }
                        .maxByOrNull { it.timestamp }
                }
            }
            BroadcastNotificationLowerThird(
                notification = latestBroadcastNotif,
                totalCount = totalNotifs,
                onOpen = callbacks.onOpenNotification,
                onDismiss = callbacks.onDismissNotification,
                appLabel = latestBroadcastNotif?.let { appLabelsByPackage[it.packageName] },
                onOpenInbox = {
                    expandedPackage = null
                    notificationCenterOpen = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
            )

            // Bottom Nothing Phone Pro-Max Dock (3 configurable hardware styles)
            NothingProMaxDock(
                style = config.dockPillStyle,
                torchHoldOnly = config.torchHoldOnly,
                rightToolId = config.dockRightTool,
                onSelectRightTool = callbacks.onSelectDockRightTool,
                onOpenSearchCalculator = { azOpen = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
            )
        }

        // === SCREEN 2: LIVE NIAGARA A-Z DRAWER OVERLAY + WAVE SCROLLER + FLOATING BUBBLE ===
        HomeAzDrawerOverlay(
            azState = AzDrawerState(
                open = azOpen,
                dragging = azDragging,
                tapBubbleActive = azTapBubbleActive,
                letter = azLetter,
                query = azQuery,
                filtered = azFiltered,
                activeAlphabet = activeAlphabet,
                listState = azListState,
                dragYState = azDragYState,
                waveActiveState = waveActiveState,
            ),
            favoritePackages = favoritePackages,
            notificationsByPackage = notificationsByPackage,
            config = config,
            callbacks = callbacks,
            iconCache = iconCache,
            grayscaleFilter = grayscaleFilter,
            timeStr = timeStr,
            onTriggerLaunch = ::triggerLaunch,
            onSelectLetterAt = ::selectLetterAt,
            onContextMenu = { app, isFav -> contextMenuTarget = app to isFav },
            onClose = {
                azOpen = false
                azDragging = false
                azTapBubbleJob?.cancel()
                azTapBubbleActive = false
                azQuery = ""
                azDragYState.floatValue = -1f
            },
            onQueryChange = { azQuery = it },
            onDraggingChange = { dragging ->
                azDragging = dragging
                if (dragging) {
                    azTapBubbleJob?.cancel()
                    azTapBubbleActive = false
                }
            },
            onRailHeightChange = { railHeightPx = it },
        )

        // (Duplicate giant dot-matrix bubble removed to prevent overlap with A-Z app tiles)

        HomeDialogs(
            contextMenuTarget = contextMenuTarget,
            activeFolder = activeFolder,
            folderPickApp = folderPickApp,
            renameTarget = renameTarget,
            allApps = allApps,
            folders = folders,
            notificationsByPackage = notificationsByPackage,
            getShortcuts = callbacks.getShortcuts,
            onDismissContextMenu = { contextMenuTarget = null },
            onStartReorderingFavorites = { reorderingFavorites = true },
            onMoveFavorite = callbacks.onMoveFavorite,
            onToggleFavorite = callbacks.onToggleFavorite,
            onRequestRename = { renameTarget = it },
            onRequestFolderPick = { folderPickApp = it },
            onHideApp = callbacks.onHideApp,
            onAppInfo = callbacks.onAppInfo,
            onCloseDrawer = {
                azOpen = false
                azDragging = false
                azTapBubbleJob?.cancel()
                azTapBubbleActive = false
                azQuery = ""
            },
            onLaunchShortcut = callbacks.onLaunchShortcut,
            onDismissFolder = { activeFolder = null },
            onDeleteFolder = callbacks.onDeleteFolder,
            onLaunchApp = callbacks.onLaunchApp,
            onRemoveFromFolder = callbacks.onRemoveFromFolder,
            onDismissFolderPick = { folderPickApp = null },
            onAddToFolder = callbacks.onAddToFolder,
            onDismissRename = { renameTarget = null },
            onRenameApp = callbacks.onRenameApp,
        )

        AnimatedVisibility(
            visible = universalSearchOpen,
            enter = fadeIn(motion.tweenSpec(160)) + expandVertically(motion.springSpec()),
            exit = fadeOut(motion.exitTweenSpec(160)) + shrinkVertically(motion.exitTweenSpec(160)),
        ) {
            UniversalSearchOverlay(
                allApps = allApps,
                iconCache = iconCache,
                showMonochromeIcons = config.showMonochromeIcons,
                grayscaleFilter = grayscaleFilter,
                onLaunchApp = { app -> triggerLaunch(app, null) },
                onOpenSettings = callbacks.onOpenSettings,
                onOpenAiWithPrompt = callbacks.onOpenGeminiWithPrompt,
                onClose = { universalSearchOpen = false },
            )
        }

        // === UNIFIED NOTIFICATION CENTER SHEET ===
        NotificationCenterSheet(
            visible = notificationCenterOpen,
            notificationsByPackage = notificationsByPackage,
            appLabelsByPackage = appLabelsByPackage,
            onOpenNotification = callbacks.onOpenNotification,
            onDismissNotification = callbacks.onDismissNotification,
            onDismissAllForPackage = callbacks.onDismissAllForPackage,
            onDismissAll = callbacks.onDismissAllNotifications,
            onNotificationQuickAction = callbacks.onNotificationQuickAction,
            onOpenSystemShade = {
                notificationCenterOpen = false
                expandSystemNotifications(context)
            },
            onClose = { notificationCenterOpen = false },
        )

        // === PROPOSAL 5: DOT-MATRIX LAUNCH RIPPLE OVERLAY (144 HZ) ===
        val rippleP = launchRippleProgress.value
        if (motion.launchRippleEnabled && !motion.isOff && rippleP < 0.99f) {
            DotMatrixLaunchRippleOverlay(
                progress = rippleP,
                origin = launchRippleOrigin,
            )
        }
    }
}

private data class AzDrawerState(
    val open: Boolean,
    val dragging: Boolean,
    val tapBubbleActive: Boolean,
    val letter: Char,
    val query: String,
    val filtered: List<AppEntry>,
    val activeAlphabet: List<Char>,
    val listState: LazyListState,
    val dragYState: MutableFloatState,
    val waveActiveState: State<Float>,
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BoxScope.HomeAzDrawerOverlay(
    azState: AzDrawerState,
    favoritePackages: Set<String>,
    notificationsByPackage: Map<String, List<LauncherNotification>>,
    config: HomeConfig,
    callbacks: HomeCallbacks,
    iconCache: Map<String, ImageBitmap>,
    grayscaleFilter: ColorFilter,
    timeStr: String,
    onTriggerLaunch: (AppEntry, android.graphics.Rect?) -> Unit,
    onSelectLetterAt: (yPx: Float, isTap: Boolean, animate: Boolean) -> Unit,
    onContextMenu: (AppEntry, Boolean) -> Unit,
    onClose: () -> Unit,
    onQueryChange: (String) -> Unit,
    onDraggingChange: (Boolean) -> Unit,
    onRailHeightChange: (Int) -> Unit,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val density = LocalDensity.current

    var railTopWindowY by remember { mutableFloatStateOf(0f) }
    var railHeightPx by remember { mutableIntStateOf(1) }
    val letterCounts = remember(azState.filtered) {
        azState.filtered.groupingBy { it.sortKey }.eachCount()
    }
    val currentAzOpen by rememberUpdatedState(azState.open)
    val currentOnSelectLetterAt by rememberUpdatedState(onSelectLetterAt)
    val currentOnDraggingChange by rememberUpdatedState(onDraggingChange)

    // === SCREEN 2: LIVE NIAGARA A-Z DRAWER OVERLAY ===
    AnimatedVisibility(
        visible = azState.open,
        enter = fadeIn(motion.tweenSpec(200)) + scaleIn(
            initialScale = 0.96f,
            animationSpec = motion.springSpec(),
        ),
        exit = fadeOut(motion.exitTweenSpec(160)) + scaleOut(
            targetScale = 0.94f,
            animationSpec = motion.exitTweenSpec(160),
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background.copy(alpha = 0.70f)),
        ) {
            val drawerStartPad = if (config.leftHanded) 48.dp else 24.dp
            val drawerEndPad = if (config.leftHanded) 24.dp else 48.dp
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 56.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = drawerStartPad, end = drawerEndPad),
                ) {
                    MatchCutClockCornerBug(
                        timeStr = timeStr,
                        activeLetter = azState.letter,
                        onReturnHome = onClose,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(999.dp))
                            .background(palette.surface)
                            .border(1.dp, palette.border, RoundedCornerShape(999.dp))
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                    ) {
                        if (azState.query.isEmpty()) {
                            Text(
                                text = "Buscar aplicación...",
                                color = palette.textSecondary,
                                fontFamily = monoFont,
                                fontSize = 13.sp,
                            )
                        }
                        BasicTextField(
                            value = azState.query,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            textStyle = TextStyle(
                                color = palette.textPrimary,
                                fontFamily = monoFont,
                                fontSize = 13.sp,
                            ),
                            cursorBrush = SolidColor(palette.accentRed),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val mathResult = remember(azState.query) { evaluateMathOrNull(azState.query) }
                    if (mathResult != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.surface)
                                .border(1.dp, palette.accentRed, RoundedCornerShape(14.dp))
                                .clickable {
                                    clipboard.setText(AnnotatedString(mathResult))
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "= $mathResult",
                                color = palette.textPrimary,
                                fontFamily = monoFont,
                                fontSize = 18.sp,
                            )
                            Text(
                                text = "COPIAR",
                                color = palette.accentRed,
                                fontFamily = monoFont,
                                fontSize = 10.sp,
                            )
                        }
                    }

                    if (azState.query.isNotBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "BUSCAR EN WEB",
                                color = palette.textSecondary,
                                fontFamily = monoFont,
                                fontSize = 10.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(palette.surface)
                                    .border(1.dp, palette.border, RoundedCornerShape(999.dp))
                                    .clickable {
                                        val q = azState.query
                                        onClose()
                                        runCatching {
                                            context.startActivity(
                                                Intent(Intent.ACTION_WEB_SEARCH)
                                                    .putExtra("query", q)
                                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                            )
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                            Text(
                                text = "PREGUNTAR A GEMINI",
                                color = palette.accentRed,
                                fontFamily = monoFont,
                                fontSize = 10.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(palette.surface)
                                    .border(1.dp, palette.border, RoundedCornerShape(999.dp))
                                    .clickable {
                                        val q = azState.query
                                        onClose()
                                        callbacks.onOpenGeminiWithPrompt(q)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }

                val maxRowShiftPx = with(density) {
                    when (motion.waveStyle) {
                        WaveAnimationStyle.TYPEWRITER_SNAP -> 14.dp.toPx()
                        WaveAnimationStyle.GLYPH_INVERSION -> 10.dp.toPx()
                        WaveAnimationStyle.OSCILLOSCOPE_WAVE -> 22.dp.toPx()
                        WaveAnimationStyle.HARDWARE_BRACKETS -> 0.dp.toPx()
                        WaveAnimationStyle.NIAGARA_SILK -> 18.dp.toPx()
                        WaveAnimationStyle.NOTHING_DOT_MATRIX -> 14.dp.toPx()
                        WaveAnimationStyle.WINDOWS_METRO -> 16.dp.toPx()
                        WaveAnimationStyle.MINIMAL_HORIZON -> 0.dp.toPx()
                        WaveAnimationStyle.GLYPH_SNAP -> 14.dp.toPx()
                        WaveAnimationStyle.KINETIC_LENS_3D -> 18.dp.toPx()
                        WaveAnimationStyle.PULSE_RIBBON -> 10.dp.toPx()
                        WaveAnimationStyle.LASER_TETHER -> 14.dp.toPx()
                        WaveAnimationStyle.ACCORDION_PUSH -> 10.dp.toPx()
                        WaveAnimationStyle.DIAL_ARC -> 22.dp.toPx()
                        WaveAnimationStyle.LED_SPOTLIGHT -> 12.dp.toPx()
                        WaveAnimationStyle.INERTIA_TILT_3D -> 16.dp.toPx()
                    }
                }
                val rowWaveSigmaPx = with(density) { 78.dp.toPx() }
                val ribbonGapSigmaPx = with(density) { 160.dp.toPx() }
                val ribbonPushPx = with(density) { 8.dp.toPx() }

                LazyColumn(
                    state = azState.listState,
                    contentPadding = PaddingValues(
                        start = if (config.leftHanded) 88.dp else drawerStartPad,
                        end = if (config.leftHanded) drawerEndPad else 88.dp,
                        top = 8.dp,
                        bottom = 24.dp,
                    ),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    itemsIndexed(
                        items = azState.filtered,
                        key = { _, app -> "${app.packageName}:${app.activityName}" },
                        contentType = { idx, app ->
                            if (idx == 0 || azState.filtered[idx - 1].sortKey != app.sortKey) 1 else 0
                        },
                    ) { idx, app ->
                        val showSectionHeader = idx == 0 || azState.filtered[idx - 1].sortKey != app.sortKey
                        var rowCoords by remember { mutableStateOf<androidx.compose.ui.layout.LayoutCoordinates?>(null) }
                        val rowCenterWindowYState = remember { mutableFloatStateOf(0f) }
                        val isFav = favoritePackages.contains(app.packageName)
                        val hasNotif = notificationsByPackage[app.packageName].orEmpty().isNotEmpty()
                        val interactionSource = remember { MutableInteractionSource() }
                        val isPressed by interactionSource.collectIsPressedAsState()
                        val sign = if (config.leftHanded) -1f else 1f
                        val isLetterActive = azState.open && !azState.dragging && app.sortKey == azState.letter

                        val metroAccent = Color(0xFF00A8E8)
                        val pillBg = when {
                            isPressed && (motion.waveStyle == WaveAnimationStyle.GLYPH_SNAP || motion.waveStyle == WaveAnimationStyle.GLYPH_INVERSION) -> palette.invertedSurface
                            isPressed && motion.waveStyle == WaveAnimationStyle.NOTHING_DOT_MATRIX -> palette.accentRed.copy(alpha = 0.22f)
                            isPressed && motion.waveStyle == WaveAnimationStyle.WINDOWS_METRO -> metroAccent.copy(alpha = 0.22f)
                            isPressed && motion.waveStyle == WaveAnimationStyle.KINETIC_LENS_3D -> palette.surfaceElevated
                            isPressed && motion.waveStyle == WaveAnimationStyle.PULSE_RIBBON -> palette.accentRed.copy(alpha = 0.18f)
                            isPressed && (motion.waveStyle == WaveAnimationStyle.LASER_TETHER ||
                                motion.waveStyle == WaveAnimationStyle.LED_SPOTLIGHT ||
                                motion.waveStyle == WaveAnimationStyle.INERTIA_TILT_3D) -> palette.accentRed.copy(alpha = 0.18f)
                            isPressed -> palette.surfaceElevated
                            isLetterActive && motion.waveStyle == WaveAnimationStyle.GLYPH_INVERSION -> palette.invertedSurface
                            isLetterActive && motion.waveStyle == WaveAnimationStyle.NOTHING_DOT_MATRIX -> palette.accentRed.copy(alpha = 0.12f)
                            isLetterActive && motion.waveStyle == WaveAnimationStyle.WINDOWS_METRO -> metroAccent.copy(alpha = 0.14f)
                            isLetterActive && motion.waveStyle == WaveAnimationStyle.GLYPH_SNAP -> palette.surfaceElevated
                            isLetterActive && motion.waveStyle == WaveAnimationStyle.PULSE_RIBBON -> palette.accentRed.copy(alpha = 0.14f)
                            isLetterActive && (motion.waveStyle == WaveAnimationStyle.LASER_TETHER ||
                                motion.waveStyle == WaveAnimationStyle.LED_SPOTLIGHT ||
                                motion.waveStyle == WaveAnimationStyle.INERTIA_TILT_3D) -> palette.accentRed.copy(alpha = 0.12f)
                            isLetterActive && (motion.waveStyle == WaveAnimationStyle.ACCORDION_PUSH ||
                                motion.waveStyle == WaveAnimationStyle.DIAL_ARC) -> palette.surfaceElevated
                            else -> Color.Transparent
                        }
                        val pillBorder = when {
                            isPressed && motion.waveStyle == WaveAnimationStyle.WINDOWS_METRO -> metroAccent
                            isPressed -> palette.accentRed
                            isLetterActive && motion.waveStyle == WaveAnimationStyle.WINDOWS_METRO -> metroAccent
                            isLetterActive && (motion.waveStyle == WaveAnimationStyle.GLYPH_SNAP ||
                                motion.waveStyle == WaveAnimationStyle.GLYPH_INVERSION ||
                                motion.waveStyle == WaveAnimationStyle.PULSE_RIBBON ||
                                motion.waveStyle == WaveAnimationStyle.NOTHING_DOT_MATRIX ||
                                motion.waveStyle == WaveAnimationStyle.LASER_TETHER ||
                                motion.waveStyle == WaveAnimationStyle.ACCORDION_PUSH ||
                                motion.waveStyle == WaveAnimationStyle.DIAL_ARC ||
                                motion.waveStyle == WaveAnimationStyle.LED_SPOTLIGHT ||
                                motion.waveStyle == WaveAnimationStyle.INERTIA_TILT_3D) -> palette.accentRed
                            else -> Color.Transparent
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer {
                                    transformOrigin = TransformOrigin(0f, 0.5f)
                                    val waveActive = azState.waveActiveState.value
                                    val dragY = azState.dragYState.floatValue
                                    val waveOn = waveActive > 0.01f && dragY >= 0f && !motion.isOff
                                    if (waveOn) {
                                        val dyPx = rowCenterWindowYState.floatValue - (railTopWindowY + dragY)
                                        val yFalloff = exp(-(dyPx * dyPx) / (2f * rowWaveSigmaPx * rowWaveSigmaPx))
                                        when (motion.waveStyle) {
                                            WaveAnimationStyle.TYPEWRITER_SNAP -> {
                                                val snap = if (yFalloff > 0.72f) 1f else 0f
                                                translationX = sign * maxRowShiftPx * motion.waveIntensity * snap * waveActive
                                                val s = if (snap > 0f) 1.06f else 0.97f
                                                scaleX = 1f + (s - 1f) * waveActive
                                                scaleY = 1f + (s - 1f) * waveActive
                                                alpha = if (snap > 0f) 1f else (1f - 0.56f * waveActive)
                                            }
                                            WaveAnimationStyle.GLYPH_INVERSION -> {
                                                val snap = if (yFalloff > 0.72f) 1f else 0f
                                                translationX = sign * maxRowShiftPx * motion.waveIntensity * snap * waveActive
                                                val s = if (snap > 0f) 1.05f else 0.98f
                                                scaleX = 1f + (s - 1f) * waveActive
                                                scaleY = 1f + (s - 1f) * waveActive
                                                alpha = if (snap > 0f) 1f else (1f - 0.50f * waveActive)
                                            }
                                            WaveAnimationStyle.OSCILLOSCOPE_WAVE -> {
                                                translationX = sign * maxRowShiftPx * motion.waveIntensity * yFalloff * waveActive
                                                rotationZ = (-(dyPx * 0.015f)).coerceIn(-5f, 5f) * (1f - yFalloff * 0.45f) * motion.waveIntensity * waveActive
                                                val s = 0.95f + 0.12f * yFalloff
                                                scaleX = 1f + (s - 1f) * waveActive
                                                scaleY = 1f + (s - 1f) * waveActive
                                                alpha = 1f - (0.56f * (1f - yFalloff) * waveActive)
                                            }
                                            WaveAnimationStyle.HARDWARE_BRACKETS -> {
                                                translationX = 0f
                                                val s = 0.96f + 0.10f * motion.waveIntensity * yFalloff
                                                scaleX = 1f + (s - 1f) * waveActive
                                                scaleY = 1f + (s - 1f) * waveActive
                                                alpha = 1f - (0.62f * (1f - yFalloff) * waveActive)
                                            }
                                            WaveAnimationStyle.NIAGARA_SILK -> {
                                                translationX = sign * maxRowShiftPx * motion.waveIntensity * yFalloff * waveActive
                                                val s = 1f + 0.08f * yFalloff
                                                scaleX = 1f + (s - 1f) * waveActive
                                                scaleY = 1f + (s - 1f) * waveActive
                                                alpha = 1f - (0.48f * (1f - yFalloff) * waveActive)
                                            }
                                            WaveAnimationStyle.NOTHING_DOT_MATRIX -> {
                                                translationX = sign * maxRowShiftPx * motion.waveIntensity * yFalloff * waveActive
                                                val s = 0.98f + 0.09f * yFalloff
                                                scaleX = 1f + (s - 1f) * waveActive
                                                scaleY = 1f + (s - 1f) * waveActive
                                                alpha = 1f - (0.50f * (1f - yFalloff) * waveActive)
                                            }
                                            WaveAnimationStyle.WINDOWS_METRO -> {
                                                cameraDistance = 14f * density.density
                                                rotationY = (sign * -10f * (1f - yFalloff)) * waveActive
                                                translationX = sign * maxRowShiftPx * motion.waveIntensity * yFalloff * waveActive
                                                val s = 0.97f + 0.10f * yFalloff
                                                scaleX = 1f + (s - 1f) * waveActive
                                                scaleY = 1f + (s - 1f) * waveActive
                                                alpha = 1f - (0.52f * (1f - yFalloff) * waveActive)
                                            }
                                            WaveAnimationStyle.MINIMAL_HORIZON -> {
                                                translationX = 0f
                                                val s = 0.96f + 0.12f * yFalloff
                                                scaleX = 1f + (s - 1f) * waveActive
                                                scaleY = 1f + (s - 1f) * waveActive
                                                alpha = 1f - (0.60f * (1f - yFalloff) * waveActive)
                                            }
                                            WaveAnimationStyle.GLYPH_SNAP -> {
                                                val snap = if (yFalloff > 0.72f) 1f else 0f
                                                translationX = sign * maxRowShiftPx * snap * waveActive
                                                val s = if (snap > 0f) 1.06f else 0.97f
                                                scaleX = 1f + (s - 1f) * waveActive
                                                scaleY = 1f + (s - 1f) * waveActive
                                                alpha = if (snap > 0f) 1f else (1f - 0.50f * waveActive)
                                            }
                                            WaveAnimationStyle.KINETIC_LENS_3D -> {
                                                cameraDistance = 14f * density.density
                                                rotationX = (-(dyPx * 0.05f)).coerceIn(-14f, 14f) * waveActive
                                                translationX = sign * maxRowShiftPx * motion.waveIntensity * yFalloff * waveActive
                                                val s = 0.96f + 0.12f * yFalloff
                                                scaleX = 1f + (s - 1f) * waveActive
                                                scaleY = 1f + (s - 1f) * waveActive
                                                alpha = 1f - (0.55f * (1f - yFalloff) * waveActive)
                                            }
                                            WaveAnimationStyle.PULSE_RIBBON -> {
                                                val dir = if (dyPx > 0f) 1f else if (dyPx < 0f) -1f else 0f
                                                val gapDecay = exp(-(dyPx * dyPx) / (2f * ribbonGapSigmaPx * ribbonGapSigmaPx))
                                                translationY = dir * ribbonPushPx * (1f - yFalloff) * gapDecay * waveActive
                                                val s = 1f + 0.08f * yFalloff
                                                scaleX = 1f + (s - 1f) * waveActive
                                                scaleY = 1f + (s - 1f) * waveActive
                                                alpha = 1f - (0.48f * (1f - yFalloff) * waveActive)
                                            }
                                            WaveAnimationStyle.LASER_TETHER -> {
                                                val snap = if (yFalloff > 0.65f) 1f else yFalloff * 0.45f
                                                translationX = sign * maxRowShiftPx * motion.waveIntensity * snap * waveActive
                                                val s = 0.97f + 0.09f * yFalloff
                                                scaleX = 1f + (s - 1f) * waveActive
                                                scaleY = 1f + (s - 1f) * waveActive
                                                alpha = 1f - (0.45f * (1f - yFalloff) * waveActive)
                                            }
                                            WaveAnimationStyle.ACCORDION_PUSH -> {
                                                val dir = if (dyPx > 0f) 1f else if (dyPx < 0f) -1f else 0f
                                                translationY = dir * ribbonPushPx * (1f - yFalloff) * motion.waveIntensity * waveActive
                                                translationX = sign * maxRowShiftPx * 0.5f * yFalloff * waveActive
                                                val s = 0.96f + 0.11f * yFalloff
                                                scaleX = 1f + (s - 1f) * waveActive
                                                scaleY = 1f + (s - 1f) * waveActive
                                                alpha = 1f - (0.46f * (1f - yFalloff) * waveActive)
                                            }
                                            WaveAnimationStyle.DIAL_ARC -> {
                                                translationX = sign * maxRowShiftPx * motion.waveIntensity * yFalloff * waveActive
                                                val s = 0.96f + 0.12f * yFalloff
                                                scaleX = 1f + (s - 1f) * waveActive
                                                scaleY = 1f + (s - 1f) * waveActive
                                                alpha = 1f - (0.50f * (1f - yFalloff) * waveActive)
                                            }
                                            WaveAnimationStyle.LED_SPOTLIGHT -> {
                                                translationX = sign * maxRowShiftPx * motion.waveIntensity * yFalloff * waveActive
                                                val s = 0.94f + 0.14f * yFalloff
                                                scaleX = 1f + (s - 1f) * waveActive
                                                scaleY = 1f + (s - 1f) * waveActive
                                                alpha = 1f - (0.72f * (1f - yFalloff) * waveActive)
                                            }
                                            WaveAnimationStyle.INERTIA_TILT_3D -> {
                                                cameraDistance = 14f * density.density
                                                rotationX = (-(dyPx * 0.045f)).coerceIn(-14f, 14f) * waveActive
                                                rotationY = (sign * -8f * yFalloff) * waveActive
                                                translationX = sign * maxRowShiftPx * motion.waveIntensity * yFalloff * waveActive
                                                val s = 0.96f + 0.10f * yFalloff
                                                scaleX = 1f + (s - 1f) * waveActive
                                                scaleY = 1f + (s - 1f) * waveActive
                                                alpha = 1f - (0.48f * (1f - yFalloff) * waveActive)
                                            }
                                        }
                                    }
                                    if (isPressed && !motion.isOff) {
                                        val ps = when (motion.waveStyle) {
                                            WaveAnimationStyle.TYPEWRITER_SNAP -> 0.98f
                                            WaveAnimationStyle.GLYPH_INVERSION -> 0.97f
                                            WaveAnimationStyle.OSCILLOSCOPE_WAVE -> 1.03f
                                            WaveAnimationStyle.HARDWARE_BRACKETS -> 1.02f
                                            WaveAnimationStyle.NIAGARA_SILK -> 1.02f
                                            WaveAnimationStyle.NOTHING_DOT_MATRIX -> 0.98f
                                            WaveAnimationStyle.WINDOWS_METRO -> 0.96f
                                            WaveAnimationStyle.MINIMAL_HORIZON -> 1.03f
                                            WaveAnimationStyle.KINETIC_LENS_3D -> 1.04f
                                            WaveAnimationStyle.LASER_TETHER,
                                            WaveAnimationStyle.ACCORDION_PUSH,
                                            WaveAnimationStyle.DIAL_ARC,
                                            WaveAnimationStyle.LED_SPOTLIGHT,
                                            WaveAnimationStyle.INERTIA_TILT_3D -> 1.03f
                                            WaveAnimationStyle.PULSE_RIBBON -> 0.96f
                                            WaveAnimationStyle.GLYPH_SNAP -> 0.98f
                                        }
                                        scaleX *= ps
                                        scaleY *= ps
                                    }
                                }
                                .clip(RoundedCornerShape(14.dp))
                                .background(pillBg)
                                .border(1.dp, pillBorder, RoundedCornerShape(14.dp))
                                .onGloballyPositioned { coords ->
                                    rowCoords = coords
                                    rowCenterWindowYState.floatValue = coords.positionInWindow().y + coords.size.height / 2f
                                }
                                .combinedClickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                    onClick = {
                                        val launchRect = rowCoords?.takeIf { it.isAttached }?.boundsInWindow()?.toAndroidIntRect()
                                        onClose()
                                        onTriggerLaunch(app, launchRect)
                                    },
                                    onLongClick = {
                                        onContextMenu(app, isFav)
                                    },
                                )
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                if (showSectionHeader) {
                                    val sectionActive = app.sortKey == azState.letter
                                    val secCount = letterCounts[app.sortKey] ?: 0
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 4.dp, bottom = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Text(
                                            text = app.sortKey.toString(),
                                            color = if (sectionActive) palette.accentRed else palette.textPrimary.copy(alpha = 0.48f),
                                            fontFamily = monoFont,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            lineHeight = 18.sp,
                                        )
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(1.dp)
                                                .background(
                                                    Brush.horizontalGradient(
                                                        colors = listOf(
                                                            if (sectionActive) palette.accentRed.copy(alpha = 0.75f) else palette.border,
                                                            Color.Transparent,
                                                        ),
                                                    ),
                                                ),
                                        )
                                        Text(
                                            text = String.format("%02d", secCount),
                                            color = if (sectionActive) palette.accentRed else palette.textTertiary,
                                            fontFamily = monoFont,
                                            fontSize = 10.sp,
                                            letterSpacing = 1.sp,
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                                ) {
                                    if (config.showDrawerIcons) {
                                        if (config.showDotMatrixIcons) {
                                            DotMatrixMonogramIcon(
                                                label = app.label,
                                                hasNotification = hasNotif,
                                                size = 46.dp,
                                            )
                                        } else if (palette.isCmfCeramic) {
                                            CmfHardwareKeycapIcon(
                                                label = app.label,
                                                iconBitmap = iconCache[app.packageName],
                                                hasNotification = hasNotif,
                                                showMonochrome = config.showMonochromeIcons,
                                                grayscaleFilter = grayscaleFilter,
                                                size = 46.dp,
                                            )
                                        } else {
                                            val bmp = iconCache[app.packageName]
                                            Box(
                                                modifier = Modifier.size(46.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(46.dp)
                                                        .clip(CircleShape)
                                                        .background(palette.surfaceElevated)
                                                        .border(
                                                            1.dp,
                                                            if (hasNotif) palette.accentRed.copy(alpha = 0.7f) else palette.border,
                                                            CircleShape,
                                                        ),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    if (bmp != null) {
                                                        Image(
                                                            bitmap = bmp,
                                                            contentDescription = null,
                                                            colorFilter = if (config.showMonochromeIcons) grayscaleFilter else null,
                                                            modifier = Modifier.size(30.dp).clip(CircleShape),
                                                        )
                                                    } else {
                                                        Text(
                                                            text = app.label.take(1).uppercase(),
                                                            color = palette.textSecondary,
                                                            fontFamily = monoFont,
                                                            fontSize = 14.sp,
                                                            fontWeight = FontWeight.Bold,
                                                        )
                                                    }
                                                }
                                                if (hasNotif) {
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .size(10.dp)
                                                            .clip(CircleShape)
                                                            .background(palette.accentRed)
                                                            .border(1.5.dp, palette.background, CircleShape),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    val showBrackets = isLetterActive && azState.dragging && motion.waveStyle == WaveAnimationStyle.HARDWARE_BRACKETS
                                    val showCursor = isLetterActive && azState.dragging && motion.waveStyle == WaveAnimationStyle.TYPEWRITER_SNAP
                                    val invertedText = (isPressed && motion.waveStyle == WaveAnimationStyle.GLYPH_SNAP) ||
                                        ((isPressed || isLetterActive) && motion.waveStyle == WaveAnimationStyle.GLYPH_INVERSION)
                                    if (showBrackets) {
                                        Text(
                                            text = "[",
                                            color = palette.accentRed,
                                            fontFamily = monoFont,
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    Text(
                                        text = app.label,
                                        color = if (invertedText) palette.invertedOnSurface else palette.textPrimary,
                                        fontFamily = bodyFont,
                                        fontSize = 25.sp * config.appTextScale,
                                        lineHeight = 29.sp * config.appTextScale,
                                        letterSpacing = (-0.3).sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = if (showBrackets || showCursor) Modifier else Modifier.weight(1f),
                                    )
                                    if (showCursor) {
                                        Text(
                                            text = "_",
                                            color = palette.accentRed,
                                            fontFamily = monoFont,
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f),
                                        )
                                    } else if (showBrackets) {
                                        Text(
                                            text = "]",
                                            color = palette.accentRed,
                                            fontFamily = monoFont,
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    if (isFav) {
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(palette.accentRed),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // === CUSTOMIZABLE THUMB-POSTURE A-Z WAVE SCROLLER (ONLY ACTIVE LETTERS) ===
    Box(
        modifier = Modifier
            .align(if (config.leftHanded) Alignment.BottomStart else Alignment.BottomEnd)
            .navigationBarsPadding()
            .padding(bottom = config.azRailBottomOffsetDp.coerceIn(64, 220).dp, start = 2.dp, end = 4.dp)
            .fillMaxHeight(config.azRailHeightFraction.coerceIn(0.38f, 0.84f))
            .width(40.dp),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val stepPx = 10.dp.toPx()
            val shortLen = 4.dp.toPx()
            val longLen = 8.dp.toPx()
            val strokePx = 1.dp.toPx()
            val minorColor = palette.border.copy(alpha = 0.45f)
            val majorColor = palette.textSecondary.copy(alpha = 0.38f)
            var y = stepPx * 0.5f
            var tickIndex = 0
            while (y < size.height) {
                val isMajor = tickIndex % 5 == 0
                val len = if (isMajor) longLen else shortLen
                val startX = if (config.leftHanded) 0f else size.width - len
                val endX = if (config.leftHanded) len else size.width
                drawLine(
                    color = if (isMajor) majorColor else minorColor,
                    start = Offset(startX, y),
                    end = Offset(endX, y),
                    strokeWidth = strokePx,
                    cap = StrokeCap.Round,
                )
                y += stepPx
                tickIndex++
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { railTopWindowY = it.positionInWindow().y }
                .onSizeChanged {
                    railHeightPx = it.height
                    onRailHeightChange(it.height)
                }
                .pointerInput(azState.filtered, azState.activeAlphabet) {
                    val touchSlop = viewConfiguration.touchSlop
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        down.consume()
                        val wasAlreadyOpen = currentAzOpen
                        var hasDragged = false
                        currentOnSelectLetterAt(down.position.y, true, wasAlreadyOpen)
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                change.consume()
                                break
                            }
                            if (!hasDragged && kotlin.math.abs(change.position.y - down.position.y) > touchSlop) {
                                hasDragged = true
                                currentOnDraggingChange(true)
                            }
                            if (hasDragged) {
                                change.consume()
                                currentOnSelectLetterAt(change.position.y, false, false)
                            }
                        }
                        currentOnDraggingChange(false)
                        if (hasDragged) {
                            azState.dragYState.floatValue = -1f
                        }
                    }
                },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val sigmaPx = with(density) { 52.dp.toPx() }
            val maxShiftPx = with(density) { 22.dp.toPx() }

            azState.activeAlphabet.forEachIndexed { idx, ch ->
                val isSelected = azState.open && azState.letter == ch

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = ch.toString(),
                        color = if (isSelected) palette.accentRed else palette.textSecondary,
                        fontFamily = monoFont,
                        fontSize = 11.sp,
                        lineHeight = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.graphicsLayer {
                            val dragY = azState.dragYState.floatValue
                            val waveActive = azState.waveActiveState.value
                            val itemY = ((idx + 0.5f) / azState.activeAlphabet.size) * railHeightPx.coerceAtLeast(1)
                            val gaussian = if (dragY >= 0f && !motion.isOff) {
                                gaussianRailFalloff(dy = itemY - dragY, sigmaPx = sigmaPx)
                            } else {
                                0f
                            }
                            translationX = computeWaveShiftX(
                                maxShiftPx = maxShiftPx,
                                waveIntensity = motion.waveIntensity,
                                falloff = gaussian,
                                waveActive = waveActive,
                                leftHanded = config.leftHanded,
                            )
                            val scale = computeRailWaveScale(
                                waveIntensity = motion.waveIntensity,
                                falloff = gaussian,
                                waveActive = waveActive,
                            )
                            scaleX = scale
                            scaleY = scale
                        },
                    )
                }
            }
        }
    }

    // === NIAGARA FLOATING LETTER BUBBLE (SINGLE MINIMALIST PILL, NO OVERLAP) ===
    AnimatedVisibility(
        visible = azState.dragging || azState.tapBubbleActive,
        enter = fadeIn(motion.tweenSpec(90)) + scaleIn(
            initialScale = 0.76f,
            animationSpec = motion.springSpec(),
        ),
        exit = fadeOut(motion.exitTweenSpec(110)) + scaleOut(
            targetScale = 0.82f,
            animationSpec = motion.exitTweenSpec(110),
        ),
        modifier = Modifier
            .align(if (config.leftHanded) Alignment.TopStart else Alignment.TopEnd)
            .padding(horizontal = 52.dp)
            .graphicsLayer {
                val bubbleY = (railTopWindowY + azState.dragYState.floatValue - with(density) { 24.dp.toPx() })
                    .coerceAtLeast(with(density) { 72.dp.toPx() })
                translationY = bubbleY
            },
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(palette.accentRed),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = azState.letter.toString(),
                color = Color.White,
                fontFamily = monoFont,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }

    // === PULSE RIBBON EDGE LIGHT (Style 5) ===
    if (azState.dragging && motion.waveStyle == WaveAnimationStyle.PULSE_RIBBON && !motion.isOff) {
        Box(
            modifier = Modifier
                .align(if (config.leftHanded) Alignment.TopStart else Alignment.TopEnd)
                .offset {
                    val y = (railTopWindowY + azState.dragYState.floatValue - with(density) { 48.dp.toPx() }).roundToInt()
                    IntOffset(0, y)
                }
                .padding(horizontal = 3.dp)
                .size(width = 4.dp, height = 96.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            palette.textPrimary.copy(alpha = 0.85f),
                            palette.accentRed,
                            palette.textPrimary.copy(alpha = 0.85f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
    }
}

@Composable
private fun DotMatrixLaunchRippleOverlay(
    progress: Float,
    origin: Offset?,
) {
    val palette = LocalNothingPalette.current
    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = origin ?: Offset(size.width * 0.5f, size.height * 0.5f)
        val maxR = kotlin.math.hypot(size.width, size.height)
        val eased = 1f - (1f - progress) * (1f - progress) * (1f - progress)
        val curR = maxR * eased
        val band = 36.dp.toPx()
        val step = 15.dp.toPx()
        val fadeOut = (1f - progress).coerceIn(0f, 1f)
        val cols = (size.width / step).toInt() + 1
        val rows = (size.height / step).toInt() + 1
        val minC = ((center.x - curR - band) / step).toInt().coerceAtLeast(0)
        val maxC = ((center.x + curR + band) / step).toInt().coerceAtMost(cols)
        val minR = ((center.y - curR - band) / step).toInt().coerceAtLeast(0)
        val maxRIdx = ((center.y + curR + band) / step).toInt().coerceAtMost(rows)
        val baseDotR = 1.1.dp.toPx()
        val boostDotR = 2.0.dp.toPx()
        for (r in minR..maxRIdx) {
            val py = r * step
            for (c in minC..maxC) {
                val px = c * step
                val d = abs(kotlin.math.hypot(px - center.x, py - center.y) - curR)
                if (d < band) {
                    val k = (1f - d / band) * fadeOut
                    val dotColor = if (k > 0.45f) {
                        palette.accentRed.copy(alpha = k)
                    } else {
                        palette.textPrimary.copy(alpha = k * 0.78f)
                    }
                    drawCircle(
                        color = dotColor,
                        radius = baseDotR + boostDotR * k,
                        center = Offset(px, py),
                    )
                }
            }
        }
    }
}

@Composable
private fun InlineMediaRow(
    media: ActiveMediaState,
    batteryFleet: BatteryFleetState,
    onPlayPause: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onOpenMediaApp: () -> Unit,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    val density = LocalDensity.current
    val isPlaying = media.isPlaying
    var expanded by remember { mutableStateOf(false) }
    var showArtwork by remember(media.title) { mutableStateOf(false) }
    var elapsedExtraMs by remember(media.title, media.positionMs) { mutableStateOf(0L) }

    LaunchedEffect(isPlaying, media.title, media.positionMs) {
        elapsedExtraMs = 0L
        while (isPlaying) {
            delay(1_000L)
            elapsedExtraMs += 1_000L
        }
    }

    val liveProgress = remember(media.positionMs, media.durationMs, elapsedExtraMs) {
        if (media.durationMs > 0L) {
            ((media.positionMs + elapsedExtraMs).toFloat() / media.durationMs.toFloat()).coerceIn(0.03f, 1f)
        } else {
            0.35f
        }
    }

    val btAudioDevice = remember(batteryFleet.devices) {
        batteryFleet.devices.firstOrNull { it.kind == "BUDS" } ?: batteryFleet.devices.firstOrNull()
    }
    val artworkBmp = remember(media.artwork) { media.artwork?.asImageBitmap() }

    val phase = if (isPlaying && !motion.isOff) {
        val inf = rememberInfiniteTransition(label = "media_wave")
        val v by inf.animateFloat(
            initialValue = 0f,
            targetValue = 6.28f,
            animationSpec = infiniteRepeatable(
                animation = tween(motion.scaledMs(850)),
                repeatMode = RepeatMode.Restart,
            ),
            label = "wave_phase",
        )
        v
    } else {
        0f
    }

    val vinylAngle = if (isPlaying && !motion.isOff) {
        val inf = rememberInfiniteTransition(label = "vinyl_spin")
        val a by inf.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4800, easing = androidx.compose.animation.core.LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "vinyl_deg",
        )
        a
    } else {
        0f
    }

    val flipRotationY by animateFloatAsState(
        targetValue = if (expanded && showArtwork) 180f else 0f,
        animationSpec = motion.springSpec(),
        label = "disc_flip",
    )

    val discSize by androidx.compose.animation.core.animateDpAsState(
        targetValue = if (expanded) 52.dp else 32.dp,
        animationSpec = motion.springSpec(),
        label = "disc_size",
    )

    val invertedSecondary = palette.invertedOnSurface.copy(alpha = 0.68f)
    val cornerRadius by androidx.compose.animation.core.animateDpAsState(
        targetValue = if (expanded) 24.dp else 999.dp,
        animationSpec = motion.springSpec(),
        label = "media_corner",
    )
    val cardShape = RoundedCornerShape(cornerRadius)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(cardShape)
            .background(palette.invertedSurface)
            .border(1.dp, if (expanded) palette.accentRed.copy(alpha = 0.65f) else palette.border, cardShape)
            .animateContentSize(motion.springSpec())
            .clickable { expanded = !expanded }
            .padding(horizontal = 14.dp, vertical = if (expanded) 14.dp else 9.dp),
    ) {
        // Minimized 1-line Vinyl + Progress Ring + Bluetooth Chip (morphs smoothly when expanded)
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
                // Vinyl Disc + Circular Progress Ring + 3D Swipe Flip to Artwork when expanded
                Box(
                    modifier = Modifier
                        .size(discSize)
                        .pointerInput(expanded) {
                            if (expanded) {
                                var dragTotal = 0f
                                detectHorizontalDragGestures(
                                    onDragStart = { dragTotal = 0f },
                                    onHorizontalDrag = { _, delta -> dragTotal += delta },
                                    onDragEnd = {
                                        if (kotlin.math.abs(dragTotal) > 22f) {
                                            showArtwork = !showArtwork
                                        }
                                    },
                                )
                            }
                        }
                        .graphicsLayer {
                            cameraDistance = 12f * density.density
                            rotationY = flipRotationY
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    // Progress Ring around the disc (visible in both minimized & maximized)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeW = if (expanded) 2.6.dp.toPx() else 2.dp.toPx()
                        drawArc(
                            color = palette.invertedOnSurface.copy(alpha = 0.18f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round),
                        )
                        drawArc(
                            color = palette.accentRed,
                            startAngle = -90f,
                            sweepAngle = 360f * liveProgress,
                            useCenter = false,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round),
                        )
                    }

                    if (flipRotationY <= 90f) {
                        // Front: Spinning Nothing Vinyl Disc
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(if (expanded) 4.dp else 3.dp)
                                .graphicsLayer { rotationZ = vinylAngle },
                        ) {
                            val r = size.minDimension / 2f
                            drawCircle(color = Color(0xFF141418), radius = r)
                            drawCircle(
                                color = Color(0xFF2B2B33),
                                radius = r * 0.72f,
                                style = Stroke(width = 1.dp.toPx()),
                            )
                            drawCircle(
                                color = Color(0xFF2B2B33),
                                radius = r * 0.48f,
                                style = Stroke(width = 1.dp.toPx()),
                            )
                            drawCircle(color = palette.accentRed, radius = r * 0.24f)
                            drawCircle(color = Color.White, radius = r * 0.08f)
                            // Subtle rotation marker notch
                            drawCircle(
                                color = Color.White.copy(alpha = 0.65f),
                                radius = 1.2.dp.toPx(),
                                center = Offset(center.x + r * 0.6f, center.y),
                            )
                        }
                    } else {
                        // Back (after 180 deg swipe): Real Album Artwork
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp)
                                .graphicsLayer { rotationY = 180f }
                                .clip(CircleShape)
                                .background(palette.surfaceElevated)
                                .border(1.dp, palette.accentRed, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (artworkBmp != null) {
                                Image(
                                    bitmap = artworkBmp,
                                    contentDescription = media.title,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                                )
                            } else {
                                Text(
                                    text = media.title.take(2).uppercase(),
                                    color = palette.accentRed,
                                    fontFamily = monoFont,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = media.title,
                        color = palette.invertedOnSurface,
                        fontFamily = bodyFont,
                        fontSize = if (expanded) 17.sp else 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.2).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (expanded) {
                        Text(
                            text = if (showArtwork) {
                                "${media.artist.ifBlank { "En reproducción" }} · CARÁTULA"
                            } else {
                                "${media.artist.ifBlank { "En reproducción" }} · DESLIZA DISCO ⇄"
                            },
                            color = invertedSecondary,
                            fontFamily = monoFont,
                            fontSize = 9.sp,
                            letterSpacing = 0.8.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Right: Bluetooth Audio Output Chip (Propuesta 4) or PLAY/PAUSA
            if (btAudioDevice != null) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(palette.accentRed.copy(alpha = 0.14f))
                        .border(1.dp, palette.accentRed.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                        .clickable { onPlayPause() }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.5.dp)
                            .clip(CircleShape)
                            .background(palette.accentRed),
                    )
                    Text(
                        text = "${btAudioDevice.name.take(7).uppercase()} ${btAudioDevice.batteryPct}%",
                        color = palette.accentRed,
                        fontFamily = monoFont,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                }
            } else {
                Text(
                    text = if (isPlaying) "PLAY" else "PAUSA",
                    color = palette.accentRed,
                    fontFamily = monoFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { onPlayPause() }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                )
            }
        }

        // Expanded Card: 5x15 LED Dot-Matrix Waveform + Segmented Progress + Controls
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(motion.springSpec()) + fadeIn(motion.tweenSpec(180)),
            exit = shrinkVertically(motion.springSpec()) + fadeOut(motion.tweenSpec(120)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(palette.invertedOnSurface.copy(alpha = 0.16f)),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val colsCount = 15
                    val rowsCount = 5
                    Canvas(modifier = Modifier.size(width = 110.dp, height = 20.dp)) {
                        val stepX = size.width / colsCount
                        val stepY = size.height / rowsCount
                        val dotR = (minOf(stepX, stepY) * 0.34f)
                        for (c in 0 until colsCount) {
                            val norm = if (isPlaying) {
                                0.22f + 0.78f * abs(sin(phase + c * 0.75f))
                            } else {
                                0.25f + 0.2f * (c % 3)
                            }
                            val litRows = (norm * rowsCount).roundToInt().coerceIn(1, rowsCount)
                            val isAccentCol = c % 4 == 0
                            for (r in 0 until rowsCount) {
                                val rowFromBottom = rowsCount - 1 - r
                                val isLit = rowFromBottom < litRows
                                val dotColor = when {
                                    isLit && isAccentCol -> palette.accentRed
                                    isLit -> palette.invertedOnSurface.copy(alpha = 0.92f)
                                    else -> palette.invertedOnSurface.copy(alpha = 0.16f)
                                }
                                drawCircle(
                                    color = dotColor,
                                    radius = if (isLit) dotR else dotR * 0.72f,
                                    center = Offset((c + 0.5f) * stepX, (r + 0.5f) * stepY),
                                )
                            }
                        }
                    }

                    Text(
                        text = "ABRIR APP",
                        color = palette.invertedOnSurface,
                        fontFamily = monoFont,
                        fontSize = 9.sp,
                        letterSpacing = 1.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .border(1.dp, palette.invertedOnSurface.copy(alpha = 0.25f), RoundedCornerShape(999.dp))
                            .clickable { onOpenMediaApp() }
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                val litSegments = (liveProgress * 11f).roundToInt().coerceIn(1, 11)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    repeat(11) { idx ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    if (idx < litSegments) palette.accentRed
                                    else palette.invertedOnSurface.copy(alpha = 0.22f),
                                ),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "◀◀ ANTERIOR",
                        color = invertedSecondary,
                        fontFamily = monoFont,
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier
                            .clickable { onPrev() }
                            .padding(vertical = 4.dp),
                    )
                    Text(
                        text = if (isPlaying) "PAUSAR" else "REPRODUCIR",
                        color = palette.accentRed,
                        fontFamily = monoFont,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier
                            .clickable { onPlayPause() }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                    Text(
                        text = "SIGUIENTE ▶▶",
                        color = invertedSecondary,
                        fontFamily = monoFont,
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier
                            .clickable { onNext() }
                            .padding(vertical = 4.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
private fun NiagaraAppRow(
    index: Int,
    app: AppEntry,
    notifications: List<LauncherNotification>,
    rotationTick: Int,
    isTemp: Boolean,
    showHomeIcon: Boolean = true,
    appTextScale: Float = 1.0f,
    launchCount: Int = 0,
    expanded: Boolean,
    dimmed: Boolean = false,
    showMonochromeIcons: Boolean,
    showDotMatrixIcons: Boolean = false,
    dockPillStyle: String = "GLYPH_CAPSULE",
    cachedIcon: ImageBitmap? = null,
    getIcon: (String) -> Drawable?,
    scrollTiltState: androidx.compose.runtime.State<Float>? = null,
    modifier: Modifier = Modifier,
    onLongClick: () -> Unit,
    onToggleExpand: () -> Unit,
    onCollapseExpanded: () -> Unit = {},
    onLaunch: (android.graphics.Rect?) -> Unit,
    onOpenNotification: (LauncherNotification) -> Unit,
    onDismissNotification: (LauncherNotification) -> Unit,
    onDismissAll: () -> Unit,
    onNotificationQuickAction: (LauncherNotification, NotificationQuickAction, String?) -> Unit,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    val hasNotifs = notifications.isNotEmpty()
    val currentNotif = if (notifications.isEmpty()) null else notifications[rotationTick % notifications.size]
    val grayscaleFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    }
    val iconBmp = cachedIcon ?: remember(app.packageName) {
        getIcon(app.packageName)?.toBitmap(96, 96)?.asImageBitmap()
    }
    var rowSwipeX by remember { mutableFloatStateOf(0f) }
    var rowBounds by remember { mutableStateOf<android.graphics.Rect?>(null) }

    val enterProgress = remember(app.packageName) { Animatable(if (motion.isOff) 1f else 0f) }
    LaunchedEffect(app.packageName) {
        if (!motion.isOff) {
            delay((index.coerceAtMost(8) * motion.staggerMs).toLong())
            enterProgress.animateTo(1f, motion.springSpec())
        } else {
            enterProgress.snapTo(1f)
        }
    }

    val animRowSwipeX by animateFloatAsState(rowSwipeX, motion.springSpec(), label = "row_swipe")
    val focusAlpha by animateFloatAsState(
        targetValue = if (dimmed) 0.40f else 1f,
        animationSpec = motion.tweenSpec(180),
        label = "focus_dim",
    )

    val rowInteraction = remember { MutableInteractionSource() }
    val isRowPressed by rowInteraction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isRowPressed && !motion.isOff) 0.95f else 1f,
        animationSpec = if (motion.isOff) {
            motion.springSpec()
        } else {
            spring(dampingRatio = 0.65f, stiffness = 620f)
        },
        label = "row_press_scale",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                rowBounds = coords.boundsInWindow().toAndroidIntRect()
            }
            .graphicsLayer {
                alpha = enterProgress.value * focusAlpha
                translationY = (1f - enterProgress.value) * 16f
                translationX = animRowSwipeX
                scaleX = pressScale
                scaleY = pressScale
                val tilt = scrollTiltState?.value ?: 0f
                if (kotlin.math.abs(tilt) > 0.05f) {
                    cameraDistance = 14f * density
                    rotationX = tilt
                    val s = (1f - kotlin.math.abs(tilt) * 0.002f) * pressScale
                    scaleX = s
                    scaleY = s
                }
            }
            .pointerInput(app.packageName, notifications.size) {
                if (notifications.isNotEmpty()) {
                    detectHorizontalDragGestures(
                        onDragStart = { rowSwipeX = 0f },
                        onHorizontalDrag = { _, delta ->
                            if (rowSwipeX + delta >= 0f) {
                                rowSwipeX = (rowSwipeX + delta * 0.45f).coerceAtMost(120f)
                            }
                        },
                        onDragEnd = {
                            if (rowSwipeX > 42f) onToggleExpand()
                            rowSwipeX = 0f
                        },
                        onDragCancel = { rowSwipeX = 0f },
                    )
                }
            }
            .combinedClickable(
                interactionSource = rowInteraction,
                indication = null,
                onClick = {
                    when {
                        dimmed -> onCollapseExpanded()
                        hasNotifs -> onToggleExpand()
                        else -> onLaunch(rowBounds)
                    }
                },
                onLongClick = onLongClick,
            )
            .padding(vertical = 4.dp),
    ) {
        val rowHeadModifier = if (hasNotifs || isRowPressed) {
            Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (!palette.isDark) 3.dp else 0.dp,
                    shape = RoundedCornerShape(18.dp),
                    clip = false,
                )
                .clip(RoundedCornerShape(18.dp))
                .background(if (isRowPressed) palette.accentRed.copy(alpha = 0.12f) else palette.surface)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (palette.isDark) 0.06f else 0.42f),
                            Color.Transparent,
                        ),
                    ),
                )
                .border(
                    width = 1.dp,
                    color = if (isRowPressed) palette.accentRed else palette.border,
                    shape = RoundedCornerShape(18.dp),
                )
                .padding(horizontal = 12.dp, vertical = 10.dp)
        } else {
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp)
        }

        Column(modifier = rowHeadModifier) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (showHomeIcon) {
                    if (showDotMatrixIcons) {
                        DotMatrixMonogramIcon(
                            label = app.label,
                            hasNotification = hasNotifs,
                            size = 34.dp,
                            modifier = Modifier.clickable { onLaunch(rowBounds) },
                        )
                    } else if (palette.isCmfCeramic) {
                        Box(modifier = Modifier.clickable { onLaunch(rowBounds) }) {
                            CmfHardwareKeycapIcon(
                                label = app.label,
                                iconBitmap = iconBmp,
                                hasNotification = hasNotifs,
                                showMonochrome = showMonochromeIcons,
                                grayscaleFilter = grayscaleFilter,
                                size = 34.dp,
                            )
                        }
                    } else {
                    Box(
                        modifier = Modifier.size(34.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(palette.surfaceElevated)
                                .border(
                                    1.dp,
                                    if (hasNotifs) palette.accentRed.copy(alpha = 0.7f) else palette.border,
                                    CircleShape,
                                )
                                .clickable { onLaunch(rowBounds) },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (iconBmp != null) {
                                Image(
                                    bitmap = iconBmp,
                                    contentDescription = null,
                                    colorFilter = if (showMonochromeIcons) grayscaleFilter else null,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape),
                                )
                            } else {
                                Text(
                                    text = app.label.take(1).uppercase(),
                                    color = palette.textSecondary,
                                    fontFamily = monoFont,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                        if (hasNotifs) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(palette.accentRed)
                                    .border(1.dp, palette.surface, CircleShape),
                            )
                        }
                    }
                    }
                } else if (hasNotifs) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(palette.accentRed),
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = app.label,
                            color = palette.textPrimary,
                            fontFamily = bodyFont,
                            fontSize = 22.sp * appTextScale,
                            lineHeight = 25.sp * appTextScale,
                            letterSpacing = (-0.32).sp,
                            fontWeight = FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (isTemp) {
                            Text(
                                text = "TEMP",
                                color = palette.textSecondary,
                                fontFamily = monoFont,
                                fontSize = 9.sp,
                                letterSpacing = 1.sp,
                                modifier = Modifier
                                    .border(1.dp, palette.border, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp, vertical = 1.dp),
                            )
                        }
                        if (notifications.size > 1) {
                            Text(
                                text = "+${notifications.size - 1}",
                                color = palette.accentRed,
                                fontFamily = monoFont,
                                fontSize = 9.sp,
                                modifier = Modifier.clickable { onToggleExpand() },
                            )
                        }
                        if (!isTemp && launchCount > 0 && !expanded) {
                            val heatLevel = when {
                                launchCount >= 26 -> 4
                                launchCount >= 11 -> 3
                                launchCount >= 4 -> 2
                                else -> 1
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                repeat(4) { dotIdx ->
                                    val lit = dotIdx < heatLevel
                                    val isHot = lit && heatLevel == 4 && dotIdx == 3
                                    Box(
                                        modifier = Modifier
                                            .size(4.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isHot -> palette.accentRed
                                                    lit -> palette.textSecondary.copy(alpha = 0.8f)
                                                    else -> palette.dotGrid
                                                },
                                            ),
                                    )
                                }
                            }
                        }
                    }

                    if (currentNotif != null && !expanded) {
                        AnimatedContent(
                            targetState = currentNotif,
                            transitionSpec = {
                                fadeIn(motion.tweenSpec(160)) togetherWith fadeOut(motion.tweenSpec(120))
                            },
                            label = "notif_preview",
                        ) { notif ->
                            val preview = listOf(notif.title, notif.text).filter { it.isNotBlank() }.joinToString(": ")
                            Text(
                                text = preview,
                                color = palette.textSecondary,
                                fontFamily = bodyFont,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .clickable { onToggleExpand() },
                            )
                        }
                    }
                }
                if (hasNotifs) {
                    Text(
                        text = "ABRIR ↗",
                        color = palette.textPrimary,
                        fontFamily = monoFont,
                        fontSize = 9.sp,
                        letterSpacing = 0.8.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(palette.surfaceElevated)
                            .border(1.dp, palette.border, RoundedCornerShape(999.dp))
                            .clickable { onLaunch(rowBounds) }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = expanded && notifications.isNotEmpty(),
            enter = expandVertically(motion.springSpec()) + fadeIn(motion.tweenSpec(160)),
            exit = shrinkVertically(motion.springSpec()) + fadeOut(motion.tweenSpec(120)),
        ) {
            val cardScope = rememberCoroutineScope()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val haptics = LocalHapticFeedback.current
                notifications.forEach { notif ->
                    val dragOffsetX = remember(notif.key) { Animatable(0f) }
                    var activeReplyAction by remember(notif.key) { mutableStateOf<NotificationQuickAction?>(null) }
                    var replyText by remember(notif.key) { mutableStateOf("") }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                val ox = dragOffsetX.value
                                translationX = ox
                                alpha = (1f - (abs(ox) / 320f)).coerceIn(0.20f, 1f)
                            }
                            .then(
                                if (notif.isClearable) {
                                    Modifier.pointerInput(notif.key) {
                                        detectHorizontalDragGestures(
                                            onHorizontalDrag = { _, delta ->
                                                cardScope.launch {
                                                    dragOffsetX.snapTo(dragOffsetX.value + delta)
                                                }
                                            },
                                            onDragEnd = {
                                                val cur = dragOffsetX.value
                                                if (abs(cur) > 85f) {
                                                    if (motion.hapticsEnabled) {
                                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    }
                                                    cardScope.launch {
                                                        dragOffsetX.animateTo(
                                                            targetValue = if (cur > 0f) 600f else -600f,
                                                            animationSpec = motion.tweenSpec(140),
                                                        )
                                                        onDismissNotification(notif)
                                                    }
                                                } else {
                                                    cardScope.launch {
                                                        dragOffsetX.animateTo(0f, motion.springSpec())
                                                    }
                                                }
                                            },
                                            onDragCancel = {
                                                cardScope.launch {
                                                    dragOffsetX.animateTo(0f, motion.springSpec())
                                                }
                                            },
                                        )
                                    }
                                } else {
                                    Modifier
                                },
                            )
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.surface)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = if (palette.isDark) 0.07f else 0.48f),
                                        Color.Transparent,
                                    ),
                                ),
                            )
                            .border(1.dp, palette.accentRed.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                            .clickable { onOpenNotification(notif) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(palette.accentRed),
                                )
                                Text(
                                    text = notif.title.ifBlank { app.label },
                                    color = palette.textPrimary,
                                    fontFamily = bodyFont,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                Text(
                                    text = formatRelativeTimeEs(notif.timestamp),
                                    color = palette.textTertiary,
                                    fontFamily = monoFont,
                                    fontSize = 9.sp,
                                )
                            }
                            if (notif.isClearable) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "✕",
                                    color = palette.accentRed,
                                    fontFamily = monoFont,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(palette.surfaceElevated)
                                        .border(1.dp, palette.border, CircleShape)
                                        .clickable {
                                            if (motion.hapticsEnabled) {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                            onDismissNotification(notif)
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                        if (notif.text.isNotBlank()) {
                            Text(
                                text = notif.text,
                                color = palette.textSecondary,
                                fontFamily = bodyFont,
                                fontSize = 12.5.sp,
                                lineHeight = 17.sp,
                                maxLines = 6,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            notif.quickActions.forEach { action ->
                                val isReplyOpen = activeReplyAction == action
                                Text(
                                    text = action.title.uppercase(Locale.getDefault()),
                                    color = if (isReplyOpen) palette.accentRed else palette.textPrimary,
                                    fontFamily = monoFont,
                                    fontSize = 10.sp,
                                    letterSpacing = 1.sp,
                                    modifier = Modifier.clickable {
                                        if (action.hasRemoteInput) {
                                            activeReplyAction = if (isReplyOpen) null else action
                                        } else {
                                            onNotificationQuickAction(notif, action, null)
                                        }
                                    },
                                )
                            }
                            Text(
                                text = "ABRIR",
                                color = palette.textPrimary,
                                fontFamily = monoFont,
                                fontSize = 10.sp,
                                letterSpacing = 1.sp,
                                modifier = Modifier.clickable { onOpenNotification(notif) },
                            )
                            if (notif.isClearable) {
                                Text(
                                    text = "DESCARTAR",
                                    color = palette.accentRed,
                                    fontFamily = monoFont,
                                    fontSize = 10.sp,
                                    letterSpacing = 1.sp,
                                    modifier = Modifier.clickable { onDismissNotification(notif) },
                                )
                            }
                        }
                        val replyAction = activeReplyAction
                        if (replyAction != null) {
                            val submitReply = {
                                val trimmed = replyText.trim()
                                if (trimmed.isNotEmpty()) {
                                    onNotificationQuickAction(notif, replyAction, trimmed)
                                    replyText = ""
                                    activeReplyAction = null
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(palette.background)
                                    .border(1.dp, palette.border, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    if (replyText.isEmpty()) {
                                        Text(
                                            text = replyAction.remoteInput?.label?.toString()
                                                ?.takeIf { it.isNotBlank() } ?: "Responder...",
                                            color = palette.textSecondary,
                                            fontFamily = monoFont,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    BasicTextField(
                                        value = replyText,
                                        onValueChange = { replyText = it },
                                        singleLine = true,
                                        textStyle = TextStyle(
                                            color = palette.textPrimary,
                                            fontFamily = monoFont,
                                            fontSize = 11.sp,
                                        ),
                                        cursorBrush = SolidColor(palette.accentRed),
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                        keyboardActions = KeyboardActions(onSend = { submitReply() }),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                Text(
                                    text = "ENVIAR",
                                    color = if (replyText.isNotBlank()) palette.accentRed else palette.textSecondary,
                                    fontFamily = monoFont,
                                    fontSize = 10.sp,
                                    letterSpacing = 1.sp,
                                    modifier = Modifier.clickable(enabled = replyText.isNotBlank()) {
                                        submitReply()
                                    },
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "MINIMIZAR ▲",
                        color = palette.textSecondary,
                        fontFamily = monoFont,
                        fontSize = 9.sp,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(palette.surfaceElevated)
                            .border(1.dp, palette.border, RoundedCornerShape(999.dp))
                            .clickable { onToggleExpand() }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                    Text(
                        text = if (notifications.size > 1) "LIMPIAR (${notifications.size})" else "LIMPIAR",
                        color = palette.accentRed,
                        fontFamily = monoFont,
                        fontSize = 9.sp,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(palette.surfaceElevated)
                            .border(1.dp, palette.accentRed.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
                            .clickable {
                                if (motion.hapticsEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                onDismissAll()
                            }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun GearGlyphIcon(color: Color) {
    Canvas(modifier = Modifier.size(15.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val rInner = size.minDimension * 0.2f
        val rOuter = size.minDimension * 0.36f
        val stroke = 1.5.dp.toPx()
        drawCircle(color = color, radius = rInner, style = Stroke(stroke))
        drawCircle(color = color, radius = rOuter, style = Stroke(stroke))
        for (i in 0 until 8) {
            val angle = Math.toRadians(i * 45.0)
            val x1 = cx + (rOuter * cos(angle)).toFloat()
            val y1 = cy + (rOuter * sin(angle)).toFloat()
            val x2 = cx + ((rOuter + 2.dp.toPx()) * cos(angle)).toFloat()
            val y2 = cy + ((rOuter + 2.dp.toPx()) * sin(angle)).toFloat()
            drawLine(color = color, start = Offset(x1, y1), end = Offset(x2, y2), strokeWidth = stroke, cap = StrokeCap.Round)
        }
    }
}

@Composable
private fun MicGlyphIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(14.dp)) {
        val stroke = 1.5.dp.toPx()
        val cx = size.width / 2f
        drawRoundRect(
            color = color,
            topLeft = Offset(cx - 2.3.dp.toPx(), 1.dp.toPx()),
            size = Size(4.6.dp.toPx(), 7.dp.toPx()),
            cornerRadius = CornerRadius(2.3.dp.toPx()),
            style = Stroke(stroke),
        )
        drawArc(
            color = color,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(cx - 4.5.dp.toPx(), 3.dp.toPx()),
            size = Size(9.dp.toPx(), 7.dp.toPx()),
            style = Stroke(stroke, cap = StrokeCap.Round),
        )
        drawLine(
            color = color,
            start = Offset(cx, 10.dp.toPx()),
            end = Offset(cx, 13.dp.toPx()),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
internal fun ContextMenuActionRow(
    label: String,
    isSecondary: Boolean = false,
    onClick: () -> Unit,
) {
    val palette = LocalNothingPalette.current
    val bodyFont = LocalBodyFontFamily.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = if (isSecondary) palette.textSecondary else palette.textPrimary,
            fontFamily = bodyFont,
            fontSize = 16.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun expandSystemNotifications(context: Context) {
    runCatching {
        val service = context.getSystemService("statusbar")
        val clazz = Class.forName("android.app.StatusBarManager")
        val method = clazz.getMethod("expandNotificationsPanel")
        method.invoke(service)
    }
}

private fun isDistractionApp(app: AppEntry): Boolean {
    val key = "${app.label} ${app.packageName}".lowercase()
    return listOf(
        "instagram", "tiktok", "musically", "facebook", "twitter", "threads",
        "reddit", "youtube", "netflix", "twitch", "snapchat", "discord",
    ).any { key.contains(it) }
}

internal fun androidx.compose.ui.geometry.Rect.toAndroidIntRect(): android.graphics.Rect =
    android.graphics.Rect(
        left.roundToInt(),
        top.roundToInt(),
        right.roundToInt(),
        bottom.roundToInt(),
    )

@Composable
private fun OrbitalDotReactorIcon(
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val phase = if (!motion.isOff) {
        val inf = rememberInfiniteTransition(label = "orbital_reactor")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * kotlin.math.PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = if (active) 1400 else 3600, easing = androidx.compose.animation.core.LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "reactor_phase",
        )
        p
    } else {
        0f
    }

    Canvas(modifier = modifier.size(28.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        if (!active) {
            // 2 concentric orbital dot rings
            val radii = listOf(size.minDimension * 0.22f, size.minDimension * 0.42f)
            val counts = listOf(6, 10)
            radii.forEachIndexed { rIdx, rad ->
                val count = counts[rIdx]
                val dir = if (rIdx % 2 == 0) 1f else -0.7f
                for (i in 0 until count) {
                    val ang = (i.toFloat() / count) * (2f * kotlin.math.PI.toFloat()) + phase * dir
                    val x = cx + kotlin.math.cos(ang) * rad
                    val y = cy + kotlin.math.sin(ang) * rad * 0.78f
                    val depth = 0.5f + 0.5f * kotlin.math.sin(ang)
                    drawCircle(
                        color = (if (i % 4 == 0) palette.accentRed else palette.textPrimary)
                            .copy(alpha = 0.30f + depth * 0.70f),
                        radius = (1.0.dp + (depth * 0.7f).dp).toPx(),
                        center = Offset(x, y),
                    )
                }
            }
        } else {
            // Kinetic red spectrum when Gemini capsule is expanded
            val cols = 5
            val stepX = size.width / cols
            for (c in 0 until cols) {
                val amp = 0.3f + 0.7f * abs(sin(phase * 2f + c * 0.9f))
                val halfDots = (amp * 2.2f).roundToInt().coerceIn(1, 2)
                for (d in -halfDots..halfDots) {
                    drawCircle(
                        color = if (abs(d) <= 1) palette.accentRed else palette.textPrimary,
                        radius = 1.6.dp.toPx(),
                        center = Offset((c + 0.5f) * stepX, cy + d * 4.dp.toPx()),
                    )
                }
            }
        }
    }
}

private data class OfficialAiOption(
    val name: String,
    val packageNames: List<String>,
    val webUrl: String,
)

private val OFFICIAL_AI_OPTIONS = listOf(
    OfficialAiOption("DeepSeek", listOf("com.deepseek.chat"), "https://chat.deepseek.com"),
    OfficialAiOption("Gemini", listOf("com.google.android.apps.bard", "com.google.android.googlequicksearchbox"), "https://gemini.google.com"),
    OfficialAiOption("ChatGPT", listOf("com.openai.chatgpt"), "https://chatgpt.com"),
    OfficialAiOption("Perplexity", listOf("ai.perplexity.app.android"), "https://www.perplexity.ai"),
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BottomAiToolsDock(
    torchHoldOnly: Boolean = false,
    onOpenSearchCalculator: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    var selectedAiIdx by remember { mutableIntStateOf(0) } // Default: DeepSeek
    var aiPickerOpen by remember { mutableStateOf(false) }
    var torchPanelOpen by remember { mutableStateOf(false) }
    var torchLevelPct by remember { mutableIntStateOf(0) } // 0 = OFF, 25, 50, 75, 100

    val selectedAi = OFFICIAL_AI_OPTIONS[selectedAiIdx]

    fun launchOfficialAi(option: OfficialAiOption) {
        val pm = context.packageManager
        val intent = option.packageNames.firstNotNullOfOrNull { pkg ->
            pm.getLaunchIntentForPackage(pkg)?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (intent != null) {
            runCatching { context.startActivity(intent) }
        } else {
            runCatching {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, android.net.Uri.parse(option.webUrl))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }
        }
    }

    fun applyTorchIntensity(pct: Int) {
        torchLevelPct = pct
        runCatching {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as android.hardware.camera2.CameraManager
            val camId = cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id)
                    .get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return@runCatching

            if (pct <= 0) {
                cm.setTorchMode(camId, false)
            } else {
                val maxLevel = cm.getCameraCharacteristics(camId)
                    .get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_STRENGTH_MAXIMUM_LEVEL) ?: 1
                if (maxLevel > 1) {
                    val targetLevel = ((pct / 100f) * maxLevel).roundToInt().coerceIn(1, maxLevel)
                    cm.turnOnTorchWithStrengthLevel(camId, targetLevel)
                } else {
                    cm.setTorchMode(camId, true)
                }
            }
        }
    }

    fun launchCalculator() {
        val pm = context.packageManager
        val selectorIntent = runCatching {
            Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALCULATOR)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }.getOrNull()
        val launchedSelector = selectorIntent != null && runCatching {
            context.startActivity(selectorIntent)
            true
        }.getOrDefault(false)
        if (launchedSelector) return

        val pkgIntent = listOf(
            "com.google.android.calculator",
            "com.motorola.calculator",
            "com.android.calculator2",
        ).firstNotNullOfOrNull { pkg ->
            pm.getLaunchIntentForPackage(pkg)?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (pkgIntent != null) {
            runCatching { context.startActivity(pkgIntent) }
        } else {
            onOpenSearchCalculator()
        }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Dynamic Flashlight Intensity Panel (expands with spring animation)
        AnimatedVisibility(
            visible = torchPanelOpen,
            enter = expandVertically(motion.springSpec()) + fadeIn(motion.tweenSpec(160)),
            exit = shrinkVertically(motion.springSpec()) + fadeOut(motion.tweenSpec(120)),
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 350.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.surface)
                    .border(
                        1.dp,
                        if (torchLevelPct > 0) palette.accentRed else palette.border,
                        RoundedCornerShape(20.dp),
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (torchLevelPct > 0) "LINTERNA LED · $torchLevelPct%" else "LINTERNA LED · APAGADA",
                        color = if (torchLevelPct > 0) palette.accentRed else palette.textSecondary,
                        fontFamily = monoFont,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                    )
                    Text(
                        text = "CERRAR",
                        color = palette.textSecondary,
                        fontFamily = monoFont,
                        fontSize = 9.sp,
                        modifier = Modifier
                            .clickable { torchPanelOpen = false }
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(
                        0 to "OFF",
                        25 to "25%",
                        50 to "50%",
                        75 to "75%",
                        100 to "MÁX",
                    ).forEach { (pct, label) ->
                        val active = torchLevelPct == pct
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    when {
                                        active && pct > 0 -> palette.accentRed
                                        active -> palette.textPrimary
                                        else -> palette.surfaceElevated
                                    },
                                )
                                .border(
                                    1.dp,
                                    if (active) Color.Transparent else palette.border,
                                    RoundedCornerShape(999.dp),
                                )
                                .clickable {
                                    if (motion.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    applyTorchIntensity(pct)
                                    if (pct == 0) torchPanelOpen = false
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                color = when {
                                    active && pct > 0 -> Color.White
                                    active -> palette.background
                                    else -> palette.textPrimary
                                },
                                fontFamily = monoFont,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }

        // Quick Official AI App Switcher (toggled by ⇄ or long-press)
        AnimatedVisibility(
            visible = aiPickerOpen,
            enter = expandVertically(motion.springSpec()) + fadeIn(motion.tweenSpec(160)),
            exit = shrinkVertically(motion.springSpec()) + fadeOut(motion.tweenSpec(120)),
        ) {
            Row(
                modifier = Modifier
                    .widthIn(max = 350.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.surface)
                    .border(1.dp, palette.border, RoundedCornerShape(20.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                OFFICIAL_AI_OPTIONS.forEachIndexed { idx, opt ->
                    val selected = idx == selectedAiIdx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (selected) palette.accentRed else palette.surfaceElevated)
                            .clickable {
                                selectedAiIdx = idx
                                aiPickerOpen = false
                                launchOfficialAi(opt)
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = opt.name.uppercase(),
                            color = if (selected) Color.White else palette.textPrimary,
                            fontFamily = monoFont,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // Idea 01 Main Row: Official AI Pill + Torch Circle + Calculator Circle
        Row(
            modifier = Modifier
                .widthIn(max = 350.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Direct Official AI App Pill
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(palette.surface)
                    .border(
                        1.dp,
                        if (aiPickerOpen) palette.accentRed else palette.border,
                        RoundedCornerShape(999.dp),
                    )
                    .combinedClickable(
                        onClick = {
                            torchPanelOpen = false
                            aiPickerOpen = false
                            launchOfficialAi(selectedAi)
                        },
                        onLongClick = {
                            if (motion.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            torchPanelOpen = false
                            aiPickerOpen = !aiPickerOpen
                        },
                    )
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    OrbitalDotReactorIcon(active = aiPickerOpen)
                    Text(
                        text = "Abrir ${selectedAi.name}",
                        color = palette.textPrimary,
                        fontFamily = bodyFont,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = "⇄",
                    color = palette.accentRed,
                    fontFamily = monoFont,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            torchPanelOpen = false
                            aiPickerOpen = !aiPickerOpen
                        }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                )
            }

            // Nothing Dot-Matrix Flashlight Button (supports momentary hold-to-light OR tap intensity panel)
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(if (torchLevelPct > 0) palette.accentRed.copy(alpha = 0.16f) else palette.surface)
                    .border(
                        1.dp,
                        if (torchLevelPct > 0 || torchPanelOpen) palette.accentRed else palette.border,
                        CircleShape,
                    )
                    .then(
                        if (torchHoldOnly) {
                            Modifier.pointerInput(torchHoldOnly) {
                                awaitEachGesture {
                                    awaitFirstDown()
                                    if (motion.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    aiPickerOpen = false
                                    torchPanelOpen = false
                                    applyTorchIntensity(75)
                                    waitForUpOrCancellation()
                                    applyTorchIntensity(0)
                                }
                            }
                        } else {
                            Modifier.clickable {
                                if (motion.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                aiPickerOpen = false
                                if (!torchPanelOpen && torchLevelPct == 0) {
                                    applyTorchIntensity(50)
                                }
                                torchPanelOpen = !torchPanelOpen
                            }
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                NothingTorchGlyphIcon(
                    on = torchLevelPct > 0,
                    color = if (torchLevelPct > 0) palette.accentRed else palette.textPrimary,
                    accentColor = palette.accentRed,
                )
            }

            // Nothing Dot-Matrix Calculator Button
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(palette.surface)
                    .border(1.dp, palette.border, CircleShape)
                    .clickable {
                        if (motion.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        torchPanelOpen = false
                        aiPickerOpen = false
                        launchCalculator()
                    },
                contentAlignment = Alignment.Center,
            ) {
                NothingCalcGlyphIcon(
                    color = palette.textPrimary,
                    accentColor = palette.accentRed,
                )
            }
        }
    }
}

@Composable
private fun NothingTorchGlyphIcon(
    on: Boolean,
    color: Color,
    accentColor: Color,
) {
    Canvas(modifier = Modifier.size(20.dp)) {
        val beamColor = if (on) accentColor else color.copy(alpha = 0.55f)
        // 3 dot-matrix light rays
        drawCircle(color = beamColor, radius = 1.4.dp.toPx(), center = Offset(size.width * 0.30f, size.height * 0.18f))
        drawCircle(color = accentColor, radius = 1.5.dp.toPx(), center = Offset(size.width * 0.50f, size.height * 0.12f))
        drawCircle(color = beamColor, radius = 1.4.dp.toPx(), center = Offset(size.width * 0.70f, size.height * 0.18f))
        // Torch head
        drawRoundRect(
            color = color,
            topLeft = Offset(size.width * 0.28f, size.height * 0.34f),
            size = Size(size.width * 0.44f, size.height * 0.18f),
            cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
        )
        // Torch handle
        drawRoundRect(
            color = color,
            topLeft = Offset(size.width * 0.38f, size.height * 0.55f),
            size = Size(size.width * 0.24f, size.height * 0.36f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
        )
    }
}

@Composable
private fun NothingCalcGlyphIcon(
    color: Color,
    accentColor: Color,
) {
    Canvas(modifier = Modifier.size(20.dp)) {
        val pad = 2.dp.toPx()
        drawRoundRect(
            color = color,
            topLeft = Offset(pad, pad),
            size = Size(size.width - pad * 2, size.height - pad * 2),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = Stroke(width = 1.5.dp.toPx()),
        )
        val dotR = 1.4.dp.toPx()
        drawCircle(color = color, radius = dotR, center = Offset(size.width * 0.36f, size.height * 0.38f))
        drawCircle(color = accentColor, radius = dotR, center = Offset(size.width * 0.64f, size.height * 0.38f))
        drawCircle(color = color, radius = dotR, center = Offset(size.width * 0.36f, size.height * 0.64f))
        drawCircle(color = color, radius = dotR, center = Offset(size.width * 0.64f, size.height * 0.64f))
    }
}

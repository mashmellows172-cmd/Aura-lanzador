package com.laura.launcher.feature.home

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.laura.launcher.core.data.battery.BatteryFleetState
import com.laura.launcher.core.data.model.AppEntry
import com.laura.launcher.core.data.model.AppFolder
import com.laura.launcher.core.data.weather.WeatherState
import com.laura.launcher.core.designsystem.theme.LocalBodyFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMonoFontFamily
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import com.laura.launcher.feature.notifications.ActiveMediaState
import com.laura.launcher.feature.notifications.LauncherNotification
import com.laura.launcher.feature.notifications.NotificationQuickAction
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal val FULL_SPANISH_ALPHABET: List<Char> =
    listOf('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z')

/**
 * Single lightweight bundle passed to Experience01/02/03 screens so every composable
 * stays at 1 parameter (eliminating ART 255-register pressure completely).
 */
@Stable
internal class ExperienceBundle(
    val allApps: List<AppEntry>,
    val favoriteApps: List<AppEntry>,
    val folders: List<AppFolder>,
    val favoritePackages: Set<String>,
    val notificationsByPackage: Map<String, List<LauncherNotification>>,
    val activeMedia: ActiveMediaState?,
    val weather: WeatherState,
    val batteryFleet: BatteryFleetState,
    val iconCache: Map<String, ImageBitmap>,
    val config: HomeConfig,
    val callbacks: HomeCallbacks,
    val onOpenContextMenu: (AppEntry, Boolean) -> Unit,
    val onTriggerLaunch: (AppEntry, android.graphics.Rect?) -> Unit,
    val onOpenNotificationCenter: () -> Unit,
)

/**
 * True 1-Gesture Niagara Curved A–Z Controller:
 * - Touch & drag vertically on the edge rail -> in-place directory crossfade + 1:1 letter scrub A..Z.
 * - Slide finger inward (leftward on right-hand rail, rightward on left-hand rail) > 50dp ->
 *   locks onto the exact visible app row aligned with the thumb's Y coordinate and launches it on release!
 * - Release directly on the rail -> keeps the in-place directory parked at that letter.
 */
@Stable
internal class TrueNiagaraAzController(
    val listState: LazyListState,
) {
    var directoryOpen by mutableStateOf(false)
    var isScrubbing by mutableStateOf(false)
    var isSlideLaunchArmed by mutableStateOf(false)
    var activeLetter by mutableStateOf('A')
    var activeLetterIndex by mutableIntStateOf(0)
    val dragYState = mutableFloatStateOf(-1f)
    val dragDeltaXState = mutableFloatStateOf(0f)
    var railTopWindowY by mutableFloatStateOf(0f)
    var railHeightPx by mutableIntStateOf(1)
    var listTopWindowY by mutableFloatStateOf(0f)
    var targetedPackage by mutableStateOf<String?>(null)
    var searchQuery by mutableStateOf("")

    fun closeDirectory() {
        directoryOpen = false
        isScrubbing = false
        isSlideLaunchArmed = false
        targetedPackage = null
        dragYState.floatValue = -1f
        dragDeltaXState.floatValue = 0f
        searchQuery = ""
    }
}

@Composable
internal fun rememberTrueNiagaraAzController(): TrueNiagaraAzController {
    val listState = rememberLazyListState()
    return remember(listState) { TrueNiagaraAzController(listState) }
}

@Composable
internal fun Modifier.trueNiagaraAzRailGesture(
    controller: TrueNiagaraAzController,
    apps: List<AppEntry>,
    leftHanded: Boolean,
    hapticsEnabled: Boolean,
    onLaunchApp: (AppEntry) -> Unit,
): Modifier {
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val verticalConfirmPx = with(density) { 12.dp.toPx() }
    val backCancelPx = with(density) { 14.dp.toPx() }
    val tapMaxSlopPx = with(density) { 10.dp.toPx() }
    val slideLaunchThresholdPx = with(density) { 78.dp.toPx() }
    val maxSettleStepPx = with(density) { 18.dp.toPx() }

    val letterIndexMap = remember(apps) {
        buildMap<Char, Int> {
            apps.forEachIndexed { idx, app ->
                putIfAbsent(app.sortKey, idx)
            }
        }
    }
    val currentApps by rememberUpdatedState(apps)
    val currentLetterMap by rememberUpdatedState(letterIndexMap)
    val currentLeftHanded by rememberUpdatedState(leftHanded)
    val currentHaptics by rememberUpdatedState(hapticsEnabled)
    val currentOnLaunch by rememberUpdatedState(onLaunchApp)

    // Only exclude Android's edge-back gesture when on Home so that when A-Z is open,
    // Android's native Back swipe works naturally without ever launching an app.
    val exclusionModifier = if (!controller.directoryOpen) {
        Modifier.systemGestureExclusion()
    } else {
        Modifier
    }

    return this
        .then(exclusionModifier)
        .pointerInput(controller) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                if (currentApps.isEmpty()) return@awaitEachGesture

                val startX = down.position.x
                val startY = down.position.y
                var prevX = startX
                var lastX = startX
                var lastY = startY
                // 0 = PENDING (disambiguating vertical scrub vs horizontal back swipe),
                // 1 = SCRUBBING (verified vertical A-Z scrub),
                // 2 = CANCELLED_BACK (horizontal back gesture — never open or launch!)
                var gesturePhase = 0
                var candidatePkg: String? = null
                var candidateSinceMs = 0L

                fun scrubLetterAt(localY: Float) {
                    val h = controller.railHeightPx.coerceAtLeast(1).toFloat()
                    val clampedY = localY.coerceIn(0f, h)
                    controller.dragYState.floatValue = clampedY
                    val exactPos = (clampedY / h) * FULL_SPANISH_ALPHABET.size
                    val lIdx = exactPos.toInt().coerceIn(0, FULL_SPANISH_ALPHABET.lastIndex)
                    val letter = FULL_SPANISH_ALPHABET[lIdx]
                    if (letter != controller.activeLetter || lIdx != controller.activeLetterIndex) {
                        controller.activeLetter = letter
                        controller.activeLetterIndex = lIdx
                        if (currentHaptics) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    }

                    val startItemIdx = currentLetterMap[letter]
                        ?: currentApps.indexOfFirst { it.sortKey >= letter }.takeIf { it >= 0 }
                        ?: currentApps.lastIndex
                    val nextItemIdx = FULL_SPANISH_ALPHABET
                        .drop(lIdx + 1)
                        .firstNotNullOfOrNull { currentLetterMap[it] }
                        ?: currentApps.size
                    val groupSize = (nextItemIdx - startItemIdx).coerceAtLeast(1)
                    val frac = (exactPos - lIdx).coerceIn(0f, 0.999f)
                    val targetItem = (startItemIdx + (frac * (groupSize - 1)).toInt())
                        .coerceIn(0, currentApps.lastIndex)

                    controller.listState.requestScrollToItem(targetItem, 0)
                }

                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (!change.pressed) {
                        if (gesturePhase != 2) change.consume()
                        break
                    }

                    val curX = change.position.x
                    val curY = change.position.y
                    val stepDx = kotlin.math.abs(curX - prevX)
                    prevX = curX
                    lastX = curX
                    lastY = curY

                    val dx = curX - startX
                    val dy = curY - startY
                    val absDy = kotlin.math.abs(dy)
                    val inwardPx = if (currentLeftHanded) dx else -dx

                    if (gesturePhase == 0) {
                        if (inwardPx >= backCancelPx && inwardPx > absDy * 1.1f) {
                            // Horizontal inward edge swipe = Back gesture! Never open A-Z or launch an app.
                            gesturePhase = 2
                            if (controller.directoryOpen) {
                                change.consume()
                                controller.closeDirectory()
                                if (currentHaptics) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            }
                            continue
                        } else if (absDy >= verticalConfirmPx && absDy >= inwardPx) {
                            // Confirmed vertical scrub along the A-Z rail!
                            gesturePhase = 1
                            change.consume()
                            controller.directoryOpen = true
                            controller.isScrubbing = true
                            controller.isSlideLaunchArmed = false
                            controller.targetedPackage = null
                            scrubLetterAt(curY)
                        }
                        continue
                    }

                    if (gesturePhase == 2) {
                        // Ignore remaining pointer events of a horizontal Back swipe
                        continue
                    }

                    // gesturePhase == 1 (Confirmed vertical A-Z scrubbing)
                    change.consume()
                    val h = controller.railHeightPx.coerceAtLeast(1).toFloat()
                    val clampedY = curY.coerceIn(0f, h)
                    controller.dragYState.floatValue = clampedY
                    controller.dragDeltaXState.floatValue = dx

                    if (inwardPx < slideLaunchThresholdPx) {
                        controller.isSlideLaunchArmed = false
                        controller.targetedPackage = null
                        candidatePkg = null
                        scrubLetterAt(curY)
                    } else if (stepDx <= maxSettleStepPx) {
                        // Deliberate deep inward slide after vertical scrub: require 130ms steady dwell on row
                        val pointerWindowY = controller.railTopWindowY + clampedY
                        val localListY = pointerWindowY - controller.listTopWindowY
                        val visible = controller.listState.layoutInfo.visibleItemsInfo
                        val hitInfo = visible.minByOrNull { info ->
                            val center = info.offset + info.size * 0.5f
                            kotlin.math.abs(center - localListY)
                        }
                        val nextPkg = hitInfo?.index?.let { currentApps.getOrNull(it)?.packageName }
                        val nowMs = android.os.SystemClock.uptimeMillis()
                        if (nextPkg != candidatePkg) {
                            candidatePkg = nextPkg
                            candidateSinceMs = nowMs
                            controller.isSlideLaunchArmed = false
                            controller.targetedPackage = null
                        } else if (nextPkg != null && nowMs - candidateSinceMs >= 130L) {
                            if (!controller.isSlideLaunchArmed || controller.targetedPackage != nextPkg) {
                                controller.isSlideLaunchArmed = true
                                controller.targetedPackage = nextPkg
                                if (currentHaptics) {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                            }
                        }
                    } else {
                        // Fast horizontal flick cancels launch arming safely
                        controller.isSlideLaunchArmed = false
                        controller.targetedPackage = null
                        candidatePkg = null
                    }
                }

                // Finger lifted: check if it was a clean stationary tap on a letter
                val totalDx = kotlin.math.abs(lastX - startX)
                val totalDy = kotlin.math.abs(lastY - startY)
                if (gesturePhase == 0 && totalDx <= tapMaxSlopPx && totalDy <= tapMaxSlopPx) {
                    controller.directoryOpen = true
                    scrubLetterAt(startY)
                }

                val armedPkg = if (gesturePhase == 1 && controller.isSlideLaunchArmed) {
                    controller.targetedPackage
                } else {
                    null
                }
                val appToLaunch = armedPkg?.let { pkg -> currentApps.firstOrNull { it.packageName == pkg } }

                controller.isScrubbing = false
                controller.isSlideLaunchArmed = false
                controller.targetedPackage = null
                controller.dragYState.floatValue = -1f
                controller.dragDeltaXState.floatValue = 0f

                if (appToLaunch != null) {
                    controller.closeDirectory()
                    currentOnLaunch(appToLaunch)
                }
            }
        }
}

/**
 * Real Android CameraManager Hardware Torch Controller supporting:
 * - Momentary hold-to-ramp (25% -> 50% -> 75% -> 100%)
 * - Short tap stepped cycle (OFF -> 35% -> 70% -> 100% -> OFF)
 */
@Stable
internal class HardwareTorchController(
    private val context: Context,
) {
    var levelPct by mutableIntStateOf(0)
        private set

    private val cameraManager = runCatching {
        context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    }.getOrNull()

    private val cameraInfo: Pair<String, Int>? = runCatching {
        val cm = cameraManager ?: return@runCatching null
        val id = cm.cameraIdList.firstOrNull { cid ->
            cm.getCameraCharacteristics(cid).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        } ?: return@runCatching null
        val maxLvl = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            cm.getCameraCharacteristics(id)
                .get(CameraCharacteristics.FLASH_INFO_STRENGTH_MAXIMUM_LEVEL) ?: 1
        } else 1
        id to maxLvl.coerceAtLeast(1)
    }.getOrNull()

    fun setTorchPercent(pct: Int) {
        val clamped = pct.coerceIn(0, 100)
        levelPct = clamped
        val (camId, maxLvl) = cameraInfo ?: return
        val cm = cameraManager ?: return
        runCatching {
            if (clamped == 0) {
                cm.setTorchMode(camId, false)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && maxLvl > 1) {
                val strength = ((clamped / 100f) * maxLvl).toInt().coerceIn(1, maxLvl)
                cm.turnOnTorchWithStrengthLevel(camId, strength)
            } else {
                cm.setTorchMode(camId, true)
            }
        }
    }

    fun cycleTap() {
        val next = when (levelPct) {
            0 -> 35
            in 1..45 -> 70
            in 46..85 -> 100
            else -> 0
        }
        setTorchPercent(next)
    }
}

@Composable
internal fun rememberHardwareTorchController(): HardwareTorchController {
    val context = LocalContext.current
    val ctrl = remember(context) { HardwareTorchController(context) }
    val scope = rememberCoroutineScope()
    DisposableEffect(Unit) {
        onDispose { /* Keep user's torch state alive across Settings navigation */ }
    }
    return ctrl
}

@Composable
internal fun Modifier.torchHoldAndTapGesture(
    torch: HardwareTorchController,
    hapticsEnabled: Boolean,
): Modifier {
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    return this.pointerInput(torch, hapticsEnabled) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            down.consume()
            var held = false
            val rampJob: Job = scope.launch {
                delay(190L)
                held = true
                for (step in listOf(35, 65, 85, 100)) {
                    torch.setTorchPercent(step)
                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    delay(180L)
                }
            }
            while (true) {
                val ev = awaitPointerEvent()
                val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                if (!ch.pressed) {
                    ch.consume()
                    break
                }
            }
            rampJob.cancel()
            if (held) {
                torch.setTorchPercent(0)
            } else {
                torch.cycleTap()
                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }
    }
}

/**
 * Shared Inline Notification Drawer (real Android RemoteInput reply + open + dismiss).
 */
@Composable
internal fun SharedInlineNotificationDrawer(
    visible: Boolean,
    notifications: List<LauncherNotification>,
    accentColor: Color,
    surfaceColor: Color,
    borderColor: Color,
    textPrimary: Color,
    textSecondary: Color,
    cornerRadiusDp: Int = 16,
    onOpen: (LauncherNotification) -> Unit,
    onDismiss: (LauncherNotification) -> Unit,
    onQuickAction: (LauncherNotification, NotificationQuickAction, String?) -> Unit,
) {
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current

    AnimatedVisibility(
        visible = visible && notifications.isNotEmpty(),
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            notifications.take(3).forEach { notif ->
                var replyDraft by remember(notif.key) { mutableStateOf("") }
                var replying by remember(notif.key) { mutableStateOf(false) }
                val replyAction = remember(notif.quickActions) {
                    notif.quickActions.firstOrNull { it.hasRemoteInput }
                }
                val shape = RoundedCornerShape(cornerRadiusDp.dp)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(surfaceColor, shape)
                        .border(0.75.dp, borderColor, shape)
                        .clickable { onOpen(notif) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = notif.title.ifBlank { "Notificación" },
                            color = textPrimary,
                            fontFamily = bodyFont,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "DESCARTAR",
                            color = accentColor,
                            fontFamily = monoFont,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { onDismiss(notif) }
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                    if (notif.text.isNotBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = notif.text,
                            color = textSecondary,
                            fontFamily = bodyFont,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (replyAction != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        if (!replying) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Voy ahora", "En 5 min", "Ok").forEach { quick ->
                                    Text(
                                        text = quick,
                                        color = textPrimary,
                                        fontFamily = bodyFont,
                                        fontSize = 10.5.sp,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(borderColor.copy(alpha = 0.35f))
                                            .clickable {
                                                onQuickAction(notif, replyAction, quick)
                                                onDismiss(notif)
                                            }
                                            .padding(horizontal = 9.dp, vertical = 4.dp),
                                    )
                                }
                                Text(
                                    text = "RESPONDER",
                                    color = accentColor,
                                    fontFamily = monoFont,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable { replying = true }
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(borderColor.copy(alpha = 0.25f))
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                ) {
                                    if (replyDraft.isEmpty()) {
                                        Text(
                                            text = "Escribe respuesta...",
                                            color = textSecondary,
                                            fontFamily = bodyFont,
                                            fontSize = 12.sp,
                                        )
                                    }
                                    BasicTextField(
                                        value = replyDraft,
                                        onValueChange = { replyDraft = it },
                                        singleLine = true,
                                        textStyle = TextStyle(
                                            color = textPrimary,
                                            fontFamily = bodyFont,
                                            fontSize = 12.sp,
                                        ),
                                        cursorBrush = SolidColor(accentColor),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                Text(
                                    text = "ENVIAR",
                                    color = Color.White,
                                    fontFamily = monoFont,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(accentColor)
                                        .clickable {
                                            if (replyDraft.isNotBlank()) {
                                                onQuickAction(notif, replyAction, replyDraft.trim())
                                                replying = false
                                                replyDraft = ""
                                                onDismiss(notif)
                                            }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

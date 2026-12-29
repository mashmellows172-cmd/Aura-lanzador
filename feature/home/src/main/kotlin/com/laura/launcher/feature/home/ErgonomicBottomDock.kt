package com.laura.launcher.feature.home

import android.app.SearchManager
import android.content.Context
import android.content.Intent
import android.provider.AlarmClock
import android.provider.MediaStore
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.laura.launcher.core.data.model.AppEntry
import com.laura.launcher.core.data.model.DockSlotSpec
import com.laura.launcher.core.designsystem.theme.LocalBodyFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMonoFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMotionConfig
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class DockCatalogAction(
    val type: String,
    val label: String,
) {
    AI("AI", "IA Oficial"),
    TORCH("TORCH", "Linterna"),
    CALC("CALC", "Calculadora"),
    PHONE("PHONE", "Teléfono"),
    CAMERA("CAMERA", "Cámara"),
    WHATSAPP("WHATSAPP", "WhatsApp"),
    CLOCK("CLOCK", "Reloj"),
    MESSAGES("MESSAGES", "Mensajes"),
    GALLERY("GALLERY", "Galería"),
    SEARCH("SEARCH", "Buscar");

    companion object {
        fun fromType(type: String): DockCatalogAction? =
            entries.firstOrNull { it.type.equals(type, ignoreCase = true) }
    }
}

internal fun dockSlotDisplayTitle(spec: DockSlotSpec, activeAi: AiProviderOption): String = when (spec.type) {
    "AI" -> "IA (${activeAi.displayName})"
    "APP" -> spec.label.ifBlank { spec.packageName.substringAfterLast('.') }
    else -> DockCatalogAction.fromType(spec.type)?.label ?: spec.type
}

internal fun launchDockSlotAction(
    context: Context,
    spec: DockSlotSpec,
    allApps: List<AppEntry>,
    activeAi: AiProviderOption,
    onToggleCalc: () -> Unit,
    onOpenSearch: () -> Unit,
) {
    when (spec.type) {
        "AI" -> launchOfficialAiApp(context, allApps, activeAi)
        "CALC" -> onToggleCalc()
        "SEARCH" -> {
            val openedSearch = runCatching {
                context.startActivity(
                    Intent(SearchManager.INTENT_ACTION_GLOBAL_SEARCH).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
                true
            }.getOrDefault(false)
            if (!openedSearch) onOpenSearch()
        }
        "PHONE" -> {
            val dialer = allApps.firstOrNull {
                it.packageName.contains("dialer", ignoreCase = true) || it.packageName.contains("phone", ignoreCase = true)
            }
            if (dialer != null) {
                launchPackageDirect(context, dialer.packageName)
            } else {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_DIAL).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
        }
        "CAMERA" -> {
            val cam = allApps.firstOrNull {
                it.packageName.contains("camera", ignoreCase = true) || it.packageName.contains("gcam", ignoreCase = true)
            }
            if (cam != null) {
                launchPackageDirect(context, cam.packageName)
            } else {
                runCatching {
                    context.startActivity(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
        }
        "WHATSAPP" -> {
            val wa = allApps.firstOrNull { it.packageName == "com.whatsapp" || it.packageName.startsWith("com.whatsapp.") }
            if (wa != null) launchPackageDirect(context, wa.packageName)
            else launchPackageDirect(context, "com.whatsapp")
        }
        "CLOCK" -> {
            val clk = allApps.firstOrNull { it.packageName.contains("deskclock", ignoreCase = true) || it.packageName.contains("clock", ignoreCase = true) }
            if (clk != null) {
                launchPackageDirect(context, clk.packageName)
            } else {
                runCatching {
                    context.startActivity(Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
        }
        "MESSAGES" -> {
            val msg = allApps.firstOrNull {
                it.packageName.contains("messaging", ignoreCase = true) || it.packageName.contains("sms", ignoreCase = true)
            }
            if (msg != null) {
                launchPackageDirect(context, msg.packageName)
            } else {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MESSAGING).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
        }
        "GALLERY" -> {
            val gal = allApps.firstOrNull {
                it.packageName.contains("photos", ignoreCase = true) || it.packageName.contains("gallery", ignoreCase = true)
            }
            if (gal != null) {
                launchPackageDirect(context, gal.packageName)
            } else {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_GALLERY).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
        }
        "APP" -> if (spec.packageName.isNotBlank()) launchPackageDirect(context, spec.packageName)
    }
}

private fun launchPackageDirect(context: Context, packageName: String) {
    runCatching {
        context.packageManager.getLaunchIntentForPackage(packageName)
            ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ?.let { context.startActivity(it) }
    }
}

/**
 * Crisp 1.65dp icon renderer for all DockSlotSpec types (icon-only on non-AI slots).
 */
@Composable
internal fun DockSlotVectorIcon(
    spec: DockSlotSpec,
    tint: Color,
    accentColor: Color,
    size: Dp = 20.dp,
    isActive: Boolean = false,
) {
    val path = remember { Path() }
    val appIconGlyph = remember(spec.type, spec.packageName, spec.label) {
        if (spec.type == "APP") {
            ThemeIconClassifier.classify(
                AppEntry(
                    packageName = spec.packageName,
                    activityName = "",
                    label = spec.label,
                ),
            )
        } else null
    }

    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val r = minOf(w, h) * 0.38f
        val strokePx = 1.65.dp.toPx()
        val stroke = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val drawColor = if (isActive) accentColor else tint

        when (spec.type) {
            "TORCH" -> {
                path.reset()
                path.moveTo(cx + w * 0.04f, cy - r * 1.05f)
                path.lineTo(cx - w * 0.28f, cy + h * 0.04f)
                path.lineTo(cx + w * 0.02f, cy + h * 0.04f)
                path.lineTo(cx - w * 0.06f, cy + r * 1.05f)
                path.lineTo(cx + w * 0.28f, cy - h * 0.04f)
                path.lineTo(cx - w * 0.02f, cy - h * 0.04f)
                path.close()
                if (isActive) drawPath(path, accentColor)
                else drawPath(path, drawColor, style = stroke)
            }
            "CALC" -> {
                drawRoundRect(
                    color = drawColor,
                    topLeft = Offset(cx - r, cy - r),
                    size = Size(r * 2f, r * 2f),
                    cornerRadius = CornerRadius(r * 0.28f, r * 0.28f),
                    style = stroke,
                )
                drawLine(drawColor, Offset(cx - r * 0.55f, cy - r * 0.42f), Offset(cx + r * 0.55f, cy - r * 0.42f), strokePx, StrokeCap.Round)
                drawCircle(drawColor, strokePx * 0.72f, Offset(cx - r * 0.40f, cy + r * 0.14f))
                drawCircle(drawColor, strokePx * 0.72f, Offset(cx + r * 0.40f, cy + r * 0.14f))
                drawCircle(drawColor, strokePx * 0.72f, Offset(cx - r * 0.40f, cy + r * 0.56f))
                drawCircle(accentColor, strokePx * 0.80f, Offset(cx + r * 0.40f, cy + r * 0.56f))
            }
            "PHONE" -> {
                path.reset()
                path.moveTo(cx - r * 0.82f, cy - r * 0.68f)
                path.quadraticTo(cx - r * 0.95f, cy + r * 0.25f, cx - r * 0.25f, cy + r * 0.65f)
                path.quadraticTo(cx + r * 0.45f, cy + r * 0.98f, cx + r * 0.82f, cy + r * 0.55f)
                path.lineTo(cx + r * 0.52f, cy + r * 0.24f)
                path.lineTo(cx + r * 0.24f, cy + r * 0.42f)
                path.quadraticTo(cx - r * 0.12f, cy + r * 0.20f, cx - r * 0.36f, cy - r * 0.18f)
                path.lineTo(cx - r * 0.18f, cy - r * 0.46f)
                path.close()
                drawPath(path, drawColor, style = stroke)
            }
            "CAMERA" -> {
                drawRoundRect(
                    color = drawColor,
                    topLeft = Offset(cx - r, cy - r * 0.72f),
                    size = Size(r * 2f, r * 1.54f),
                    cornerRadius = CornerRadius(r * 0.26f, r * 0.26f),
                    style = stroke,
                )
                drawCircle(drawColor, r * 0.42f, Offset(cx, cy + r * 0.06f), style = stroke)
                drawCircle(accentColor, r * 0.14f, Offset(cx + r * 0.64f, cy - r * 0.34f))
            }
            "WHATSAPP" -> {
                drawCircle(drawColor, r * 0.92f, Offset(cx, cy - r * 0.04f), style = stroke)
                path.reset()
                path.moveTo(cx - r * 0.65f, cy + r * 0.62f)
                path.lineTo(cx - r * 0.92f, cy + r * 0.96f)
                path.lineTo(cx - r * 0.25f, cy + r * 0.82f)
                drawPath(path, drawColor, style = stroke)
                drawCircle(accentColor, r * 0.18f, Offset(cx, cy - r * 0.04f))
            }
            "CLOCK" -> {
                drawCircle(drawColor, r, Offset(cx, cy), style = stroke)
                drawLine(drawColor, Offset(cx, cy), Offset(cx, cy - r * 0.56f), strokePx, StrokeCap.Round)
                drawLine(accentColor, Offset(cx, cy), Offset(cx + r * 0.48f, cy + r * 0.18f), strokePx, StrokeCap.Round)
            }
            "MESSAGES" -> {
                drawRoundRect(
                    color = drawColor,
                    topLeft = Offset(cx - r, cy - r * 0.78f),
                    size = Size(r * 2f, r * 1.38f),
                    cornerRadius = CornerRadius(r * 0.34f, r * 0.34f),
                    style = stroke,
                )
                drawLine(drawColor, Offset(cx - r * 0.45f, cy - r * 0.20f), Offset(cx + r * 0.45f, cy - r * 0.20f), strokePx, StrokeCap.Round)
                drawLine(drawColor, Offset(cx - r * 0.45f, cy + r * 0.16f), Offset(cx + r * 0.18f, cy + r * 0.16f), strokePx, StrokeCap.Round)
            }
            "GALLERY" -> {
                drawRoundRect(
                    color = drawColor,
                    topLeft = Offset(cx - r, cy - r * 0.84f),
                    size = Size(r * 2f, r * 1.68f),
                    cornerRadius = CornerRadius(r * 0.24f, r * 0.24f),
                    style = stroke,
                )
                path.reset()
                path.moveTo(cx - r * 0.78f, cy + r * 0.54f)
                path.lineTo(cx - r * 0.18f, cy - r * 0.14f)
                path.lineTo(cx + r * 0.22f, cy + r * 0.28f)
                path.lineTo(cx + r * 0.52f, cy - r * 0.04f)
                path.lineTo(cx + r * 0.80f, cy + r * 0.54f)
                drawPath(path, drawColor, style = stroke)
                drawCircle(accentColor, r * 0.18f, Offset(cx + r * 0.44f, cy - r * 0.36f))
            }
            "SEARCH" -> {
                drawCircle(drawColor, r * 0.68f, Offset(cx - r * 0.16f, cy - r * 0.16f), style = stroke)
                drawLine(drawColor, Offset(cx + r * 0.34f, cy + r * 0.34f), Offset(cx + r * 0.86f, cy + r * 0.86f), strokePx * 1.1f, StrokeCap.Round)
            }
            else -> {
                // Custom installed APP slot icon
                val g = appIconGlyph ?: SemanticIconGlyph.DESKTOP_LINK
                when (g) {
                    SemanticIconGlyph.SPOTIFY_WAVES, SemanticIconGlyph.MUSIC_NOTE -> {
                        drawCircle(drawColor, r * 0.92f, Offset(cx, cy), style = stroke)
                        drawLine(accentColor, Offset(cx - r * 0.42f, cy - r * 0.20f), Offset(cx + r * 0.42f, cy - r * 0.20f), strokePx, StrokeCap.Round)
                        drawLine(drawColor, Offset(cx - r * 0.32f, cy + r * 0.18f), Offset(cx + r * 0.32f, cy + r * 0.18f), strokePx, StrokeCap.Round)
                    }
                    SemanticIconGlyph.VIDEO_PLAY -> {
                        drawCircle(drawColor, r * 0.92f, Offset(cx, cy), style = stroke)
                        path.reset()
                        path.moveTo(cx - r * 0.22f, cy - r * 0.38f)
                        path.lineTo(cx + r * 0.44f, cy)
                        path.lineTo(cx - r * 0.22f, cy + r * 0.38f)
                        path.close()
                        drawPath(path, accentColor)
                    }
                    SemanticIconGlyph.MAP_NAVIGATION -> {
                        path.reset()
                        path.moveTo(cx, cy - r)
                        path.lineTo(cx + r * 0.72f, cy + r * 0.82f)
                        path.lineTo(cx, cy + r * 0.42f)
                        path.lineTo(cx - r * 0.72f, cy + r * 0.82f)
                        path.close()
                        drawPath(path, drawColor, style = stroke)
                        drawCircle(accentColor, r * 0.18f, Offset(cx, cy))
                    }
                    SemanticIconGlyph.MAIL_ENVELOPE -> {
                        drawRoundRect(drawColor, Offset(cx - r, cy - r * 0.72f), Size(r * 2f, r * 1.44f), CornerRadius(r * 0.22f, r * 0.22f), style = stroke)
                        path.reset()
                        path.moveTo(cx - r * 0.88f, cy - r * 0.52f)
                        path.lineTo(cx, cy + r * 0.12f)
                        path.lineTo(cx + r * 0.88f, cy - r * 0.52f)
                        drawPath(path, drawColor, style = stroke)
                    }
                    else -> {
                        drawRoundRect(drawColor, Offset(cx - r * 0.86f, cy - r * 0.86f), Size(r * 1.72f, r * 1.72f), CornerRadius(r * 0.42f, r * 0.42f), style = stroke)
                        drawCircle(accentColor, r * 0.28f, Offset(cx, cy))
                    }
                }
            }
        }
    }
}

/**
 * Shared Ergonomic 3-Slot Bottom Pill:
 * - Centered with 40.dp horizontal clearance, elevated 26.dp above navigation bar, 64.dp tall.
 * - Auto-hides smoothly downward when A–Z directory is open.
 * - Non-torch slots: Tap = launch; Swipe Up = open switcher strip (AI 6-logo strip or Catalog + '+' strip).
 * - Torch slot: Hold ~190ms = turn on at 50% + slide up/down live brightness [25..100%]; release = OFF.
 */
@Composable
internal fun ErgonomicThreeSlotDock(
    slots: List<DockSlotSpec>,
    activeAiProviderId: String,
    allApps: List<AppEntry>,
    torch: HardwareTorchController,
    azDirectoryOpen: Boolean,
    dockSurfaceColor: Color,
    slotElevatedColor: Color,
    borderColor: Color,
    topHighlightColor: Color,
    textPrimary: Color,
    textSecondary: Color,
    accentColor: Color,
    cornerRadiusDp: Int = 32,
    onSelectAiProvider: (String) -> Unit,
    onSetDockSlot: (Int, DockSlotSpec) -> Unit,
    onToggleCalc: () -> Unit,
    onOpenSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val motion = LocalMotionConfig.current
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current

    val activeAi = AiProviderOption.fromId(activeAiProviderId)
    val safeSlots = remember(slots) {
        if (slots.size == 3) slots else listOf(DockSlotSpec("AI"), DockSlotSpec("TORCH"), DockSlotSpec("CALC"))
    }

    // Which slot has its swipe-up switcher strip open (-1 = none)
    var openStripSlotIndex by remember { mutableIntStateOf(-1) }
    var fullAppPickerSlotIndex by remember { mutableIntStateOf(-1) }

    AnimatedVisibility(
        visible = !azDirectoryOpen,
        enter = fadeIn(motion.tweenSpec(180)) + slideInVertically(motion.springSpec()) { it / 2 },
        exit = fadeOut(motion.exitTweenSpec(140)) + slideOutVertically(motion.exitTweenSpec(140)) { it },
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 40.dp, end = 40.dp, bottom = 26.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Live Torch Brightness HUD while holding Torch slot
            AnimatedVisibility(
                visible = torch.levelPct > 0,
                enter = fadeIn(motion.tweenSpec(110)) + scaleIn(initialScale = 0.88f, animationSpec = motion.springSpec()),
                exit = fadeOut(motion.exitTweenSpec(100)),
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(dockSurfaceColor)
                        .border(0.85.dp, accentColor.copy(alpha = 0.65f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(accentColor),
                    )
                    Text(
                        text = if (torch.levelPct >= 100) "LINTERNA · MÁX" else "LINTERNA · ${torch.levelPct}%",
                        color = textPrimary,
                        fontFamily = monoFont,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                    )
                }
            }

            // Swipe-Up Strip (AI 6-logo strip if slot is AI, or Catalog + '+' strip if another slot)
            val stripSlot = safeSlots.getOrNull(openStripSlotIndex)
            SharedAiCompactStrip(
                visible = stripSlot?.type == "AI",
                activeProviderId = activeAi.id,
                surfaceColor = dockSurfaceColor,
                elevatedColor = slotElevatedColor,
                borderColor = borderColor,
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                onSelectProvider = onSelectAiProvider,
                onDismiss = { openStripSlotIndex = -1 },
            )

            SharedSlotCatalogStrip(
                visible = stripSlot != null && stripSlot.type != "AI" && stripSlot.type != "TORCH",
                currentSpec = stripSlot ?: DockSlotSpec("CALC"),
                surfaceColor = dockSurfaceColor,
                elevatedColor = slotElevatedColor,
                borderColor = borderColor,
                textPrimary = textPrimary,
                accentColor = accentColor,
                onPickAction = { pickedSpec ->
                    if (openStripSlotIndex in 0..2) {
                        onSetDockSlot(openStripSlotIndex, pickedSpec)
                    }
                    openStripSlotIndex = -1
                },
                onOpenAllAppsPicker = {
                    fullAppPickerSlotIndex = openStripSlotIndex
                    openStripSlotIndex = -1
                },
            )

            // Main Centered 64.dp Pill Chassis
            val outerShape = RoundedCornerShape(cornerRadiusDp.dp)
            val rimBrush = remember(topHighlightColor, borderColor) {
                Brush.verticalGradient(listOf(topHighlightColor, borderColor))
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(outerShape)
                    .background(dockSurfaceColor, outerShape)
                    .border(0.85.dp, rimBrush, outerShape)
                    .padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                safeSlots.forEachIndexed { slotIdx, spec ->
                    val isAi = spec.type == "AI"
                    val isTorch = spec.type == "TORCH"
                    val isTorchLit = isTorch && torch.levelPct > 0
                    val isStripOpen = openStripSlotIndex == slotIdx
                    val slotWeight = if (isAi) 1.55f else 1f
                    val innerShape = RoundedCornerShape((cornerRadiusDp - 5).coerceAtLeast(18).dp)

                    val slotInteraction = remember { MutableInteractionSource() }
                    val pressed by slotInteraction.collectIsPressedAsState()
                    val slotScale by animateFloatAsState(
                        targetValue = if (pressed && !motion.isOff) 0.94f else 1f,
                        animationSpec = motion.springSpec(),
                        label = "dock_slot_scale_$slotIdx",
                    )

                    val currentSpec by rememberUpdatedState(spec)
                    val currentActiveAi by rememberUpdatedState(activeAi)
                    val currentAllApps by rememberUpdatedState(allApps)

                    Box(
                        modifier = Modifier
                            .weight(slotWeight)
                            .height(54.dp)
                            .graphicsLayer {
                                scaleX = slotScale
                                scaleY = slotScale
                            }
                            .clip(innerShape)
                            .background(
                                when {
                                    isTorchLit -> accentColor.copy(alpha = 0.22f)
                                    isStripOpen -> accentColor.copy(alpha = 0.14f)
                                    else -> slotElevatedColor.copy(alpha = 0.72f)
                                },
                                innerShape,
                            )
                            .then(
                                if (isTorchLit || isStripOpen) {
                                    Modifier.border(0.85.dp, accentColor.copy(alpha = 0.65f), innerShape)
                                } else {
                                    Modifier
                                },
                            )
                            .then(
                                if (isTorch) {
                                    Modifier.torchHoldAndVerticalDimGesture(
                                        torch = torch,
                                        hapticsEnabled = motion.hapticsEnabled,
                                    )
                                } else {
                                    Modifier.dockSlotTapOrSwipeUpGesture(
                                        hapticsEnabled = motion.hapticsEnabled,
                                        onTap = {
                                            openStripSlotIndex = -1
                                            launchDockSlotAction(
                                                context = context,
                                                spec = currentSpec,
                                                allApps = currentAllApps,
                                                activeAi = currentActiveAi,
                                                onToggleCalc = onToggleCalc,
                                                onOpenSearch = onOpenSearch,
                                            )
                                        },
                                        onSwipeUp = {
                                            openStripSlotIndex = if (openStripSlotIndex == slotIdx) -1 else slotIdx
                                        },
                                    )
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isAi) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                                modifier = Modifier.padding(horizontal = 8.dp),
                            ) {
                                OfficialAiBrandLogo(provider = activeAi, size = 20.dp)
                                Text(
                                    text = activeAi.shortLabel,
                                    color = textPrimary,
                                    fontFamily = bodyFont,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        } else {
                            DockSlotVectorIcon(
                                spec = spec,
                                tint = textPrimary,
                                accentColor = accentColor,
                                size = 21.dp,
                                isActive = isTorchLit,
                            )
                        }
                    }
                }
            }
        }
    }

    if (fullAppPickerSlotIndex in 0..2) {
        FullAppSlotPickerDialog(
            allApps = allApps,
            surfaceColor = dockSurfaceColor,
            elevatedColor = slotElevatedColor,
            borderColor = borderColor,
            textPrimary = textPrimary,
            textSecondary = textSecondary,
            accentColor = accentColor,
            onPickApp = { app ->
                onSetDockSlot(
                    fullAppPickerSlotIndex,
                    DockSlotSpec(
                        type = "APP",
                        packageName = app.packageName,
                        label = app.displayLabel,
                    ),
                )
                fullAppPickerSlotIndex = -1
            },
            onDismiss = { fullAppPickerSlotIndex = -1 },
        )
    }
}

@Composable
private fun Modifier.dockSlotTapOrSwipeUpGesture(
    hapticsEnabled: Boolean,
    onTap: () -> Unit,
    onSwipeUp: () -> Unit,
): Modifier {
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val swipeUpThresholdPx = with(density) { 24.dp.toPx() }
    val maxTapSlopPx = with(density) { 12.dp.toPx() }
    val currentHaptics by rememberUpdatedState(hapticsEnabled)
    val currentOnTap by rememberUpdatedState(onTap)
    val currentOnSwipeUp by rememberUpdatedState(onSwipeUp)

    return this.pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            down.consume()
            val startY = down.position.y
            var triggeredSwipe = false
            var movedTooFar = false

            while (true) {
                val ev = awaitPointerEvent()
                val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                if (!ch.pressed) {
                    ch.consume()
                    break
                }
                val dy = ch.position.y - startY
                if (kotlin.math.abs(dy) > maxTapSlopPx || kotlin.math.abs(ch.position.x - down.position.x) > maxTapSlopPx) {
                    movedTooFar = true
                }
                if (!triggeredSwipe && dy <= -swipeUpThresholdPx) {
                    triggeredSwipe = true
                    ch.consume()
                    if (currentHaptics) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    currentOnSwipeUp()
                }
            }
            if (!triggeredSwipe && !movedTooFar) {
                if (currentHaptics) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                currentOnTap()
            }
        }
    }
}

@Composable
private fun Modifier.torchHoldAndVerticalDimGesture(
    torch: HardwareTorchController,
    hapticsEnabled: Boolean,
): Modifier {
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val stepPx = with(density) { 24.dp.toPx() }
    val scope = rememberCoroutineScope()
    val currentHaptics by rememberUpdatedState(hapticsEnabled)

    return this.pointerInput(torch) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            down.consume()
            val startY = down.position.y
            var holdActivated = false
            val holdJob: Job = scope.launch {
                delay(190L)
                holdActivated = true
                torch.setTorchPercent(50)
                if (currentHaptics) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            }

            while (true) {
                val ev = awaitPointerEvent()
                val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                if (!ch.pressed) {
                    ch.consume()
                    break
                }
                if (holdActivated) {
                    ch.consume()
                    val dy = startY - ch.position.y // positive = dragged upward (brighter)
                    val targetPct = when {
                        dy >= stepPx * 2f -> 100
                        dy >= stepPx * 0.7f -> 75
                        dy <= -stepPx * 0.9f -> 25
                        else -> 50
                    }
                    if (targetPct != torch.levelPct) {
                        torch.setTorchPercent(targetPct)
                        if (currentHaptics) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                }
            }
            holdJob.cancel()
            if (holdActivated) {
                torch.setTorchPercent(0)
            }
        }
    }
}

@Composable
private fun SharedSlotCatalogStrip(
    visible: Boolean,
    currentSpec: DockSlotSpec,
    surfaceColor: Color,
    elevatedColor: Color,
    borderColor: Color,
    textPrimary: Color,
    accentColor: Color,
    onPickAction: (DockSlotSpec) -> Unit,
    onOpenAllAppsPicker: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val motion = LocalMotionConfig.current
    val monoFont = LocalMonoFontFamily.current
    val scrollState = rememberScrollState()

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(motion.tweenSpec(150)) +
            slideInVertically(motion.springSpec()) { it / 3 } +
            scaleIn(initialScale = 0.94f, animationSpec = motion.springSpec()),
        exit = fadeOut(motion.exitTweenSpec(110)) +
            slideOutVertically(motion.exitTweenSpec(110)) { it / 4 } +
            scaleOut(targetScale = 0.95f, animationSpec = motion.exitTweenSpec(110)),
    ) {
        val outerShape = RoundedCornerShape(999.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(outerShape)
                .background(surfaceColor, outerShape)
                .border(0.85.dp, borderColor, outerShape)
                .horizontalScroll(scrollState)
                .padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DockCatalogAction.entries.forEach { action ->
                val isSelected = currentSpec.type == action.type
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) accentColor.copy(alpha = 0.18f) else elevatedColor)
                        .border(
                            width = if (isSelected) 1.dp else 0.6.dp,
                            color = if (isSelected) accentColor else borderColor.copy(alpha = 0.6f),
                            shape = CircleShape,
                        )
                        .clickable {
                            if (motion.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onPickAction(DockSlotSpec(type = action.type))
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    if (action == DockCatalogAction.AI) {
                        OfficialAiBrandLogo(provider = AiProviderOption.CLAUDE, size = 18.dp)
                    } else {
                        DockSlotVectorIcon(
                            spec = DockSlotSpec(type = action.type),
                            tint = textPrimary,
                            accentColor = accentColor,
                            size = 18.dp,
                            isActive = isSelected,
                        )
                    }
                }
            }

            // '+' Button -> Open full list of all installed apps
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.16f))
                    .border(0.85.dp, accentColor, CircleShape)
                    .clickable {
                        if (motion.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenAllAppsPicker()
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "+",
                    color = accentColor,
                    fontFamily = monoFont,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
internal fun FullAppSlotPickerDialog(
    allApps: List<AppEntry>,
    surfaceColor: Color,
    elevatedColor: Color,
    borderColor: Color,
    textPrimary: Color,
    textSecondary: Color,
    accentColor: Color,
    onPickApp: (AppEntry) -> Unit,
    onDismiss: () -> Unit,
) {
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(allApps, query) {
        if (query.isBlank()) allApps
        else allApps.filter { it.displayLabel.contains(query, ignoreCase = true) }
    }

    Dialog(onDismissRequest = onDismiss) {
        val shape = RoundedCornerShape(24.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 460.dp)
                .clip(shape)
                .background(surfaceColor, shape)
                .border(0.85.dp, borderColor, shape)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "ELEGIR APLICACIÓN",
                    color = textPrimary,
                    fontFamily = monoFont,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                )
                Text(
                    text = "CERRAR",
                    color = textSecondary,
                    fontFamily = monoFont,
                    fontSize = 10.sp,
                    modifier = Modifier
                        .clickable { onDismiss() }
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(elevatedColor)
                    .border(0.75.dp, borderColor, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = "Buscar entre tus apps...",
                        color = textSecondary,
                        fontFamily = bodyFont,
                        fontSize = 13.sp,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = TextStyle(color = textPrimary, fontFamily = bodyFont, fontSize = 13.sp),
                    cursorBrush = SolidColor(accentColor),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(filtered, key = { "${it.packageName}:${it.activityName}" }) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onPickApp(app) }
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        DockSlotVectorIcon(
                            spec = DockSlotSpec("APP", app.packageName, app.displayLabel),
                            tint = textPrimary,
                            accentColor = accentColor,
                            size = 18.dp,
                        )
                        Text(
                            text = app.displayLabel,
                            color = textPrimary,
                            fontFamily = bodyFont,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

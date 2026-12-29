package com.laura.launcher.feature.home

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.provider.AlarmClock
import android.provider.MediaStore
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.laura.launcher.core.data.model.AppEntry
import com.laura.launcher.core.designsystem.motion.pulseToConfirm
import com.laura.launcher.core.designsystem.theme.LocalDotFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMonoFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMotionConfig
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import com.laura.launcher.core.designsystem.theme.NothingPalette
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class DockRightTool(
    val id: String,
    val label: String,
    val shortCode: String,
) {
    CALC("CALC", "Calculadora", "CALC"),
    CAMERA("CAMERA", "Cámara", "CAM"),
    PHONE("PHONE", "Teléfono", "TEL"),
    WHATSAPP("WHATSAPP", "WhatsApp", "WA"),
    CLOCK("CLOCK", "Reloj", "REL");

    companion object {
        fun fromId(id: String): DockRightTool =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: CALC
    }
}

private enum class ProDockPod {
    NONE,
    AI,
    TORCH,
    CALC,
    RIGHT_TOOL_PICKER,
}

private val TORCH_STEP_LEVELS = intArrayOf(25, 50, 75, 100)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NothingProMaxDock(
    style: String,
    torchHoldOnly: Boolean,
    onOpenSearchCalculator: () -> Unit,
    onOpenGemini: () -> Unit = {},
    rightToolId: String = "CALC",
    onSelectRightTool: (String) -> Unit = {},
    allApps: List<AppEntry> = emptyList(),
    selectedAiProviderId: String = "CLAUDE",
    onSelectAiProvider: (String) -> Unit = {},
    onOpenGeminiWithPrompt: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    var activePod by remember { mutableStateOf(ProDockPod.NONE) }
    var localAiProviderId by remember(selectedAiProviderId) { mutableStateOf(selectedAiProviderId) }
    var torchLevelPct by remember { mutableIntStateOf(0) }
    var calcExpression by remember { mutableStateOf("") }
    var lastCalcResult by remember { mutableStateOf("0") }

    val selectedAi = remember(localAiProviderId) { AiProviderOption.fromId(localAiProviderId) }
    val selectedRightTool = remember(rightToolId) { DockRightTool.fromId(rightToolId) }

    fun performHaptic(type: HapticFeedbackType) {
        if (motion.hapticsEnabled) {
            haptics.performHapticFeedback(type)
        }
    }

    fun applyTorchIntensity(pct: Int) {
        val clamped = pct.coerceIn(0, 100)
        torchLevelPct = clamped
        runCatching {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val camId = cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return@runCatching

            if (clamped <= 0) {
                cm.setTorchMode(camId, false)
            } else {
                val maxLevel = cm.getCameraCharacteristics(camId)
                    .get(CameraCharacteristics.FLASH_INFO_STRENGTH_MAXIMUM_LEVEL) ?: 1
                if (maxLevel > 1) {
                    val targetLevel = ((clamped / 100f) * maxLevel).roundToInt().coerceIn(1, maxLevel)
                    cm.turnOnTorchWithStrengthLevel(camId, targetLevel)
                } else {
                    cm.setTorchMode(camId, true)
                }
            }
        }
    }

    fun launchAi(option: AiProviderOption) {
        performHaptic(HapticFeedbackType.LongPress)
        activePod = ProDockPod.NONE
        launchOfficialAiApp(
            context = context,
            allApps = allApps,
            provider = option,
        )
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

    fun launchQuickTool(tool: DockRightTool) {
        performHaptic(HapticFeedbackType.TextHandleMove)
        when (tool) {
            DockRightTool.CALC -> {
                activePod = if (activePod == ProDockPod.CALC) ProDockPod.NONE else ProDockPod.CALC
            }

            DockRightTool.CAMERA -> {
                activePod = ProDockPod.NONE
                val stillIntent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                val launched = runCatching {
                    context.startActivity(stillIntent)
                    true
                }.getOrDefault(false)
                if (!launched) {
                    runCatching {
                        context.startActivity(
                            Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                        )
                    }
                }
            }

            DockRightTool.PHONE -> {
                activePod = ProDockPod.NONE
                runCatching {
                    context.startActivity(
                        Intent(Intent.ACTION_DIAL).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                }
            }

            DockRightTool.WHATSAPP -> {
                activePod = ProDockPod.NONE
                val pm = context.packageManager
                val waIntent = listOf("com.whatsapp", "com.whatsapp.w4b").firstNotNullOfOrNull { pkg ->
                    pm.getLaunchIntentForPackage(pkg)?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                if (waIntent != null) {
                    runCatching { context.startActivity(waIntent) }
                } else {
                    runCatching {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me"))
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                        )
                    }
                }
            }

            DockRightTool.CLOCK -> {
                activePod = ProDockPod.NONE
                runCatching {
                    context.startActivity(
                        Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                }
            }
        }
    }

    var aiPulseCount by remember { mutableIntStateOf(0) }
    var rightToolPulseCount by remember { mutableIntStateOf(0) }
    var torchPulseCount by remember { mutableIntStateOf(0) }

    val aiInteractionModifier = Modifier
        .pulseToConfirm(triggerKey = aiPulseCount, cornerRadius = 24.dp, maxSpread = 4.dp)
        .combinedClickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {
                aiPulseCount += 1
                performHaptic(HapticFeedbackType.TextHandleMove)
                activePod = if (activePod == ProDockPod.AI) ProDockPod.NONE else ProDockPod.AI
            },
            onDoubleClick = {
                aiPulseCount += 1
                launchAi(selectedAi)
            },
        )

    val rightToolInteractionModifier = Modifier
        .pulseToConfirm(triggerKey = rightToolPulseCount, cornerRadius = 24.dp, maxSpread = 4.dp)
        .combinedClickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {
                rightToolPulseCount += 1
                launchQuickTool(selectedRightTool)
            },
            onLongClick = {
                rightToolPulseCount += 1
                if (motion.hapticsEnabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                }
                activePod = if (activePod == ProDockPod.RIGHT_TOOL_PICKER) {
                    ProDockPod.NONE
                } else {
                    ProDockPod.RIGHT_TOOL_PICKER
                }
            },
        )

    val latestApplyTorch by rememberUpdatedState(::applyTorchIntensity)
    val latestPerformHaptic by rememberUpdatedState(::performHaptic)

    val torchInteractionModifier = Modifier
        .pulseToConfirm(
            triggerKey = if (torchLevelPct > 0) torchLevelPct else torchPulseCount,
            cornerRadius = 24.dp,
            maxSpread = 4.dp,
        )
        .then(
            if (torchHoldOnly) {
        Modifier.pointerInput(true) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                var currentIdx = 2 // 75% initial intensity on press
                latestApplyTorch(TORCH_STEP_LEVELS[currentIdx])
                activePod = ProDockPod.TORCH
                latestPerformHaptic(HapticFeedbackType.LongPress)

                try {
                    while (true) {
                        val event = awaitPointerEvent()
                        val activeChange = event.changes.firstOrNull { it.id == down.id }
                            ?: event.changes.firstOrNull()
                        if (activeChange == null || !activeChange.pressed) {
                            break
                        }
                        val dx = activeChange.position.x - down.position.x
                        val dy = activeChange.position.y - down.position.y
                        val axisDelta = if (abs(dy) >= abs(dx)) -dy else dx
                        val stepShift = (axisDelta / 44f).roundToInt()
                        val targetIdx = (2 + stepShift).coerceIn(0, TORCH_STEP_LEVELS.lastIndex)
                        if (targetIdx != currentIdx) {
                            currentIdx = targetIdx
                            latestApplyTorch(TORCH_STEP_LEVELS[currentIdx])
                            latestPerformHaptic(HapticFeedbackType.TextHandleMove)
                        }
                        activeChange.consume()
                    }
                } finally {
                    latestApplyTorch(0)
                    if (activePod == ProDockPod.TORCH) {
                        activePod = ProDockPod.NONE
                    }
                }
            }
        }
    } else {
        Modifier.combinedClickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {
                torchPulseCount += 1
                latestPerformHaptic(HapticFeedbackType.TextHandleMove)
                if (torchLevelPct > 0) {
                    latestApplyTorch(0)
                    if (activePod == ProDockPod.TORCH) activePod = ProDockPod.NONE
                } else {
                    latestApplyTorch(50)
                }
            },
            onLongClick = {
                torchPulseCount += 1
                latestPerformHaptic(HapticFeedbackType.LongPress)
                activePod = if (activePod == ProDockPod.TORCH) ProDockPod.NONE else ProDockPod.TORCH
            },
        )
    },
    )

    val animPhaseState: State<Float> = if (motion.isOff) {
        remember { mutableFloatStateOf(0f) }
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "proMaxDockPhase")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = motion.scaledMs(2600).coerceAtLeast(300),
                    easing = LinearEasing,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "dockWavePhase",
        )
    }

    Column(
        modifier = modifier.widthIn(max = 368.dp).fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Floating Compact AI Switcher Strip
        AiContextualPod(
            visible = activePod == ProDockPod.AI,
            palette = palette,
            selectedProvider = selectedAi,
            onSelectProvider = { providerId ->
                performHaptic(HapticFeedbackType.TextHandleMove)
                localAiProviderId = providerId
                onSelectAiProvider(providerId)
            },
            onLaunchAi = { option ->
                launchAi(option)
            },
            onDismiss = { activePod = ProDockPod.NONE },
        )

        // Floating Contextual Pod (Hardware Torch, Calc, Right Tool Picker)
        AnimatedVisibility(
            visible = activePod != ProDockPod.NONE && activePod != ProDockPod.AI,
            enter = fadeIn(motion.tweenSpec(160)) + scaleIn(
                initialScale = 0.92f,
                transformOrigin = TransformOrigin(0.5f, 1f),
                animationSpec = motion.springSpec(),
            ),
            exit = fadeOut(motion.tweenSpec(120)) + scaleOut(
                targetScale = 0.94f,
                transformOrigin = TransformOrigin(0.5f, 1f),
                animationSpec = motion.tweenSpec(120),
            ),
        ) {
            when (activePod) {
                ProDockPod.TORCH -> TorchContextualPod(
                    palette = palette,
                    torchLevelPct = torchLevelPct,
                    torchHoldOnly = torchHoldOnly,
                    onSelectLevel = { pct ->
                        performHaptic(HapticFeedbackType.TextHandleMove)
                        applyTorchIntensity(pct)
                    },
                    onClose = { activePod = ProDockPod.NONE },
                )

                ProDockPod.CALC -> NothingCalculatorPod(
                    expression = calcExpression,
                    resultPreview = lastCalcResult,
                    onExpressionChange = { expr ->
                        calcExpression = expr
                        if (expr.isEmpty()) {
                            lastCalcResult = "0"
                        } else {
                            evaluateMathOrNull(expr)?.let { lastCalcResult = it }
                        }
                    },
                    onResultCommitted = { res ->
                        lastCalcResult = res
                        calcExpression = res
                    },
                    onOpenSystemApp = {
                        performHaptic(HapticFeedbackType.LongPress)
                        launchCalculator()
                        activePod = ProDockPod.NONE
                    },
                    onClose = { activePod = ProDockPod.NONE },
                )

                ProDockPod.RIGHT_TOOL_PICKER -> RightToolPickerPod(
                    palette = palette,
                    selectedTool = selectedRightTool,
                    onSelectTool = { tool ->
                        performHaptic(HapticFeedbackType.TextHandleMove)
                        onSelectRightTool(tool.id)
                        activePod = ProDockPod.NONE
                    },
                    onClose = { activePod = ProDockPod.NONE },
                )

                ProDockPod.AI,
                ProDockPod.NONE,
                -> Unit
            }
        }

        // Flagship Dock Shell (3 Nothing Phone Styles)
        when (style) {
            "CMF_DIAL_ISLAND" -> CmfDialIslandDock(
                palette = palette,
                activePod = activePod,
                torchLevelPct = torchLevelPct,
                lastCalcResult = lastCalcResult,
                selectedAi = selectedAi,
                selectedRightTool = selectedRightTool,
                aiModifier = aiInteractionModifier,
                torchModifier = torchInteractionModifier,
                rightToolModifier = rightToolInteractionModifier,
            )

            "MONOLITH_HUD" -> MonolithHudDock(
                palette = palette,
                activePod = activePod,
                torchLevelPct = torchLevelPct,
                selectedAi = selectedAi,
                selectedRightTool = selectedRightTool,
                phaseProvider = { animPhaseState.value },
                aiModifier = aiInteractionModifier,
                torchModifier = torchInteractionModifier,
                rightToolModifier = rightToolInteractionModifier,
            )

            else -> GlyphCapsuleDock(
                palette = palette,
                activePod = activePod,
                torchLevelPct = torchLevelPct,
                selectedAi = selectedAi,
                selectedRightTool = selectedRightTool,
                aiModifier = aiInteractionModifier,
                torchModifier = torchInteractionModifier,
                rightToolModifier = rightToolInteractionModifier,
            )
        }
    }
}

// =============================================================================
// STYLE 1: GLYPH_CAPSULE — Translucent Machined-Glass Capsule + 3 Tactile Keys
// =============================================================================

@Composable
private fun GlyphCapsuleDock(
    palette: NothingPalette,
    activePod: ProDockPod,
    torchLevelPct: Int,
    selectedAi: AiProviderOption,
    selectedRightTool: DockRightTool,
    aiModifier: Modifier,
    torchModifier: Modifier,
    rightToolModifier: Modifier,
) {
    val outerShape = RoundedCornerShape(999.dp)
    val topSheen = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (palette.isDark) 0.06f else 0.18f),
            Color.Transparent,
        ),
    )
    val borderBrush = Brush.verticalGradient(
        colors = listOf(palette.glassBorderTop, palette.glassBorderBottom),
    )
    val hairlineColor = palette.border.copy(alpha = 0.35f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(outerShape)
            .background(palette.glassSurface)
            .background(topSheen)
            .border(0.75.dp, borderBrush, outerShape)
            .padding(5.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlyphRecessedKey(
                label = selectedAi.shortLabel,
                isActive = activePod == ProDockPod.AI,
                palette = palette,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .then(aiModifier),
                icon = {
                    OfficialAiBrandLogo(
                        provider = selectedAi,
                        size = 18.dp,
                    )
                },
            )

            Box(
                modifier = Modifier
                    .width(0.5.dp)
                    .height(22.dp)
                    .background(hairlineColor),
            )

            GlyphRecessedKey(
                label = if (torchLevelPct > 0) "${torchLevelPct}%" else "LUZ",
                isActive = torchLevelPct > 0 || activePod == ProDockPod.TORCH,
                palette = palette,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .then(torchModifier),
                icon = { tint -> MicroDotTorchIcon(tint = tint, active = torchLevelPct > 0, modifier = Modifier.size(18.dp)) },
            )

            Box(
                modifier = Modifier
                    .width(0.5.dp)
                    .height(22.dp)
                    .background(hairlineColor),
            )

            GlyphRecessedKey(
                label = selectedRightTool.shortCode,
                isActive = activePod == ProDockPod.CALC || activePod == ProDockPod.RIGHT_TOOL_PICKER,
                palette = palette,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .then(rightToolModifier),
                icon = { tint ->
                    DockRightToolGlyph(
                        tool = selectedRightTool,
                        tint = tint,
                        modifier = Modifier.size(18.dp),
                    )
                },
            )
        }
    }
}

@Composable
private fun GlyphRecessedKey(
    label: String,
    isActive: Boolean,
    palette: NothingPalette,
    modifier: Modifier = Modifier,
    icon: @Composable (Color) -> Unit,
) {
    val monoFont = LocalMonoFontFamily.current
    val motion = LocalMotionConfig.current
    val keyShape = RoundedCornerShape(999.dp)

    val bgColor by animateColorAsState(
        targetValue = if (isActive) {
            palette.surfaceElevated.copy(alpha = if (palette.isDark) 0.72f else 0.78f)
        } else {
            Color.Transparent
        },
        animationSpec = motion.tweenSpec(160),
        label = "glyphKeyBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isActive) palette.accentRed.copy(alpha = 0.55f) else Color.Transparent,
        animationSpec = motion.tweenSpec(160),
        label = "glyphKeyBorder",
    )
    val contentTint by animateColorAsState(
        targetValue = if (isActive) palette.textPrimary else palette.textSecondary,
        animationSpec = motion.tweenSpec(160),
        label = "glyphKeyTint",
    )

    Box(
        modifier = modifier
            .clip(keyShape)
            .background(bgColor)
            .border(0.75.dp, borderColor, keyShape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        if (isActive) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 3.dp, end = 6.dp)
                    .size(4.5.dp)
                    .clip(CircleShape)
                    .background(palette.accentRed),
            )
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            icon(contentTint)
            Text(
                text = label,
                fontFamily = monoFont,
                fontSize = 9.sp,
                letterSpacing = 1.1.sp,
                color = contentTint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

// =============================================================================
// STYLE 2: CMF_DIAL_ISLAND — Asymmetric Pill + Central 12-LED Knurled Dial
// =============================================================================

@Composable
private fun CmfDialIslandDock(
    palette: NothingPalette,
    activePod: ProDockPod,
    torchLevelPct: Int,
    lastCalcResult: String,
    selectedAi: AiProviderOption,
    selectedRightTool: DockRightTool,
    aiModifier: Modifier,
    torchModifier: Modifier,
    rightToolModifier: Modifier,
) {
    val monoFont = LocalMonoFontFamily.current
    val outerShape = RoundedCornerShape(999.dp)
    val paddleShape = RoundedCornerShape(999.dp)

    val shellSheen = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (palette.isDark) 0.06f else 0.18f),
            Color.Transparent,
        ),
    )
    val rimBrush = Brush.verticalGradient(
        colors = listOf(palette.glassBorderTop, palette.glassBorderBottom),
    )
    val paddleBg = palette.surfaceElevated.copy(alpha = if (palette.isDark) 0.36f else 0.45f)
    val keywellBrush = Brush.verticalGradient(
        colors = if (palette.isDark) {
            listOf(Color(0xFF0A0A0D).copy(alpha = 0.72f), Color(0xFF1C1C20).copy(alpha = 0.72f))
        } else {
            listOf(palette.background.copy(alpha = 0.75f), palette.surfaceElevated.copy(alpha = 0.80f))
        },
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(outerShape)
            .background(palette.glassSurface)
            .background(shellSheen)
            .border(0.75.dp, rimBrush, outerShape),
    ) {
        // Micro-engraved millimeter ticks along the inner top anodized rail
        Canvas(modifier = Modifier.fillMaxSize()) {
            val tickColor = palette.textPrimary.copy(alpha = 0.18f)
            val tickStroke = 0.75.dp.toPx()
            val tickHeight = 3.dp.toPx()
            val topY = 1.dp.toPx()
            val stepPx = 12.dp.toPx()
            val edgeInset = 32.dp.toPx()
            var x = edgeInset
            val endX = size.width - edgeInset
            while (x <= endX) {
                drawLine(
                    color = tickColor,
                    start = Offset(x, topY),
                    end = Offset(x, topY + tickHeight),
                    strokeWidth = tickStroke,
                    cap = StrokeCap.Butt,
                )
                x += stepPx
            }
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 5.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // Left Anodized Paddle: Active Official AI (Recessed circular keywell + mono label + LED dot)
            val aiActive = activePod == ProDockPod.AI
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(paddleShape)
                    .background(if (aiActive) palette.surfaceElevated.copy(alpha = 0.70f) else paddleBg)
                    .border(
                        width = 0.75.dp,
                        color = if (aiActive) palette.accentRed.copy(alpha = 0.65f) else Color.Transparent,
                        shape = paddleShape,
                    )
                    .then(aiModifier)
                    .padding(start = 7.dp, end = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.Start),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(keywellBrush)
                        .border(
                            width = 1.dp,
                            color = if (aiActive) palette.accentRed.copy(alpha = 0.85f) else palette.border,
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    OfficialAiBrandLogo(
                        provider = selectedAi,
                        size = 18.dp,
                    )
                }
                Text(
                    text = selectedAi.shortLabel,
                    fontFamily = monoFont,
                    fontSize = 9.5.sp,
                    letterSpacing = 0.8.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (aiActive) palette.accentRed else palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(
                            if (aiActive) palette.accentRed else palette.textTertiary.copy(alpha = 0.28f),
                        ),
                )
            }

            // Center Circular Knurled Hardware Dial with Live 12-LED Radial Ring
            val litSegments = when {
                torchLevelPct >= 90 -> 12
                torchLevelPct >= 65 -> 9
                torchLevelPct >= 40 -> 6
                torchLevelPct > 0 -> 3
                else -> 0
            }
            val torchActive = torchLevelPct > 0 || activePod == ProDockPod.TORCH

            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .then(torchModifier),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val outerR = size.minDimension / 2f - 1.dp.toPx()
                    val tickInnerR = outerR - 4.dp.toPx()
                    val innerDialR = tickInnerR - 2.5.dp.toPx()

                    // 12-LED radial ring
                    for (i in 0 until 12) {
                        val angleRad = ((-90.0 + i * 30.0) * PI / 180.0).toFloat()
                        val start = Offset(
                            x = center.x + cos(angleRad) * tickInnerR,
                            y = center.y + sin(angleRad) * tickInnerR,
                        )
                        val end = Offset(
                            x = center.x + cos(angleRad) * outerR,
                            y = center.y + sin(angleRad) * outerR,
                        )
                        val isLit = i < litSegments
                        drawLine(
                            color = if (isLit) palette.accentRed else palette.textTertiary.copy(alpha = 0.42f),
                            start = start,
                            end = end,
                            strokeWidth = if (isLit) 2.dp.toPx() else 1.25.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }

                    // Knurled dial core
                    drawCircle(
                        color = if (torchActive) Color(0xFF1F1617) else if (palette.isDark) Color(0xFF1B1B1E) else palette.surfaceElevated,
                        radius = innerDialR,
                        center = center,
                    )
                    // Subtle knurled perimeter dots (16 micro notches)
                    val notchR = innerDialR - 2.dp.toPx()
                    for (n in 0 until 16) {
                        val a = (n * 22.5 * PI / 180.0).toFloat()
                        drawCircle(
                            color = palette.textTertiary.copy(alpha = if (torchActive) 0.55f else 0.30f),
                            radius = 0.75.dp.toPx(),
                            center = Offset(center.x + cos(a) * notchR, center.y + sin(a) * notchR),
                        )
                    }
                    // Center core LED
                    drawCircle(
                        color = if (torchLevelPct > 0) palette.accentRed else palette.textSecondary.copy(alpha = 0.7f),
                        radius = if (torchLevelPct > 0) 3.2.dp.toPx() else 2.4.dp.toPx(),
                        center = center,
                    )
                }
            }

            // Right Anodized Paddle: Quick-Tool (Exact mirror symmetry with left IA paddle)
            val rightActive = activePod == ProDockPod.CALC || activePod == ProDockPod.RIGHT_TOOL_PICKER
            val rightLabel = if (selectedRightTool == DockRightTool.CALC && lastCalcResult != "0") {
                lastCalcResult.take(6)
            } else {
                selectedRightTool.shortCode
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(paddleShape)
                    .background(if (rightActive) palette.surfaceElevated.copy(alpha = 0.70f) else paddleBg)
                    .border(
                        width = 0.75.dp,
                        color = if (rightActive) palette.accentRed.copy(alpha = 0.65f) else Color.Transparent,
                        shape = paddleShape,
                    )
                    .then(rightToolModifier)
                    .padding(start = 10.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            ) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(
                            if (rightActive) palette.accentRed else palette.textTertiary.copy(alpha = 0.28f),
                        ),
                )
                Text(
                    text = rightLabel,
                    fontFamily = monoFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.1.sp,
                    color = if (rightActive) palette.accentRed else palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                )
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(keywellBrush)
                        .border(
                            width = 1.dp,
                            color = if (rightActive) palette.accentRed.copy(alpha = 0.85f) else palette.border,
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    DockRightToolGlyph(
                        tool = selectedRightTool,
                        tint = if (rightActive) palette.accentRed else palette.textPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

// =============================================================================
// STYLE 3: MONOLITH_HUD — Floating OLED Monolith + Hairlines + 24-Dot Status Bar
// =============================================================================

@Composable
private fun MonolithHudDock(
    palette: NothingPalette,
    activePod: ProDockPod,
    torchLevelPct: Int,
    selectedAi: AiProviderOption,
    selectedRightTool: DockRightTool,
    phaseProvider: () -> Float,
    aiModifier: Modifier,
    torchModifier: Modifier,
    rightToolModifier: Modifier,
) {
    val outerShape = RoundedCornerShape(26.dp)
    val topSheen = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (palette.isDark) 0.06f else 0.18f),
            Color.Transparent,
        ),
    )
    val rimBrush = Brush.verticalGradient(
        colors = listOf(palette.glassBorderTop, palette.glassBorderBottom),
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(outerShape)
            .background(palette.glassSurface)
            .background(topSheen)
            .border(0.75.dp, rimBrush, outerShape),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Segment 1: Active Official AI
            MonolithSegment(
                title = selectedAi.shortLabel,
                isActive = activePod == ProDockPod.AI,
                palette = palette,
                leadingIcon = {
                    OfficialAiBrandLogo(
                        provider = selectedAi,
                        size = 18.dp,
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .then(aiModifier),
            )

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(26.dp)
                    .background(palette.border),
            )

            // Segment 2: LUZ
            MonolithSegment(
                title = if (torchLevelPct > 0) "LUZ ${torchLevelPct}%" else "LUZ",
                isActive = torchLevelPct > 0 || activePod == ProDockPod.TORCH,
                palette = palette,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .then(torchModifier),
            )

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(26.dp)
                    .background(palette.border),
            )

            // Segment 3: Configurable Quick-Tool
            MonolithSegment(
                title = selectedRightTool.shortCode,
                isActive = activePod == ProDockPod.CALC || activePod == ProDockPod.RIGHT_TOOL_PICKER,
                palette = palette,
                leadingIcon = { tint ->
                    DockRightToolGlyph(
                        tool = selectedRightTool,
                        tint = tint,
                        modifier = Modifier.size(13.dp),
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .then(rightToolModifier),
            )
        }

        // Hairline separator above 24-dot HUD status bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(palette.border.copy(alpha = 0.7f)),
        )

        // Integrated 24-dot status bar along bottom edge
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .padding(horizontal = 16.dp),
        ) {
            val dotCount = 24
            val phase = phaseProvider()
            val spacing = size.width / (dotCount - 1).coerceAtLeast(1)
            val cy = size.height / 2f
            val baseRadius = 1.55.dp.toPx()

            val torchLitCount = ((torchLevelPct / 100f) * dotCount).roundToInt().coerceIn(0, dotCount)

            for (i in 0 until dotCount) {
                val cx = i * spacing
                val (color, radius) = when {
                    torchLevelPct > 0 -> {
                        if (i < torchLitCount) {
                            palette.accentRed to (baseRadius * 1.15f)
                        } else {
                            palette.textTertiary.copy(alpha = 0.28f) to baseRadius
                        }
                    }
                    activePod == ProDockPod.AI -> {
                        val wave = 0.5f + 0.5f * sin(phase * 1.8f - i * 0.45f)
                        val c = if (wave > 0.72f) {
                            palette.accentRed.copy(alpha = 0.55f + 0.45f * wave)
                        } else {
                            palette.textPrimary.copy(alpha = 0.18f + 0.52f * wave)
                        }
                        c to (baseRadius * (0.85f + 0.45f * wave))
                    }
                    activePod == ProDockPod.CALC || activePod == ProDockPod.RIGHT_TOOL_PICKER -> {
                        val isRightThird = i >= 16
                        if (isRightThird) {
                            palette.accentRed.copy(alpha = 0.85f) to (baseRadius * 1.1f)
                        } else {
                            palette.textTertiary.copy(alpha = 0.30f) to baseRadius
                        }
                    }
                    else -> {
                        // Subtle idle pulse
                        val pulse = 0.5f + 0.5f * sin(phase - i * 0.25f)
                        palette.textSecondary.copy(alpha = 0.18f + 0.28f * pulse) to baseRadius
                    }
                }
                drawCircle(color = color, radius = radius, center = Offset(cx, cy))
            }
        }
    }
}

@Composable
private fun MonolithSegment(
    title: String,
    isActive: Boolean,
    palette: NothingPalette,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable (Color) -> Unit)? = null,
) {
    val monoFont = LocalMonoFontFamily.current
    val tint = if (isActive) palette.textPrimary else palette.textSecondary
    Row(
        modifier = modifier.padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(if (isActive) palette.accentRed else palette.textTertiary.copy(alpha = 0.45f)),
        )
        Spacer(modifier = Modifier.width(6.dp))
        if (leadingIcon != null) {
            leadingIcon(tint)
            Spacer(modifier = Modifier.width(5.dp))
        }
        Text(
            text = title,
            fontFamily = monoFont,
            fontSize = 10.sp,
            letterSpacing = 0.9.sp,
            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// =============================================================================
// FLOATING CONTEXTUAL PODS (IA, LINTERNA, CALCULADORA)
// =============================================================================

@Composable
private fun ContextualPodShell(
    palette: NothingPalette,
    title: String,
    trailingActionLabel: String? = null,
    onTrailingAction: (() -> Unit)? = null,
    onClose: () -> Unit,
    content: @Composable () -> Unit,
) {
    val monoFont = LocalMonoFontFamily.current
    val outerShape = RoundedCornerShape(26.dp)
    val topSheen = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (palette.isDark) 0.06f else 0.18f),
            Color.Transparent,
        ),
    )
    val rimBrush = Brush.verticalGradient(
        colors = listOf(palette.glassBorderTop, palette.glassBorderBottom),
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(outerShape)
            .background(palette.glassSurface)
            .background(topSheen)
            .border(0.75.dp, rimBrush, outerShape)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(palette.accentRed),
                )
                Text(
                    text = title,
                    fontFamily = monoFont,
                    fontSize = 10.sp,
                    letterSpacing = 1.4.sp,
                    color = palette.textSecondary,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (trailingActionLabel != null && onTrailingAction != null) {
                    val chipShape = RoundedCornerShape(10.dp)
                    Box(
                        modifier = Modifier
                            .clip(chipShape)
                            .background(palette.surfaceElevated)
                            .border(1.dp, palette.border, chipShape)
                            .clickable(onClick = onTrailingAction)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = trailingActionLabel,
                            fontFamily = monoFont,
                            fontSize = 9.sp,
                            letterSpacing = 0.9.sp,
                            color = palette.textPrimary,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(palette.surfaceElevated)
                        .border(1.dp, palette.border, CircleShape)
                        .clickable(onClick = onClose),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "×",
                        fontFamily = monoFont,
                        fontSize = 13.sp,
                        color = palette.textSecondary,
                    )
                }
            }
        }

        content()
    }
}

@Composable
private fun AiContextualPod(
    visible: Boolean,
    palette: NothingPalette,
    selectedProvider: AiProviderOption,
    onSelectProvider: (String) -> Unit,
    onLaunchAi: (AiProviderOption) -> Unit,
    onDismiss: () -> Unit,
) {
    SharedAiCompactStrip(
        visible = visible,
        activeProviderId = selectedProvider.id,
        surfaceColor = palette.glassSurface,
        elevatedColor = palette.surfaceElevated,
        borderColor = palette.border,
        textPrimary = palette.textPrimary,
        textSecondary = palette.textSecondary,
        onSelectProvider = { providerId ->
            if (providerId.equals(selectedProvider.id, ignoreCase = true)) {
                onLaunchAi(selectedProvider)
            } else {
                onSelectProvider(providerId)
            }
        },
        onDismiss = onDismiss,
    )
}

@Composable
private fun TorchContextualPod(
    palette: NothingPalette,
    torchLevelPct: Int,
    torchHoldOnly: Boolean,
    onSelectLevel: (Int) -> Unit,
    onClose: () -> Unit,
) {
    val monoFont = LocalMonoFontFamily.current
    val dotFont = LocalDotFontFamily.current
    val innerShape = RoundedCornerShape(12.dp)

    val readout = when {
        torchLevelPct >= 95 -> "MÁX"
        torchLevelPct > 0 -> "${torchLevelPct}%"
        else -> "APAGADA"
    }

    ContextualPodShell(
        palette = palette,
        title = "LINTERNA HARDWARE",
        onClose = onClose,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = readout,
                fontFamily = dotFont,
                fontSize = 24.sp,
                letterSpacing = 1.5.sp,
                color = if (torchLevelPct > 0) palette.accentRed else palette.textSecondary,
            )
            Text(
                text = if (torchHoldOnly) "DESLIZA · SUELTA" else "CONTROL DIRECTO",
                fontFamily = monoFont,
                fontSize = 9.sp,
                letterSpacing = 1.0.sp,
                color = palette.textTertiary,
            )
        }

        // 4-step segmented LED bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            TORCH_STEP_LEVELS.forEach { step ->
                val isLit = torchLevelPct >= step
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isLit) palette.accentRed else palette.surfaceElevated)
                        .border(
                            width = 1.dp,
                            color = if (isLit) palette.accentRed else palette.border,
                            shape = RoundedCornerShape(6.dp),
                        ),
                )
            }
        }

        if (!torchHoldOnly) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val options = listOf(0 to "OFF", 25 to "25%", 50 to "50%", 75 to "75%", 100 to "MÁX")
                options.forEach { (pct, label) ->
                    val isSelected = torchLevelPct == pct
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(innerShape)
                            .background(if (isSelected) palette.accentRed else palette.surfaceElevated)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) palette.accentRed else palette.border,
                                shape = innerShape,
                            )
                            .clickable { onSelectLevel(pct) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            fontFamily = monoFont,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) Color.White else palette.textPrimary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RightToolPickerPod(
    palette: NothingPalette,
    selectedTool: DockRightTool,
    onSelectTool: (DockRightTool) -> Unit,
    onClose: () -> Unit,
) {
    val monoFont = LocalMonoFontFamily.current
    // Concentric radius: 24.dp outer pod - 12.dp padding = 12.dp inner keywells
    val keyShape = RoundedCornerShape(12.dp)
    val activeAccent = palette.accentRed
    val tools = DockRightTool.entries
    val entranceProgress = remember { List(tools.size) { Animatable(0f) } }

    LaunchedEffect(Unit) {
        val mechanicalEasing = CubicBezierEasing(0.34f, 1.38f, 0.64f, 1f)
        entranceProgress.forEachIndexed { index, anim ->
            launch {
                delay(index * 35L)
                anim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 220, easing = mechanicalEasing),
                )
            }
        }
    }

    val idleKeyBrush = Brush.verticalGradient(
        colors = if (palette.isDark) {
            listOf(Color(0xFF0A0A0D), Color(0xFF151519))
        } else {
            listOf(palette.background.copy(alpha = 0.88f), palette.surface)
        },
    )
    val selectedKeyBrush = Brush.verticalGradient(
        colors = if (palette.isDark) {
            listOf(Color(0xFF1E1717), Color(0xFF131112))
        } else {
            listOf(palette.surfaceElevated, palette.background.copy(alpha = 0.92f))
        },
    )

    ContextualPodShell(
        palette = palette,
        title = "SELECTOR CMF // ACCESO RÁPIDO",
        onClose = onClose,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tools.forEachIndexed { index, tool ->
                val isSelected = tool == selectedTool
                val keyAnim = entranceProgress[index]
                val contentTint = if (isSelected) palette.textPrimary else palette.textSecondary

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(64.dp)
                        .graphicsLayer {
                            val p = keyAnim.value
                            translationY = (1f - p) * 14.dp.toPx()
                            alpha = p.coerceIn(0f, 1f)
                        }
                        .clip(keyShape)
                        .background(if (isSelected) selectedKeyBrush else idleKeyBrush)
                        .border(
                            width = 1.dp,
                            color = if (isSelected) activeAccent else palette.border,
                            shape = keyShape,
                        )
                        .clickable { onSelectTool(tool) }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    DockRightToolGlyph(
                        tool = tool,
                        tint = if (isSelected) activeAccent else contentTint,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = tool.shortCode,
                        fontFamily = monoFont,
                        fontSize = 9.sp,
                        letterSpacing = 0.8.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (isSelected) activeAccent else contentTint,
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                    )
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) activeAccent else palette.textTertiary.copy(alpha = 0.22f),
                            ),
                    )
                }
            }
        }
    }
}

// =============================================================================
// CUSTOM CANVAS MICRO-DOT & HARDWARE GLYPH ICONS (ZERO EMOJIS)
// =============================================================================

@Composable
private fun DockRightToolGlyph(
    tool: DockRightTool,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    when (tool) {
        DockRightTool.CALC -> MicroDotCalcIcon(tint = tint, modifier = modifier)

        DockRightTool.CAMERA -> Canvas(modifier = modifier) {
            val strokePx = (size.minDimension * 0.10f).coerceAtLeast(1.3.dp.toPx())
            val stroke = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val bodyTop = size.height * 0.26f
            val bodyHeight = size.height * 0.60f
            val corner = size.minDimension * 0.16f

            // Top viewfinder bump
            drawRoundRect(
                color = tint,
                topLeft = Offset(size.width * 0.32f, size.height * 0.12f),
                size = Size(size.width * 0.36f, size.height * 0.16f),
                cornerRadius = CornerRadius(corner * 0.6f, corner * 0.6f),
                style = stroke,
            )
            // Camera chassis
            drawRoundRect(
                color = tint,
                topLeft = Offset(size.width * 0.10f, bodyTop),
                size = Size(size.width * 0.80f, bodyHeight),
                cornerRadius = CornerRadius(corner, corner),
                style = stroke,
            )
            // Optical lens ring
            drawCircle(
                color = tint,
                radius = size.minDimension * 0.16f,
                center = Offset(size.width * 0.50f, bodyTop + bodyHeight * 0.52f),
                style = stroke,
            )
            // Flash dot
            drawCircle(
                color = tint,
                radius = strokePx * 0.65f,
                center = Offset(size.width * 0.76f, bodyTop + bodyHeight * 0.26f),
            )
        }

        DockRightTool.PHONE -> Canvas(modifier = modifier) {
            val strokePx = (size.minDimension * 0.11f).coerceAtLeast(1.4.dp.toPx())
            val path = Path().apply {
                moveTo(size.width * 0.24f, size.height * 0.16f)
                lineTo(size.width * 0.40f, size.height * 0.16f)
                lineTo(size.width * 0.44f, size.height * 0.36f)
                lineTo(size.width * 0.34f, size.height * 0.44f)
                quadraticTo(
                    size.width * 0.42f,
                    size.height * 0.60f,
                    size.width * 0.56f,
                    size.height * 0.66f,
                )
                lineTo(size.width * 0.64f, size.height * 0.56f)
                lineTo(size.width * 0.84f, size.height * 0.60f)
                lineTo(size.width * 0.84f, size.height * 0.76f)
                quadraticTo(
                    size.width * 0.82f,
                    size.height * 0.86f,
                    size.width * 0.70f,
                    size.height * 0.84f,
                )
                quadraticTo(
                    size.width * 0.24f,
                    size.height * 0.74f,
                    size.width * 0.16f,
                    size.height * 0.30f,
                )
                quadraticTo(
                    size.width * 0.14f,
                    size.height * 0.18f,
                    size.width * 0.24f,
                    size.height * 0.16f,
                )
                close()
            }
            drawPath(
                path = path,
                color = tint,
                style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }

        DockRightTool.WHATSAPP -> Canvas(modifier = modifier) {
            val strokePx = (size.minDimension * 0.10f).coerceAtLeast(1.3.dp.toPx())
            val stroke = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val center = Offset(size.width * 0.52f, size.height * 0.48f)
            val radius = size.minDimension * 0.36f

            // Speech bubble ring
            drawCircle(
                color = tint,
                radius = radius,
                center = center,
                style = stroke,
            )
            // Bottom-left bubble tail
            val tail = Path().apply {
                moveTo(center.x - radius * 0.62f, center.y + radius * 0.68f)
                lineTo(size.width * 0.14f, size.height * 0.86f)
                lineTo(center.x - radius * 0.18f, center.y + radius * 0.86f)
            }
            drawPath(path = tail, color = tint, style = stroke)

            // 3 micro-dots inside bubble (Nothing OS motif)
            val dotR = (size.minDimension * 0.055f).coerceAtLeast(1.1.dp.toPx())
            val spacing = size.width * 0.15f
            for (i in -1..1) {
                drawCircle(
                    color = tint,
                    radius = dotR,
                    center = Offset(center.x + i * spacing, center.y),
                )
            }
        }

        DockRightTool.CLOCK -> Canvas(modifier = modifier) {
            val strokePx = (size.minDimension * 0.10f).coerceAtLeast(1.3.dp.toPx())
            val center = Offset(size.width * 0.5f, size.height * 0.5f)
            val radius = size.minDimension * 0.38f

            drawCircle(
                color = tint,
                radius = radius,
                center = center,
                style = Stroke(width = strokePx),
            )
            // Hour hand (12 o'clock)
            drawLine(
                color = tint,
                start = center,
                end = Offset(center.x, center.y - radius * 0.56f),
                strokeWidth = strokePx,
                cap = StrokeCap.Round,
            )
            // Minute hand (3:30 / 4 o'clock optical angle)
            drawLine(
                color = tint,
                start = center,
                end = Offset(center.x + radius * 0.46f, center.y + radius * 0.24f),
                strokeWidth = strokePx,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = tint,
                radius = strokePx * 0.65f,
                center = center,
            )
        }
    }
}


@Composable
private fun MicroDotTorchIcon(
    tint: Color,
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    val activeRed = LocalNothingPalette.current.accentRed
    Canvas(modifier = modifier) {
        val grid = arrayOf(
            intArrayOf(1, 0, 1, 0, 1),
            intArrayOf(0, 1, 1, 1, 0),
            intArrayOf(0, 1, 1, 1, 0),
            intArrayOf(0, 0, 1, 0, 0),
            intArrayOf(0, 0, 1, 0, 0),
        )
        drawDotMatrixGrid(
            grid = grid,
            tint = if (active) activeRed else tint,
        )
    }
}

@Composable
private fun MicroDotCalcIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val grid = arrayOf(
            intArrayOf(1, 1, 1, 1, 1),
            intArrayOf(0, 0, 0, 0, 0),
            intArrayOf(1, 0, 1, 0, 1),
            intArrayOf(0, 0, 0, 0, 0),
            intArrayOf(1, 0, 1, 0, 1),
        )
        drawDotMatrixGrid(grid = grid, tint = tint)
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawDotMatrixGrid(
    grid: Array<IntArray>,
    tint: Color,
) {
    val rows = grid.size
    val cols = grid[0].size
    val cellW = size.width / cols
    val cellH = size.height / rows
    val radius = minOf(cellW, cellH) * 0.34f
    for (r in 0 until rows) {
        for (c in 0 until cols) {
            if (grid[r][c] == 1) {
                drawCircle(
                    color = tint,
                    radius = radius,
                    center = Offset(c * cellW + cellW / 2f, r * cellH + cellH / 2f),
                )
            }
        }
    }
}

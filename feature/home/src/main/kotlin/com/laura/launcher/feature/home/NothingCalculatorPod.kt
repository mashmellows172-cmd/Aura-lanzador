package com.laura.launcher.feature.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.laura.launcher.core.designsystem.theme.LocalMonoFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMotionConfig
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.math.roundToInt

private data class CalcHistoryEntry(
    val expression: String,
    val result: String,
)

private enum class CalcKeyRole {
    DIGIT,
    OPERATOR,
    UTILITY,
    CLEAR,
    EQUALS,
}

private data class CalcKeySpec(
    val label: String,
    val role: CalcKeyRole,
)

private val CalculatorKeyRows: List<List<CalcKeySpec>> = listOf(
    listOf(
        CalcKeySpec("AC", CalcKeyRole.CLEAR),
        CalcKeySpec("⌫", CalcKeyRole.UTILITY),
        CalcKeySpec("%", CalcKeyRole.UTILITY),
        CalcKeySpec("÷", CalcKeyRole.OPERATOR),
    ),
    listOf(
        CalcKeySpec("7", CalcKeyRole.DIGIT),
        CalcKeySpec("8", CalcKeyRole.DIGIT),
        CalcKeySpec("9", CalcKeyRole.DIGIT),
        CalcKeySpec("×", CalcKeyRole.OPERATOR),
    ),
    listOf(
        CalcKeySpec("4", CalcKeyRole.DIGIT),
        CalcKeySpec("5", CalcKeyRole.DIGIT),
        CalcKeySpec("6", CalcKeyRole.DIGIT),
        CalcKeySpec("−", CalcKeyRole.OPERATOR),
    ),
    listOf(
        CalcKeySpec("1", CalcKeyRole.DIGIT),
        CalcKeySpec("2", CalcKeyRole.DIGIT),
        CalcKeySpec("3", CalcKeyRole.DIGIT),
        CalcKeySpec("+", CalcKeyRole.OPERATOR),
    ),
    listOf(
        CalcKeySpec("±", CalcKeyRole.UTILITY),
        CalcKeySpec("0", CalcKeyRole.DIGIT),
        CalcKeySpec(".", CalcKeyRole.DIGIT),
        CalcKeySpec("=", CalcKeyRole.EQUALS),
    ),
)

private val DisplayOperators = charArrayOf('+', '−', '×', '÷')

private fun normalizeExpressionForEval(raw: String): String =
    raw.replace('×', '*').replace('÷', '/').replace('−', '-')

private fun formatExpressionForDisplay(raw: String): String =
    raw.replace('*', '×').replace('/', '÷').replace('-', '−')

@Composable
fun NothingCalculatorPod(
    expression: String,
    resultPreview: String,
    onExpressionChange: (String) -> Unit,
    onResultCommitted: (String) -> Unit,
    onOpenSystemApp: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val monoFont = LocalMonoFontFamily.current
    val haptics = LocalHapticFeedback.current
    val clipboard = LocalClipboardManager.current

    val history = remember { mutableStateListOf<CalcHistoryEntry>() }
    var showHistory by remember { mutableStateOf(false) }
    var copiedBadgeVisible by remember { mutableStateOf(false) }
    var copiedTick by remember { mutableIntStateOf(0) }
    var commitPulseTick by remember { mutableIntStateOf(0) }
    var keyActivityTick by remember { mutableIntStateOf(0) }
    var lastCommittedExpression by remember { mutableStateOf("") }

    val displayExpression = remember(expression) { formatExpressionForDisplay(expression) }
    val liveResult = remember(expression, resultPreview) {
        resultPreview.ifBlank {
            evaluateMathOrNull(normalizeExpressionForEval(expression)).orEmpty()
        }
    }
    val heroText = remember(displayExpression, liveResult) {
        when {
            liveResult.isNotBlank() -> liveResult
            displayExpression.isNotBlank() -> displayExpression
            else -> "0"
        }
    }
    val topLineText = remember(displayExpression, liveResult, lastCommittedExpression) {
        when {
            displayExpression.isNotBlank() && liveResult.isNotBlank() -> displayExpression
            displayExpression.isEmpty() && lastCommittedExpression.isNotBlank() -> lastCommittedExpression
            displayExpression.isNotBlank() -> "ENTRADA"
            else -> "LISTO"
        }
    }

    // Pulsing header LED
    val ledAlpha = if (motion.isOff) {
        1f
    } else {
        val infinite = rememberInfiniteTransition(label = "calcLedPulse")
        val animated by infinite.animateFloat(
            initialValue = 0.38f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = motion.scaledMs(1150), easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "calcLedAlpha",
        )
        animated
    }

    // Hero readout spring pop on '=' commit
    val resultPopScale = remember { Animatable(1f) }
    LaunchedEffect(commitPulseTick) {
        if (commitPulseTick == 0 || motion.isOff) return@LaunchedEffect
        resultPopScale.snapTo(1f)
        resultPopScale.animateTo(
            targetValue = 1.07f,
            animationSpec = tween(durationMillis = motion.scaledMs(85), easing = FastOutSlowInEasing),
        )
        resultPopScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.56f, stiffness = 620f),
        )
    }

    // 16-dot LED energy burst on key press
    val ledBurst = remember { Animatable(0f) }
    LaunchedEffect(keyActivityTick) {
        if (keyActivityTick == 0 || motion.isOff) return@LaunchedEffect
        ledBurst.snapTo(1f)
        ledBurst.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = motion.scaledMs(420), easing = FastOutSlowInEasing),
        )
    }

    // Clipboard badge auto-dismiss (1.2s)
    LaunchedEffect(copiedTick) {
        if (copiedTick == 0) return@LaunchedEffect
        copiedBadgeVisible = true
        delay(1200L)
        copiedBadgeVisible = false
    }

    fun triggerHaptic() {
        if (motion.hapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    fun handleKey(spec: CalcKeySpec) {
        keyActivityTick++
        when (spec.label) {
            "AC" -> {
                lastCommittedExpression = ""
                onExpressionChange("")
            }
            "⌫" -> {
                if (expression.isNotEmpty()) {
                    onExpressionChange(expression.dropLast(1))
                }
            }
            "%" -> {
                val updated = applyPercent(displayExpression)
                if (updated != null) {
                    onExpressionChange(updated)
                }
            }
            "±" -> {
                onExpressionChange(toggleLastNumberSign(displayExpression))
            }
            "=" -> {
                val normalized = normalizeExpressionForEval(expression)
                val evaluated = evaluateMathOrNull(normalized) ?: liveResult.takeIf { it.isNotBlank() }
                if (!evaluated.isNullOrBlank()) {
                    val exprSnapshot = displayExpression.ifBlank { evaluated }
                    if (exprSnapshot != evaluated) {
                        lastCommittedExpression = "$exprSnapshot ="
                        history.removeAll { it.expression == exprSnapshot && it.result == evaluated }
                        history.add(0, CalcHistoryEntry(expression = exprSnapshot, result = evaluated))
                        while (history.size > 3) {
                            history.removeAt(history.lastIndex)
                        }
                    }
                    commitPulseTick++
                    onResultCommitted(evaluated)
                }
            }
            "+", "−", "×", "÷" -> {
                val updated = appendOperator(displayExpression, spec.label[0])
                onExpressionChange(updated)
            }
            "." -> {
                val updated = appendDecimal(displayExpression)
                onExpressionChange(updated)
            }
            else -> {
                val updated = appendDigit(displayExpression, spec.label)
                onExpressionChange(updated)
            }
        }
    }

    val outerShape = RoundedCornerShape(24.dp)
    val displayShape = RoundedCornerShape(12.dp)
    val specularBrush = remember(palette.isDark, palette.textPrimary) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (palette.isDark) 0.14f else 0.72f),
                Color.White.copy(alpha = if (palette.isDark) 0.03f else 0.18f),
                Color.Transparent,
            ),
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(outerShape)
            .background(palette.surface)
            .border(width = 1.dp, color = palette.border, shape = outerShape)
            .border(width = 1.dp, brush = specularBrush, shape = outerShape)
            .padding(12.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Top Utility Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .graphicsLayer { alpha = ledAlpha }
                        .background(palette.accentRed, CircleShape),
                )
                Text(
                    text = "CALCULADORA // CMF",
                    fontFamily = monoFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.2.sp,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                HeaderUtilityPill(
                    label = "HISTORIAL",
                    active = showHistory,
                    onClick = {
                        triggerHaptic()
                        showHistory = !showHistory
                    },
                )
                HeaderUtilityPill(
                    label = "APP ↗",
                    active = false,
                    onClick = {
                        triggerHaptic()
                        onOpenSystemApp()
                    },
                )
                HeaderUtilityPill(
                    label = "✕",
                    active = false,
                    onClick = {
                        triggerHaptic()
                        onClose()
                    },
                )
            }

            // Collapsible History Strip (last 3 committed calculations)
            AnimatedVisibility(
                visible = showHistory,
                enter = expandVertically(motion.tweenSpec(180)) + fadeIn(motion.tweenSpec(150)),
                exit = shrinkVertically(motion.tweenSpec(160)) + fadeOut(motion.tweenSpec(120)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(displayShape)
                        .background(palette.surfaceElevated.copy(alpha = 0.72f))
                        .border(1.dp, palette.border, displayShape)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (history.isEmpty()) {
                        Text(
                            text = "SIN OPERACIONES RECIENTES",
                            fontFamily = monoFont,
                            fontSize = 10.sp,
                            letterSpacing = 0.8.sp,
                            color = palette.textTertiary,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                        )
                    } else {
                        history.forEach { entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(palette.surface)
                                    .border(1.dp, palette.border, RoundedCornerShape(8.dp))
                                    .clickable {
                                        triggerHaptic()
                                        onExpressionChange(entry.result)
                                        showHistory = false
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = entry.expression,
                                    fontFamily = monoFont,
                                    fontSize = 11.sp,
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = TextStyle(fontFeatureSettings = "tnum"),
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "= ${entry.result}",
                                    fontFamily = monoFont,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    style = TextStyle(fontFeatureSettings = "tnum"),
                                )
                            }
                        }
                    }
                }
            }

            // Animated Dual-Line Dot-Matrix LCD Display
            val lcdInteraction = remember { MutableInteractionSource() }
            val lcdPressed by lcdInteraction.collectIsPressedAsState()
            val lcdBorderColor by animateColorAsState(
                targetValue = if (lcdPressed || copiedBadgeVisible) palette.accentRed else palette.border,
                animationSpec = motion.tweenSpec(140),
                label = "lcdBorder",
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(displayShape)
                    .background(palette.surfaceElevated)
                    .border(1.dp, lcdBorderColor, displayShape)
                    .clickable(
                        interactionSource = lcdInteraction,
                        indication = null,
                    ) {
                        triggerHaptic()
                        clipboard.setText(AnnotatedString(heroText))
                        copiedTick++
                    }
                    .padding(horizontal = 14.dp, vertical = 11.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        AnimatedVisibility(
                            visible = copiedBadgeVisible,
                            enter = fadeIn(motion.tweenSpec(120)),
                            exit = fadeOut(motion.tweenSpec(180)),
                        ) {
                            Text(
                                text = "COPIADO",
                                fontFamily = monoFont,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = Color.White,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(palette.accentRed)
                                    .padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        AnimatedContent(
                            targetState = topLineText,
                            transitionSpec = {
                                if (motion.isOff) {
                                    fadeIn(snap()) togetherWith fadeOut(snap())
                                } else {
                                    (slideInVertically(tween(motion.scaledMs(140))) { -it / 2 } + fadeIn(tween(motion.scaledMs(120))))
                                        .togetherWith(
                                            slideOutVertically(tween(motion.scaledMs(120))) { it / 2 } + fadeOut(tween(motion.scaledMs(100))),
                                        )
                                }
                            },
                            label = "calcTopLine",
                        ) { line ->
                            Text(
                                text = line,
                                fontFamily = monoFont,
                                fontSize = 13.sp,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.End,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                            )
                        }
                    }

                    Text(
                        text = heroText,
                        fontFamily = monoFont,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                val s = resultPopScale.value
                                scaleX = s
                                scaleY = s
                            },
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    // Subtle 16-dot LED status bar along bottom edge of LCD
                    val activeDots = (expression.length.coerceAtMost(16))
                    val inactiveDotColor = palette.textTertiary.copy(alpha = 0.28f)
                    val litDotColor = palette.textPrimary.copy(alpha = 0.62f)
                    val accentDotColor = palette.accentRed
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp),
                    ) {
                        val dotCount = 16
                        val radius = 1.6.dp.toPx()
                        val burst = ledBurst.value
                        val boostedCount = (activeDots + (burst * 4f).roundToInt()).coerceIn(0, dotCount)
                        val step = if (dotCount > 1) (size.width - radius * 2f) / (dotCount - 1) else 0f
                        val cy = size.height / 2f
                        for (i in 0 until dotCount) {
                            val cx = radius + i * step
                            val color = when {
                                i < activeDots -> if (i >= dotCount - 3) accentDotColor else litDotColor
                                i < boostedCount -> accentDotColor.copy(alpha = 0.35f + 0.55f * burst)
                                else -> inactiveDotColor
                            }
                            drawCircle(color = color, radius = radius, center = Offset(cx, cy))
                        }
                    }
                }
            }

            // Ergonomic 5x4 Nothing OS Keypad
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CalculatorKeyRows.forEachIndexed { rowIndex, rowKeys ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowKeys.forEachIndexed { colIndex, keySpec ->
                            val radialDelayMs = remember(rowIndex, colIndex) {
                                (hypot((rowIndex - 2f), (colIndex - 1.5f)) * 16f).roundToInt()
                            }
                            NothingCalculatorKey(
                                spec = keySpec,
                                entranceDelayMs = radialDelayMs,
                                onPress = {
                                    triggerHaptic()
                                    handleKey(keySpec)
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderUtilityPill(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val monoFont = LocalMonoFontFamily.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = if (motion.isOff) snap() else spring(dampingRatio = 0.56f, stiffness = 620f),
        label = "headerPillScale",
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            pressed -> palette.accentRed.copy(alpha = 0.22f)
            active -> palette.accentRed.copy(alpha = 0.16f)
            else -> palette.surfaceElevated
        },
        animationSpec = motion.tweenSpec(120),
        label = "headerPillBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (pressed || active) palette.accentRed else palette.border,
        animationSpec = motion.tweenSpec(120),
        label = "headerPillBorder",
    )
    val textColor = if (active) palette.accentRed else palette.textPrimary
    val pillShape = RoundedCornerShape(10.dp)

    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(pillShape)
            .background(bgColor)
            .border(1.dp, borderColor, pillShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontFamily = monoFont,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.6.sp,
            color = textColor,
            maxLines = 1,
        )
    }
}

@Composable
private fun NothingCalculatorKey(
    spec: CalcKeySpec,
    entranceDelayMs: Int,
    onPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val monoFont = LocalMonoFontFamily.current

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    // Radial 16ms staggered entrance cascade via graphicsLayer
    val entranceProgress = remember { Animatable(if (motion.isOff) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (motion.isOff) {
            entranceProgress.snapTo(1f)
        } else {
            delay(entranceDelayMs.toLong())
            entranceProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = 520f),
            )
        }
    }

    // Tactile anticipation dip (0.91f) -> spring release (damping 0.56f, stiffness 620f)
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.91f else 1f,
        animationSpec = when {
            motion.isOff -> snap()
            pressed -> tween(durationMillis = 48, easing = FastOutSlowInEasing)
            else -> spring(dampingRatio = 0.56f, stiffness = 620f)
        },
        label = "calcKeyScale",
    )

    val baseBg = when (spec.role) {
        CalcKeyRole.EQUALS -> palette.accentRed
        CalcKeyRole.CLEAR -> palette.accentRed.copy(alpha = 0.14f)
        CalcKeyRole.OPERATOR -> palette.surfaceElevated
        CalcKeyRole.UTILITY -> palette.surfaceElevated.copy(alpha = 0.78f)
        CalcKeyRole.DIGIT -> palette.surface
    }
    val pressedBg = when (spec.role) {
        CalcKeyRole.EQUALS -> palette.accentRed.copy(alpha = 0.84f)
        else -> palette.accentRed.copy(alpha = 0.22f)
    }
    val bgColor by animateColorAsState(
        targetValue = if (pressed) pressedBg else baseBg,
        animationSpec = if (motion.isOff) snap() else tween(durationMillis = if (pressed) 45 else 150),
        label = "calcKeyBg",
    )

    val baseBorder = when (spec.role) {
        CalcKeyRole.EQUALS -> palette.accentRed
        CalcKeyRole.CLEAR -> palette.accentRed.copy(alpha = 0.48f)
        else -> palette.border
    }
    val borderColor by animateColorAsState(
        targetValue = if (pressed) palette.accentRed else baseBorder,
        animationSpec = if (motion.isOff) snap() else tween(durationMillis = if (pressed) 45 else 160),
        label = "calcKeyBorder",
    )

    val glyphColor = when (spec.role) {
        CalcKeyRole.EQUALS -> Color.White
        CalcKeyRole.CLEAR -> palette.accentRed
        CalcKeyRole.OPERATOR -> if (pressed) palette.accentRed else palette.textPrimary
        CalcKeyRole.UTILITY -> palette.textSecondary
        CalcKeyRole.DIGIT -> palette.textPrimary
    }

    val keyShape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .height(48.dp)
            .graphicsLayer {
                val p = entranceProgress.value
                alpha = p.coerceIn(0f, 1f)
                translationY = (1f - p) * 14.dp.toPx()
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(keyShape)
            .background(bgColor)
            .border(width = 1.dp, color = borderColor, shape = keyShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onPress,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = spec.label,
            fontFamily = monoFont,
            fontSize = when (spec.role) {
                CalcKeyRole.EQUALS -> 21.sp
                CalcKeyRole.OPERATOR -> 20.sp
                CalcKeyRole.CLEAR -> 14.sp
                else -> 17.sp
            },
            fontWeight = when (spec.role) {
                CalcKeyRole.EQUALS, CalcKeyRole.CLEAR -> FontWeight.Bold
                CalcKeyRole.OPERATOR -> FontWeight.SemiBold
                else -> FontWeight.Medium
            },
            color = glyphColor,
            style = TextStyle(fontFeatureSettings = "tnum"),
            maxLines = 1,
        )
    }
}

private fun appendDigit(expr: String, digit: String): String {
    if (expr == "0") return digit
    if (expr == "−0") return "−$digit"
    return expr + digit
}

private fun appendDecimal(expr: String): String {
    if (expr.isEmpty()) return "0."
    val lastOpIdx = expr.indexOfLast { it in DisplayOperators }
    val currentToken = if (lastOpIdx >= 0) expr.substring(lastOpIdx + 1) else expr
    if (currentToken.contains('.')) return expr
    return if (currentToken.isEmpty()) "${expr}0." else "$expr."
}

private fun appendOperator(expr: String, op: Char): String {
    if (expr.isEmpty()) return if (op == '−') "−" else ""
    val last = expr.last()
    if (last in DisplayOperators) {
        if (expr.length == 1 && last == '−' && op != '−') return ""
        return expr.dropLast(1) + op
    }
    return expr + op
}

private fun applyPercent(expr: String): String? {
    if (expr.isEmpty()) return null
    val lastOpIdx = expr.indexOfLast { it in DisplayOperators }
    // Handle single number (possibly negative, e.g. "−50")
    if (lastOpIdx <= 0) {
        val norm = normalizeExpressionForEval(expr)
        return evaluateMathOrNull("$norm/100")
    }
    val prefix = expr.substring(0, lastOpIdx + 1)
    val token = expr.substring(lastOpIdx + 1)
    if (token.isEmpty()) return null
    val scaled = evaluateMathOrNull("$token/100") ?: return null
    return prefix + scaled
}

private fun toggleLastNumberSign(expr: String): String {
    if (expr.isEmpty()) return "−"
    if (expr == "−") return ""
    val lastOpIdx = expr.indexOfLast { it in DisplayOperators }
    if (lastOpIdx < 0) return "−$expr"
    if (lastOpIdx == 0 && expr[0] == '−') return expr.substring(1)
    val op = expr[lastOpIdx]
    val before = expr.substring(0, lastOpIdx)
    val after = expr.substring(lastOpIdx + 1)
    if (after.isEmpty()) return expr
    return when (op) {
        '+' -> "$before−$after"
        '−' -> {
            if (before.isNotEmpty() && before.last() in DisplayOperators) {
                "$before$after"
            } else {
                "$before+$after"
            }
        }
        else -> "$before$op−$after"
    }
}

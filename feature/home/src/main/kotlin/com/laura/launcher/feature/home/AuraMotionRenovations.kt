package com.laura.launcher.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.laura.launcher.core.designsystem.theme.LocalBodyFontFamily
import com.laura.launcher.core.designsystem.theme.LocalDotFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMonoFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMotionConfig
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import com.laura.launcher.feature.notifications.LauncherNotification
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

private val CalmSharpEnterEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val CalmSharpExitEasing = CubicBezierEasing(0.7f, 0f, 0.84f, 0f)
private val PillShape = RoundedCornerShape(999.dp)
private val LowerThirdOuterShape = RoundedCornerShape(16.dp)
private val LowerThirdInnerShape = RoundedCornerShape(10.dp)
private val TabularNumsTextStyle = TextStyle(fontFeatureSettings = "tnum")

/**
 * Propuesta 1 — Editorial Horizon OS:
 * Cinta horizontal modular de micro-píldoras de estado Nothing OS con entrada
 * escalonada Calm-Sharp (45 ms por píldora) y soporte para 144 Hz sin recomposiciones.
 */
@Composable
fun EditorialStatusRibbon(
    dateStr: String,
    totalNotifs: Int,
    activeProfileLabel: String,
    is144Hz: Boolean,
    onCycleProfile: () -> Unit,
    onNotifChipClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val monoFont = LocalMonoFontFamily.current
    val haptics = LocalHapticFeedback.current
    val scrollState = rememberScrollState()

    val hasNotifs = totalNotifs > 0
    val notifLabel = if (hasNotifs) "$totalNotifs NOTIF" else "SIN NOTIF"
    val refreshLabel = if (is144Hz) "144 HZ" else "60 HZ"

    val ledPulseAlpha = if (hasNotifs && !motion.isOff) {
        val transition = rememberInfiniteTransition(label = "editorial_notif_led")
        val animatedAlpha by transition.animateFloat(
            initialValue = 0.35f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = motion.scaledMs(900), easing = CalmSharpEnterEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "editorial_notif_led_alpha",
        )
        animatedAlpha
    } else {
        1f
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StaggeredRibbonSlot(index = 0) {
            EditorialMicroPill(
                text = dateStr.uppercase(),
                monoFont = monoFont,
                accentActive = false,
                onClick = null,
            )
        }

        StaggeredRibbonSlot(index = 1) {
            EditorialMicroPill(
                text = notifLabel,
                monoFont = monoFont,
                accentActive = hasNotifs,
                leadingDotColor = if (hasNotifs) palette.accentRed else null,
                leadingDotAlpha = ledPulseAlpha,
                onClick = {
                    if (motion.hapticsEnabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onNotifChipClick()
                },
            )
        }

        StaggeredRibbonSlot(index = 2) {
            EditorialMicroPill(
                text = activeProfileLabel.uppercase(),
                monoFont = monoFont,
                accentActive = false,
                onClick = {
                    if (motion.hapticsEnabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onCycleProfile()
                },
            )
        }

        StaggeredRibbonSlot(index = 3) {
            EditorialMicroPill(
                text = refreshLabel,
                monoFont = monoFont,
                accentActive = false,
                textColor = if (is144Hz) palette.textPrimary else palette.textSecondary,
                onClick = null,
            )
        }
    }
}

@Composable
private fun StaggeredRibbonSlot(
    index: Int,
    content: @Composable () -> Unit,
) {
    val motion = LocalMotionConfig.current
    val density = LocalDensity.current
    val travelPx = with(density) { 8.dp.toPx() }
    val progress = remember { Animatable(if (motion.isOff) 1f else 0f) }

    LaunchedEffect(motion.isOff) {
        if (motion.isOff) {
            progress.snapTo(1f)
        } else if (progress.value < 1f) {
            delay(motion.scaledMs(index * 45).toLong())
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = motion.scaledMs(220),
                    easing = CalmSharpEnterEasing,
                ),
            )
        }
    }

    Box(
        modifier = Modifier.graphicsLayer {
            val p = progress.value
            alpha = p
            translationY = (1f - p) * travelPx
            val scale = 0.96f + (0.04f * p)
            scaleX = scale
            scaleY = scale
        },
    ) {
        content()
    }
}

@Composable
private fun EditorialMicroPill(
    text: String,
    monoFont: FontFamily,
    accentActive: Boolean,
    leadingDotColor: Color? = null,
    leadingDotAlpha: Float = 1f,
    textColor: Color? = null,
    onClick: (() -> Unit)?,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null && !motion.isOff) 0.96f else 1f,
        animationSpec = if (motion.isOff) snap() else tween(motion.scaledMs(120), easing = CalmSharpEnterEasing),
        label = "editorial_pill_press",
    )

    val borderColor = if (accentActive) {
        palette.accentRed.copy(alpha = 0.52f)
    } else {
        palette.border
    }

    val baseFill = if (accentActive) {
        palette.accentRed.copy(alpha = if (palette.isDark) 0.14f else 0.08f)
    } else {
        palette.surface
    }

    val specularBrush = remember(palette.isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (palette.isDark) 0.08f else 0.45f),
                Color.Transparent,
            ),
        )
    }

    val resolvedTextColor = textColor ?: if (accentActive) palette.textPrimary else palette.textSecondary

    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(PillShape)
            .background(baseFill)
            .background(specularBrush)
            .border(width = 1.dp, color = borderColor, shape = PillShape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                },
            )
            .padding(
                start = if (leadingDotColor != null) 9.dp else 11.dp,
                end = 11.dp,
                top = 5.dp,
                bottom = 5.dp,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (leadingDotColor != null) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .graphicsLayer { alpha = leadingDotAlpha }
                        .clip(CircleShape)
                        .background(leadingDotColor),
                )
            }
            Text(
                text = text,
                style = TabularNumsTextStyle.copy(
                    fontFamily = monoFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.9.sp,
                    color = resolvedTextColor,
                ),
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

/**
 * Propuesta 2 — Broadcast Lower-Third Notification Deck:
 * Banda inferior estilo emisión con entrada Calm-Sharp (240 ms), salida acelerada (180 ms),
 * reposo inmóvil para lectura sin fatiga, deslizamiento horizontal para descartar y
 * píldora contadora de notificaciones adicionales.
 */
@Composable
fun BroadcastNotificationLowerThird(
    notification: LauncherNotification?,
    totalCount: Int,
    onOpen: (LauncherNotification) -> Unit,
    onDismiss: (LauncherNotification) -> Unit,
    appLabel: String? = null,
    onOpenInbox: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var cachedNotif by remember { mutableStateOf(notification) }
    if (notification != null) {
        cachedNotif = notification
    }

    val enterSpec = if (motion.isOff) {
        snap<IntOffset>()
    } else {
        tween<IntOffset>(durationMillis = motion.scaledMs(240), easing = CalmSharpEnterEasing)
    }
    val enterFadeSpec = if (motion.isOff) {
        snap<Float>()
    } else {
        tween<Float>(durationMillis = motion.scaledMs(240), easing = CalmSharpEnterEasing)
    }
    val exitSpec = if (motion.isOff) {
        snap<IntOffset>()
    } else {
        tween<IntOffset>(durationMillis = motion.scaledMs(180), easing = CalmSharpExitEasing)
    }
    val exitFadeSpec = if (motion.isOff) {
        snap<Float>()
    } else {
        tween<Float>(durationMillis = motion.scaledMs(180), easing = CalmSharpExitEasing)
    }

    AnimatedVisibility(
        visible = notification != null,
        modifier = modifier,
        enter = slideInVertically(
            animationSpec = enterSpec,
            initialOffsetY = { it / 2 },
        ) + fadeIn(animationSpec = enterFadeSpec),
        exit = slideOutVertically(
            animationSpec = exitSpec,
            targetOffsetY = { it / 2 },
        ) + fadeOut(animationSpec = exitFadeSpec),
    ) {
        val activeNotif = cachedNotif ?: return@AnimatedVisibility
        val dragOffsetX = remember(activeNotif.key) { Animatable(0f) }

        val specularBrush = remember(palette.isDark) {
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (palette.isDark) 0.07f else 0.50f),
                    Color.Transparent,
                ),
            )
        }

        val sourceLabel = remember(appLabel, activeNotif.packageName) {
            (appLabel?.takeIf { it.isNotBlank() }
                ?: activeNotif.packageName.substringAfterLast('.').ifBlank { "AVISO" })
                .uppercase()
        }
        val extraCount = (totalCount - 1).coerceAtLeast(0)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    val dx = dragOffsetX.value
                    translationX = dx
                    alpha = (1f - (abs(dx) / 300f)).coerceIn(0.25f, 1f)
                }
                .then(
                    if (activeNotif.isClearable) {
                        Modifier.pointerInput(activeNotif.key) {
                            detectHorizontalDragGestures(
                                onHorizontalDrag = { change, dragAmount ->
                                    change.consume()
                                    scope.launch {
                                        dragOffsetX.snapTo(dragOffsetX.value + dragAmount)
                                    }
                                },
                                onDragEnd = {
                                    val currentOffset = dragOffsetX.value
                                    if (abs(currentOffset) > 85f) {
                                        if (motion.hapticsEnabled) {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        }
                                        scope.launch {
                                            val target = if (currentOffset > 0f) 600f else -600f
                                            if (!motion.isOff) {
                                                dragOffsetX.animateTo(
                                                    targetValue = target,
                                                    animationSpec = tween(
                                                        durationMillis = motion.scaledMs(140),
                                                        easing = CalmSharpExitEasing,
                                                    ),
                                                )
                                            }
                                            onDismiss(activeNotif)
                                        }
                                    } else {
                                        scope.launch {
                                            dragOffsetX.animateTo(
                                                targetValue = 0f,
                                                animationSpec = if (motion.isOff) {
                                                    snap()
                                                } else {
                                                    tween(
                                                        durationMillis = motion.scaledMs(200),
                                                        easing = CalmSharpEnterEasing,
                                                    )
                                                },
                                            )
                                        }
                                    }
                                },
                                onDragCancel = {
                                    scope.launch {
                                        dragOffsetX.animateTo(
                                            targetValue = 0f,
                                            animationSpec = if (motion.isOff) {
                                                snap()
                                            } else {
                                                tween(
                                                    durationMillis = motion.scaledMs(200),
                                                    easing = CalmSharpEnterEasing,
                                                )
                                            },
                                        )
                                    }
                                },
                            )
                        }
                    } else {
                        Modifier
                    },
                )
                .clip(LowerThirdOuterShape)
                .background(palette.surface)
                .background(specularBrush)
                .border(width = 1.dp, color = palette.border, shape = LowerThirdOuterShape)
                .clickable {
                    if (motion.hapticsEnabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onOpen(activeNotif)
                },
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Barra de acento vertical roja Nothing OS
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .fillMaxHeight()
                        .background(palette.accentRed),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 12.dp,
                            end = if (activeNotif.isClearable) 8.dp else 12.dp,
                            top = 10.dp,
                            bottom = 10.dp,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = sourceLabel,
                                modifier = Modifier.weight(1f, fill = false),
                                style = TabularNumsTextStyle.copy(
                                    fontFamily = monoFont,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Medium,
                                    letterSpacing = 1.1.sp,
                                    color = palette.accentRed,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = formatRelativeTimeEs(activeNotif.timestamp),
                                style = TabularNumsTextStyle.copy(
                                    fontFamily = monoFont,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Medium,
                                    letterSpacing = 0.7.sp,
                                    color = palette.textSecondary,
                                ),
                                maxLines = 1,
                                softWrap = false,
                            )
                            if (extraCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .clip(PillShape)
                                        .background(palette.surfaceElevated)
                                        .border(1.dp, palette.border, PillShape)
                                        .clickable {
                                            if (motion.hapticsEnabled) {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                            onOpenInbox()
                                        }
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = "+$extraCount",
                                        style = TabularNumsTextStyle.copy(
                                            fontFamily = monoFont,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Medium,
                                            letterSpacing = 0.6.sp,
                                            color = palette.textPrimary,
                                        ),
                                        maxLines = 1,
                                    )
                                }
                            }
                        }

                        Text(
                            text = activeNotif.title.ifBlank { "Notificación" },
                            style = TextStyle(
                                fontFamily = bodyFont,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )

                        if (activeNotif.text.isNotBlank()) {
                            Text(
                                text = activeNotif.text,
                                style = TextStyle(
                                    fontFamily = bodyFont,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = palette.textSecondary,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    // Botón de descarte concéntrico (outer 16dp - padding 6dp = 10dp)
                    if (activeNotif.isClearable) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(LowerThirdInnerShape)
                                .background(palette.surfaceElevated)
                                .border(1.dp, palette.border, LowerThirdInnerShape)
                                .clickable {
                                    if (motion.hapticsEnabled) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    onDismiss(activeNotif)
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "✕",
                                style = TextStyle(
                                    fontFamily = monoFont,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = palette.textSecondary,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Propuesta 5 — Spatial Match-Cut Continuity para el cajón A–Z:
 * Barra superior compacta que conserva el reloj principal reducido (con dos puntos en rojo
 * Nothing OS y dígitos tabulares), la insignia de sección activa ("A–Z · X") y la píldora
 * táctil de retorno inmediato al inicio ("← INICIO").
 */
@Composable
fun MatchCutClockCornerBug(
    timeStr: String,
    activeLetter: Char,
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val dotFont = LocalDotFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current

    val enterProgress = remember { Animatable(if (motion.isOff) 1f else 0f) }
    val enterOffsetPx = with(density) { 6.dp.toPx() }

    LaunchedEffect(motion.isOff) {
        if (motion.isOff) {
            enterProgress.snapTo(1f)
        } else {
            enterProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = motion.scaledMs(220),
                    easing = CalmSharpEnterEasing,
                ),
            )
        }
    }

    val returnInteraction = remember { MutableInteractionSource() }
    val isReturnPressed by returnInteraction.collectIsPressedAsState()
    val returnScale by animateFloatAsState(
        targetValue = if (isReturnPressed && !motion.isOff) 0.95f else 1f,
        animationSpec = if (motion.isOff) snap() else tween(motion.scaledMs(120), easing = CalmSharpEnterEasing),
        label = "match_cut_return_scale",
    )

    val specularBrush = remember(palette.isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (palette.isDark) 0.08f else 0.45f),
                Color.Transparent,
            ),
        )
    }

    val formattedTime = remember(timeStr, palette.textPrimary, palette.accentRed) {
        buildAnnotatedString {
            timeStr.forEach { ch ->
                if (ch == ':') {
                    withStyle(SpanStyle(color = palette.accentRed)) {
                        append(ch)
                    }
                } else {
                    withStyle(SpanStyle(color = palette.textPrimary)) {
                        append(ch)
                    }
                }
            }
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                val p = enterProgress.value
                alpha = p
                translationY = -(1f - p) * enterOffsetPx
            },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = formattedTime,
                style = TabularNumsTextStyle.copy(
                    fontFamily = dotFont,
                    fontSize = 20.sp,
                    letterSpacing = 1.sp,
                ),
                maxLines = 1,
                softWrap = false,
            )

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(16.dp)
                    .background(palette.border),
            )

            Box(
                modifier = Modifier
                    .clip(PillShape)
                    .background(palette.surface)
                    .background(specularBrush)
                    .border(1.dp, palette.border, PillShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "A–Z · ${activeLetter.uppercaseChar()}",
                    style = TabularNumsTextStyle.copy(
                        fontFamily = monoFont,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.sp,
                        color = palette.textPrimary,
                    ),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = returnScale
                    scaleY = returnScale
                }
                .clip(PillShape)
                .background(palette.surface)
                .background(specularBrush)
                .border(1.dp, palette.border, PillShape)
                .clickable(
                    interactionSource = returnInteraction,
                    indication = null,
                    onClick = {
                        if (motion.hapticsEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onReturnHome()
                    },
                )
                .padding(start = 10.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "← INICIO",
                style = TabularNumsTextStyle.copy(
                    fontFamily = monoFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.sp,
                    color = palette.textPrimary,
                ),
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

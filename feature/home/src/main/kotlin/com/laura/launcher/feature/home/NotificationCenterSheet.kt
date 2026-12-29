package com.laura.launcher.feature.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.laura.launcher.core.designsystem.theme.LocalBodyFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMonoFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMotionConfig
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import com.laura.launcher.feature.notifications.LauncherNotification
import com.laura.launcher.feature.notifications.NotificationQuickAction
import kotlinx.coroutines.launch
import kotlin.math.abs

private val SheetEnterEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val SheetExitEasing = CubicBezierEasing(0.7f, 0f, 0.84f, 0f)
private const val SWIPE_DISMISS_OFFSCREEN_PX = 600f

internal fun formatRelativeTimeEs(
    timestampMs: Long,
    nowMs: Long = System.currentTimeMillis(),
): String {
    val elapsedSeconds = ((nowMs - timestampMs).coerceAtLeast(0L)) / 1_000L
    return when {
        elapsedSeconds < 60L -> "ahora"
        elapsedSeconds < 3_600L -> "${elapsedSeconds / 60L}m"
        elapsedSeconds < 86_400L -> "${elapsedSeconds / 3_600L}h"
        else -> "${elapsedSeconds / 86_400L}d"
    }
}

@Composable
fun NotificationCenterSheet(
    visible: Boolean,
    notificationsByPackage: Map<String, List<LauncherNotification>>,
    appLabelsByPackage: Map<String, String>,
    onOpenNotification: (LauncherNotification) -> Unit,
    onDismissNotification: (LauncherNotification) -> Unit,
    onDismissAllForPackage: (String) -> Unit,
    onDismissAll: () -> Unit,
    onNotificationQuickAction: (LauncherNotification, NotificationQuickAction, String?) -> Unit,
    onOpenSystemShade: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current

    val allNotifications = remember(notificationsByPackage) {
        notificationsByPackage.values
            .flatten()
            .sortedByDescending { it.timestamp }
    }
    val hasClearable = remember(allNotifications) {
        allNotifications.any { it.isClearable }
    }

    val motion = LocalMotionConfig.current

    BackHandler(enabled = visible) {
        onClose()
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(motion.dohertyMs(180))) +
            slideInVertically(animationSpec = motion.springSpec()) { it / 4 } +
            scaleIn(initialScale = 0.97f, animationSpec = motion.springSpec()),
        exit = fadeOut(tween(motion.dohertyMs(140))) +
            slideOutVertically(
                animationSpec = tween(motion.dohertyMs(170), easing = SheetExitEasing),
            ) { it / 4 } +
            scaleOut(targetScale = 0.97f, animationSpec = tween(motion.dohertyMs(150))),
        modifier = modifier.fillMaxSize(),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Full-screen dimmed backdrop
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.58f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClose,
                    ),
            )

            // Bottom-aligned floating Nothing Glass sheet
            val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(0.78f)
                    .clip(sheetShape)
                    .background(palette.background)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (palette.isDark) 0.08f else 0.50f),
                                Color.Transparent,
                            ),
                            endY = 120f,
                        ),
                    )
                    .border(
                        width = 1.dp,
                        color = palette.border,
                        shape = sheetShape,
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .navigationBarsPadding()
                    .imePadding(),
            ) {
                // Grab handle
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, bottom = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .width(36.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(palette.border),
                    )
                }

                // Header row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "NOTIFICACIONES",
                            fontFamily = monoFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            letterSpacing = 1.4.sp,
                            color = palette.textPrimary,
                        )
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (allNotifications.isNotEmpty()) palette.accentRed
                                    else palette.surfaceElevated,
                                )
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = allNotifications.size.toString(),
                                style = TextStyle(
                                    fontFamily = monoFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    fontFeatureSettings = "tnum",
                                    color = if (allNotifications.isNotEmpty()) Color.White
                                    else palette.textTertiary,
                                ),
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (hasClearable) {
                            SheetHeaderPill(
                                label = "LIMPIAR TODO",
                                onClick = onDismissAll,
                            )
                        }
                        SheetHeaderPill(
                            label = "CERRAR",
                            onClick = onClose,
                        )
                    }
                }

                // Subtle hairline divider
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(palette.border.copy(alpha = 0.65f)),
                )

                if (allNotifications.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(palette.textTertiary),
                            )
                            Text(
                                text = "Sin notificaciones pendientes",
                                fontFamily = bodyFont,
                                fontSize = 15.sp,
                                color = palette.textSecondary,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 38.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(palette.surfaceElevated)
                                    .border(1.dp, palette.border, RoundedCornerShape(999.dp))
                                    .clickable(onClick = onOpenSystemShade)
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "ABRIR PANEL DEL SISTEMA",
                                    fontFamily = monoFont,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.sp,
                                    letterSpacing = 1.sp,
                                    color = palette.textPrimary,
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 12.dp,
                            bottom = 20.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(
                            items = allNotifications,
                            key = { it.key },
                        ) { notif ->
                            val appLabel = appLabelsByPackage[notif.packageName]
                                ?: notif.packageName.substringAfterLast('.')
                            NotificationCenterCard(
                                notification = notif,
                                appLabel = appLabel,
                                onOpen = {
                                    onOpenNotification(notif)
                                    onClose()
                                },
                                onDismiss = { onDismissNotification(notif) },
                                onQuickAction = { action, reply ->
                                    onNotificationQuickAction(notif, action, reply)
                                },
                                modifier = Modifier.animateItem(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SheetHeaderPill(
    label: String,
    onClick: () -> Unit,
) {
    val palette = LocalNothingPalette.current
    val monoFont = LocalMonoFontFamily.current
    val pillShape = RoundedCornerShape(999.dp)

    Box(
        modifier = Modifier
            .heightIn(min = 32.dp)
            .clip(pillShape)
            .background(palette.surfaceElevated)
            .border(1.dp, palette.border, pillShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontFamily = monoFont,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            letterSpacing = 0.9.sp,
            color = palette.textPrimary,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NotificationCenterCard(
    notification: LauncherNotification,
    appLabel: String,
    onOpen: () -> Unit,
    onDismiss: () -> Unit,
    onQuickAction: (NotificationQuickAction, String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val offsetX = remember(notification.key) { Animatable(0f) }
    var isDismissed by remember(notification.key) { mutableStateOf(false) }
    var activeReplyAction by remember(notification.key) {
        mutableStateOf<NotificationQuickAction?>(null)
    }
    var replyDraft by remember(notification.key) { mutableStateOf("") }

    val dismissThresholdPx = with(density) { 104.dp.toPx() }
    val cardShape = RoundedCornerShape(18.dp)

    val swipeModifier = if (notification.isClearable) {
        Modifier.pointerInput(notification.key) {
            detectHorizontalDragGestures(
                onHorizontalDrag = { _, dragAmount ->
                    if (!isDismissed) {
                        scope.launch {
                            offsetX.snapTo(offsetX.value + dragAmount)
                        }
                    }
                },
                onDragEnd = {
                    if (isDismissed) return@detectHorizontalDragGestures
                    val current = offsetX.value
                    if (abs(current) >= dismissThresholdPx) {
                        isDismissed = true
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        val target = if (current >= 0f) {
                            SWIPE_DISMISS_OFFSCREEN_PX
                        } else {
                            -SWIPE_DISMISS_OFFSCREEN_PX
                        }
                        scope.launch {
                            offsetX.animateTo(
                                targetValue = target,
                                animationSpec = tween(180, easing = SheetExitEasing),
                            )
                            onDismiss()
                        }
                    } else {
                        scope.launch {
                            offsetX.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium,
                                ),
                            )
                        }
                    }
                },
                onDragCancel = {
                    if (!isDismissed) {
                        scope.launch {
                            offsetX.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium,
                                ),
                            )
                        }
                    }
                },
            )
        }
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                val dx = offsetX.value
                translationX = dx
                alpha = (1f - (abs(dx) / SWIPE_DISMISS_OFFSCREEN_PX) * 0.78f).coerceIn(0f, 1f)
            }
            .then(swipeModifier)
            .clip(cardShape)
            .background(palette.surface)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (palette.isDark) 0.06f else 0.42f),
                        Color.Transparent,
                    ),
                    endY = 96f,
                ),
            )
            .border(1.dp, palette.border, cardShape)
            .clickable(enabled = !isDismissed, onClick = onOpen)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Top meta row: red dot + uppercase app name + relative time + dismiss button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(palette.accentRed),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = appLabel.uppercase(),
                    fontFamily = monoFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = formatRelativeTimeEs(notification.timestamp),
                    style = TextStyle(
                        fontFamily = monoFont,
                        fontSize = 11.sp,
                        fontFeatureSettings = "tnum",
                        color = palette.textTertiary,
                    ),
                )
            }
            if (notification.isClearable) {
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable(enabled = !isDismissed) {
                            isDismissed = true
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            scope.launch {
                                offsetX.animateTo(
                                    targetValue = SWIPE_DISMISS_OFFSCREEN_PX,
                                    animationSpec = tween(160, easing = SheetExitEasing),
                                )
                                onDismiss()
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "✕",
                        fontFamily = monoFont,
                        fontSize = 12.sp,
                        color = palette.textSecondary,
                    )
                }
            }
        }

        // Title
        if (notification.title.isNotBlank()) {
            Text(
                text = notification.title,
                fontFamily = bodyFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 19.sp,
                color = palette.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        // Body
        if (notification.text.isNotBlank()) {
            Text(
                text = notification.text,
                fontFamily = bodyFont,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = palette.textSecondary,
                maxLines = 6,
                overflow = TextOverflow.Ellipsis,
            )
        }

        // Quick actions
        if (notification.quickActions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(2.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                notification.quickActions.forEach { action ->
                    val isReplySelected = activeReplyAction == action
                    val chipShape = RoundedCornerShape(999.dp)
                    Box(
                        modifier = Modifier
                            .heightIn(min = 34.dp)
                            .clip(chipShape)
                            .background(
                                if (isReplySelected) palette.accentRed.copy(alpha = 0.14f)
                                else palette.surfaceElevated,
                            )
                            .border(
                                width = 1.dp,
                                color = if (isReplySelected) palette.accentRed else palette.border,
                                shape = chipShape,
                            )
                            .clickable {
                                if (action.hasRemoteInput) {
                                    activeReplyAction = if (isReplySelected) null else action
                                    if (isReplySelected) replyDraft = ""
                                } else {
                                    onQuickAction(action, null)
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = action.title.uppercase(),
                            fontFamily = monoFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            letterSpacing = 0.7.sp,
                            color = if (isReplySelected) palette.accentRed else palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Inline reply composer for RemoteInput actions
        AnimatedVisibility(
            visible = activeReplyAction != null,
            enter = fadeIn(tween(150)) + expandVertically(tween(180, easing = SheetEnterEasing)),
            exit = fadeOut(tween(120)) + shrinkVertically(tween(150, easing = SheetExitEasing)),
        ) {
            val replyAction = activeReplyAction
            val submitReply = {
                val trimmed = replyDraft.trim()
                if (replyAction != null && trimmed.isNotEmpty()) {
                    onQuickAction(replyAction, trimmed)
                    replyDraft = ""
                    activeReplyAction = null
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val inputShape = RoundedCornerShape(14.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 38.dp)
                        .clip(inputShape)
                        .background(palette.background)
                        .border(1.dp, palette.border, inputShape)
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (replyDraft.isEmpty()) {
                        Text(
                            text = "Escribir respuesta...",
                            fontFamily = bodyFont,
                            fontSize = 13.sp,
                            color = palette.textTertiary,
                        )
                    }
                    BasicTextField(
                        value = replyDraft,
                        onValueChange = { replyDraft = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            fontFamily = bodyFont,
                            fontSize = 13.sp,
                            color = palette.textPrimary,
                        ),
                        cursorBrush = SolidColor(palette.accentRed),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { submitReply() }),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                val canSend = replyDraft.isNotBlank()
                val sendShape = RoundedCornerShape(999.dp)
                Box(
                    modifier = Modifier
                        .heightIn(min = 38.dp)
                        .clip(sendShape)
                        .background(
                            if (canSend) palette.accentRed else palette.surfaceElevated,
                        )
                        .clickable(enabled = canSend, onClick = submitReply)
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "ENVIAR",
                        fontFamily = monoFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 0.9.sp,
                        color = if (canSend) Color.White else palette.textTertiary,
                    )
                }
            }
        }
    }
}

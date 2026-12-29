package com.laura.launcher.core.designsystem.motion

import android.graphics.RenderEffect
import android.graphics.Shader
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.laura.launcher.core.designsystem.theme.LocalMotionConfig
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign

/**
 * Tip #1 (Pulse to confirm):
 * Dibuja un anillo de pulso expansivo alrededor del componente cada vez que [triggerKey] cambia,
 * leyendo el progreso únicamente en la fase de dibujo para mantener 144 Hz sin recomposiciones.
 */
fun Modifier.pulseToConfirm(
    triggerKey: Int,
    pulseColor: Color? = null,
    cornerRadius: Dp = 16.dp,
    maxSpread: Dp = 6.dp,
): Modifier = composed {
    val motion = LocalMotionConfig.current
    val palette = LocalNothingPalette.current
    val resolvedColor = pulseColor ?: palette.accentRed
    val progress = remember { Animatable(1f) }

    LaunchedEffect(triggerKey) {
        if (triggerKey > 0 && !motion.isOff) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = motion.dohertyMs(340),
                    easing = CalmSharpEasing,
                ),
            )
        } else {
            progress.snapTo(1f)
        }
    }

    drawWithContent {
        drawContent()
        val p = progress.value
        if (p < 1f) {
            val spreadPx = maxSpread.toPx() * p
            val radiusPx = cornerRadius.toPx() + spreadPx
            val alpha = (1f - p) * 0.72f
            drawRoundRect(
                color = resolvedColor.copy(alpha = alpha),
                topLeft = Offset(-spreadPx, -spreadPx),
                size = Size(size.width + spreadPx * 2f, size.height + spreadPx * 2f),
                cornerRadius = CornerRadius(radiusPx, radiusPx),
                style = Stroke(width = 1.5.dp.toPx()),
            )
        }
    }
}

/**
 * Tip #3 (Crossfade icons with blur):
 * Intercambia iconos/estados con desenfoque hardware (RenderEffect nativo en minSdk 34+)
 * y escala sutil dentro del presupuesto Doherty (< 400 ms).
 */
@Composable
fun <T> BlurCrossfadeIcon(
    targetState: T,
    modifier: Modifier = Modifier,
    maxBlur: Dp = 5.dp,
    label: String = "blur_crossfade_icon",
    content: @Composable (T) -> Unit,
) {
    val motion = LocalMotionConfig.current
    val density = LocalDensity.current
    val maxBlurPx = with(density) { maxBlur.toPx() }
    val blurAnim = remember { Animatable(0f) }

    LaunchedEffect(targetState) {
        if (!motion.isOff) {
            blurAnim.snapTo(1f)
            blurAnim.animateTo(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = motion.dohertyMs(240),
                    easing = CalmSharpEasing,
                ),
            )
        } else {
            blurAnim.snapTo(0f)
        }
    }

    AnimatedContent(
        targetState = targetState,
        modifier = modifier.graphicsLayer {
            val radius = blurAnim.value * maxBlurPx
            if (radius > 0.5f) {
                renderEffect = RenderEffect
                    .createBlurEffect(radius, radius, Shader.TileMode.CLAMP)
                    .asComposeRenderEffect()
            }
        },
        transitionSpec = {
            if (motion.isOff) {
                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
            } else {
                val ms = motion.dohertyMs(220)
                (fadeIn(tween(ms, easing = CalmSharpEasing)) +
                    scaleIn(initialScale = 0.86f, animationSpec = tween(ms, easing = CalmSharpEasing)))
                    .togetherWith(
                        fadeOut(tween(ms / 2)) +
                            scaleOut(targetScale = 0.86f, animationSpec = tween(ms / 2)),
                    )
            }
        },
        label = label,
    ) { state ->
        content(state)
    }
}

/**
 * Tip #4 (Rubber-band past the edge):
 * Aplica estiramiento elástico amortiguado al arrastrar más allá del borde y retorno por resorte.
 */
fun Modifier.rubberBandVertical(
    maxOffset: Dp = 28.dp,
): Modifier = composed {
    val motion = LocalMotionConfig.current
    val density = LocalDensity.current
    val maxPx = with(density) { maxOffset.toPx() }
    val scope = rememberCoroutineScope()
    val offsetY = remember { Animatable(0f) }

    this
        .pointerInput(motion.isOff, maxPx) {
            if (motion.isOff) return@pointerInput
            detectVerticalDragGestures(
                onDragEnd = {
                    scope.launch {
                        offsetY.animateTo(0f, motion.springSpec())
                    }
                },
                onDragCancel = {
                    scope.launch {
                        offsetY.animateTo(0f, motion.springSpec())
                    }
                },
                onVerticalDrag = { _, dragAmount ->
                    scope.launch {
                        val next = offsetY.value + dragAmount * 0.35f
                        val clamped = next.sign * abs(next).coerceAtMost(maxPx)
                        offsetY.snapTo(clamped)
                    }
                },
            )
        }
        .graphicsLayer {
            translationY = offsetY.value
        }
}

/**
 * Tip #5 (Reveal with masks):
 * Revela contenido con máscara vertical de recorte sin recalcular layout durante la animación.
 */
@Composable
fun MaskRevealBox(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val motion = LocalMotionConfig.current
    val progress = remember { Animatable(if (visible) 1f else 0f) }

    LaunchedEffect(visible, motion.isOff) {
        val target = if (visible) 1f else 0f
        if (motion.isOff) {
            progress.snapTo(target)
        } else {
            progress.animateTo(
                targetValue = target,
                animationSpec = tween(
                    durationMillis = motion.dohertyMs(260),
                    easing = CalmSharpEasing,
                ),
            )
        }
    }

    if (progress.value > 0.01f || visible) {
        Box(
            modifier = modifier
                .clipToBounds()
                .graphicsLayer {
                    val p = progress.value
                    alpha = p
                    scaleY = 0.92f + (0.08f * p)
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0f)
                },
        ) {
            content()
        }
    }
}

/**
 * Tip #6 (Stage the focus):
 * Atenúa, escala sutilmente y desenfoca el fondo cuando un diálogo o panel toma protagonismo.
 */
fun Modifier.stageFocusBackdrop(
    staged: Boolean,
    blurRadius: Dp = 8.dp,
): Modifier = composed {
    val motion = LocalMotionConfig.current
    val density = LocalDensity.current
    val maxBlurPx = with(density) { blurRadius.toPx() }
    val progress = remember { Animatable(if (staged) 1f else 0f) }

    LaunchedEffect(staged, motion.isOff) {
        val target = if (staged) 1f else 0f
        if (motion.isOff) {
            progress.snapTo(target)
        } else {
            progress.animateTo(
                targetValue = target,
                animationSpec = tween(
                    durationMillis = motion.dohertyMs(240),
                    easing = CalmSharpEasing,
                ),
            )
        }
    }

    graphicsLayer {
        val p = progress.value
        val scale = 1f - (0.025f * p)
        scaleX = scale
        scaleY = scale
        alpha = 1f - (0.28f * p)
        val radius = maxBlurPx * p
        if (radius > 0.5f) {
            renderEffect = RenderEffect
                .createBlurEffect(radius, radius, Shader.TileMode.CLAMP)
                .asComposeRenderEffect()
        }
    }
}

package com.laura.launcher.feature.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.laura.launcher.core.data.battery.BatteryFleetState
import com.laura.launcher.core.data.battery.BtDeviceBattery
import com.laura.launcher.core.designsystem.theme.LocalBodyFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMonoFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMotionConfig
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import com.laura.launcher.feature.notifications.ActiveMediaState
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val CalmSharpEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

@Composable
fun VinylMediaCapsuleWidget(
    media: ActiveMediaState,
    batteryFleet: BatteryFleetState,
    onPlayPause: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onOpenMediaApp: () -> Unit,
    onDismiss: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    val density = LocalDensity.current

    var expanded by remember { mutableStateOf(false) }
    var showBackFace by remember(media.title) { mutableStateOf(false) }
    var elapsedExtraMs by remember(media.title, media.positionMs) { mutableLongStateOf(0L) }

    LaunchedEffect(media.isPlaying, media.title, media.positionMs) {
        elapsedExtraMs = 0L
        while (media.isPlaying) {
            delay(1_000L)
            elapsedExtraMs += 1_000L
        }
    }

    val currentPosMs = remember(media.positionMs, media.durationMs, elapsedExtraMs) {
        val raw = (media.positionMs + elapsedExtraMs).coerceAtLeast(0L)
        if (media.durationMs > 0L) raw.coerceAtMost(media.durationMs) else raw
    }

    val liveProgress = remember(currentPosMs, media.durationMs) {
        if (media.durationMs > 0L) {
            (currentPosMs.toFloat() / media.durationMs.toFloat()).coerceIn(0f, 1f)
        } else {
            0.35f
        }
    }

    val btAudioDevice = remember(batteryFleet.devices) {
        batteryFleet.devices.firstOrNull { it.kind == "BUDS" } ?: batteryFleet.devices.firstOrNull()
    }
    val artworkBmp = remember(media.artwork) { media.artwork?.asImageBitmap() }

    val vinylAngleState: State<Float> = if (media.isPlaying && !motion.isOff) {
        val spinTransition = rememberInfiniteTransition(label = "vinyl_spin")
        spinTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "vinyl_deg",
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    val ledPulseAlphaState: State<Float> = if (expanded && media.isPlaying && !motion.isOff) {
        val pulseTransition = rememberInfiniteTransition(label = "led_pulse")
        pulseTransition.animateFloat(
            initialValue = 0.35f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = motion.scaledMs(900), easing = CalmSharpEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "led_alpha",
        )
    } else {
        val staticAlpha = if (media.isPlaying) 1f else 0.4f
        remember(staticAlpha) { mutableFloatStateOf(staticAlpha) }
    }

    val eqPhaseState: State<Float> = if (expanded && showBackFace && media.isPlaying && !motion.isOff) {
        val eqTransition = rememberInfiniteTransition(label = "eq_wave")
        eqTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = motion.scaledMs(920), easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "eq_phase",
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    val flipAngle by animateFloatAsState(
        targetValue = if (expanded && showBackFace) 180f else 0f,
        animationSpec = if (motion.isOff) {
            snap()
        } else {
            tween(durationMillis = motion.scaledMs(420), easing = CalmSharpEasing)
        },
        label = "stage_flip_y",
    )

    val outerShape = RoundedCornerShape(26.dp)

    val topSpecularBrush = remember(palette.isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (palette.isDark) 0.06f else 0.18f),
                Color.Transparent,
            ),
        )
    }
    val glassBorderBrush = remember(palette.glassBorderTop, palette.glassBorderBottom) {
        Brush.verticalGradient(
            colors = listOf(palette.glassBorderTop, palette.glassBorderBottom),
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(outerShape)
            .background(palette.glassSurface)
            .background(topSpecularBrush)
            .border(0.75.dp, glassBorderBrush, outerShape)
            .animateContentSize(
                animationSpec = if (motion.isOff) {
                    snap()
                } else {
                    tween(durationMillis = motion.scaledMs(320), easing = CalmSharpEasing)
                },
            ),
    ) {
        AnimatedContent(
            targetState = expanded,
            transitionSpec = {
                if (motion.isOff) {
                    fadeIn(snap()) togetherWith fadeOut(snap())
                } else {
                    fadeIn(tween(motion.scaledMs(220), easing = CalmSharpEasing)) togetherWith
                        fadeOut(tween(motion.scaledMs(140), easing = CalmSharpEasing))
                }
            },
            label = "vinyl_capsule_mode",
        ) { isExpanded ->
            if (!isExpanded) {
                MinimizedVinylCapsule(
                    media = media,
                    btAudioDevice = btAudioDevice,
                    vinylAngleProvider = { vinylAngleState.value },
                    liveProgress = liveProgress,
                    onExpand = { expanded = true },
                    onPlayPause = onPlayPause,
                    onDismiss = onDismiss,
                )
            } else {
                ExpandedVinylCapsule(
                    media = media,
                    btAudioDevice = btAudioDevice,
                    artworkBmp = artworkBmp,
                    vinylAngleProvider = { vinylAngleState.value },
                    liveProgress = liveProgress,
                    currentPosMs = currentPosMs,
                    ledPulseAlphaProvider = { ledPulseAlphaState.value },
                    eqPhaseProvider = { eqPhaseState.value },
                    flipAngle = flipAngle,
                    densityValue = density.density,
                    onMinimize = { expanded = false },
                    onToggleFlip = { showBackFace = !showBackFace },
                    onPlayPause = onPlayPause,
                    onPrev = onPrev,
                    onNext = onNext,
                    onOpenMediaApp = onOpenMediaApp,
                    onDismiss = onDismiss,
                )
            }
        }
    }
}

@Composable
private fun MinimizedVinylCapsule(
    media: ActiveMediaState,
    btAudioDevice: BtDeviceBattery?,
    vinylAngleProvider: () -> Float,
    liveProgress: Float,
    onExpand: () -> Unit,
    onPlayPause: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalNothingPalette.current
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onExpand)
            .padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        VinylDiscCanvas(
            modifier = Modifier.size(40.dp),
            rotationDegProvider = vinylAngleProvider,
            progress = liveProgress,
            accentColor = palette.accentRed,
            trackColor = palette.textPrimary.copy(alpha = 0.14f),
            strokeWidth = 2.2.dp,
            discInset = 3.5.dp,
            showTonearm = false,
            grooveCount = 4,
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = media.title,
                color = palette.textPrimary,
                fontFamily = bodyFont,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.2).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = media.artist.ifBlank { if (media.isPlaying) "En reproducción" else "En pausa" },
                color = palette.textSecondary,
                fontFamily = bodyFont,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (btAudioDevice != null) {
            BluetoothAudioChip(device = btAudioDevice)
        }

        if (!media.isPlaying) {
            TactileCircleButton(
                size = 28.dp,
                containerColor = palette.surfaceElevated,
                borderColor = palette.border,
                onClick = onDismiss,
            ) {
                Text(
                    text = "×",
                    color = palette.textSecondary,
                    fontFamily = monoFont,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        TactileCircleButton(
            size = 34.dp,
            containerColor = palette.accentRed,
            borderColor = Color.White.copy(alpha = 0.16f),
            onClick = onPlayPause,
        ) {
            if (media.isPlaying) {
                PauseGlyph(color = Color.White, modifier = Modifier.size(13.dp))
            } else {
                PlayGlyph(color = Color.White, modifier = Modifier.size(13.dp))
            }
        }
    }
}

@Composable
private fun ExpandedVinylCapsule(
    media: ActiveMediaState,
    btAudioDevice: BtDeviceBattery?,
    artworkBmp: ImageBitmap?,
    vinylAngleProvider: () -> Float,
    liveProgress: Float,
    currentPosMs: Long,
    ledPulseAlphaProvider: () -> Float,
    eqPhaseProvider: () -> Float,
    flipAngle: Float,
    densityValue: Float,
    onMinimize: () -> Unit,
    onToggleFlip: () -> Unit,
    onPlayPause: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onOpenMediaApp: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalNothingPalette.current
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    val innerShape = RoundedCornerShape(14.dp)

    // Outer 26dp - 12dp padding = 14dp exact concentric inner radius
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header row: pulsing LED + status + BT chip + MINIMIZAR pill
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
                        .graphicsLayer { alpha = ledPulseAlphaProvider() }
                        .clip(CircleShape)
                        .background(palette.accentRed),
                )
                Text(
                    text = if (media.isPlaying) "REPRODUCIENDO" else "EN PAUSA",
                    color = palette.textPrimary,
                    fontFamily = monoFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (btAudioDevice != null) {
                    BluetoothAudioChip(device = btAudioDevice)
                }
                TactilePillButton(
                    text = "MINIMIZAR ▲",
                    onClick = onMinimize,
                )
                if (!media.isPlaying) {
                    TactileCircleButton(
                        size = 24.dp,
                        containerColor = palette.surfaceElevated,
                        borderColor = palette.border,
                        onClick = onDismiss,
                    ) {
                        Text(
                            text = "×",
                            color = palette.textSecondary,
                            fontFamily = monoFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        // 3D-Flippable Center Stage (horizontal swipe OR "3D ⇄" chip)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(Unit) {
                    var dragTotal = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { dragTotal = 0f },
                        onHorizontalDrag = { _, delta -> dragTotal += delta },
                        onDragEnd = {
                            if (abs(dragTotal) > 24f) {
                                onToggleFlip()
                            }
                        },
                    )
                }
                .graphicsLayer {
                    cameraDistance = 12f * densityValue
                    rotationY = flipAngle
                }
                .clip(innerShape)
                .background(palette.surfaceElevated.copy(alpha = 0.55f))
                .border(0.75.dp, palette.border.copy(alpha = 0.40f), innerShape)
                .padding(12.dp),
        ) {
            if (flipAngle <= 90f) {
                // Front face: 108dp Sculpted Vinyl + Track/Artist + Tabular-Nums Progress
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    VinylDiscCanvas(
                        modifier = Modifier.size(108.dp),
                        rotationDegProvider = vinylAngleProvider,
                        progress = liveProgress,
                        accentColor = palette.accentRed,
                        trackColor = palette.textPrimary.copy(alpha = 0.14f),
                        strokeWidth = 3.dp,
                        discInset = 5.dp,
                        showTonearm = true,
                        grooveCount = 6,
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "VINILO",
                                color = palette.textTertiary,
                                fontFamily = monoFont,
                                fontSize = 9.sp,
                                letterSpacing = 1.sp,
                            )
                            TactilePillButton(
                                text = "3D ⇄",
                                accentHighlight = true,
                                onClick = onToggleFlip,
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = media.title,
                                color = palette.textPrimary,
                                fontFamily = bodyFont,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = (-0.2).sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = media.artist.ifBlank { "Artista desconocido" },
                                color = palette.textSecondary,
                                fontFamily = bodyFont,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            val timeLabel = remember(currentPosMs, media.durationMs) {
                                "${formatMediaTime(currentPosMs)} / ${formatMediaTime(media.durationMs)}"
                            }
                            Text(
                                text = timeLabel,
                                style = TextStyle(
                                    color = palette.textSecondary,
                                    fontFamily = monoFont,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    letterSpacing = 0.6.sp,
                                    fontFeatureSettings = "tnum",
                                ),
                                maxLines = 1,
                            )
                            HardwareProgressBar(
                                progress = liveProgress,
                                activeColor = palette.accentRed,
                                trackColor = palette.textPrimary.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp),
                            )
                        }
                    }
                }
            } else {
                // Back face (counter-rotated 180°): Framed Album Artwork + 5×15 LED Equalizer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp)
                        .graphicsLayer { rotationY = 180f },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    val imageOutlineColor = if (palette.isDark) {
                        Color.White.copy(alpha = 0.10f)
                    } else {
                        Color.Black.copy(alpha = 0.10f)
                    }
                    Box(
                        modifier = Modifier
                            .size(104.dp)
                            .clip(innerShape)
                            .background(palette.surface),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (artworkBmp != null) {
                            Image(
                                bitmap = artworkBmp,
                                contentDescription = media.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = media.title.take(2).uppercase(),
                                    color = palette.accentRed,
                                    fontFamily = monoFont,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "SIN CARÁTULA",
                                    color = palette.textTertiary,
                                    fontFamily = monoFont,
                                    fontSize = 8.sp,
                                    letterSpacing = 0.8.sp,
                                )
                            }
                        }
                        // better-ui: 1dp pure white/black 0.10f inset outline on content images
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .border(1.dp, imageOutlineColor, innerShape),
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "MATRIZ 5×15",
                                color = palette.textTertiary,
                                fontFamily = monoFont,
                                fontSize = 9.sp,
                                letterSpacing = 1.sp,
                            )
                            TactilePillButton(
                                text = "3D ⇄",
                                accentHighlight = true,
                                onClick = onToggleFlip,
                            )
                        }

                        DotMatrixEqualizerCanvas(
                            phaseProvider = eqPhaseProvider,
                            isPlaying = media.isPlaying,
                            peakColor = palette.accentRed,
                            bodyColor = palette.textPrimary,
                            dimColor = palette.textPrimary.copy(alpha = 0.12f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = media.title,
                                color = palette.textPrimary,
                                fontFamily = bodyFont,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = formatMediaTime(currentPosMs),
                                style = TextStyle(
                                    color = palette.textSecondary,
                                    fontFamily = monoFont,
                                    fontSize = 10.sp,
                                    fontFeatureSettings = "tnum",
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // Machined Hardware Transport Controls + ABRIR APP pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TactileCircleButton(
                    size = 40.dp,
                    containerColor = palette.surfaceElevated.copy(alpha = 0.55f),
                    borderColor = palette.border.copy(alpha = 0.40f),
                    onClick = onPrev,
                ) {
                    SkipGlyph(
                        isNext = false,
                        color = palette.textPrimary,
                        modifier = Modifier.size(15.dp),
                    )
                }

                TactileCircleButton(
                    size = 48.dp,
                    containerColor = palette.accentRed,
                    borderColor = Color.White.copy(alpha = 0.18f),
                    onClick = onPlayPause,
                ) {
                    if (media.isPlaying) {
                        PauseGlyph(color = Color.White, modifier = Modifier.size(18.dp))
                    } else {
                        PlayGlyph(color = Color.White, modifier = Modifier.size(18.dp))
                    }
                }

                TactileCircleButton(
                    size = 40.dp,
                    containerColor = palette.surfaceElevated.copy(alpha = 0.55f),
                    borderColor = palette.border.copy(alpha = 0.40f),
                    onClick = onNext,
                ) {
                    SkipGlyph(
                        isNext = true,
                        color = palette.textPrimary,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }

            TactilePillButton(
                text = "ABRIR APP ↗",
                onClick = onOpenMediaApp,
            )
        }
    }
}

@Composable
private fun BluetoothAudioChip(device: BtDeviceBattery) {
    val palette = LocalNothingPalette.current
    val monoFont = LocalMonoFontFamily.current
    val chipShape = RoundedCornerShape(999.dp)

    Row(
        modifier = Modifier
            .clip(chipShape)
            .background(palette.accentRed.copy(alpha = 0.12f))
            .border(1.dp, palette.accentRed.copy(alpha = 0.40f), chipShape)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(palette.accentRed),
        )
        Text(
            text = "${device.name.take(8).uppercase()} · ${device.batteryPct}%",
            style = TextStyle(
                color = palette.accentRed,
                fontFamily = monoFont,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
                fontFeatureSettings = "tnum",
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun TactileCircleButton(
    size: Dp,
    containerColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val motion = LocalMotionConfig.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !motion.isOff) 0.94f else 1f,
        animationSpec = if (motion.isOff) {
            snap()
        } else {
            tween(durationMillis = motion.scaledMs(110), easing = CalmSharpEasing)
        },
        label = "circle_press_scale",
    )

    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(containerColor)
            .border(0.75.dp, borderColor, CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun TactilePillButton(
    text: String,
    accentHighlight: Boolean = false,
    onClick: () -> Unit,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val monoFont = LocalMonoFontFamily.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !motion.isOff) 0.94f else 1f,
        animationSpec = if (motion.isOff) {
            snap()
        } else {
            tween(durationMillis = motion.scaledMs(110), easing = CalmSharpEasing)
        },
        label = "pill_press_scale",
    )
    val pillShape = RoundedCornerShape(999.dp)

    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(pillShape)
            .background(
                if (accentHighlight) palette.accentRed.copy(alpha = 0.14f) else palette.surfaceElevated.copy(alpha = 0.55f),
            )
            .border(
                width = 0.75.dp,
                color = if (accentHighlight) palette.accentRed.copy(alpha = 0.45f) else palette.border.copy(alpha = 0.40f),
                shape = pillShape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 9.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (accentHighlight) palette.accentRed else palette.textPrimary,
            fontFamily = monoFont,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            maxLines = 1,
        )
    }
}

@Composable
private fun VinylDiscCanvas(
    rotationDegProvider: () -> Float,
    progress: Float,
    accentColor: Color,
    trackColor: Color,
    strokeWidth: Dp,
    discInset: Dp,
    showTonearm: Boolean,
    grooveCount: Int,
    modifier: Modifier = Modifier,
) {
    val specularSweepBrush = remember {
        Brush.sweepGradient(
            0.00f to Color.Transparent,
            0.10f to Color.White.copy(alpha = 0.13f),
            0.20f to Color.Transparent,
            0.55f to Color.Transparent,
            0.64f to Color.White.copy(alpha = 0.10f),
            0.74f to Color.Transparent,
            1.00f to Color.Transparent,
        )
    }

    Canvas(modifier = modifier) {
        val ringStrokePx = strokeWidth.toPx()
        val ringInset = ringStrokePx / 2f
        val arcSize = Size(size.width - ringStrokePx, size.height - ringStrokePx)
        val arcTopLeft = Offset(ringInset, ringInset)

        // 360° circular progress track + active arc
        drawArc(
            color = trackColor,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcSize,
            style = Stroke(width = ringStrokePx, cap = StrokeCap.Round),
        )
        drawArc(
            color = accentColor,
            startAngle = -90f,
            sweepAngle = (360f * progress.coerceIn(0f, 1f)).coerceAtLeast(4f),
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcSize,
            style = Stroke(width = ringStrokePx, cap = StrokeCap.Round),
        )

        val discRadius = (size.minDimension / 2f - discInset.toPx()).coerceAtLeast(4f)

        // Spinning vinyl platter with concentric micro-grooves
        rotate(degrees = rotationDegProvider(), pivot = center) {
            drawCircle(
                color = Color(0xFF111115),
                radius = discRadius,
                center = center,
            )

            // Outer bevel rim
            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = discRadius - 0.5.dp.toPx(),
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )

            // Concentric micro-grooves
            for (i in 1..grooveCount) {
                val frac = 0.44f + (i.toFloat() / (grooveCount + 1)) * 0.48f
                val grooveAlpha = if (i % 2 == 0) 0.14f else 0.08f
                drawCircle(
                    color = Color.White.copy(alpha = grooveAlpha),
                    radius = discRadius * frac,
                    center = center,
                    style = Stroke(width = 0.75.dp.toPx()),
                )
            }

            // Center Nothing red label
            drawCircle(
                color = accentColor,
                radius = discRadius * 0.34f,
                center = center,
            )
            drawCircle(
                color = Color(0xFF111115).copy(alpha = 0.28f),
                radius = discRadius * 0.22f,
                center = center,
                style = Stroke(width = 0.9.dp.toPx()),
            )

            // Rotation reference notch on outer groove
            drawCircle(
                color = Color.White.copy(alpha = 0.65f),
                radius = (discRadius * 0.035f).coerceAtLeast(1.1.dp.toPx()),
                center = Offset(center.x + discRadius * 0.72f, center.y),
            )

            // Machined center spindle
            drawCircle(
                color = Color(0xFFF2F2F2),
                radius = (discRadius * 0.095f).coerceAtLeast(1.8.dp.toPx()),
                center = center,
            )
            drawCircle(
                color = Color(0xFF111115),
                radius = (discRadius * 0.035f).coerceAtLeast(0.8.dp.toPx()),
                center = center,
            )
        }

        // World-space diagonal specular light sweep across the vinyl grooves
        drawCircle(
            brush = specularSweepBrush,
            radius = discRadius,
            center = center,
        )

        // Sculpted rotating tonearm tick for expanded flagship stage
        if (showTonearm) {
            val pivot = Offset(center.x + discRadius * 0.86f, center.y - discRadius * 0.76f)
            val armAngleRad = ((126f + progress.coerceIn(0f, 1f) * 18f) * PI / 180.0)
            val armLen = discRadius * 0.66f
            val tip = Offset(
                x = pivot.x + (cos(armAngleRad) * armLen).toFloat(),
                y = pivot.y + (sin(armAngleRad) * armLen).toFloat(),
            )
            drawLine(
                color = Color(0xFFD8D8DC),
                start = pivot,
                end = tip,
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = Color(0xFF2B2B32),
                radius = 4.dp.toPx(),
                center = pivot,
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.75f),
                radius = 1.6.dp.toPx(),
                center = pivot,
            )
            drawCircle(
                color = accentColor,
                radius = 2.2.dp.toPx(),
                center = tip,
            )
        }
    }
}

@Composable
private fun DotMatrixEqualizerCanvas(
    phaseProvider: () -> Float,
    isPlaying: Boolean,
    peakColor: Color,
    bodyColor: Color,
    dimColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val phase = phaseProvider()
        val cols = 15
        val rows = 5
        val stepX = size.width / cols
        val stepY = size.height / rows
        val dotRadius = minOf(stepX, stepY) * 0.34f

        for (c in 0 until cols) {
            val norm = if (isPlaying) {
                val h1 = abs(sin(phase + c * 0.58f))
                val h2 = abs(sin(phase * 1.65f - c * 0.37f))
                (0.20f + 0.52f * h1 + 0.28f * h2).coerceIn(0.18f, 1f)
            } else {
                0.22f + 0.14f * ((c * 3) % 3)
            }
            val litRows = (norm * rows).roundToInt().coerceIn(1, rows)

            for (r in 0 until rows) {
                val rowFromBottom = rows - 1 - r
                val isLit = rowFromBottom < litRows
                val isPeakDot = isLit && rowFromBottom == litRows - 1 && litRows >= 3
                val color = when {
                    isPeakDot -> peakColor
                    isLit -> bodyColor.copy(alpha = 0.90f)
                    else -> dimColor
                }
                drawCircle(
                    color = color,
                    radius = if (isLit) dotRadius else dotRadius * 0.72f,
                    center = Offset((c + 0.5f) * stepX, (r + 0.5f) * stepY),
                )
            }
        }
    }
}

@Composable
private fun HardwareProgressBar(
    progress: Float,
    activeColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val clamped = progress.coerceIn(0f, 1f)
        val radius = CornerRadius(size.height / 2f, size.height / 2f)
        drawRoundRect(
            color = trackColor,
            topLeft = Offset.Zero,
            size = size,
            cornerRadius = radius,
        )
        drawRoundRect(
            color = activeColor,
            topLeft = Offset.Zero,
            size = Size(width = (size.width * clamped).coerceAtLeast(size.height), height = size.height),
            cornerRadius = radius,
        )
    }
}

@Composable
private fun PlayGlyph(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        // better-ui optical alignment: nudge play triangle slightly right toward its point
        val opticalNudgeX = size.width * 0.08f
        val path = Path().apply {
            moveTo(size.width * 0.20f + opticalNudgeX, size.height * 0.14f)
            lineTo(size.width * 0.86f + opticalNudgeX, size.height * 0.50f)
            lineTo(size.width * 0.20f + opticalNudgeX, size.height * 0.86f)
            close()
        }
        drawPath(path = path, color = color)
    }
}

@Composable
private fun PauseGlyph(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val barWidth = size.width * 0.24f
        val barHeight = size.height * 0.70f
        val top = (size.height - barHeight) / 2f
        val radius = CornerRadius(barWidth / 2f, barWidth / 2f)
        drawRoundRect(
            color = color,
            topLeft = Offset(size.width * 0.22f, top),
            size = Size(barWidth, barHeight),
            cornerRadius = radius,
        )
        drawRoundRect(
            color = color,
            topLeft = Offset(size.width * 0.54f, top),
            size = Size(barWidth, barHeight),
            cornerRadius = radius,
        )
    }
}

@Composable
private fun SkipGlyph(
    isNext: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val barWidth = size.width * 0.14f
        val barHeight = size.height * 0.68f
        val top = (size.height - barHeight) / 2f
        val radius = CornerRadius(barWidth / 2f, barWidth / 2f)

        if (isNext) {
            val tri = Path().apply {
                moveTo(size.width * 0.16f, size.height * 0.18f)
                lineTo(size.width * 0.68f, size.height * 0.50f)
                lineTo(size.width * 0.16f, size.height * 0.82f)
                close()
            }
            drawPath(path = tri, color = color)
            drawRoundRect(
                color = color,
                topLeft = Offset(size.width * 0.72f, top),
                size = Size(barWidth, barHeight),
                cornerRadius = radius,
            )
        } else {
            drawRoundRect(
                color = color,
                topLeft = Offset(size.width * 0.14f, top),
                size = Size(barWidth, barHeight),
                cornerRadius = radius,
            )
            val tri = Path().apply {
                moveTo(size.width * 0.84f, size.height * 0.18f)
                lineTo(size.width * 0.32f, size.height * 0.50f)
                lineTo(size.width * 0.84f, size.height * 0.82f)
                close()
            }
            drawPath(path = tri, color = color)
        }
    }
}

private fun formatMediaTime(ms: Long): String {
    val totalSeconds = (ms / 1_000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    val mStr = if (minutes < 10L) "0$minutes" else "$minutes"
    val sStr = if (seconds < 10L) "0$seconds" else "$seconds"
    return "$mStr:$sStr"
}

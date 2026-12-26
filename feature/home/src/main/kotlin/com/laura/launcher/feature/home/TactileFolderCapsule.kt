package com.laura.launcher.feature.home

import android.graphics.Rect
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.laura.launcher.core.data.model.AppEntry
import com.laura.launcher.core.data.model.AppFolder
import com.laura.launcher.core.designsystem.components.DotMatrixMonogramIcon
import com.laura.launcher.core.designsystem.theme.LocalBodyFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMonoFontFamily
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import kotlinx.coroutines.delay

private val FolderEnterEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val FolderExitEasing = CubicBezierEasing(0.7f, 0f, 0.84f, 0f)
private val OuterCapsuleShape = RoundedCornerShape(18.dp)
private val InnerTileShape = RoundedCornerShape(10.dp)
private val BadgePillShape = RoundedCornerShape(999.dp)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TactileFolderCapsule(
    folder: AppFolder,
    folderApps: List<AppEntry>,
    hasNotification: Boolean,
    expanded: Boolean,
    showHomeIcons: Boolean,
    showMonochromeIcons: Boolean,
    showDotMatrixIcons: Boolean,
    appTextScale: Float,
    iconCache: Map<String, ImageBitmap>,
    grayscaleFilter: ColorFilter,
    onToggleExpand: () -> Unit,
    onManageFolder: () -> Unit,
    onLaunchApp: (AppEntry, Rect?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current

    val borderColor by animateColorAsState(
        targetValue = if (expanded) palette.accentRed.copy(alpha = 0.7f) else palette.border,
        animationSpec = tween(durationMillis = 200, easing = FolderEnterEasing),
        label = "folderBorder",
    )
    val chevronRotationState = animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FolderEnterEasing),
        label = "folderChevron",
    )
    val specularBrush = remember(palette.isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (palette.isDark) 0.06f else 0.45f),
                Color.Transparent,
            ),
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(OuterCapsuleShape)
            .background(palette.surface)
            .background(specularBrush)
            .border(width = 1.dp, color = borderColor, shape = OuterCapsuleShape),
    ) {
        // Header row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = onToggleExpand,
                    onLongClick = onManageFolder,
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FolderDotMatrixGlyph(
                hasNotification = hasNotification,
                expanded = expanded,
            )

            Text(
                text = folder.name,
                color = palette.textPrimary,
                fontFamily = bodyFont,
                fontSize = (16f * appTextScale).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )

            Box(
                modifier = Modifier
                    .clip(BadgePillShape)
                    .background(palette.surfaceElevated)
                    .border(1.dp, palette.border, BadgePillShape)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(
                    text = "${folderApps.size} APPS",
                    color = palette.textSecondary,
                    style = TextStyle(
                        fontFamily = monoFont,
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp,
                        fontFeatureSettings = "tnum",
                    ),
                    maxLines = 1,
                )
            }

            Text(
                text = "▾",
                color = if (expanded) palette.accentRed else palette.textSecondary,
                fontFamily = monoFont,
                fontSize = 14.sp,
                modifier = Modifier
                    .padding(end = 2.dp)
                    .graphicsLayer {
                        rotationZ = chevronRotationState.value
                    },
            )
        }

        // Expanded concentric app grid tray
        AnimatedVisibility(
            visible = expanded && folderApps.isNotEmpty(),
            enter = expandVertically(
                animationSpec = tween(durationMillis = 240, easing = FolderEnterEasing),
            ) + fadeIn(
                animationSpec = tween(durationMillis = 200, easing = FolderEnterEasing),
            ),
            exit = shrinkVertically(
                animationSpec = tween(durationMillis = 180, easing = FolderExitEasing),
            ) + fadeOut(
                animationSpec = tween(durationMillis = 140, easing = FolderExitEasing),
            ),
        ) {
            val columns = if (folderApps.size >= 3) 3 else 2
            val rows = remember(folderApps, columns) { folderApps.chunked(columns) }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rows.forEachIndexed { rowIdx, rowApps ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowApps.forEachIndexed { colIdx, app ->
                            val itemIndex = rowIdx * columns + colIdx
                            FolderAppTile(
                                app = app,
                                index = itemIndex,
                                expanded = expanded,
                                showHomeIcons = showHomeIcons,
                                showMonochromeIcons = showMonochromeIcons,
                                showDotMatrixIcons = showDotMatrixIcons,
                                appTextScale = appTextScale,
                                iconBitmap = iconCache[app.packageName],
                                grayscaleFilter = grayscaleFilter,
                                onLaunchApp = onLaunchApp,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(columns - rowApps.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                // Footer action pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(BadgePillShape)
                            .background(palette.surfaceElevated)
                            .border(1.dp, palette.border, BadgePillShape)
                            .clickable(onClick = onManageFolder)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = "GESTIONAR",
                            color = palette.textSecondary,
                            fontFamily = monoFont,
                            fontSize = 10.sp,
                            letterSpacing = 1.2.sp,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FolderDotMatrixGlyph(
    hasNotification: Boolean,
    expanded: Boolean,
) {
    val palette = LocalNothingPalette.current
    val glyphShape = RoundedCornerShape(10.dp)

    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(glyphShape)
            .background(palette.surfaceElevated)
            .border(
                width = 1.dp,
                color = if (hasNotification || expanded) {
                    palette.accentRed.copy(alpha = 0.65f)
                } else {
                    palette.border
                },
                shape = glyphShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(16.dp)) {
            val radius = size.minDimension * 0.17f
            val step = size.minDimension * 0.28f
            val cx = size.width / 2f
            val cy = size.height / 2f

            val dotPositions = arrayOf(
                Offset(cx - step, cy - step),
                Offset(cx + step, cy - step),
                Offset(cx - step, cy + step),
                Offset(cx + step, cy + step),
            )
            dotPositions.forEachIndexed { idx, offset ->
                val isTopRight = idx == 1
                val dotColor = if (isTopRight && hasNotification) {
                    palette.accentRed
                } else {
                    palette.textPrimary
                }
                drawCircle(
                    color = dotColor,
                    radius = radius,
                    center = offset,
                )
            }
        }
    }
}

@Composable
private fun FolderAppTile(
    app: AppEntry,
    index: Int,
    expanded: Boolean,
    showHomeIcons: Boolean,
    showMonochromeIcons: Boolean,
    showDotMatrixIcons: Boolean,
    appTextScale: Float,
    iconBitmap: ImageBitmap?,
    grayscaleFilter: ColorFilter,
    onLaunchApp: (AppEntry, Rect?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    val slideOffsetPx = with(LocalDensity.current) { 10.dp.toPx() }

    val revealProgress = remember(app.packageName) { Animatable(0f) }
    val boundsRef = remember(app.packageName) { arrayOfNulls<Rect>(1) }

    LaunchedEffect(expanded) {
        if (expanded) {
            delay((index * 40L).coerceAtMost(320L))
            revealProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 220, easing = FolderEnterEasing),
            )
        } else {
            revealProgress.snapTo(0f)
        }
    }

    Column(
        modifier = modifier
            .graphicsLayer {
                val p = revealProgress.value
                alpha = p
                translationY = (1f - p) * slideOffsetPx
            }
            .onGloballyPositioned { coords ->
                if (coords.isAttached) {
                    boundsRef[0] = coords.boundsInWindow().toAndroidIntRect()
                }
            }
            .clip(InnerTileShape)
            .background(palette.surfaceElevated)
            .border(width = 1.dp, color = palette.border, shape = InnerTileShape)
            .clickable { onLaunchApp(app, boundsRef[0]) }
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (showHomeIcons) {
            if (showDotMatrixIcons) {
                DotMatrixMonogramIcon(
                    label = app.displayLabel,
                    size = 32.dp,
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(palette.surface)
                        .border(1.dp, palette.border, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (iconBitmap != null) {
                        Image(
                            bitmap = iconBitmap,
                            contentDescription = null,
                            colorFilter = if (showMonochromeIcons) grayscaleFilter else null,
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape),
                        )
                    } else {
                        Text(
                            text = app.displayLabel.take(1).uppercase(),
                            color = palette.textSecondary,
                            fontFamily = monoFont,
                            fontSize = 11.sp,
                        )
                    }
                }
            }
        }

        Text(
            text = app.displayLabel,
            color = palette.textPrimary,
            fontFamily = bodyFont,
            fontSize = (11.5f * appTextScale).sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

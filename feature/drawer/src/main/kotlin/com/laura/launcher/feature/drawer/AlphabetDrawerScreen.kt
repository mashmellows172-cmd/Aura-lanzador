package com.laura.launcher.feature.drawer

import android.content.pm.ShortcutInfo
import android.graphics.drawable.Drawable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.laura.launcher.core.data.model.AppEntry
import com.laura.launcher.core.designsystem.components.DotMatrixText
import com.laura.launcher.core.designsystem.theme.LocalMotionConfig
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import com.laura.launcher.core.designsystem.theme.SpaceGroteskFontFamily
import kotlinx.coroutines.launch
import kotlin.math.exp
import kotlin.math.roundToInt

private val ALPHABET = listOf('#') + ('A'..'Z').toList()

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AlphabetDrawerScreen(
    apps: List<AppEntry>,
    favoritePackages: Set<String>,
    leftHanded: Boolean,
    showMonochromeIcons: Boolean,
    getIcon: (String) -> Drawable?,
    getShortcuts: (AppEntry) -> List<ShortcutInfo>,
    onLaunchShortcut: (ShortcutInfo) -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onToggleFavorite: (AppEntry) -> Unit,
    onHideApp: (AppEntry) -> Unit,
    onAppInfo: (AppEntry) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val grayscaleFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    }

    var query by remember { mutableStateOf("") }
    var activeLetter by remember { mutableStateOf<Char?>(null) }
    var dragY by remember { mutableFloatStateOf(-1f) }
    var railHeightPx by remember { mutableIntStateOf(1) }

    val filtered = remember(apps, query) {
        if (query.isBlank()) apps
        else apps.filter { it.label.contains(query, ignoreCase = true) }
    }

    val letterIndexMap = remember(filtered) {
        buildMap {
            filtered.forEachIndexed { idx, entry ->
                putIfAbsent(entry.sortKey, idx)
            }
        }
    }

    fun selectLetterAt(yPx: Float) {
        val ratio = (yPx / railHeightPx.coerceAtLeast(1)).coerceIn(0f, 0.999f)
        val idx = (ratio * ALPHABET.size).toInt().coerceIn(0, ALPHABET.lastIndex)
        val letter = ALPHABET[idx]
        if (letter != activeLetter) {
            activeLetter = letter
            if (motion.hapticsEnabled) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            val targetIdx = letterIndexMap[letter]
                ?: filtered.indexOfFirst { it.sortKey >= letter }.takeIf { it >= 0 }
            if (targetIdx != null) {
                scope.launch { listState.scrollToItem(targetIdx) }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = if (leftHanded) 48.dp else 24.dp,
                    end = if (leftHanded) 24.dp else 48.dp,
                    top = 56.dp,
                    bottom = 24.dp,
                ),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DotMatrixText(
                    text = "TODAS LAS APPS",
                    dotSize = 2.2.dp,
                    dotGap = 1.1.dp,
                    charGap = 3.5.dp,
                )
                Text(
                    text = "${filtered.size} · CERRAR",
                    color = palette.textSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(palette.surfaceElevated)
                        .border(1.dp, palette.border, RoundedCornerShape(999.dp))
                        .pointerInput(Unit) { detectTapGestures { onBack() } }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(999.dp))
                    .background(palette.surface)
                    .border(1.dp, palette.border, RoundedCornerShape(999.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = "Buscar aplicación...",
                        color = palette.textSecondary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = palette.textPrimary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                    ),
                    cursorBrush = SolidColor(palette.accentRed),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
            ) {
                itemsIndexed(filtered, key = { _, app -> "${app.packageName}:${app.activityName}" }) { _, app ->
                    var menuOpen by remember { mutableStateOf(false) }
                    var shortcuts by remember { mutableStateOf<List<ShortcutInfo>>(emptyList()) }
                    val isFav = favoritePackages.contains(app.packageName)

                    val targetWavePx = remember(activeLetter, motion.waveIntensity) {
                        if (activeLetter == null || motion.waveIntensity <= 0.01f) 0
                        else {
                            val dist = kotlin.math.abs(app.sortKey - activeLetter!!)
                            val dp = 24f * motion.waveIntensity * exp(-(dist * dist) / 4.5f)
                            val sign = if (leftHanded) 1 else -1
                            with(density) { (sign * dp).dp.toPx().roundToInt() }
                        }
                    }
                    val waveOffset by animateIntOffsetAsState(
                        targetValue = IntOffset(targetWavePx, 0),
                        animationSpec = motion.springSpec(),
                        label = "wave_bulge",
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset { waveOffset }
                            .combinedClickable(
                                onClick = { onLaunchApp(app) },
                                onLongClick = {
                                    shortcuts = getShortcuts(app)
                                    menuOpen = true
                                },
                            )
                            .padding(vertical = 10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (showMonochromeIcons) {
                                val bmp = remember(app.packageName) {
                                    getIcon(app.packageName)?.toBitmap(64, 64)?.asImageBitmap()
                                }
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp,
                                        contentDescription = null,
                                        colorFilter = grayscaleFilter,
                                        modifier = Modifier.size(20.dp).clip(CircleShape),
                                    )
                                }
                            }
                            if (isFav) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(palette.accentRed),
                                )
                            }
                            Text(
                                text = app.label,
                                color = palette.textPrimary,
                                fontFamily = SpaceGroteskFontFamily,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Normal,
                            )
                        }

                        DropdownMenu(
                            expanded = menuOpen,
                            onDismissRequest = { menuOpen = false },
                        ) {
                            shortcuts.forEach { sc ->
                                val scLabel = sc.shortLabel?.toString() ?: sc.longLabel?.toString() ?: "Acceso directo"
                                DropdownMenuItem(
                                    text = { Text("↳ $scLabel") },
                                    onClick = {
                                        menuOpen = false
                                        onLaunchShortcut(sc)
                                    },
                                )
                            }
                            DropdownMenuItem(
                                text = { Text(if (isFav) "Quitar de favoritos" else "Añadir a favoritos") },
                                onClick = {
                                    menuOpen = false
                                    onToggleFavorite(app)
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Ocultar aplicación") },
                                onClick = {
                                    menuOpen = false
                                    onHideApp(app)
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Información de la app") },
                                onClick = {
                                    menuOpen = false
                                    onAppInfo(app)
                                },
                            )
                        }
                    }
                }
            }
        }

        // Edge A-Z Scroller
        Column(
            modifier = Modifier
                .align(if (leftHanded) Alignment.CenterStart else Alignment.CenterEnd)
                .fillMaxHeight(0.76f)
                .width(36.dp)
                .onSizeChanged { railHeightPx = it.height }
                .pointerInput(filtered) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            dragY = offset.y
                            selectLetterAt(offset.y)
                        },
                        onDrag = { change, _ ->
                            dragY = change.position.y
                            selectLetterAt(change.position.y)
                        },
                        onDragEnd = {
                            dragY = -1f
                            activeLetter = null
                        },
                        onDragCancel = {
                            dragY = -1f
                            activeLetter = null
                        },
                    )
                },
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ALPHABET.forEach { ch ->
                val isSelected = activeLetter == ch
                val hasApps = letterIndexMap.containsKey(ch)
                Text(
                    text = ch.toString(),
                    color = when {
                        isSelected -> palette.accentRed
                        hasApps -> palette.textPrimary
                        else -> palette.textSecondary.copy(alpha = 0.35f)
                    },
                    fontFamily = FontFamily.Monospace,
                    fontSize = if (isSelected) 13.sp else 9.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                )
            }
        }

        // Big Dot-Matrix Bubble on active drag
        AnimatedVisibility(
            visible = activeLetter != null,
            enter = fadeIn(motion.tweenSpec(90)),
            exit = fadeOut(motion.tweenSpec(120)),
            modifier = Modifier
                .align(if (leftHanded) Alignment.CenterStart else Alignment.CenterEnd)
                .padding(horizontal = 56.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.surfaceElevated)
                    .border(1.dp, palette.border, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center,
            ) {
                DotMatrixText(
                    text = activeLetter?.toString() ?: "",
                    dotSize = 4.2.dp,
                    dotGap = 1.6.dp,
                    color = palette.accentRed,
                )
            }
        }
    }
}

package com.laura.launcher.feature.home

import android.content.pm.ShortcutInfo
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.laura.launcher.core.data.model.AppEntry
import com.laura.launcher.core.data.model.AppFolder
import com.laura.launcher.core.designsystem.components.DotMatrixText
import com.laura.launcher.core.designsystem.theme.LocalBodyFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMonoFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMotionConfig
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import com.laura.launcher.feature.notifications.LauncherNotification
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun HomeDialogs(
    contextMenuTarget: Pair<AppEntry, Boolean>?,
    activeFolder: AppFolder?,
    folderPickApp: AppEntry?,
    renameTarget: AppEntry?,
    allApps: List<AppEntry>,
    folders: List<AppFolder>,
    notificationsByPackage: Map<String, List<LauncherNotification>>,
    getShortcuts: (AppEntry) -> List<ShortcutInfo>,
    onDismissContextMenu: () -> Unit,
    onStartReorderingFavorites: () -> Unit,
    onMoveFavorite: (String, Int) -> Unit,
    onToggleFavorite: (AppEntry) -> Unit,
    onRequestRename: (AppEntry) -> Unit,
    onRequestFolderPick: (AppEntry) -> Unit,
    onHideApp: (AppEntry) -> Unit,
    onAppInfo: (AppEntry) -> Unit,
    onCloseDrawer: () -> Unit,
    onLaunchShortcut: (ShortcutInfo) -> Unit,
    onDismissFolder: () -> Unit,
    onDeleteFolder: (String) -> Unit,
    onLaunchApp: (AppEntry, android.graphics.Rect?) -> Unit,
    onRemoveFromFolder: (String, String) -> Unit,
    onDismissFolderPick: () -> Unit,
    onAddToFolder: (String, String) -> Unit,
    onDismissRename: () -> Unit,
    onRenameApp: (AppEntry, String) -> Unit,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current

    contextMenuTarget?.let { (target, isFav) ->
        val shortcuts = remember(target.packageName) { getShortcuts(target) }
        val favReorderActions = if (isFav) {
            listOf(
                "Mover / Ordenar favoritos" to {
                    onDismissContextMenu()
                    onStartReorderingFavorites()
                },
                "Subir favorito ↑" to {
                    onDismissContextMenu()
                    onMoveFavorite(target.packageName, -1)
                },
                "Bajar favorito ↓" to {
                    onDismissContextMenu()
                    onMoveFavorite(target.packageName, 1)
                },
            )
        } else {
            emptyList()
        }
        val actions = favReorderActions + listOf(
            (if (isFav) "Quitar de favoritos" else "Añadir a favoritos") to {
                onDismissContextMenu()
                onToggleFavorite(target)
            },
            "Renombrar app" to {
                onDismissContextMenu()
                onRequestRename(target)
            },
            "Añadir a carpeta" to {
                onDismissContextMenu()
                onRequestFolderPick(target)
            },
            "Ocultar aplicación" to {
                onDismissContextMenu()
                onHideApp(target)
            },
            "Información de la app" to {
                onDismissContextMenu()
                onAppInfo(target)
            },
        )
        Dialog(onDismissRequest = onDismissContextMenu) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.surface)
                    .border(1.dp, palette.border, RoundedCornerShape(20.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DotMatrixText(
                    text = target.label.uppercase().take(14),
                    dotSize = 2.4.dp,
                    dotGap = 1.1.dp,
                    charGap = 3.5.dp,
                    color = palette.textPrimary,
                )
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 4.dp),
                    thickness = 1.dp,
                    color = palette.border,
                )
                if (shortcuts.isNotEmpty()) {
                    shortcuts.forEach { sc ->
                        val scLabel = sc.shortLabel?.toString() ?: sc.longLabel?.toString() ?: "Acceso directo"
                        ContextMenuActionRow(
                            label = "↳ $scLabel",
                            isSecondary = true,
                            onClick = {
                                onDismissContextMenu()
                                onCloseDrawer()
                                onLaunchShortcut(sc)
                            },
                        )
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 4.dp),
                        thickness = 1.dp,
                        color = palette.border,
                    )
                }
                actions.forEach { (label, onClick) ->
                    ContextMenuActionRow(
                        label = label,
                        onClick = onClick,
                    )
                }
            }
        }
    }

    activeFolder?.let { currentFolder ->
        val liveFolder = folders.firstOrNull { it.id == currentFolder.id } ?: currentFolder
        val folderApps = allApps.filter { liveFolder.packages.contains(it.packageName) }
        Dialog(onDismissRequest = onDismissFolder) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.surface)
                    .border(1.dp, palette.border, RoundedCornerShape(20.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DotMatrixText(
                        text = liveFolder.name.uppercase(),
                        dotSize = 2.4.dp,
                        dotGap = 1.1.dp,
                        charGap = 3.5.dp,
                        color = palette.textPrimary,
                    )
                    Text(
                        text = "ELIMINAR",
                        color = palette.accentRed,
                        fontFamily = monoFont,
                        fontSize = 10.sp,
                        modifier = Modifier.clickable {
                            onDeleteFolder(liveFolder.id)
                            onDismissFolder()
                        },
                    )
                }
                if (motion.folderStaggerUnfold && !motion.isOff) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        folderApps.chunked(2).forEachIndexed { rowIdx, pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                pair.forEachIndexed { colIdx, app ->
                                    val idx = rowIdx * 2 + colIdx
                                    val itemAlpha = remember(liveFolder.id, app.packageName) { Animatable(0f) }
                                    val itemShift = remember(liveFolder.id, app.packageName) { Animatable(18f) }
                                    LaunchedEffect(liveFolder.id, app.packageName) {
                                        delay(idx * 45L)
                                        launch { itemAlpha.animateTo(1f, motion.tweenSpec(200)) }
                                        launch { itemShift.animateTo(0f, motion.springSpec()) }
                                    }
                                    val hasNotif = notificationsByPackage[app.packageName].orEmpty().isNotEmpty()
                                    var tileBounds by remember { mutableStateOf<android.graphics.Rect?>(null) }
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .graphicsLayer {
                                                alpha = itemAlpha.value
                                                translationY = itemShift.value
                                            }
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(palette.surfaceElevated)
                                            .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                                            .onGloballyPositioned { coords ->
                                                tileBounds = coords.boundsInWindow().toAndroidIntRect()
                                            }
                                            .combinedClickable(
                                                onClick = {
                                                    onDismissFolder()
                                                    onLaunchApp(app, tileBounds)
                                                },
                                                onLongClick = {
                                                    onRemoveFromFolder(liveFolder.id, app.packageName)
                                                    if (folderApps.size <= 1) onDismissFolder()
                                                },
                                            )
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = app.label,
                                                color = palette.textPrimary,
                                                fontFamily = bodyFont,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f),
                                            )
                                            if (hasNotif) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(6.dp)
                                                        .clip(CircleShape)
                                                        .background(palette.accentRed),
                                                )
                                            }
                                        }
                                        Text(
                                            text = "MANTÉN PARA QUITAR",
                                            color = palette.textSecondary,
                                            fontFamily = monoFont,
                                            fontSize = 8.sp,
                                        )
                                    }
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                } else {
                    folderApps.forEach { app ->
                        val hasNotif = notificationsByPackage[app.packageName].orEmpty().isNotEmpty()
                        var rowBounds by remember { mutableStateOf<android.graphics.Rect?>(null) }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .onGloballyPositioned { coords ->
                                    rowBounds = coords.boundsInWindow().toAndroidIntRect()
                                }
                                .clickable {
                                    onDismissFolder()
                                    onLaunchApp(app, rowBounds)
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                if (hasNotif) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(palette.accentRed),
                                    )
                                }
                                Text(
                                    text = app.label,
                                    color = palette.textPrimary,
                                    fontFamily = bodyFont,
                                    fontSize = 19.sp,
                                )
                            }
                            Text(
                                text = "QUITAR",
                                color = palette.textSecondary,
                                fontFamily = monoFont,
                                fontSize = 9.sp,
                                modifier = Modifier.clickable {
                                    onRemoveFromFolder(liveFolder.id, app.packageName)
                                    if (folderApps.size <= 1) onDismissFolder()
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    folderPickApp?.let { targetApp ->
        var newFolderName by remember(targetApp.packageName) { mutableStateOf("") }
        Dialog(onDismissRequest = onDismissFolderPick) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.surface)
                    .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "AÑADIR A CARPETA · ${targetApp.label.uppercase()}",
                    color = palette.textSecondary,
                    fontFamily = monoFont,
                    fontSize = 10.sp,
                    letterSpacing = 1.2.sp,
                )
                folders.forEach { f ->
                    Text(
                        text = "↳ ${f.name} [${f.packages.size}]",
                        color = palette.textPrimary,
                        fontFamily = bodyFont,
                        fontSize = 16.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onAddToFolder(f.name, targetApp.packageName)
                                onDismissFolderPick()
                            }
                            .padding(vertical = 6.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.background)
                        .border(1.dp, palette.border, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    if (newFolderName.isEmpty()) {
                        Text(
                            text = "Nueva carpeta (ej. Bancos)...",
                            color = palette.textSecondary,
                            fontFamily = monoFont,
                            fontSize = 12.sp,
                        )
                    }
                    BasicTextField(
                        value = newFolderName,
                        onValueChange = { newFolderName = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = palette.textPrimary,
                            fontFamily = monoFont,
                            fontSize = 12.sp,
                        ),
                        cursorBrush = SolidColor(palette.accentRed),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Text(
                        text = "CREAR Y AÑADIR",
                        color = palette.accentRed,
                        fontFamily = monoFont,
                        fontSize = 11.sp,
                        modifier = Modifier
                            .clickable {
                                if (newFolderName.isNotBlank()) {
                                    onAddToFolder(newFolderName, targetApp.packageName)
                                    onDismissFolderPick()
                                }
                            }
                            .padding(6.dp),
                    )
                }
            }
        }
    }

    renameTarget?.let { target ->
        var renameInput by remember(target.packageName) { mutableStateOf(target.customLabel.ifBlank { target.label }) }
        Dialog(onDismissRequest = onDismissRename) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.surface)
                    .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "RENOMBRAR APP",
                    color = palette.textSecondary,
                    fontFamily = monoFont,
                    fontSize = 10.sp,
                    letterSpacing = 1.2.sp,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.background)
                        .border(1.dp, palette.border, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    BasicTextField(
                        value = renameInput,
                        onValueChange = { renameInput = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = palette.textPrimary,
                            fontFamily = bodyFont,
                            fontSize = 16.sp,
                        ),
                        cursorBrush = SolidColor(palette.accentRed),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (target.customLabel.isNotBlank()) {
                        Text(
                            text = "ORIGINAL",
                            color = palette.textSecondary,
                            fontFamily = monoFont,
                            fontSize = 10.sp,
                            letterSpacing = 1.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable {
                                    onRenameApp(target, "")
                                    onDismissRename()
                                }
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                        )
                    }
                    Text(
                        text = "CANCELAR",
                        color = palette.textSecondary,
                        fontFamily = monoFont,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .border(1.dp, palette.border, RoundedCornerShape(999.dp))
                            .clickable(onClick = onDismissRename)
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                    Text(
                        text = "GUARDAR",
                        color = palette.background,
                        fontFamily = monoFont,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(palette.textPrimary)
                            .clickable {
                                onRenameApp(target, renameInput.trim())
                                onDismissRename()
                            }
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                    )
                }
            }
        }
    }
}

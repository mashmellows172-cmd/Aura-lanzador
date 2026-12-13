package com.laura.launcher.feature.home

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.ContactsContract
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.laura.launcher.core.data.model.AppEntry
import com.laura.launcher.core.designsystem.components.DotMatrixText
import com.laura.launcher.core.designsystem.theme.LocalBodyFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMonoFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMotionConfig
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class ContactMatch(
    val name: String,
    val number: String,
)

private data class SystemCommandToggle(
    val id: String,
    val title: String,
    val subtitle: String,
    val keywords: List<String>,
    val tag: String = "SISTEMA",
)

private val SYSTEM_TOGGLES = listOf(
    SystemCommandToggle(
        id = "wifi",
        title = "Wi-Fi",
        subtitle = "Panel rápido de red inalámbrica",
        keywords = listOf("wifi", "wi-fi", "red", "internet"),
    ),
    SystemCommandToggle(
        id = "bluetooth",
        title = "Bluetooth",
        subtitle = "Dispositivos y audio vinculados",
        keywords = listOf("bluetooth", "bt", "audifonos", "auriculares", "reloj"),
    ),
    SystemCommandToggle(
        id = "volume",
        title = "Sonido y Volumen",
        subtitle = "Control multimedia y timbre",
        keywords = listOf("volumen", "sonido", "audio", "silencio"),
    ),
    SystemCommandToggle(
        id = "airplane",
        title = "Modo Avión / Red",
        subtitle = "Conectividad y datos móviles",
        keywords = listOf("avion", "avión", "datos", "5g", "red"),
    ),
    SystemCommandToggle(
        id = "settings",
        title = "Ajustes de Aura",
        subtitle = "Pieles, fuentes, A–Z y widgets",
        keywords = listOf("ajustes", "config", "tema", "aura", "fuente"),
        tag = "AURA",
    ),
)

/**
 * Propuesta 4: Swipe-to-Search universal command overlay with instant math evaluation,
 * system quick toggles, and 144 Hz pre-cached app filtering.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun UniversalSearchOverlay(
    allApps: List<AppEntry>,
    iconCache: Map<String, ImageBitmap>,
    showMonochromeIcons: Boolean,
    grayscaleFilter: ColorFilter,
    onLaunchApp: (AppEntry) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAiWithPrompt: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val motion = LocalMotionConfig.current
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val haptics = LocalHapticFeedback.current

    var query by remember { mutableStateOf("") }
    var copiedMath by remember { mutableStateOf(false) }
    var hasContactsPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var matchedContacts by remember { mutableStateOf<List<ContactMatch>>(emptyList()) }
    val requestContactsPerm = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasContactsPerm = granted
    }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    LaunchedEffect(query, hasContactsPerm) {
        val trimmed = query.trim()
        matchedContacts = if (!hasContactsPerm || trimmed.length < 2) {
            emptyList()
        } else {
            withContext(Dispatchers.IO) { queryContacts(context, trimmed) }
        }
    }

    val mathResult = remember(query) { evaluateMathOrNull(query) }

    val matchedToggles = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            SYSTEM_TOGGLES.take(3)
        } else {
            SYSTEM_TOGGLES.filter { t ->
                t.title.lowercase().contains(q) ||
                    t.subtitle.lowercase().contains(q) ||
                    t.keywords.any { it.contains(q) || q.contains(it) }
            }.take(4)
        }
    }

    val matchedApps = remember(allApps, query) {
        val q = query.trim()
        if (q.isEmpty()) {
            emptyList()
        } else {
            val starts = allApps.filter { it.label.startsWith(q, ignoreCase = true) }
            val contains = allApps.filter {
                !it.label.startsWith(q, ignoreCase = true) && it.label.contains(q, ignoreCase = true)
            }
            (starts + contains).take(6)
        }
    }

    fun executeToggle(toggle: SystemCommandToggle) {
        if (motion.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onClose()
        when (toggle.id) {
            "settings" -> onOpenSettings()
            "wifi" -> launchSystemPanelOrSettings(
                context = context,
                panelAction = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) Settings.Panel.ACTION_WIFI else null,
                fallbackAction = Settings.ACTION_WIFI_SETTINGS,
            )
            "volume" -> launchSystemPanelOrSettings(
                context = context,
                panelAction = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) Settings.Panel.ACTION_VOLUME else null,
                fallbackAction = Settings.ACTION_SOUND_SETTINGS,
            )
            "bluetooth" -> launchSystemPanelOrSettings(
                context = context,
                panelAction = null,
                fallbackAction = Settings.ACTION_BLUETOOTH_SETTINGS,
            )
            "airplane" -> launchSystemPanelOrSettings(
                context = context,
                panelAction = null,
                fallbackAction = Settings.ACTION_AIRPLANE_MODE_SETTINGS,
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background.copy(alpha = 0.72f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose,
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(palette.surface.copy(alpha = 0.96f))
                .border(1.dp, palette.border, RoundedCornerShape(24.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DotMatrixText(
                    text = "BUSQUEDA RAPIDA",
                    dotSize = 2.4.dp,
                    dotGap = 1.1.dp,
                    charGap = 3.5.dp,
                    color = palette.textPrimary,
                )
                Text(
                    text = "ESC",
                    color = palette.textSecondary,
                    fontFamily = monoFont,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(palette.surfaceElevated)
                        .border(1.dp, palette.border, RoundedCornerShape(999.dp))
                        .clickable { onClose() }
                        .padding(horizontal = 11.dp, vertical = 5.dp),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Search input capsule
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.background)
                    .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = "App, cálculo (144*2) o toggle (wifi)...",
                            color = palette.textSecondary,
                            fontFamily = monoFont,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = {
                            query = it
                            copiedMath = false
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                matchedApps.firstOrNull()?.let { app ->
                                    onLaunchApp(app)
                                    onClose()
                                } ?: matchedToggles.firstOrNull()?.let { toggle ->
                                    executeToggle(toggle)
                                }
                            },
                        ),
                        textStyle = TextStyle(
                            color = palette.textPrimary,
                            fontFamily = monoFont,
                            fontSize = 13.sp,
                        ),
                        cursorBrush = SolidColor(palette.accentRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester),
                    )
                }
                if (query.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "✕",
                        color = palette.textSecondary,
                        fontFamily = monoFont,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable {
                                query = ""
                                copiedMath = false
                            }
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }

            // Quick suggestion pills when empty
            if (query.isEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf("144*2", "wifi", "bt", "ajustes").forEach { chip ->
                        Text(
                            text = chip,
                            color = palette.textSecondary,
                            fontFamily = monoFont,
                            fontSize = 10.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(palette.surfaceElevated)
                                .border(1.dp, palette.border, RoundedCornerShape(999.dp))
                                .clickable { query = chip }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }

            // Real-time math evaluator result
            if (mathResult != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.surfaceElevated)
                        .border(1.dp, palette.accentRed, RoundedCornerShape(14.dp))
                        .clickable {
                            clipboard.setText(AnnotatedString(mathResult))
                            copiedMath = true
                            if (motion.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "= $mathResult",
                        color = palette.textPrimary,
                        fontFamily = monoFont,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (copiedMath) "COPIADO" else "COPIAR",
                        color = palette.accentRed,
                        fontFamily = monoFont,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                items(matchedApps, key = { "app_${it.packageName}" }) { app ->
                    val bmp = iconCache[app.packageName]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.surfaceElevated)
                            .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                            .clickable {
                                onLaunchApp(app)
                                onClose()
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp,
                                    contentDescription = app.label,
                                    colorFilter = if (showMonochromeIcons) grayscaleFilter else null,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(palette.surface)
                                        .border(1.dp, palette.border, RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = app.label.take(1).uppercase(),
                                        color = palette.textPrimary,
                                        fontFamily = monoFont,
                                        fontSize = 11.sp,
                                    )
                                }
                            }
                            Text(
                                text = app.label,
                                color = palette.textPrimary,
                                fontFamily = bodyFont,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = "APP",
                            color = palette.accentRed,
                            fontFamily = monoFont,
                            fontSize = 9.sp,
                            letterSpacing = 1.sp,
                        )
                    }
                }

                items(matchedContacts, key = { "contact_${it.name}_${it.number}" }) { contact ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.surfaceElevated)
                            .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                            .clickable {
                                if (motion.hapticsEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                onClose()
                                runCatching {
                                    context.startActivity(
                                        Intent(
                                            Intent.ACTION_DIAL,
                                            Uri.parse("tel:${Uri.encode(contact.number)}"),
                                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                    )
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = contact.name,
                                color = palette.textPrimary,
                                fontFamily = bodyFont,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = contact.number,
                                color = palette.textSecondary,
                                fontFamily = monoFont,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "CONTACTO",
                            color = palette.accentRed,
                            fontFamily = monoFont,
                            fontSize = 9.sp,
                            letterSpacing = 1.sp,
                        )
                    }
                }

                if (!hasContactsPerm && query.trim().length >= 2 && matchedApps.isEmpty()) {
                    item(key = "perm_contacts") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.surfaceElevated)
                                .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                                .clickable {
                                    requestContactsPerm.launch(Manifest.permission.READ_CONTACTS)
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Buscar en contactos del teléfono",
                                color = palette.textSecondary,
                                fontFamily = bodyFont,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "PERMITIR CONTACTOS",
                                color = palette.accentRed,
                                fontFamily = monoFont,
                                fontSize = 9.sp,
                                letterSpacing = 1.sp,
                            )
                        }
                    }
                }

                items(matchedToggles, key = { "sys_${it.id}" }) { toggle ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.surfaceElevated)
                            .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                            .clickable { executeToggle(toggle) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = toggle.title,
                                color = palette.textPrimary,
                                fontFamily = bodyFont,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = toggle.subtitle,
                                color = palette.textSecondary,
                                fontFamily = bodyFont,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = toggle.tag,
                            color = palette.accentRed,
                            fontFamily = monoFont,
                            fontSize = 9.sp,
                            letterSpacing = 1.sp,
                        )
                    }
                }
            }

            if (query.isNotBlank() && mathResult == null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "BUSCAR EN WEB",
                        color = palette.textSecondary,
                        fontFamily = monoFont,
                        fontSize = 10.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(palette.surfaceElevated)
                            .border(1.dp, palette.border, RoundedCornerShape(999.dp))
                            .clickable {
                                val q = query
                                onClose()
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_WEB_SEARCH)
                                            .putExtra("query", q)
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                    )
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                    Text(
                        text = "PREGUNTAR A IA",
                        color = palette.accentRed,
                        fontFamily = monoFont,
                        fontSize = 10.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(palette.surfaceElevated)
                            .border(1.dp, palette.border, RoundedCornerShape(999.dp))
                            .clickable {
                                val q = query
                                onClose()
                                onOpenAiWithPrompt(q)
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

private fun queryContacts(
    context: Context,
    query: String,
): List<ContactMatch> = runCatching {
    val results = mutableListOf<ContactMatch>()
    val seenNames = HashSet<String>()
    val projection = arrayOf(
        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
        ContactsContract.CommonDataKinds.Phone.NUMBER,
    )
    context.contentResolver.query(
        ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
        projection,
        "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ?",
        arrayOf("%$query%"),
        "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC",
    )?.use { cursor ->
        val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
        val numIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
        if (nameIdx < 0 || numIdx < 0) return@use
        while (cursor.moveToNext() && results.size < 3) {
            val name = cursor.getString(nameIdx)?.trim().orEmpty()
            val number = cursor.getString(numIdx)?.trim().orEmpty()
            if (name.isNotEmpty() && number.isNotEmpty() && seenNames.add(name.lowercase())) {
                results.add(ContactMatch(name = name, number = number))
            }
        }
    }
    results
}.getOrDefault(emptyList())

private fun launchSystemPanelOrSettings(
    context: Context,
    panelAction: String?,
    fallbackAction: String,
) {
    val launchedPanel = panelAction != null && runCatching {
        context.startActivity(
            Intent(panelAction).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }.isSuccess
    if (!launchedPanel) {
        runCatching {
            context.startActivity(
                Intent(fallbackAction).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }
}

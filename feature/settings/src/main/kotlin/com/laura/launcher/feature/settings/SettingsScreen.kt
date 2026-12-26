package com.laura.launcher.feature.settings

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.laura.launcher.core.data.model.LauncherPreferences
import com.laura.launcher.core.designsystem.components.DotMatrixText
import com.laura.launcher.core.designsystem.motion.MotionConfig
import com.laura.launcher.core.designsystem.motion.MotionPreset
import com.laura.launcher.core.designsystem.motion.WaveAnimationStyle
import com.laura.launcher.core.designsystem.theme.LauncherFontPack
import com.laura.launcher.core.designsystem.theme.LocalBodyFontFamily
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import com.laura.launcher.core.designsystem.theme.NothingSkin
import com.laura.launcher.core.designsystem.theme.ThemeMode
import kotlin.math.exp

private val CalmSharpEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

private enum class SettingsPage(
    val title: String,
    val subtitle: String,
    val tag: String,
    val keywords: String,
) {
    HUB(
        title = "AJUSTES",
        subtitle = "Aura Lanzador // Nothing OS",
        tag = "HUB",
        keywords = "",
    ),
    APARIENCIA(
        title = "APARIENCIA Y TEMAS",
        subtitle = "Tema, 13 pieles y 5 tipografías",
        tag = "01",
        keywords = "tema claro oscuro automatico piel pieles skin color tipografia fuente letra font nothing",
    ),
    OLED_CONTRASTE(
        title = "MOTOR CONTRASTE OLED",
        subtitle = "Viñeta adaptativa, 3 modos y máscara",
        tag = "02",
        keywords = "oled poled contraste vineta viñeta mascara nocturna proteccion chroma brillo modo",
    ),
    INICIO(
        title = "PANTALLA DE INICIO",
        subtitle = "Pastilla Dock, iconos, tamaños y widgets",
        tag = "03",
        keywords = "inicio dock pastilla glyph cmf monolith widget widgets icono iconos monocromo dot matrix texto reloj tamano tamaño escala",
    ),
    MOTION(
        title = "MOVIMIENTO Y 144 HZ",
        subtitle = "Ondas A–Z, curvas, ripple y bordes Glyph",
        tag = "04",
        keywords = "motion movimiento animacion onda ondas az 144 hz velocidad rapidez intensidad curva fisica haptica vibracion ripple dot grid atmosferico carpeta glyph bordes",
    ),
    GESTOS(
        title = "GESTOS Y ERGONOMÍA",
        subtitle = "Swipes, doble toque, riel A–Z y zurdo",
        tag = "05",
        keywords = "gesto gestos deslizar swipe abajo arriba doble toque riel az postura zurdo diestro ergonomia linterna mantener pulsado",
    ),
    IA_DATOS(
        title = "IA, NOTIF Y RESPALDO",
        subtitle = "Permisos, Gemini API y copia JSON",
        tag = "06",
        keywords = "ia gemini deepseek api clave modelo chat notificacion notificaciones temporales permisos respaldo backup json exportar importar portapapeles",
    ),
}

private val HubCategories = listOf(
    SettingsPage.APARIENCIA,
    SettingsPage.OLED_CONTRASTE,
    SettingsPage.INICIO,
    SettingsPage.MOTION,
    SettingsPage.GESTOS,
    SettingsPage.IA_DATOS,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    prefs: LauncherPreferences,
    motionConfig: MotionConfig,
    notificationsConnected: Boolean,
    hasGeminiKey: Boolean,
    onSelectTheme: (ThemeMode) -> Unit,
    onSelectSkin: (NothingSkin) -> Unit,
    onSelectFontPack: (LauncherFontPack) -> Unit,
    onUpdateMotion: (MotionConfig) -> Unit,
    onSelectWaveStyle: (WaveAnimationStyle) -> Unit,
    onToggleGlyphEdges: (Boolean) -> Unit,
    onToggleLeftHanded: (Boolean) -> Unit,
    onToggleTempApps: (Boolean) -> Unit,
    onToggleDrawerIcons: (Boolean) -> Unit,
    onToggleHomeIcons: (Boolean) -> Unit = {},
    onToggleWidgetIcons: (Boolean) -> Unit = {},
    onUpdateAppTextScale: (Float) -> Unit = {},
    onUpdateClockScale: (Float) -> Unit = {},
    onToggleMonochromeIcons: (Boolean) -> Unit,
    onToggleDotMatrixIcons: (Boolean) -> Unit = {},
    onSelectDockPillStyle: (String) -> Unit = {},
    cmfDockEnabled: Boolean = true,
    cmfSplitEnabled: Boolean = true,
    onToggleCmfDock: (Boolean) -> Unit = {},
    onToggleCmfSplit: (Boolean) -> Unit = {},
    onResetCmfWidgets: () -> Unit = {},
    onUpdateGestures: (swipeDown: String, swipeUp: String, doubleTap: String) -> Unit,
    onToggleTorchHoldOnly: (Boolean) -> Unit = {},
    onToggleOledNightGuard: (Boolean) -> Unit = {},
    onUpdateAzRailPosture: (Float, Int) -> Unit = { _, _ -> },
    onSaveGeminiKey: (String) -> Unit,
    onSelectGeminiModel: (String) -> Unit,
    onExportBackup: () -> String = { "" },
    onImportBackup: (String) -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var activePage by remember { mutableStateOf(SettingsPage.HUB) }
    var searchQuery by remember { mutableStateOf("") }
    var apiKeyInput by remember { mutableStateOf("") }
    var backupStatus by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = activePage != SettingsPage.HUB) {
        activePage = SettingsPage.HUB
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 48.dp, bottom = 24.dp),
    ) {
        // Unified Top Bar
        SettingsTopBar(
            activePage = activePage,
            onBackToHome = onBack,
            onBackToHub = { activePage = SettingsPage.HUB },
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Animated Hub <-> Sub-pages
        AnimatedContent(
            targetState = activePage,
            transitionSpec = {
                val enteringSubPage = targetState != SettingsPage.HUB
                val enterSlide = slideInHorizontally(
                    animationSpec = tween(durationMillis = 240, easing = CalmSharpEasing),
                    initialOffsetX = { fullWidth -> if (enteringSubPage) fullWidth / 6 else -fullWidth / 10 },
                )
                val exitSlide = slideOutHorizontally(
                    animationSpec = tween(durationMillis = 180, easing = CalmSharpEasing),
                    targetOffsetX = { fullWidth -> if (enteringSubPage) -fullWidth / 10 else fullWidth / 6 },
                )
                (enterSlide + fadeIn(tween(220, easing = CalmSharpEasing))) togetherWith
                    (exitSlide + fadeOut(tween(160, easing = CalmSharpEasing)))
            },
            label = "settingsPageTransition",
            modifier = Modifier.weight(1f),
        ) { page ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                when (page) {
                    SettingsPage.HUB -> {
                        SettingsHubContent(
                            prefs = prefs,
                            motionConfig = motionConfig,
                            notificationsConnected = notificationsConnected,
                            hasGeminiKey = hasGeminiKey,
                            searchQuery = searchQuery,
                            onSearchQueryChange = { searchQuery = it },
                            onOpenPage = { activePage = it },
                        )
                    }

                    SettingsPage.APARIENCIA -> {
                        LiveLauncherPreviewCard(
                            prefs = prefs,
                            motionConfig = motionConfig,
                            showMotionMeta = false,
                        )

                        SectionCard(title = "TEMA (CLARO / OSCURO / AUTOMÁTICO)") {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                ThemeMode.entries.forEach { mode ->
                                    ChipButton(
                                        label = mode.label,
                                        selected = prefs.themeModeName == mode.name,
                                        onClick = { onSelectTheme(mode) },
                                    )
                                }
                            }
                        }

                        SectionCard(title = "PIELES VISUALES NOTHING (${NothingSkin.entries.size})") {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                NothingSkin.entries.forEach { skin ->
                                    ChipButton(
                                        label = skin.label,
                                        selected = prefs.skinName == skin.name,
                                        onClick = { onSelectSkin(skin) },
                                    )
                                }
                            }
                        }

                        SectionCard(title = "TIPOGRAFÍA (${LauncherFontPack.entries.size})") {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                LauncherFontPack.entries.forEach { pack ->
                                    ChipButton(
                                        label = pack.label,
                                        selected = prefs.fontPackName == pack.name,
                                        onClick = { onSelectFontPack(pack) },
                                    )
                                }
                            }
                        }
                    }

                    SettingsPage.OLED_CONTRASTE -> {
                        OledContrastSettingsPage(
                            motionConfig = motionConfig,
                            oledNightGuardEnabled = prefs.oledNightGuardEnabled,
                            onUpdateMotion = onUpdateMotion,
                            onToggleOledNightGuard = onToggleOledNightGuard,
                        )
                    }

                    SettingsPage.INICIO -> {
                        SectionCard(title = "PASTILLA DE ACCESOS RÁPIDOS (DOCK)") {
                            val dockBodyFont = LocalBodyFontFamily.current
                            Text(
                                text = "Elige el diseño hardware Nothing Phone para la pastilla inferior (IA · Linterna · Calculadora).",
                                color = palette.textSecondary,
                                fontFamily = dockBodyFont,
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            val dockStyles = listOf(
                                Triple("GLYPH_CAPSULE", "GLYPH CAPSULE", "Cristal mecanizado Nothing Phone 3 · 3 teclas empotradas"),
                                Triple("CMF_DIAL_ISLAND", "CMF DIAL ISLAND", "Gatillo central 12-LED + ecualizador IA + visor LCD"),
                                Triple("MONOLITH_HUD", "MONOLITH HUD", "Monolito OLED editorial + barra dot-matrix 24 puntos"),
                            )
                            dockStyles.forEach { (id, title, desc) ->
                                val selected = prefs.dockPillStyleName == id
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (selected) palette.accentRed.copy(alpha = 0.14f) else palette.surfaceElevated)
                                        .border(
                                            width = 1.dp,
                                            color = if (selected) palette.accentRed else palette.border,
                                            shape = RoundedCornerShape(12.dp),
                                        )
                                        .clickable { onSelectDockPillStyle(id) }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = title,
                                            color = if (selected) palette.accentRed else palette.textPrimary,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.8.sp,
                                        )
                                        Text(
                                            text = desc,
                                            color = palette.textSecondary,
                                            fontFamily = dockBodyFont,
                                            fontSize = 11.sp,
                                            lineHeight = 14.sp,
                                        )
                                    }
                                    if (selected) {
                                        Text(
                                            text = "ACTIVO",
                                            color = palette.accentRed,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp,
                                        )
                                    }
                                }
                            }
                        }

                        SectionCard(title = "ICONOS Y TAMAÑOS (TEXTOS Y RELOJ)") {
                            ToggleRow("Iconos en pantalla principal", prefs.showHomeIcons, onToggleHomeIcons)
                            ToggleRow("Iconos en lista A–Z", prefs.showDrawerIcons, onToggleDrawerIcons)
                            ToggleRow("Iconos en widgets (Clima / Batería)", prefs.showWidgetIcons, onToggleWidgetIcons)
                            ToggleRow("Iconos en blanco y negro", prefs.showMonochromeIcons, onToggleMonochromeIcons)
                            ToggleRow("Iconos monograma Dot-Matrix (5×5)", prefs.showDotMatrixIcons, onToggleDotMatrixIcons)
                            Spacer(modifier = Modifier.height(6.dp))
                            SliderRow(
                                label = "Tamaño de textos (${(prefs.appTextScale * 100).toInt()}%)",
                                value = prefs.appTextScale,
                                range = 0.80f..1.35f,
                                onValueChange = onUpdateAppTextScale,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                ChipButton(
                                    label = "PEQUEÑO",
                                    selected = prefs.appTextScale <= 0.88f,
                                    onClick = { onUpdateAppTextScale(0.85f) },
                                )
                                ChipButton(
                                    label = "NORMAL",
                                    selected = prefs.appTextScale in 0.89f..1.10f,
                                    onClick = { onUpdateAppTextScale(1.0f) },
                                )
                                ChipButton(
                                    label = "GRANDE",
                                    selected = prefs.appTextScale >= 1.11f,
                                    onClick = { onUpdateAppTextScale(1.22f) },
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            SliderRow(
                                label = "Tamaño del reloj (${(prefs.clockScale * 100).toInt()}%)",
                                value = prefs.clockScale,
                                range = 0.75f..1.30f,
                                onValueChange = onUpdateClockScale,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                ChipButton(
                                    label = "PEQ",
                                    selected = prefs.clockScale <= 0.85f,
                                    onClick = { onUpdateClockScale(0.80f) },
                                )
                                ChipButton(
                                    label = "MED",
                                    selected = prefs.clockScale in 0.86f..1.09f,
                                    onClick = { onUpdateClockScale(1.0f) },
                                )
                                ChipButton(
                                    label = "GDE",
                                    selected = prefs.clockScale >= 1.10f,
                                    onClick = { onUpdateClockScale(1.20f) },
                                )
                            }
                        }

                        SectionCard(title = "WIDGETS CMF (MANTÉN PULSADO PARA EDITAR)") {
                            ToggleRow("Propuesta A: Dock Telemetría CMF", cmfDockEnabled, onToggleCmfDock)
                            ToggleRow("Propuesta B: Tarjetas Cinéticas CMF", cmfSplitEnabled, onToggleCmfSplit)
                            Spacer(modifier = Modifier.height(8.dp))
                            ChipButton(
                                label = "RESTABLECER WIDGETS CMF",
                                selected = !cmfDockEnabled || !cmfSplitEnabled,
                                onClick = onResetCmfWidgets,
                            )
                        }
                    }

                    SettingsPage.MOTION -> {
                        LiveLauncherPreviewCard(
                            prefs = prefs,
                            motionConfig = motionConfig,
                            showMotionMeta = true,
                        )

                        SectionCard(title = "ESTILO DE ANIMACIÓN A–Z (${WaveAnimationStyle.entries.size})") {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                WaveAnimationStyle.entries.forEach { style ->
                                    ChipButton(
                                        label = style.label,
                                        selected = motionConfig.waveStyle == style,
                                        onClick = { onSelectWaveStyle(style) },
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            SliderRow(
                                label = "Rapidez de animación (${String.format("%.1fx", motionConfig.speedScale)})",
                                value = motionConfig.speedScale,
                                range = 0.5f..2.0f,
                                onValueChange = { onUpdateMotion(motionConfig.copy(speedScale = it)) },
                            )
                            SliderRow(
                                label = "Intensidad de onda A–Z (${String.format("%.1fx", motionConfig.waveIntensity)})",
                                value = motionConfig.waveIntensity,
                                range = 0f..1.6f,
                                onValueChange = { onUpdateMotion(motionConfig.copy(waveIntensity = it)) },
                            )
                        }

                        SectionCard(title = "PERFIL DE FÍSICA Y HARDWARE") {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                MotionPreset.entries.forEach { preset ->
                                    ChipButton(
                                        label = preset.label,
                                        selected = motionConfig.preset == preset,
                                        onClick = { onUpdateMotion(MotionConfig.fromPreset(preset)) },
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            ToggleRow("Vibración háptica", motionConfig.hapticsEnabled) {
                                onUpdateMotion(motionConfig.copy(hapticsEnabled = it))
                            }
                            ToggleRow("Fijar 144 Hz en Edge 50 Ultra", motionConfig.lock144Hz) {
                                onUpdateMotion(motionConfig.copy(lock144Hz = it))
                            }
                            ToggleRow("Onda táctil en fondo Dot-Grid (Opc.)", motionConfig.dotGridRippleEnabled) {
                                onUpdateMotion(motionConfig.copy(dotGridRippleEnabled = it))
                            }
                            ToggleRow("Fondo Dot-Grid atmosférico (Clima/Hora)", motionConfig.atmosphericDotGridEnabled) {
                                onUpdateMotion(motionConfig.copy(atmosphericDotGridEnabled = it))
                            }
                            ToggleRow("Onda Dot-Matrix al abrir apps", motionConfig.launchRippleEnabled) {
                                onUpdateMotion(motionConfig.copy(launchRippleEnabled = it))
                            }
                            ToggleRow("Despliegue escalonado de carpetas (Opc.)", motionConfig.folderStaggerUnfold) {
                                onUpdateMotion(motionConfig.copy(folderStaggerUnfold = it))
                            }
                            ToggleRow("Bordes Glyph Visuales (pOLED)", prefs.glyphEdgesEnabled, onToggleGlyphEdges)
                        }
                    }

                    SettingsPage.GESTOS -> {
                        SectionCard(title = "GESTOS EN EL INICIO") {
                            GestureRow(
                                label = "Deslizar abajo",
                                options = listOf("NOTIFICACIONES", "BUSQUEDA", "GEMINI", "NADA"),
                                selected = prefs.swipeDownAction,
                                onSelect = { onUpdateGestures(it, prefs.swipeUpAction, prefs.doubleTapAction) },
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            GestureRow(
                                label = "Deslizar arriba",
                                options = listOf("GEMINI", "BUSQUEDA", "AJUSTES", "NADA"),
                                selected = prefs.swipeUpAction,
                                onSelect = { onUpdateGestures(prefs.swipeDownAction, it, prefs.doubleTapAction) },
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            GestureRow(
                                label = "Doble toque",
                                options = listOf("AJUSTES", "GEMINI", "BUSQUEDA", "NADA"),
                                selected = prefs.doubleTapAction,
                                onSelect = { onUpdateGestures(prefs.swipeDownAction, prefs.swipeUpAction, it) },
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            ToggleRow(
                                "Linterna solo al mantener pulsado",
                                prefs.torchHoldOnly,
                                onToggleTorchHoldOnly,
                            )
                        }

                        SectionCard(title = "ERGONOMÍA Y RIEL A–Z") {
                            ToggleRow("Índice A–Z para zurdos", prefs.leftHandedScroller, onToggleLeftHanded)
                            Spacer(modifier = Modifier.height(8.dp))
                            AzRailPostureVisualEditor(
                                heightFraction = prefs.azRailHeightFraction,
                                bottomOffsetDp = prefs.azRailBottomOffsetDp,
                                leftHanded = prefs.leftHandedScroller,
                                onUpdate = onUpdateAzRailPosture,
                            )
                        }
                    }

                    SettingsPage.IA_DATOS -> {
                        SectionCard(title = "NOTIFICACIONES Y PERMISOS") {
                            ToggleRow("Apps temporales con notificación", prefs.showTempNotificationApps, onToggleTempApps)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = if (notificationsConnected) "Acceso: CONECTADO" else "Acceso: PENDIENTE",
                                    color = if (notificationsConnected) palette.textPrimary else palette.accentRed,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                )
                                ChipButton(
                                    label = "PERMISOS",
                                    selected = false,
                                    onClick = {
                                        context.startActivity(
                                            Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                        )
                                    },
                                )
                            }
                        }

                        SectionCard(title = "GEMINI IA DIRECTO") {
                            Text(
                                text = if (hasGeminiKey) {
                                    "Clave guardada (cifrada) · Chat integrado activo"
                                } else {
                                    "Sin clave: al tocar Gemini se abre la app oficial gratis. Pega una clave gratuita de AI Studio para chat integrado."
                                },
                                color = palette.textSecondary,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(palette.background)
                                        .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                ) {
                                    if (apiKeyInput.isEmpty()) {
                                        Text(
                                            text = "Pega tu clave de API de Gemini...",
                                            color = palette.textSecondary,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 12.sp,
                                        )
                                    }
                                    BasicTextField(
                                        value = apiKeyInput,
                                        onValueChange = { apiKeyInput = it },
                                        singleLine = true,
                                        textStyle = TextStyle(
                                            color = palette.textPrimary,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 12.sp,
                                        ),
                                        cursorBrush = SolidColor(palette.accentRed),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                ChipButton(
                                    label = "GUARDAR",
                                    selected = apiKeyInput.isNotBlank(),
                                    onClick = {
                                        if (apiKeyInput.isNotBlank()) {
                                            onSaveGeminiKey(apiKeyInput)
                                            apiKeyInput = ""
                                        }
                                    },
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                listOf(
                                    "gemini-3.8-flash",
                                    "gemini-2.5-flash",
                                    "deepseek-chat",
                                    "deepseek-reasoner",
                                ).forEach { m ->
                                    ChipButton(
                                        label = m,
                                        selected = prefs.geminiModel == m,
                                        onClick = { onSelectGeminiModel(m) },
                                    )
                                }
                            }
                        }

                        SectionCard(title = "RESPALDO JSON") {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                ChipButton(
                                    label = "COPIAR RESPALDO",
                                    selected = false,
                                    onClick = {
                                        val json = onExportBackup()
                                        if (json.isNotBlank()) {
                                            clipboard.setText(AnnotatedString(json))
                                            backupStatus = "Respaldo JSON copiado al portapapeles."
                                        } else {
                                            backupStatus = "No hay datos para exportar."
                                        }
                                    },
                                )
                                ChipButton(
                                    label = "IMPORTAR DEL PORTAPAPELES",
                                    selected = false,
                                    onClick = {
                                        val text = clipboard.getText()?.text?.trim().orEmpty()
                                        if (text.isNotBlank()) {
                                            onImportBackup(text)
                                            backupStatus = "Respaldo enviado para importar."
                                        } else {
                                            backupStatus = "Portapapeles vacío."
                                        }
                                    },
                                )
                            }
                            backupStatus?.let { status ->
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = status,
                                    color = palette.textSecondary,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SettingsTopBar(
    activePage: SettingsPage,
    onBackToHome: () -> Unit,
    onBackToHub: () -> Unit,
) {
    val palette = LocalNothingPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (activePage == SettingsPage.HUB) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                DotMatrixText(text = "AJUSTES", dotSize = 2.4.dp, dotGap = 1.2.dp, charGap = 4.dp)
                Text(
                    text = activePage.subtitle.uppercase(),
                    color = palette.textSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    letterSpacing = 1.2.sp,
                )
            }
            Text(
                text = "← INICIO",
                color = palette.textSecondary,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(palette.surface)
                    .border(1.dp, palette.border, RoundedCornerShape(999.dp))
                    .clickable { onBackToHome() }
                    .padding(start = 12.dp, end = 14.dp, top = 7.dp, bottom = 7.dp),
            )
        } else {
            Text(
                text = "← AJUSTES",
                color = palette.textPrimary,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(palette.surface)
                    .border(1.dp, palette.border, RoundedCornerShape(999.dp))
                    .clickable { onBackToHub() }
                    .padding(start = 12.dp, end = 14.dp, top = 7.dp, bottom = 7.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = activePage.tag,
                    color = palette.accentRed,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = activePage.title,
                    color = palette.textPrimary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SettingsHubContent(
    prefs: LauncherPreferences,
    motionConfig: MotionConfig,
    notificationsConnected: Boolean,
    hasGeminiKey: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onOpenPage: (SettingsPage) -> Unit,
) {
    val palette = LocalNothingPalette.current
    val normalizedQuery = remember(searchQuery) { searchQuery.trim().lowercase() }
    val filteredPages = remember(normalizedQuery) {
        if (normalizedQuery.isEmpty()) {
            HubCategories
        } else {
            HubCategories.filter { page ->
                page.title.lowercase().contains(normalizedQuery) ||
                    page.subtitle.lowercase().contains(normalizedQuery) ||
                    page.keywords.contains(normalizedQuery)
            }
        }
    }

    // Compact rounded pill search bar
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(999.dp))
            .background(palette.surface)
            .border(1.dp, palette.border, RoundedCornerShape(999.dp))
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (normalizedQuery.isNotEmpty()) palette.accentRed else palette.textSecondary),
        )
        Box(modifier = Modifier.weight(1f)) {
            if (searchQuery.isEmpty()) {
                Text(
                    text = "Buscar ajuste (ej. reloj, oled, dock)...",
                    color = palette.textSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            BasicTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = palette.textPrimary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                ),
                cursorBrush = SolidColor(palette.accentRed),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (searchQuery.isNotEmpty()) {
            Text(
                text = "×",
                color = palette.textSecondary,
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onSearchQueryChange("") }
                    .padding(horizontal = 4.dp),
            )
        }
    }

    if (filteredPages.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(palette.surface)
                .border(1.dp, palette.border, RoundedCornerShape(20.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "SIN RESULTADOS PARA «$searchQuery»",
                color = palette.textSecondary,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                letterSpacing = 0.8.sp,
            )
            ChipButton(
                label = "LIMPIAR BÚSQUEDA",
                selected = false,
                onClick = { onSearchQueryChange("") },
            )
        }
    } else {
        val themeLabel = remember(prefs.themeModeName) {
            ThemeMode.entries.firstOrNull { it.name == prefs.themeModeName }?.label ?: prefs.themeModeName
        }
        val skinLabel = remember(prefs.skinName) {
            NothingSkin.entries.firstOrNull { it.name == prefs.skinName }?.label ?: prefs.skinName
        }
        val fontLabel = remember(prefs.fontPackName) {
            LauncherFontPack.entries.firstOrNull { it.name == prefs.fontPackName }?.label ?: prefs.fontPackName
        }

        filteredPages.forEach { page ->
            val liveSummary = when (page) {
                SettingsPage.APARIENCIA -> "$themeLabel · $skinLabel · $fontLabel"
                SettingsPage.OLED_CONTRASTE -> "${motionConfig.oledChromaMood} · ${(motionConfig.oledVignetteIntensity * 100).toInt()}%"
                SettingsPage.INICIO -> "${prefs.dockPillStyleName} · Texto ${(prefs.appTextScale * 100).toInt()}%"
                SettingsPage.MOTION -> "${motionConfig.preset.name} · ${if (motionConfig.lock144Hz) "144 HZ" else "AUTO"}"
                SettingsPage.GESTOS -> "${if (prefs.leftHandedScroller) "ZURDO" else "DIESTRO"} · Riel ${(prefs.azRailHeightFraction * 100).toInt()}%"
                SettingsPage.IA_DATOS -> "${if (notificationsConnected) "NOTIF OK" else "NOTIF PEND."} · ${if (hasGeminiKey) "API OK" else "APP IA"}"
                SettingsPage.HUB -> page.subtitle
            }
            HubCategoryCard(
                page = page,
                liveSummary = liveSummary,
                onClick = { onOpenPage(page) },
            )
        }
    }
}

@Composable
private fun HubCategoryCard(
    page: SettingsPage,
    liveSummary: String,
    onClick: () -> Unit,
) {
    val palette = LocalNothingPalette.current
    val bodyFont = LocalBodyFontFamily.current
    val sheenColor = palette.textPrimary.copy(alpha = 0.14f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.surface)
            .border(1.dp, palette.border, RoundedCornerShape(20.dp))
            .drawWithContent {
                drawContent()
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, sheenColor, Color.Transparent),
                    ),
                    start = Offset(20.dp.toPx(), 1.dp.toPx()),
                    end = Offset(size.width - 20.dp.toPx(), 1.dp.toPx()),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Numeric mono badge (01..06)
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(palette.background)
                .border(1.dp, palette.border, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = page.tag,
                color = palette.accentRed,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = page.title,
                color = palette.textPrimary,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = page.subtitle,
                color = palette.textSecondary,
                fontFamily = bodyFont,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = liveSummary,
                color = palette.accentRed,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                letterSpacing = 0.4.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Text(
            text = "›",
            color = palette.textSecondary,
            fontFamily = FontFamily.Monospace,
            fontSize = 20.sp,
            modifier = Modifier.padding(end = 2.dp),
        )
    }
}

@Composable
private fun AzRailPostureVisualEditor(
    heightFraction: Float,
    bottomOffsetDp: Int,
    leftHanded: Boolean,
    onUpdate: (Float, Int) -> Unit,
) {
    val palette = LocalNothingPalette.current
    val previewHeight = 164.dp
    val railBarHeight = (previewHeight * heightFraction.coerceIn(0.38f, 0.84f))
    val bottomPad = (bottomOffsetDp / 750f * 164f).dp.coerceIn(10.dp, 56.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.background)
            .border(1.dp, palette.border, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "POSTURA VISUAL DEL RIEL A–Z",
                color = palette.textPrimary,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                letterSpacing = 1.sp,
            )
            Text(
                text = "${(heightFraction * 100).toInt()}% · ${bottomOffsetDp}dp",
                color = palette.accentRed,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .height(previewHeight)
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.surface)
                    .border(1.dp, palette.border, RoundedCornerShape(18.dp))
                    .padding(6.dp),
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .width(34.dp)
                            .height(10.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(palette.textPrimary.copy(alpha = 0.7f)),
                    )
                    repeat(3) {
                        Box(
                            modifier = Modifier
                                .width(46.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(palette.textSecondary.copy(alpha = 0.25f)),
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(palette.surfaceElevated),
                )
                Column(
                    modifier = Modifier
                        .align(if (leftHanded) Alignment.BottomStart else Alignment.BottomEnd)
                        .padding(bottom = bottomPad)
                        .width(12.dp)
                        .height(railBarHeight.coerceAtMost(previewHeight - bottomPad - 10.dp))
                        .clip(RoundedCornerShape(99.dp))
                        .background(palette.accentRed.copy(alpha = 0.22f))
                        .border(1.dp, palette.accentRed, RoundedCornerShape(99.dp))
                        .padding(vertical = 3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    listOf("A", "G", "M", "S", "Z").forEach { ltr ->
                        Text(
                            text = ltr,
                            color = palette.textPrimary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 6.sp,
                            lineHeight = 6.sp,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "PRESETS RÁPIDOS",
                    color = palette.textSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    letterSpacing = 0.8.sp,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ChipButton(
                        label = "CORTO",
                        selected = heightFraction <= 0.48f,
                        onClick = { onUpdate(0.44f, 92) },
                    )
                    ChipButton(
                        label = "MEDIO",
                        selected = heightFraction in 0.49f..0.68f && bottomOffsetDp < 130,
                        onClick = { onUpdate(0.62f, 92) },
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ChipButton(
                        label = "LARGO",
                        selected = heightFraction >= 0.72f,
                        onClick = { onUpdate(0.78f, 84) },
                    )
                    ChipButton(
                        label = "ALTO",
                        selected = bottomOffsetDp >= 140,
                        onClick = { onUpdate(0.54f, 155) },
                    )
                }
            }
        }

        SliderRow(
            label = "Altura del riel (${(heightFraction * 100).toInt()}%)",
            value = heightFraction,
            range = 0.38f..0.84f,
            onValueChange = { onUpdate(it, bottomOffsetDp) },
        )
        SliderRow(
            label = "Altura desde abajo (${bottomOffsetDp} dp)",
            value = bottomOffsetDp.toFloat(),
            range = 64f..220f,
            onValueChange = { onUpdate(heightFraction, it.toInt()) },
        )
    }
}

@Composable
private fun LiveLauncherPreviewCard(
    prefs: LauncherPreferences,
    motionConfig: MotionConfig,
    showMotionMeta: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val bodyFont = LocalBodyFontFamily.current
    val fontPackLabel = remember(prefs.fontPackName) {
        LauncherFontPack.entries.firstOrNull { it.name == prefs.fontPackName }?.label ?: "Nothing OS"
    }
    val density = LocalDensity.current

    val infiniteTransition = rememberInfiniteTransition(label = "settingsWavePreview")
    val waveProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = (2600 / motionConfig.speedScale.coerceIn(0.5f, 2f)).toInt(),
                easing = LinearEasing,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "wavePos",
    )

    val demoApps = remember { listOf("Cámara", "Mensajes", "WhatsApp") }
    val metroAccent = Color(0xFF00A8E8)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.background)
            .border(1.dp, palette.border, RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(palette.accentRed),
                )
                Text(
                    text = "VISTA PREVIA EN VIVO",
                    color = palette.textSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    letterSpacing = 1.2.sp,
                )
            }
            Text(
                text = if (showMotionMeta) {
                    "${motionConfig.waveStyle.label.uppercase()} · ${String.format("%.1fx", motionConfig.speedScale)} · ${String.format("%.1fx", motionConfig.waveIntensity)}"
                } else {
                    "${prefs.skinName} · $fontPackLabel"
                },
                color = palette.accentRed,
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                DotMatrixText(text = "14:40", dotSize = 2.0.dp, dotGap = 1.0.dp, charGap = 3.dp)
                Spacer(modifier = Modifier.height(2.dp))
                demoApps.forEachIndexed { idx, name ->
                    val dist = (idx - waveProgress)
                    val falloff = if (motionConfig.isOff) 0f else exp(-(dist * dist) / 0.55f)
                    val isFocused = falloff > 0.72f
                    val shiftPx = with(density) {
                        when (motionConfig.waveStyle) {
                            WaveAnimationStyle.TYPEWRITER_SNAP -> if (isFocused) 12.dp.toPx() else 0f
                            WaveAnimationStyle.GLYPH_INVERSION -> if (isFocused) 8.dp.toPx() else 0f
                            WaveAnimationStyle.OSCILLOSCOPE_WAVE -> 18.dp.toPx() * falloff
                            WaveAnimationStyle.HARDWARE_BRACKETS -> 0f
                            WaveAnimationStyle.NIAGARA_SILK -> 18.dp.toPx() * falloff
                            WaveAnimationStyle.NOTHING_DOT_MATRIX -> 14.dp.toPx() * falloff
                            WaveAnimationStyle.WINDOWS_METRO -> 15.dp.toPx() * falloff
                            WaveAnimationStyle.MINIMAL_HORIZON -> 0f
                            WaveAnimationStyle.GLYPH_SNAP -> if (isFocused) 14.dp.toPx() else 0f
                            WaveAnimationStyle.KINETIC_LENS_3D -> 18.dp.toPx() * falloff
                            WaveAnimationStyle.PULSE_RIBBON -> 8.dp.toPx() * falloff
                            WaveAnimationStyle.LASER_TETHER -> 12.dp.toPx() * falloff
                            WaveAnimationStyle.ACCORDION_PUSH -> if (isFocused) 6.dp.toPx() else 0f
                            WaveAnimationStyle.DIAL_ARC -> 20.dp.toPx() * falloff
                            WaveAnimationStyle.LED_SPOTLIGHT -> 10.dp.toPx() * falloff
                            WaveAnimationStyle.INERTIA_TILT_3D -> 14.dp.toPx() * falloff
                        }
                    } * motionConfig.waveIntensity.coerceIn(0f, 1.6f)

                    val rowBorder = when {
                        isFocused && motionConfig.waveStyle == WaveAnimationStyle.WINDOWS_METRO -> metroAccent
                        isFocused && (motionConfig.waveStyle == WaveAnimationStyle.NOTHING_DOT_MATRIX ||
                            motionConfig.waveStyle == WaveAnimationStyle.GLYPH_SNAP ||
                            motionConfig.waveStyle == WaveAnimationStyle.GLYPH_INVERSION ||
                            motionConfig.waveStyle == WaveAnimationStyle.PULSE_RIBBON ||
                            motionConfig.waveStyle == WaveAnimationStyle.LASER_TETHER ||
                            motionConfig.waveStyle == WaveAnimationStyle.ACCORDION_PUSH ||
                            motionConfig.waveStyle == WaveAnimationStyle.DIAL_ARC ||
                            motionConfig.waveStyle == WaveAnimationStyle.LED_SPOTLIGHT ||
                            motionConfig.waveStyle == WaveAnimationStyle.INERTIA_TILT_3D) -> palette.accentRed
                        else -> Color.Transparent
                    }
                    val rowBg = when {
                        isFocused && motionConfig.waveStyle == WaveAnimationStyle.GLYPH_INVERSION -> palette.invertedSurface
                        isFocused && motionConfig.waveStyle == WaveAnimationStyle.WINDOWS_METRO -> metroAccent.copy(alpha = 0.14f)
                        isFocused && (motionConfig.waveStyle == WaveAnimationStyle.NOTHING_DOT_MATRIX ||
                            motionConfig.waveStyle == WaveAnimationStyle.LASER_TETHER ||
                            motionConfig.waveStyle == WaveAnimationStyle.INERTIA_TILT_3D) -> palette.accentRed.copy(alpha = 0.12f)
                        isFocused && (motionConfig.waveStyle == WaveAnimationStyle.GLYPH_SNAP ||
                            motionConfig.waveStyle == WaveAnimationStyle.ACCORDION_PUSH ||
                            motionConfig.waveStyle == WaveAnimationStyle.LED_SPOTLIGHT) -> palette.surfaceElevated
                        else -> Color.Transparent
                    }

                    Row(
                        modifier = Modifier
                            .graphicsLayer {
                                transformOrigin = TransformOrigin(0f, 0.5f)
                                translationX = shiftPx
                                if (motionConfig.waveStyle == WaveAnimationStyle.ACCORDION_PUSH) {
                                    translationY = with(density) {
                                        (if (dist < 0f) -4.dp.toPx() else if (dist > 0f) 4.dp.toPx() else 0f) * (1f - falloff)
                                    } * motionConfig.waveIntensity.coerceIn(0f, 1.6f)
                                }
                                val s = when (motionConfig.waveStyle) {
                                    WaveAnimationStyle.MINIMAL_HORIZON -> 0.94f + 0.20f * falloff
                                    WaveAnimationStyle.KINETIC_LENS_3D -> 0.92f + 0.22f * falloff
                                    WaveAnimationStyle.HARDWARE_BRACKETS -> 0.95f + 0.14f * falloff
                                    WaveAnimationStyle.LED_SPOTLIGHT -> 0.94f + 0.16f * falloff
                                    else -> 0.96f + 0.14f * falloff
                                }
                                scaleX = s
                                scaleY = s
                                if (motionConfig.waveStyle == WaveAnimationStyle.WINDOWS_METRO) {
                                    cameraDistance = 12f * density.density
                                    rotationY = -12f * (1f - falloff)
                                } else if (motionConfig.waveStyle == WaveAnimationStyle.KINETIC_LENS_3D) {
                                    cameraDistance = 12f * density.density
                                    rotationX = (-dist * 10f).coerceIn(-16f, 16f)
                                } else if (motionConfig.waveStyle == WaveAnimationStyle.INERTIA_TILT_3D) {
                                    cameraDistance = 12f * density.density
                                    rotationX = (-dist * 8f).coerceIn(-14f, 14f)
                                    rotationY = if (isFocused) -8f else 0f
                                } else if (motionConfig.waveStyle == WaveAnimationStyle.OSCILLOSCOPE_WAVE) {
                                    rotationZ = (-dist * 3.5f).coerceIn(-5f, 5f) * motionConfig.waveIntensity.coerceIn(0f, 1.4f)
                                }
                                alpha = if (motionConfig.isOff) {
                                    1f
                                } else if (motionConfig.waveStyle == WaveAnimationStyle.LED_SPOTLIGHT) {
                                    0.28f + 0.72f * falloff
                                } else {
                                    0.45f + 0.55f * falloff
                                }
                            }
                            .clip(RoundedCornerShape(8.dp))
                            .background(rowBg)
                            .border(1.dp, rowBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isFocused && motionConfig.waveStyle == WaveAnimationStyle.WINDOWS_METRO) metroAccent
                                    else if (isFocused) palette.accentRed
                                    else palette.textSecondary,
                                ),
                        )
                        val displayName = when {
                            isFocused && motionConfig.waveStyle == WaveAnimationStyle.TYPEWRITER_SNAP -> "${name}_"
                            isFocused && motionConfig.waveStyle == WaveAnimationStyle.HARDWARE_BRACKETS -> "[ $name ]"
                            isFocused && motionConfig.waveStyle == WaveAnimationStyle.ACCORDION_PUSH -> "$name · ABRIR →"
                            isFocused && motionConfig.waveStyle == WaveAnimationStyle.LASER_TETHER -> "── $name"
                            else -> name
                        }
                        Text(
                            text = displayName,
                            color = if (isFocused && motionConfig.waveStyle == WaveAnimationStyle.GLYPH_INVERSION) {
                                palette.invertedOnSurface
                            } else {
                                palette.textPrimary
                            },
                            fontFamily = bodyFont,
                            fontSize = 13.sp,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                listOf("A", "C", "M", "W", "Z").forEachIndexed { idx, letter ->
                    val active = idx == (waveProgress.toInt() + 1).coerceIn(0, 4)
                    Text(
                        text = letter,
                        color = if (active) palette.accentRed else palette.textSecondary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GestureRow(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    val palette = LocalNothingPalette.current
    Column {
        Text(
            text = label,
            color = palette.textPrimary,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
        )
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            options.forEach { opt ->
                ChipButton(
                    label = opt,
                    selected = selected == opt,
                    onClick = { onSelect(opt) },
                )
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    val palette = LocalNothingPalette.current
    val sheenColor = palette.textPrimary.copy(alpha = 0.12f)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.surface)
            .border(1.dp, palette.border, RoundedCornerShape(20.dp))
            .drawWithContent {
                drawContent()
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, sheenColor, Color.Transparent),
                    ),
                    start = Offset(20.dp.toPx(), 1.dp.toPx()),
                    end = Offset(size.width - 20.dp.toPx(), 1.dp.toPx()),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            .padding(16.dp),
    ) {
        Text(
            text = title,
            color = palette.textSecondary,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            letterSpacing = 1.2.sp,
        )
        Spacer(modifier = Modifier.height(12.dp))
        content()
    }
}

@Composable
private fun ChipButton(label: String, selected: Boolean, onClick: () -> Unit) {
    val palette = LocalNothingPalette.current
    Text(
        text = label,
        color = if (selected) palette.background else palette.textPrimary,
        fontFamily = FontFamily.Monospace,
        fontSize = 11.sp,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) palette.textPrimary else palette.background)
            .border(1.dp, if (selected) palette.textPrimary else palette.border, RoundedCornerShape(999.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp),
    )
}

@Composable
private fun SliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    val palette = LocalNothingPalette.current
    Column {
        Text(
            text = label,
            color = palette.textPrimary,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = palette.accentRed,
                activeTrackColor = palette.accentRed,
                inactiveTrackColor = palette.border,
            ),
        )
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val palette = LocalNothingPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, color = palette.textPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.background,
                checkedTrackColor = palette.accentRed,
            ),
        )
    }
}

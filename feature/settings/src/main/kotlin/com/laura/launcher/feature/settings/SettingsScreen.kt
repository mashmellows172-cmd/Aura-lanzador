package com.laura.launcher.feature.settings

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.laura.launcher.core.data.model.AppEntry
import com.laura.launcher.core.data.model.DockSlotSpec
import com.laura.launcher.core.data.model.LauncherPreferences
import com.laura.launcher.core.designsystem.components.DotMatrixText
import com.laura.launcher.core.designsystem.motion.MotionConfig
import com.laura.launcher.core.designsystem.motion.MotionPreset
import com.laura.launcher.core.designsystem.motion.WaveAnimationStyle
import com.laura.launcher.core.designsystem.theme.ClaudeTerracotta
import com.laura.launcher.core.designsystem.theme.CmfSignalOrange
import com.laura.launcher.core.designsystem.theme.LauncherExperience
import com.laura.launcher.core.designsystem.theme.LauncherFontPack
import com.laura.launcher.core.designsystem.theme.LocalBodyFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMonoFontFamily
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import com.laura.launcher.core.designsystem.theme.NothingRed
import com.laura.launcher.core.designsystem.theme.NothingSkin
import com.laura.launcher.core.designsystem.theme.ThemeMode
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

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
        subtitle = "4 arquitecturas completas, ${NothingSkin.entries.size} pieles y ${LauncherFontPack.entries.size} fuentes",
        tag = "01",
        keywords = "arquitectura arquitecturas experiencia estilo completo ios liquid glass cmf teenage engineering braun pure matrix claude anthropic editorial atelier papiro terracota clasico tema claro oscuro automatico piel pieles skin color tipografia fuente letra font nothing",
    ),
    OLED_CONTRASTE(
        title = "MOTOR CONTRASTE OLED",
        subtitle = "Viñeta adaptativa, 3 modos y máscara",
        tag = "02",
        keywords = "oled poled contraste vineta viñeta mascara nocturna proteccion chroma brillo modo",
    ),
    INICIO(
        title = "PANTALLA DE INICIO",
        subtitle = "Pastilla Dock, iconos, widgets y ocultas",
        tag = "03",
        keywords = "inicio dock pastilla pildora píldora slots camara cámara telefono teléfono glyph cmf monolith widget widgets bento clima energia icono iconos monocromo dot matrix texto reloj tamano tamaño escala ocultas oculta esconder mostrar restaurar",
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
        subtitle = "IA activa, permisos, Gemini API y JSON",
        tag = "06",
        keywords = "ia claude chatgpt gemini deepseek perplexity copilot aura dock api clave modelo chat notificacion notificaciones temporales permisos respaldo backup json exportar importar portapapeles",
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
    selectedExperience: LauncherExperience = LauncherExperience.fromName(prefs.experienceName),
    onSelectExperience: (LauncherExperience) -> Unit = {},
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
    kineticAccordionEnabled: Boolean = true,
    cmfDockEnabled: Boolean = true,
    cmfSplitEnabled: Boolean = true,
    onToggleKineticAccordion: (Boolean) -> Unit = {},
    onToggleCmfDock: (Boolean) -> Unit = {},
    onToggleCmfSplit: (Boolean) -> Unit = {},
    onResetCmfWidgets: () -> Unit = {},
    hiddenApps: List<AppEntry> = emptyList(),
    onUnhideApp: (String) -> Unit = {},
    onUpdateGestures: (swipeDown: String, swipeUp: String, doubleTap: String) -> Unit,
    onToggleTorchHoldOnly: (Boolean) -> Unit = {},
    onToggleOledNightGuard: (Boolean) -> Unit = {},
    onUpdateAzRailPosture: (Float, Int) -> Unit = { _, _ -> },
    onSelectAiProvider: (String) -> Unit = {},
    dockSlots: List<DockSlotSpec> = listOf(DockSlotSpec("AI"), DockSlotSpec("TORCH"), DockSlotSpec("CALC")),
    onSetDockSlot: (Int, DockSlotSpec) -> Unit = { _, _ -> },
    onMoveDockSlot: (Int, Int) -> Unit = { _, _ -> },
    onResetDockSlots: () -> Unit = {},
    allApps: List<AppEntry> = emptyList(),
    onSaveGeminiKey: (String) -> Unit,
    onClearGeminiKey: () -> Unit = {},
    onSelectGeminiModel: (String) -> Unit,
    onExportBackup: () -> String = { "" },
    onImportBackup: (String, (Boolean) -> Unit) -> Unit = { _, onResult -> onResult(false) },
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val monoFont = LocalMonoFontFamily.current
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
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(top = 12.dp, bottom = 12.dp),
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
                            selectedExperience = selectedExperience,
                            onSelectExperience = onSelectExperience,
                            searchQuery = searchQuery,
                            onSearchQueryChange = { searchQuery = it },
                            onOpenPage = { activePage = it },
                        )
                    }

                    SettingsPage.APARIENCIA -> {
                        CompleteExperienceShowcaseSection(
                            selectedExperience = selectedExperience,
                            onSelectExperience = onSelectExperience,
                        )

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
                            val activeFontPack = remember(prefs.fontPackName) {
                                when (prefs.fontPackName) {
                                    "CLEAN_SANS" -> LauncherFontPack.SAN_FRANCISCO
                                    "TECH_MONO" -> LauncherFontPack.SPACE_GROTESK
                                    else -> LauncherFontPack.entries.firstOrNull { it.name == prefs.fontPackName }
                                        ?: LauncherFontPack.NOTHING_OS
                                }
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                LauncherFontPack.entries.forEach { pack ->
                                    ChipButton(
                                        label = pack.label,
                                        selected = activeFontPack == pack,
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
                                            fontFamily = monoFont,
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
                                            fontFamily = monoFont,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp,
                                        )
                                    }
                                }
                            }
                        }

                        DockSlotsConfiguratorSection(
                            dockSlots = dockSlots,
                            allApps = allApps,
                            onSetDockSlot = onSetDockSlot,
                            onMoveDockSlot = onMoveDockSlot,
                            onResetDockSlots = onResetDockSlots,
                        )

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

                        SectionCard(title = "WIDGETS DEL INICIO (MANTÉN PULSADO PARA EDITAR)") {
                            ToggleRow("Bento Clima y Energía", kineticAccordionEnabled, onToggleKineticAccordion)
                            ToggleRow("Dock Telemetría CMF", cmfDockEnabled, onToggleCmfDock)
                            ToggleRow("Tarjetas Cinéticas CMF", cmfSplitEnabled, onToggleCmfSplit)
                            Spacer(modifier = Modifier.height(8.dp))
                            ChipButton(
                                label = "RESTABLECER WIDGETS",
                                selected = !kineticAccordionEnabled || !cmfDockEnabled || !cmfSplitEnabled,
                                onClick = onResetCmfWidgets,
                            )
                        }

                        SectionCard(title = "APPS OCULTAS (${hiddenApps.size})") {
                            if (hiddenApps.isEmpty()) {
                                Text(
                                    text = "No hay apps ocultas. Mantén pulsada una app en la lista A–Z para ocultarla.",
                                    color = palette.textSecondary,
                                    fontFamily = LocalBodyFontFamily.current,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    hiddenApps.forEach { app ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(palette.background)
                                                .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = app.displayLabel,
                                                color = palette.textPrimary,
                                                fontFamily = LocalBodyFontFamily.current,
                                                fontSize = 13.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f),
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            ChipButton(
                                                label = "MOSTRAR",
                                                selected = false,
                                                onClick = { onUnhideApp(app.packageName) },
                                            )
                                        }
                                    }
                                }
                            }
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
                                        onClick = {
                                            val presetBase = MotionConfig.fromPreset(preset)
                                            onUpdateMotion(
                                                presetBase.copy(
                                                    waveStyle = motionConfig.waveStyle,
                                                    hapticsEnabled = motionConfig.hapticsEnabled,
                                                    lock144Hz = motionConfig.lock144Hz,
                                                    dotGridRippleEnabled = motionConfig.dotGridRippleEnabled,
                                                    folderStaggerUnfold = motionConfig.folderStaggerUnfold,
                                                    atmosphericDotGridEnabled = motionConfig.atmosphericDotGridEnabled,
                                                    launchRippleEnabled = motionConfig.launchRippleEnabled,
                                                    oledContrastVignetteEnabled = motionConfig.oledContrastVignetteEnabled,
                                                    oledChromaMood = motionConfig.oledChromaMood,
                                                    oledVignetteIntensity = motionConfig.oledVignetteIntensity,
                                                    oledDotMaskEnabled = motionConfig.oledDotMaskEnabled,
                                                ),
                                            )
                                        },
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
                            ToggleRow("Onda táctil en fondo Dot-Grid", motionConfig.dotGridRippleEnabled) {
                                onUpdateMotion(motionConfig.copy(dotGridRippleEnabled = it))
                            }
                            ToggleRow("Fondo Dot-Grid atmosférico (Clima/Hora)", motionConfig.atmosphericDotGridEnabled) {
                                onUpdateMotion(motionConfig.copy(atmosphericDotGridEnabled = it))
                            }
                            ToggleRow("Onda Dot-Matrix al abrir apps", motionConfig.launchRippleEnabled) {
                                onUpdateMotion(motionConfig.copy(launchRippleEnabled = it))
                            }
                            ToggleRow("Despliegue escalonado de carpetas", motionConfig.folderStaggerUnfold) {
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
                        SectionCard(title = "IA ACTIVA EN EL DOCK") {
                            Text(
                                text = "Asistente principal para el botón IA del Dock y las experiencias.",
                                color = palette.textSecondary,
                                fontFamily = monoFont,
                                fontSize = 11.sp,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            val normalizedAiId = when (prefs.selectedAiProvider.uppercase()) {
                                "CLAUDE", "CHATGPT", "GEMINI", "DEEPSEEK", "PERPLEXITY", "COPILOT" ->
                                    prefs.selectedAiProvider.uppercase()
                                else -> "CLAUDE"
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                listOf(
                                    "CLAUDE" to "Claude",
                                    "CHATGPT" to "ChatGPT",
                                    "GEMINI" to "Gemini",
                                    "DEEPSEEK" to "DeepSeek",
                                    "PERPLEXITY" to "Perplexity",
                                    "COPILOT" to "Copilot",
                                ).forEach { (id, label) ->
                                    ChipButton(
                                        label = label,
                                        selected = normalizedAiId == id,
                                        onClick = { onSelectAiProvider(id) },
                                    )
                                }
                            }
                        }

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
                                    fontFamily = monoFont,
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
                                fontFamily = monoFont,
                                fontSize = 11.sp,
                            )
                            if (hasGeminiKey) {
                                Spacer(modifier = Modifier.height(8.dp))
                                ChipButton(
                                    label = "BORRAR CLAVE",
                                    selected = false,
                                    onClick = onClearGeminiKey,
                                )
                            }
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
                                            fontFamily = monoFont,
                                            fontSize = 12.sp,
                                        )
                                    }
                                    BasicTextField(
                                        value = apiKeyInput,
                                        onValueChange = { apiKeyInput = it },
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
                                            onImportBackup(text) { ok ->
                                                backupStatus = if (ok) {
                                                    "Respaldo importado correctamente."
                                                } else {
                                                    "Error: JSON inválido o dañado."
                                                }
                                            }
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
                                    color = if (status.startsWith("Error:")) palette.accentRed else palette.textSecondary,
                                    fontFamily = monoFont,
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
    val monoFont = LocalMonoFontFamily.current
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
                    fontFamily = monoFont,
                    fontSize = 9.sp,
                    letterSpacing = 1.2.sp,
                )
            }
            Text(
                text = "← INICIO",
                color = palette.textSecondary,
                fontFamily = monoFont,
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
                fontFamily = monoFont,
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
                    fontFamily = monoFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = activePage.title,
                    color = palette.textPrimary,
                    fontFamily = monoFont,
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
    selectedExperience: LauncherExperience,
    onSelectExperience: (LauncherExperience) -> Unit,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onOpenPage: (SettingsPage) -> Unit,
) {
    val palette = LocalNothingPalette.current
    val monoFont = LocalMonoFontFamily.current
    val normalizedQuery = remember(searchQuery) { searchQuery.trim().lowercase() }
    val showExperienceShowcase = remember(normalizedQuery) {
        normalizedQuery.isEmpty() ||
            listOf(
                "arquitectura",
                "experiencia",
                "estilo",
                "nothing",
                "matrix",
                "ios",
                "liquid",
                "glass",
                "cmf",
                "teenage",
                "braun",
                "clasico",
                "clásico",
            ).any { it.contains(normalizedQuery) || normalizedQuery.contains(it) }
    }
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
                    fontFamily = monoFont,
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
                    fontFamily = monoFont,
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
                fontFamily = monoFont,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onSearchQueryChange("") }
                    .padding(horizontal = 4.dp),
            )
        }
    }

    if (showExperienceShowcase) {
        CompleteExperienceShowcaseSection(
            selectedExperience = selectedExperience,
            onSelectExperience = onSelectExperience,
        )
    }

    if (filteredPages.isEmpty() && !showExperienceShowcase) {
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
                fontFamily = monoFont,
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
        val oledMoodLabel = when (motionConfig.oledChromaMood) {
            "OLED_PURO" -> "OLED Puro"
            "ATARDECER_CMF" -> "Atardecer CMF"
            "CROMO_CLARO" -> "Cromo Claro"
            else -> motionConfig.oledChromaMood
        }
        val dockStyleLabel = when (prefs.dockPillStyleName) {
            "GLYPH_CAPSULE" -> "Glyph Capsule"
            "CMF_DIAL_ISLAND" -> "CMF Dial Island"
            "MONOLITH_HUD" -> "Monolith HUD"
            else -> prefs.dockPillStyleName
        }

        filteredPages.forEach { page ->
            val liveSummary = when (page) {
                SettingsPage.APARIENCIA -> "${selectedExperience.codeNumber} ${selectedExperience.title} · $skinLabel"
                SettingsPage.OLED_CONTRASTE -> if (motionConfig.oledContrastVignetteEnabled) {
                    "$oledMoodLabel · ${(motionConfig.oledVignetteIntensity * 100).toInt()}%"
                } else {
                    "Desactivado"
                }
                SettingsPage.INICIO -> "$dockStyleLabel · Texto ${(prefs.appTextScale * 100).toInt()}%"
                SettingsPage.MOTION -> "${motionConfig.preset.label} · ${if (motionConfig.lock144Hz) "144 Hz" else "Auto"}"
                SettingsPage.GESTOS -> "${if (prefs.leftHandedScroller) "Zurdo" else "Diestro"} · Riel ${(prefs.azRailHeightFraction * 100).toInt()}%"
                SettingsPage.IA_DATOS -> {
                    val activeAiLabel = when (prefs.selectedAiProvider.uppercase()) {
                        "CLAUDE" -> "Claude"
                        "CHATGPT" -> "ChatGPT"
                        "GEMINI" -> "Gemini"
                        "DEEPSEEK" -> "DeepSeek"
                        "PERPLEXITY" -> "Perplexity"
                        "COPILOT" -> "Copilot"
                        else -> "Claude"
                    }
                    "$activeAiLabel · ${if (notificationsConnected) "Notif. activas" else "Notif. pendientes"}"
                }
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
private fun CompleteExperienceShowcaseSection(
    selectedExperience: LauncherExperience,
    onSelectExperience: (LauncherExperience) -> Unit,
) {
    val palette = LocalNothingPalette.current
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current

    val flagshipExperiences = remember {
        listOf(
            LauncherExperience.NOTHING_PURE_MATRIX,
            LauncherExperience.IOS_SPATIAL_GLASS,
            LauncherExperience.CMF_TACTILE_INSTRUMENT,
            LauncherExperience.CLAUDE_ATELIER,
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.surface)
            .border(1.dp, palette.border, RoundedCornerShape(24.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(palette.accentRed),
                )
                Text(
                    text = "ARQUITECTURAS COMPLETAS DE INTERFAZ",
                    color = palette.textPrimary,
                    fontFamily = monoFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.0.sp,
                )
            }
            Text(
                text = "1 TOQUE",
                color = palette.accentRed,
                fontFamily = monoFont,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
            )
        }

        Text(
            text = "Preconfigura toda la pantalla de inicio, piel visual, modo de luz, tipografía, física 144 Hz y riel A–Z al instante.",
            color = palette.textSecondary,
            fontFamily = bodyFont,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            modifier = Modifier.padding(horizontal = 2.dp),
        )

        flagshipExperiences.forEach { exp ->
            FlagshipExperiencePreviewCard(
                experience = exp,
                selected = selectedExperience == exp,
                onSelect = { onSelectExperience(exp) },
            )
        }

        // Compact chip card for Classic Aura Modular fallback
        val classicSelected = selectedExperience == LauncherExperience.CLASSIC_AURA
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(
                    if (classicSelected) palette.accentRed.copy(alpha = 0.12f)
                    else palette.background,
                )
                .border(
                    width = 1.dp,
                    color = if (classicSelected) palette.accentRed else palette.border,
                    shape = RoundedCornerShape(14.dp),
                )
                .clickable { onSelectExperience(LauncherExperience.CLASSIC_AURA) }
                .padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = LauncherExperience.CLASSIC_AURA.codeNumber,
                    color = if (classicSelected) palette.accentRed else palette.textSecondary,
                    fontFamily = monoFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                )
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = "Modo Clásico Modular",
                        color = palette.textPrimary,
                        fontFamily = bodyFont,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Widgets Nova redimensionables + 3 pastillas de dock",
                        color = palette.textSecondary,
                        fontFamily = bodyFont,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (classicSelected) "ACTIVO ✓" else "MODO CLÁSICO",
                color = if (classicSelected) Color.White else palette.textSecondary,
                fontFamily = monoFont,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (classicSelected) palette.accentRed else palette.surface)
                    .border(
                        width = 1.dp,
                        color = if (classicSelected) palette.accentRed else palette.border,
                        shape = RoundedCornerShape(999.dp),
                    )
                    .padding(horizontal = 9.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun FlagshipExperiencePreviewCard(
    experience: LauncherExperience,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    val palette = LocalNothingPalette.current
    val bodyFont = LocalBodyFontFamily.current
    val monoFont = LocalMonoFontFamily.current

    val signatureAccent = when (experience) {
        LauncherExperience.NOTHING_PURE_MATRIX -> NothingRed
        LauncherExperience.IOS_SPATIAL_GLASS -> Color(0xFF5AC8FA)
        LauncherExperience.CMF_TACTILE_INSTRUMENT -> CmfSignalOrange
        LauncherExperience.CLAUDE_ATELIER -> ClaudeTerracotta
        LauncherExperience.CLASSIC_AURA -> palette.accentRed
    }
    val activeOnAccent = when (experience) {
        LauncherExperience.IOS_SPATIAL_GLASS -> Color(0xFF06131F)
        LauncherExperience.CLAUDE_ATELIER -> Color(0xFFFAF9F5)
        else -> Color.White
    }
    val recipeSummary = when (experience) {
        LauncherExperience.NOTHING_PURE_MATRIX -> "OLED PURO · NDOT 57 · DOT-MATRIX A–Z"
        LauncherExperience.IOS_SPATIAL_GLASS -> "GRAFITO · SAN FRANCISCO · NIAGARA SILK"
        LauncherExperience.CMF_TACTILE_INSTRUMENT -> "CERÁMICA CMF · SPACE GROTESK · DIAL ARC"
        LauncherExperience.CLAUDE_ATELIER -> "PAPIRO #F4F3EE · SERIF EDITORIAL · TERRACOTA #D97757"
        LauncherExperience.CLASSIC_AURA -> "AUTO DINÁMICO · KINETIC LENS 3D"
    }

    // Concentric radius geometry (better-ui): outer 18.dp, padding 10.dp -> inner preview 8.dp
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (selected) signatureAccent.copy(alpha = if (palette.isDark) 0.12f else 0.09f)
                else palette.background,
            )
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) signatureAccent else palette.border,
                shape = RoundedCornerShape(18.dp),
            )
            .clickable(onClick = onSelect)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        // Top header strip: 01/02/03 badge + experience.badge pill + status CTA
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
                        .clip(RoundedCornerShape(7.dp))
                        .background(if (selected) signatureAccent else palette.surface)
                        .border(
                            width = 1.dp,
                            color = if (selected) signatureAccent else palette.border,
                            shape = RoundedCornerShape(7.dp),
                        )
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = experience.codeNumber,
                        color = if (selected) activeOnAccent else signatureAccent,
                        fontFamily = monoFont,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                    )
                }
                Text(
                    text = experience.badge,
                    color = signatureAccent,
                    fontFamily = monoFont,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.7.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(signatureAccent.copy(alpha = 0.12f))
                        .border(0.75.dp, signatureAccent.copy(alpha = 0.40f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }

            Text(
                text = if (selected) "ACTIVO ✓" else "APLICAR ESTILO COMPLETO",
                color = if (selected) activeOnAccent else palette.textPrimary,
                fontFamily = monoFont,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (selected) signatureAccent else palette.surface)
                    .border(
                        width = 1.dp,
                        color = if (selected) signatureAccent else palette.border,
                        shape = RoundedCornerShape(999.dp),
                    )
                    .padding(horizontal = 9.dp, vertical = 4.dp),
            )
        }

        // Schematic miniature Canvas + editorial title/subtitle/spec strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ExperienceSchematicPreviewCanvas(
                experience = experience,
                modifier = Modifier
                    .width(82.dp)
                    .height(106.dp),
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    text = experience.title,
                    color = palette.textPrimary,
                    fontFamily = bodyFont,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = experience.subtitle,
                    color = palette.textSecondary,
                    fontFamily = bodyFont,
                    fontSize = 11.sp,
                    lineHeight = 14.5.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = recipeSummary,
                    color = signatureAccent,
                    fontFamily = monoFont,
                    fontSize = 8.5.sp,
                    letterSpacing = 0.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ExperienceSchematicPreviewCanvas(
    experience: LauncherExperience,
    modifier: Modifier = Modifier,
) {
    val frameBorder = when (experience) {
        LauncherExperience.NOTHING_PURE_MATRIX -> Color(0xFF2B2B2B)
        LauncherExperience.IOS_SPATIAL_GLASS -> Color(0x559AD8FF)
        LauncherExperience.CMF_TACTILE_INSTRUMENT -> Color(0x33141416)
        LauncherExperience.CLAUDE_ATELIER -> Color(0xFFDEDAD0)
        LauncherExperience.CLASSIC_AURA -> Color(0xFF2B2B2B)
    }

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, frameBorder, RoundedCornerShape(8.dp)),
    ) {
        val w = size.width
        val h = size.height

        when (experience) {
            LauncherExperience.NOTHING_PURE_MATRIX -> {
                // Pure #000000 OLED canvas
                drawRect(color = Color(0xFF000000))

                // Subtle dot-matrix grid
                val cols = 7
                val rows = 9
                for (r in 1 until rows) {
                    for (c in 1 until cols) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.12f),
                            radius = 0.9.dp.toPx(),
                            center = Offset(w * c / cols, h * r / rows),
                        )
                    }
                }

                // Dot-matrix clock header (left) + pulsing red LED dot
                val dotR = 1.35.dp.toPx()
                val startX = w * 0.14f
                val startY = h * 0.13f
                val step = 3.6.dp.toPx()
                for (dx in 0..3) {
                    for (dy in 0..1) {
                        drawCircle(
                            color = Color.White,
                            radius = dotR,
                            center = Offset(startX + dx * step, startY + dy * step),
                        )
                    }
                }
                drawCircle(
                    color = NothingRed,
                    radius = dotR * 1.15f,
                    center = Offset(startX + 4.7f * step, startY + 0.5f * step),
                )

                // Calibrated 1dp Swiss ruler + red needle indicator
                val rulerY = h * 0.30f
                drawLine(
                    color = Color.White.copy(alpha = 0.28f),
                    start = Offset(w * 0.12f, rulerY),
                    end = Offset(w * 0.86f, rulerY),
                    strokeWidth = 1.dp.toPx(),
                )
                for (t in 0..8) {
                    val tx = w * (0.12f + 0.74f * (t / 8f))
                    val tickH = if (t % 4 == 0) 4.dp.toPx() else 2.2.dp.toPx()
                    drawLine(
                        color = if (t == 3) NothingRed else Color.White.copy(alpha = 0.42f),
                        start = Offset(tx, rulerY - tickH),
                        end = Offset(tx, rulerY + tickH),
                        strokeWidth = 1.dp.toPx(),
                    )
                }
                // Red precision needle
                val needleX = w * (0.12f + 0.74f * (3f / 8f))
                drawLine(
                    color = NothingRed,
                    start = Offset(needleX, rulerY - 6.dp.toPx()),
                    end = Offset(needleX, rulerY + 6.dp.toPx()),
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round,
                )

                // Frameless pure typographic rows (zero boxes)
                val barWidths = listOf(0.46f, 0.58f, 0.38f, 0.50f)
                barWidths.forEachIndexed { i, frac ->
                    val y = h * (0.46f + i * 0.11f)
                    val focused = i == 1
                    drawRoundRect(
                        color = if (focused) Color.White else Color.White.copy(alpha = 0.55f),
                        topLeft = Offset(w * if (focused) 0.18f else 0.13f, y),
                        size = Size(w * frac, 2.4.dp.toPx()),
                        cornerRadius = CornerRadius(2.dp.toPx()),
                    )
                    if (focused) {
                        drawCircle(
                            color = NothingRed,
                            radius = 1.6.dp.toPx(),
                            center = Offset(w * 0.13f, y + 1.2.dp.toPx()),
                        )
                    }
                }

                // Gaussian curved A-Z dot arc on right edge
                for (k in 0..8) {
                    val norm = (k - 4) / 4f
                    val gauss = exp(-(norm * norm) * 2.4f)
                    val ax = w * 0.90f - gauss * w * 0.13f
                    val ay = h * (0.38f + k * 0.062f)
                    drawCircle(
                        color = if (k == 4) NothingRed else Color.White.copy(alpha = 0.35f + 0.55f * gauss),
                        radius = (1.0f + 1.1f * gauss).dp.toPx(),
                        center = Offset(ax, ay),
                    )
                }
            }

            LauncherExperience.IOS_SPATIAL_GLASS -> {
                // Deep midnight spatial background + living caustic glow orbs
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF0A1020), Color(0xFF111A2E), Color(0xFF090D18)),
                    ),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x6648B8FF), Color.Transparent),
                        center = Offset(w * 0.28f, h * 0.32f),
                        radius = w * 0.58f,
                    ),
                    radius = w * 0.58f,
                    center = Offset(w * 0.28f, h * 0.32f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x558B5CF6), Color.Transparent),
                        center = Offset(w * 0.76f, h * 0.68f),
                        radius = w * 0.52f,
                    ),
                    radius = w * 0.52f,
                    center = Offset(w * 0.76f, h * 0.68f),
                )

                // Dynamic Island pill centered at top
                val islandW = w * 0.42f
                val islandH = 6.5.dp.toPx()
                val islandLeft = (w - islandW) * 0.5f
                val islandTop = h * 0.07f
                drawRoundRect(
                    color = Color(0xFF040508),
                    topLeft = Offset(islandLeft, islandTop),
                    size = Size(islandW, islandH),
                    cornerRadius = CornerRadius(99.dp.toPx()),
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.24f),
                    topLeft = Offset(islandLeft, islandTop),
                    size = Size(islandW, islandH),
                    cornerRadius = CornerRadius(99.dp.toPx()),
                    style = Stroke(width = 0.7.dp.toPx()),
                )
                drawCircle(
                    color = Color(0xFF5AC8FA),
                    radius = 1.3.dp.toPx(),
                    center = Offset(islandLeft + islandW - 4.dp.toPx(), islandTop + islandH * 0.5f),
                )

                // Dual symmetrical frosted Liquid Glass squircles
                val sqGap = 5.dp.toPx()
                val padX = w * 0.10f
                val sqW = (w - padX * 2f - sqGap) * 0.5f
                val sqH = h * 0.24f
                val sqTop = h * 0.20f
                for (s in 0..1) {
                    val left = padX + s * (sqW + sqGap)
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.15f),
                        topLeft = Offset(left, sqTop),
                        size = Size(sqW, sqH),
                        cornerRadius = CornerRadius(7.dp.toPx()),
                    )
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.48f), Color.White.copy(alpha = 0.08f)),
                            startY = sqTop,
                            endY = sqTop + sqH,
                        ),
                        topLeft = Offset(left, sqTop),
                        size = Size(sqW, sqH),
                        cornerRadius = CornerRadius(7.dp.toPx()),
                        style = Stroke(width = 0.8.dp.toPx()),
                    )
                }

                // Spatial glass favorite rows + translucent A-Z lens droplet
                for (r in 0..2) {
                    val ry = h * (0.52f + r * 0.11f)
                    drawRoundRect(
                        color = Color.White.copy(alpha = if (r == 1) 0.88f else 0.48f),
                        topLeft = Offset(padX + 2.dp.toPx(), ry),
                        size = Size(w * (if (r == 1) 0.48f else 0.38f), 2.5.dp.toPx()),
                        cornerRadius = CornerRadius(2.dp.toPx()),
                    )
                }
                // Translucent A-Z optical lens on right edge
                val lensCenter = Offset(w * 0.84f, h * 0.63f)
                drawCircle(
                    color = Color.White.copy(alpha = 0.20f),
                    radius = 6.dp.toPx(),
                    center = lensCenter,
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.65f),
                    radius = 6.dp.toPx(),
                    center = lensCenter,
                    style = Stroke(width = 0.8.dp.toPx()),
                )

                // Bottom frosted glass capsule dock
                val dockTop = h * 0.86f
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.16f),
                    topLeft = Offset(padX, dockTop),
                    size = Size(w - padX * 2f, 7.dp.toPx()),
                    cornerRadius = CornerRadius(99.dp.toPx()),
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.36f),
                    topLeft = Offset(padX, dockTop),
                    size = Size(w - padX * 2f, 7.dp.toPx()),
                    cornerRadius = CornerRadius(99.dp.toPx()),
                    style = Stroke(width = 0.7.dp.toPx()),
                )
            }

            LauncherExperience.CMF_TACTILE_INSTRUMENT -> {
                // Braun / Teenage Engineering warm studio ceramic plate
                drawRect(color = Color(0xFFF2EFE9))

                // 4 corner machined micro-screws
                val screwInset = 5.dp.toPx()
                val screwR = 1.3.dp.toPx()
                listOf(
                    Offset(screwInset, screwInset),
                    Offset(w - screwInset, screwInset),
                    Offset(screwInset, h - screwInset),
                    Offset(w - screwInset, h - screwInset),
                ).forEach { pt ->
                    drawCircle(color = Color(0xFF9E9B93), radius = screwR, center = pt)
                }

                // Recessed dark charcoal LCD window (top-left)
                val lcdLeft = w * 0.11f
                val lcdTop = h * 0.13f
                val lcdW = w * 0.44f
                val lcdH = h * 0.22f
                drawRoundRect(
                    color = Color(0xFF151518),
                    topLeft = Offset(lcdLeft, lcdTop),
                    size = Size(lcdW, lcdH),
                    cornerRadius = CornerRadius(5.dp.toPx()),
                )
                drawRoundRect(
                    color = CmfSignalOrange,
                    topLeft = Offset(lcdLeft + 4.dp.toPx(), lcdTop + lcdH * 0.32f),
                    size = Size(lcdW * 0.58f, 2.5.dp.toPx()),
                    cornerRadius = CornerRadius(1.5.dp.toPx()),
                )
                drawRoundRect(
                    color = Color(0xFFF5F5F2).copy(alpha = 0.65f),
                    topLeft = Offset(lcdLeft + 4.dp.toPx(), lcdTop + lcdH * 0.62f),
                    size = Size(lcdW * 0.40f, 2.dp.toPx()),
                    cornerRadius = CornerRadius(1.dp.toPx()),
                )

                // Orange 60-tick precision rotary dial (top-right)
                val dialCenter = Offset(w * 0.75f, lcdTop + lcdH * 0.5f)
                val dialR = 10.5.dp.toPx()
                drawCircle(
                    color = Color(0xFFFFFFFF),
                    radius = dialR,
                    center = dialCenter,
                )
                val tickCount = 20 // miniature schematic representation of 60-tick crown
                for (t in 0 until tickCount) {
                    val angle = (t.toFloat() / tickCount) * (2f * Math.PI.toFloat())
                    val inner = dialR * 0.74f
                    val outer = dialR * 0.96f
                    drawLine(
                        color = if (t % 5 == 0) CmfSignalOrange else Color(0xFF5A5854),
                        start = Offset(
                            dialCenter.x + cos(angle) * inner,
                            dialCenter.y + sin(angle) * inner,
                        ),
                        end = Offset(
                            dialCenter.x + cos(angle) * outer,
                            dialCenter.y + sin(angle) * outer,
                        ),
                        strokeWidth = if (t % 5 == 0) 1.2.dp.toPx() else 0.7.dp.toPx(),
                    )
                }
                // Dial orange indicator needle
                drawLine(
                    color = CmfSignalOrange,
                    start = dialCenter,
                    end = Offset(dialCenter.x + dialR * 0.58f, dialCenter.y - dialR * 0.42f),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawCircle(color = CmfSignalOrange, radius = 1.8.dp.toPx(), center = dialCenter)

                // Tactile hardware rows + semicircular orange A-Z wheel on right edge
                for (r in 0..2) {
                    val ry = h * (0.46f + r * 0.13f)
                    val activeRow = r == 1
                    drawRoundRect(
                        color = if (activeRow) Color.White else Color(0xFFE6E2DA),
                        topLeft = Offset(lcdLeft, ry),
                        size = Size(w * 0.54f, 7.5.dp.toPx()),
                        cornerRadius = CornerRadius(3.5.dp.toPx()),
                    )
                    if (activeRow) {
                        drawRoundRect(
                            color = CmfSignalOrange,
                            topLeft = Offset(lcdLeft, ry),
                            size = Size(w * 0.54f, 7.5.dp.toPx()),
                            cornerRadius = CornerRadius(3.5.dp.toPx()),
                            style = Stroke(width = 1.dp.toPx()),
                        )
                    }
                }

                // Semicircular A-Z thumb wheel arc on right edge
                val wheelCenter = Offset(w * 1.02f, h * 0.64f)
                val wheelR = 16.dp.toPx()
                drawCircle(
                    color = CmfSignalOrange.copy(alpha = 0.18f),
                    radius = wheelR,
                    center = wheelCenter,
                )
                drawCircle(
                    color = CmfSignalOrange,
                    radius = wheelR,
                    center = wheelCenter,
                    style = Stroke(width = 1.4.dp.toPx()),
                )
            }

            LauncherExperience.CLAUDE_ATELIER -> {
                // Warm Anthropic parchment #F4F3EE canvas
                drawRect(color = Color(0xFFF4F3EE))

                // 12-ray Claude Terracotta starburst emblem (top-left)
                val starCenter = Offset(w * 0.18f, h * 0.15f)
                val outerRay = 5.8.dp.toPx()
                val innerRay = 1.4.dp.toPx()
                for (ray in 0 until 12) {
                    val angle = (ray.toFloat() / 12f) * (2f * Math.PI.toFloat())
                    drawLine(
                        color = ClaudeTerracotta,
                        start = Offset(
                            starCenter.x + cos(angle) * innerRay,
                            starCenter.y + sin(angle) * innerRay,
                        ),
                        end = Offset(
                            starCenter.x + cos(angle) * outerRay,
                            starCenter.y + sin(angle) * outerRay,
                        ),
                        strokeWidth = if (ray % 2 == 0) 1.3.dp.toPx() else 0.9.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }

                // Warm charcoal #141413 editorial serif header lines
                drawRoundRect(
                    color = Color(0xFF141413),
                    topLeft = Offset(w * 0.30f, h * 0.115f),
                    size = Size(w * 0.48f, 3.2.dp.toPx()),
                    cornerRadius = CornerRadius(1.5.dp.toPx()),
                )
                drawRoundRect(
                    color = Color(0xFF66645E),
                    topLeft = Offset(w * 0.30f, h * 0.17f),
                    size = Size(w * 0.32f, 1.8.dp.toPx()),
                    cornerRadius = CornerRadius(1.dp.toPx()),
                )

                // Ivory #FAF9F5 artifact card with #DEDAD0 border & #D97757 spline curve
                val cardLeft = w * 0.10f
                val cardTop = h * 0.27f
                val cardW = w * 0.80f
                val cardH = h * 0.27f
                drawRoundRect(
                    color = Color(0xFFFAF9F5),
                    topLeft = Offset(cardLeft, cardTop),
                    size = Size(cardW, cardH),
                    cornerRadius = CornerRadius(6.dp.toPx()),
                )
                drawRoundRect(
                    color = Color(0xFFDEDAD0),
                    topLeft = Offset(cardLeft, cardTop),
                    size = Size(cardW, cardH),
                    cornerRadius = CornerRadius(6.dp.toPx()),
                    style = Stroke(width = 0.9.dp.toPx()),
                )
                // Subtle editorial header rule inside artifact card
                drawRoundRect(
                    color = Color(0xFF141413).copy(alpha = 0.72f),
                    topLeft = Offset(cardLeft + 5.dp.toPx(), cardTop + 5.dp.toPx()),
                    size = Size(cardW * 0.44f, 1.8.dp.toPx()),
                    cornerRadius = CornerRadius(1.dp.toPx()),
                )
                // Terracotta spline curve inside artifact card
                val spline = Path().apply {
                    val x0 = cardLeft + 6.dp.toPx()
                    val y0 = cardTop + cardH * 0.76f
                    val x1 = cardLeft + cardW * 0.38f
                    val y1 = cardTop + cardH * 0.38f
                    val x2 = cardLeft + cardW * 0.66f
                    val y2 = cardTop + cardH * 0.72f
                    val x3 = cardLeft + cardW - 6.dp.toPx()
                    val y3 = cardTop + cardH * 0.34f
                    moveTo(x0, y0)
                    cubicTo(
                        x0 + cardW * 0.14f, y0 - cardH * 0.38f,
                        x1 - cardW * 0.08f, y1,
                        x1, y1,
                    )
                    cubicTo(
                        x1 + cardW * 0.12f, y1,
                        x2 - cardW * 0.10f, y2,
                        x2, y2,
                    )
                    cubicTo(
                        x2 + cardW * 0.10f, y2,
                        x3 - cardW * 0.12f, y3 + cardH * 0.12f,
                        x3, y3,
                    )
                }
                drawPath(
                    path = spline,
                    color = ClaudeTerracotta,
                    style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round),
                )
                drawCircle(
                    color = ClaudeTerracotta,
                    radius = 1.7.dp.toPx(),
                    center = Offset(cardLeft + cardW - 6.dp.toPx(), cardTop + cardH * 0.34f),
                )

                // Warm vellum #EBE8DF icon stamps + editorial label bars
                val stampSize = 8.5.dp.toPx()
                for (r in 0..1) {
                    val ry = h * (0.60f + r * 0.105f)
                    drawRoundRect(
                        color = Color(0xFFEBE8DF),
                        topLeft = Offset(cardLeft, ry),
                        size = Size(stampSize, stampSize),
                        cornerRadius = CornerRadius(2.5.dp.toPx()),
                    )
                    drawRoundRect(
                        color = Color(0xFFDEDAD0),
                        topLeft = Offset(cardLeft, ry),
                        size = Size(stampSize, stampSize),
                        cornerRadius = CornerRadius(2.5.dp.toPx()),
                        style = Stroke(width = 0.7.dp.toPx()),
                    )
                    drawCircle(
                        color = if (r == 0) ClaudeTerracotta else Color(0xFF141413),
                        radius = 1.6.dp.toPx(),
                        center = Offset(cardLeft + stampSize * 0.5f, ry + stampSize * 0.5f),
                    )
                    drawRoundRect(
                        color = Color(0xFF141413).copy(alpha = if (r == 0) 0.85f else 0.55f),
                        topLeft = Offset(cardLeft + stampSize + 4.5.dp.toPx(), ry + 3.dp.toPx()),
                        size = Size(w * (if (r == 0) 0.44f else 0.34f), 2.3.dp.toPx()),
                        cornerRadius = CornerRadius(1.2.dp.toPx()),
                    )
                }

                // Bottom Claude prompt composer bar
                val barTop = h * 0.82f
                val barH = 10.5.dp.toPx()
                drawRoundRect(
                    color = Color(0xFFFAF9F5),
                    topLeft = Offset(cardLeft, barTop),
                    size = Size(cardW, barH),
                    cornerRadius = CornerRadius(99.dp.toPx()),
                )
                drawRoundRect(
                    color = Color(0xFFDEDAD0),
                    topLeft = Offset(cardLeft, barTop),
                    size = Size(cardW, barH),
                    cornerRadius = CornerRadius(99.dp.toPx()),
                    style = Stroke(width = 0.85.dp.toPx()),
                )
                drawRoundRect(
                    color = Color(0xFF9C988E),
                    topLeft = Offset(cardLeft + 5.dp.toPx(), barTop + barH * 0.42f),
                    size = Size(cardW * 0.48f, 1.8.dp.toPx()),
                    cornerRadius = CornerRadius(1.dp.toPx()),
                )
                drawCircle(
                    color = ClaudeTerracotta,
                    radius = 3.2.dp.toPx(),
                    center = Offset(cardLeft + cardW - 5.5.dp.toPx(), barTop + barH * 0.5f),
                )
            }

            LauncherExperience.CLASSIC_AURA -> {
                drawRect(color = Color(0xFF111111))
            }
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
    val monoFont = LocalMonoFontFamily.current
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
                fontFamily = monoFont,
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
                fontFamily = monoFont,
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
                fontFamily = monoFont,
                fontSize = 10.sp,
                letterSpacing = 0.4.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Text(
            text = "›",
            color = palette.textSecondary,
            fontFamily = monoFont,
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
    val monoFont = LocalMonoFontFamily.current
    val previewHeight = 164.dp
    val railBarHeight = (previewHeight * heightFraction.coerceIn(0.38f, 0.84f))
    val bottomPad = (bottomOffsetDp / 750f * 164f).dp.coerceIn(10.dp, 56.dp)

    // Outer 22.dp, padding 12.dp -> inner phone frame 10.dp (concentric)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(palette.background)
            .border(1.dp, palette.border, RoundedCornerShape(22.dp))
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
                fontFamily = monoFont,
                fontSize = 10.sp,
                letterSpacing = 1.sp,
            )
            Text(
                text = "${(heightFraction * 100).toInt()}% · ${bottomOffsetDp}dp",
                color = palette.accentRed,
                fontFamily = monoFont,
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
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.surface)
                    .border(1.dp, palette.border, RoundedCornerShape(10.dp))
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
                            fontFamily = monoFont,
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
                    fontFamily = monoFont,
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
    val monoFont = LocalMonoFontFamily.current
    val skinLabel = remember(prefs.skinName) {
        NothingSkin.entries.firstOrNull { it.name == prefs.skinName }?.label ?: prefs.skinName
    }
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
                    fontFamily = monoFont,
                    fontSize = 9.sp,
                    letterSpacing = 1.2.sp,
                )
            }
            Text(
                text = if (showMotionMeta) {
                    "${motionConfig.waveStyle.label.uppercase()} · ${String.format("%.1fx", motionConfig.speedScale)} · ${String.format("%.1fx", motionConfig.waveIntensity)}"
                } else {
                    "$skinLabel · $fontPackLabel"
                },
                color = palette.accentRed,
                fontFamily = monoFont,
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
                        fontFamily = monoFont,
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
    val monoFont = LocalMonoFontFamily.current
    Column {
        Text(
            text = label,
            color = palette.textPrimary,
            fontFamily = monoFont,
            fontSize = 11.sp,
        )
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            options.forEach { opt ->
                val displayLabel = if (opt == "BUSQUEDA") "BÚSQUEDA" else opt
                ChipButton(
                    label = displayLabel,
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
    val monoFont = LocalMonoFontFamily.current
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
            fontFamily = monoFont,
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
    val monoFont = LocalMonoFontFamily.current
    Text(
        text = label,
        color = if (selected) palette.background else palette.textPrimary,
        fontFamily = monoFont,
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
    val monoFont = LocalMonoFontFamily.current
    Column {
        Text(
            text = label,
            color = palette.textPrimary,
            fontFamily = monoFont,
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

private val DockQuickActionOptions = listOf(
    "AI" to "IA",
    "TORCH" to "Linterna",
    "CALC" to "Calc",
    "PHONE" to "Teléfono",
    "CAMERA" to "Cámara",
    "WHATSAPP" to "WhatsApp",
    "CLOCK" to "Reloj",
    "MESSAGES" to "Mensajes",
    "GALLERY" to "Galería",
    "SEARCH" to "Buscar",
)

private fun dockSlotHumanLabel(spec: DockSlotSpec, allApps: List<AppEntry>): String = when (spec.type.uppercase()) {
    "AI" -> "IA Oficial"
    "TORCH" -> "Linterna"
    "CALC" -> "Calculadora"
    "PHONE" -> "Teléfono"
    "CAMERA" -> "Cámara"
    "WHATSAPP" -> "WhatsApp"
    "CLOCK" -> "Reloj"
    "MESSAGES" -> "Mensajes"
    "GALLERY" -> "Galería"
    "SEARCH" -> "Buscar"
    "APP" -> allApps.firstOrNull { it.packageName == spec.packageName }?.displayLabel
        ?: spec.label.ifBlank { spec.packageName.substringAfterLast('.').ifBlank { "App" } }
    else -> spec.label.ifBlank { spec.type }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DockSlotsConfiguratorSection(
    dockSlots: List<DockSlotSpec>,
    allApps: List<AppEntry>,
    onSetDockSlot: (Int, DockSlotSpec) -> Unit,
    onMoveDockSlot: (Int, Int) -> Unit,
    onResetDockSlots: () -> Unit,
) {
    val palette = LocalNothingPalette.current
    val monoFont = LocalMonoFontFamily.current
    val bodyFont = LocalBodyFontFamily.current
    val slots = remember(dockSlots) {
        if (dockSlots.size == 3) dockSlots
        else listOf(DockSlotSpec("AI"), DockSlotSpec("TORCH"), DockSlotSpec("CALC"))
    }
    var expandedSlotIdx by remember { mutableStateOf<Int?>(null) }
    var appPickerSlotIdx by remember { mutableStateOf<Int?>(null) }

    SectionCard(title = "PÍLDORA INFERIOR (3 SLOTS)") {
        Text(
            text = "Elige y reordena las 3 acciones o apps de la píldora inferior.",
            color = palette.textSecondary,
            fontFamily = bodyFont,
            fontSize = 11.sp,
            lineHeight = 15.sp,
        )
        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            slots.forEachIndexed { idx, slot ->
                val isExpanded = expandedSlotIdx == idx
                val canMoveUp = idx > 0
                val canMoveDown = idx < slots.lastIndex
                val humanLabel = dockSlotHumanLabel(slot, allApps)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.background)
                        .border(
                            width = 1.dp,
                            color = if (isExpanded) palette.accentRed else palette.border,
                            shape = RoundedCornerShape(12.dp),
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SLOT ${idx + 1}",
                                color = palette.textSecondary,
                                fontFamily = monoFont,
                                fontSize = 9.sp,
                                letterSpacing = 1.sp,
                            )
                            Text(
                                text = humanLabel,
                                color = palette.textPrimary,
                                fontFamily = bodyFont,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            SlotReorderButton(
                                arrow = "↑",
                                enabled = canMoveUp,
                                onClick = {
                                    expandedSlotIdx = null
                                    onMoveDockSlot(idx, -1)
                                },
                            )
                            SlotReorderButton(
                                arrow = "↓",
                                enabled = canMoveDown,
                                onClick = {
                                    expandedSlotIdx = null
                                    onMoveDockSlot(idx, 1)
                                },
                            )
                            ChipButton(
                                label = if (isExpanded) "CERRAR" else "CAMBIAR",
                                selected = isExpanded,
                                onClick = { expandedSlotIdx = if (isExpanded) null else idx },
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = isExpanded,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                DockQuickActionOptions.forEach { (type, chipLabel) ->
                                    ChipButton(
                                        label = chipLabel,
                                        selected = slot.type.equals(type, ignoreCase = true),
                                        onClick = {
                                            onSetDockSlot(idx, DockSlotSpec(type))
                                            expandedSlotIdx = null
                                        },
                                    )
                                }
                                ChipButton(
                                    label = "ELEGIR APP...",
                                    selected = slot.type.equals("APP", ignoreCase = true),
                                    onClick = { appPickerSlotIdx = idx },
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        ChipButton(
            label = "RESTAURAR PÍLDORA",
            selected = false,
            onClick = {
                expandedSlotIdx = null
                onResetDockSlots()
            },
        )
    }

    val activePickerIdx = appPickerSlotIdx
    if (activePickerIdx != null) {
        DockSlotAppPickerDialog(
            slotNumber = activePickerIdx + 1,
            allApps = allApps,
            onPickApp = { app ->
                onSetDockSlot(activePickerIdx, DockSlotSpec("APP", app.packageName, app.displayLabel))
                appPickerSlotIdx = null
                expandedSlotIdx = null
            },
            onDismiss = { appPickerSlotIdx = null },
        )
    }
}

@Composable
private fun SlotReorderButton(
    arrow: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalNothingPalette.current
    val monoFont = LocalMonoFontFamily.current
    Text(
        text = arrow,
        color = if (enabled) palette.textPrimary else palette.textSecondary.copy(alpha = 0.35f),
        fontFamily = monoFont,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(palette.surfaceElevated)
            .border(
                width = 1.dp,
                color = if (enabled) palette.border else palette.border.copy(alpha = 0.4f),
                shape = RoundedCornerShape(999.dp),
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    )
}

@Composable
private fun DockSlotAppPickerDialog(
    slotNumber: Int,
    allApps: List<AppEntry>,
    onPickApp: (AppEntry) -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalNothingPalette.current
    val monoFont = LocalMonoFontFamily.current
    val bodyFont = LocalBodyFontFamily.current
    var query by remember { mutableStateOf("") }
    val filteredApps = remember(allApps, query) {
        if (query.isBlank()) allApps
        else allApps.filter {
            it.displayLabel.contains(query, ignoreCase = true) ||
                it.packageName.contains(query, ignoreCase = true)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        val outerShape = RoundedCornerShape(24.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 460.dp)
                .clip(outerShape)
                .background(palette.surface, outerShape)
                .border(1.dp, palette.border, outerShape)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "ELEGIR APP · SLOT $slotNumber",
                    color = palette.textPrimary,
                    fontFamily = monoFont,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                )
                Text(
                    text = "CERRAR",
                    color = palette.textSecondary,
                    fontFamily = monoFont,
                    fontSize = 10.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onDismiss() }
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.surfaceElevated)
                    .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = "Buscar aplicación...",
                        color = palette.textSecondary,
                        fontFamily = bodyFont,
                        fontSize = 13.sp,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = palette.textPrimary,
                        fontFamily = bodyFont,
                        fontSize = 13.sp,
                    ),
                    cursorBrush = SolidColor(palette.accentRed),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (filteredApps.isEmpty()) {
                Text(
                    text = if (allApps.isEmpty()) "No hay aplicaciones disponibles." else "Sin resultados para \"$query\".",
                    color = palette.textSecondary,
                    fontFamily = bodyFont,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(filteredApps, key = { "${it.packageName}:${it.activityName}" }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.background)
                                .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                                .clickable { onPickApp(app) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = app.displayLabel,
                                color = palette.textPrimary,
                                fontFamily = bodyFont,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

package com.laura.launcher.core.designsystem.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class NothingPalette(
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val invertedSurface: Color,
    val invertedOnSurface: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val border: Color,
    val dotGrid: Color,
    val scrim: Color,
    val accentRed: Color = NothingRed,
    val isDark: Boolean,
    val isCmfCeramic: Boolean = false,
    val glassSurface: Color = if (isDark) Color(0xBF141518) else Color(0xD9FFFFFF),
    val glassBorderTop: Color = Color.White.copy(alpha = if (isDark) 0.20f else 0.92f),
    val glassBorderBottom: Color = if (isDark) Color.White.copy(alpha = 0.04f) else Color(0x14121210),
)

val NothingRed = Color(0xFFD71921)
val CmfSignalOrange = Color(0xFFFF4D00)

val DarkNothingPalette = NothingPalette(
    background = Color(0xFF000000),
    surface = Color(0xFF111111),
    surfaceElevated = Color(0xFF1A1A1A),
    invertedSurface = Color(0xFF141417),
    invertedOnSurface = Color(0xFFFFFFFF),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFF8A8A8A),
    textTertiary = Color(0xFF4D4D4D),
    border = Color(0xFF262626),
    dotGrid = Color(0x24FFFFFF),
    scrim = Color(0xA3000000),
    isDark = true,
    glassSurface = Color(0xBF141518),
    glassBorderTop = Color.White.copy(alpha = 0.20f),
    glassBorderBottom = Color.White.copy(alpha = 0.04f),
)

val LightNothingPalette = NothingPalette(
    background = Color(0xFFEFEFEF),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFE6E6E6),
    invertedSurface = Color(0xFF141416),
    invertedOnSurface = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF000000),
    textSecondary = Color(0xFF6B6B6B),
    textTertiary = Color(0xFFA8A8A8),
    border = Color(0x1F000000),
    dotGrid = Color(0x24000000),
    scrim = Color(0x47000000),
    isDark = false,
    glassSurface = Color(0xD9FFFFFF),
    glassBorderTop = Color.White.copy(alpha = 0.92f),
    glassBorderBottom = Color(0x14121210),
)

val GrafitoIndustrialPalette = NothingPalette(
    background = Color(0xFF0C0D10),
    surface = Color(0xFF181A1F),
    surfaceElevated = Color(0xFF22252C),
    invertedSurface = Color(0xFF1C1F26),
    invertedOnSurface = Color(0xFFF5F6F8),
    textPrimary = Color(0xFFF5F6F8),
    textSecondary = Color(0xFF9CA2AE),
    textTertiary = Color(0xFF5C626E),
    border = Color(0xFF2E323B),
    dotGrid = Color(0x28E2E8F0),
    scrim = Color(0xAD0C0D10),
    isDark = true,
    glassSurface = Color(0xBF141518),
    glassBorderTop = Color.White.copy(alpha = 0.20f),
    glassBorderBottom = Color.White.copy(alpha = 0.04f),
)

val CmfAnodizedDarkPalette = NothingPalette(
    background = Color(0xFF09090B),
    surface = Color(0xFF141416),
    surfaceElevated = Color(0xFF1C1C20),
    invertedSurface = Color(0xFF141416),
    invertedOnSurface = Color(0xFFF4F4F6),
    textPrimary = Color(0xFFF4F4F6),
    textSecondary = Color(0xFF9A9AA2),
    textTertiary = Color(0xFF56565E),
    border = Color(0xFF2B2B31),
    dotGrid = Color(0x22F4F4F6),
    scrim = Color(0xA809090B),
    accentRed = CmfSignalOrange,
    isDark = true,
    glassSurface = Color(0xBF141518),
    glassBorderTop = Color.White.copy(alpha = 0.20f),
    glassBorderBottom = Color.White.copy(alpha = 0.04f),
)

val CmfAnodizedLightPalette = NothingPalette(
    background = Color(0xFFEFECE6),
    surface = Color(0xFFFAF9F6),
    surfaceElevated = Color(0xFFFFFFFF),
    invertedSurface = Color(0xFF141416),
    invertedOnSurface = Color(0xFFF4F4F6),
    textPrimary = Color(0xFF111113),
    textSecondary = Color(0xFF63636A),
    textTertiary = Color(0xFFA0A0A8),
    border = Color(0x24111113),
    dotGrid = Color(0x20111113),
    scrim = Color(0x47111113),
    accentRed = CmfSignalOrange,
    isDark = false,
    glassSurface = Color(0xD9FFFFFF),
    glassBorderTop = Color.White.copy(alpha = 0.92f),
    glassBorderBottom = Color(0x14121210),
)

val CmfStudioCeramicDarkPalette = NothingPalette(
    background = Color(0xFF0B0B0D),
    surface = Color(0xFF151518),
    surfaceElevated = Color(0xFF1E1E23),
    invertedSurface = Color(0xFF151518),
    invertedOnSurface = Color(0xFFF5F5F2),
    textPrimary = Color(0xFFF5F5F2),
    textSecondary = Color(0xFFA0A0A8),
    textTertiary = Color(0xFF64646D),
    border = Color(0x24FFFFFF),
    dotGrid = Color(0x16FFFFFF),
    scrim = Color(0xA80B0B0D),
    accentRed = CmfSignalOrange,
    isDark = true,
    isCmfCeramic = true,
    glassSurface = Color(0xBF141518),
    glassBorderTop = Color.White.copy(alpha = 0.20f),
    glassBorderBottom = Color.White.copy(alpha = 0.04f),
)

val CmfStudioCeramicLightPalette = NothingPalette(
    background = Color(0xFFF2EFE9),
    surface = Color(0xFFFAF8F4),
    surfaceElevated = Color(0xFFFFFFFF),
    invertedSurface = Color(0xFF141416),
    invertedOnSurface = Color(0xFFF5F5F2),
    textPrimary = Color(0xFF141416),
    textSecondary = Color(0xFF5A5854),
    textTertiary = Color(0xFF8C8982),
    border = Color(0x1F141416),
    dotGrid = Color(0x18141416),
    scrim = Color(0x47141416),
    accentRed = CmfSignalOrange,
    isDark = false,
    isCmfCeramic = true,
    glassSurface = Color(0xD9FFFFFF),
    glassBorderTop = Color.White.copy(alpha = 0.92f),
    glassBorderBottom = Color(0x14121210),
)

val ClaudeTerracotta = Color(0xFFD97757)
val ClaudeTerracottaDark = Color(0xFFDE7C5A)

val ClaudeParchmentLightPalette = NothingPalette(
    background = Color(0xFFF4F3EE),
    surface = Color(0xFFFAF9F5),
    surfaceElevated = Color(0xFFEBE8DF),
    invertedSurface = Color(0xFF191816),
    invertedOnSurface = Color(0xFFF4F3EE),
    textPrimary = Color(0xFF141413),
    textSecondary = Color(0xFF66645E),
    textTertiary = Color(0xFF9C988E),
    border = Color(0xFFDEDAD0),
    dotGrid = Color(0x14141413),
    scrim = Color(0x47191816),
    accentRed = ClaudeTerracotta,
    isDark = false,
    glassSurface = Color(0xEBFAF9F5),
    glassBorderTop = Color.White.copy(alpha = 0.92f),
    glassBorderBottom = Color(0x26141413),
)

val ClaudeNocturneDarkPalette = NothingPalette(
    background = Color(0xFF191816),
    surface = Color(0xFF23221F),
    surfaceElevated = Color(0xFF2D2B27),
    invertedSurface = Color(0xFFF4F3EE),
    invertedOnSurface = Color(0xFF141413),
    textPrimary = Color(0xFFF2EFE9),
    textSecondary = Color(0xFFA8A39A),
    textTertiary = Color(0xFF706C64),
    border = Color(0xFF3A3732),
    dotGrid = Color(0x16F2EFE9),
    scrim = Color(0xB3121110),
    accentRed = ClaudeTerracottaDark,
    isDark = true,
    glassSurface = Color(0xD923221F),
    glassBorderTop = Color(0x33F2EFE9),
    glassBorderBottom = Color(0x12000000),
)

/**
 * Nothing OS × iOS Frosted Glass surface modifier with 0.75dp specular rim & top inner sheen.
 */
fun Modifier.nothingEditorialGlass(
    palette: NothingPalette,
    cornerRadius: Dp = 26.dp,
    elevated: Boolean = false,
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    val fillColor = if (elevated) {
        palette.surfaceElevated.copy(alpha = if (palette.isDark) 0.78f else 0.88f)
    } else {
        palette.glassSurface
    }
    val topSheenBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (palette.isDark) 0.06f else 0.18f),
            Color.Transparent,
        ),
    )
    val rimBrush = Brush.verticalGradient(
        colors = listOf(palette.glassBorderTop, palette.glassBorderBottom),
    )
    return this
        .clip(shape)
        .background(color = fillColor, shape = shape)
        .background(brush = topSheenBrush, shape = shape)
        .border(width = 0.75.dp, brush = rimBrush, shape = shape)
}

@Composable
fun Modifier.nothingEditorialGlass(
    cornerRadius: Dp = 26.dp,
    elevated: Boolean = false,
): Modifier = nothingEditorialGlass(
    palette = LocalNothingPalette.current,
    cornerRadius = cornerRadius,
    elevated = elevated,
)

enum class ThemeMode(val label: String) {
    LIGHT("Claro"),
    DARK("Oscuro"),
    AUTO_SYSTEM("Automático (Sistema)"),
    AUTO_SCHEDULE("Automático (Horario)"),
}

/**
 * 15 curated Nothing OS x CMF x Niagara visual skins.
 */
enum class NothingSkin(
    val label: String,
    val accentOverride: Color? = null,
    val dotAlphaMultiplier: Float = 1f,
    val bgTint: Color? = null,
    val forceDark: Boolean? = null,
    val darkPaletteOverride: NothingPalette? = null,
    val lightPaletteOverride: NothingPalette? = null,
) {
    NOTHING_PURE_DARK("Nothing Puro Oscuro", forceDark = true),
    NOTHING_PURE_LIGHT("Nothing Puro Claro", forceDark = false),
    AUTO_DINAMICO("Auto Dinámico", forceDark = null),
    OLED_SIGILO("OLED Sigilo", dotAlphaMultiplier = 0.45f, forceDark = true),
    MATRIZ_INTENSIVA("Matriz Punteada", dotAlphaMultiplier = 1.65f),
    ACENTO_CARMESI("Carmesí Pro", accentOverride = Color(0xFFE62028)),
    PAPEL_CALIDO("Papel Cálido", bgTint = Color(0xFFF5F2EB), forceDark = false),
    GRAFITO_INDUSTRIAL(
        label = "Grafito Industrial",
        forceDark = true,
        darkPaletteOverride = GrafitoIndustrialPalette,
    ),
    ALTO_CONTRASTE("Alto Contraste", dotAlphaMultiplier = 1.35f),
    TINTA_MINIMAL("Tinta Minimal", dotAlphaMultiplier = 0.0f),
    BRUMA_NOCTURNA("Bruma Nocturna", bgTint = Color(0xFF080A0F), accentOverride = Color(0xFFFF3B30), forceDark = true),
    ESTUDIO_GRIS("Estudio Gris", bgTint = Color(0xFFE9E9EC), forceDark = false),
    NUCLEO_MONOCROMO("Núcleo Monocromo", accentOverride = Color(0xFF9E9E9E)),
    CMF_ANODIZED_TACTILE(
        label = "CMF Anodizado",
        accentOverride = CmfSignalOrange,
        darkPaletteOverride = CmfAnodizedDarkPalette,
        lightPaletteOverride = CmfAnodizedLightPalette,
    ),
    CMF_STUDIO_CERAMIC(
        label = "CMF Studio Cerámica",
        darkPaletteOverride = CmfStudioCeramicDarkPalette,
        lightPaletteOverride = CmfStudioCeramicLightPalette,
    ),
    CLAUDE_ATELIER(
        label = "Claude Atelier",
        dotAlphaMultiplier = 0.25f,
        darkPaletteOverride = ClaudeNocturneDarkPalette,
        lightPaletteOverride = ClaudeParchmentLightPalette,
    ),
}

/**
 * 3 Complete Pre-Configured Flagship UI Architectures (+ Classic Aura fallback).
 */
enum class LauncherExperience(
    val codeNumber: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val recommendedSkin: NothingSkin,
    val recommendedThemeMode: ThemeMode,
    val recommendedFontPackName: String,
    val recommendedMotionPresetName: String,
    val recommendedWaveStyleName: String,
) {
    NOTHING_PURE_MATRIX(
        codeNumber = "01",
        title = "Nothing Pure Matrix",
        subtitle = "Lienzo OLED puro sin cajas · Regla calibrada de 1dp · Infografía matricial desplegable y arco A–Z Gaussiano.",
        badge = "SIN CAJAS · OLED PURO",
        recommendedSkin = NothingSkin.NOTHING_PURE_DARK,
        recommendedThemeMode = ThemeMode.DARK,
        recommendedFontPackName = "NOTHING_OS",
        recommendedMotionPresetName = "NOTHING",
        recommendedWaveStyleName = "NOTHING_DOT_MATRIX",
    ),
    IOS_SPATIAL_GLASS(
        codeNumber = "02",
        title = "iOS 18 Liquid Glass × Nothing",
        subtitle = "Vidrio óptico multicapa sobre cáusticas vivas · 2 Squircles simétricos · Lupa translúcida A–Z y Dynamic Island.",
        badge = "LIQUID GLASS · ESPACIAL",
        recommendedSkin = NothingSkin.GRAFITO_INDUSTRIAL,
        recommendedThemeMode = ThemeMode.DARK,
        recommendedFontPackName = "SAN_FRANCISCO",
        recommendedMotionPresetName = "CALM",
        recommendedWaveStyleName = "NIAGARA_SILK",
    ),
    CMF_TACTILE_INSTRUMENT(
        codeNumber = "03",
        title = "CMF × Teenage Engineering",
        subtitle = "Instrumento físico Braun en cerámica o carbón · Micro-dial de 60 ticks · Ventana LCD giratoria y rueda semicircular A–Z.",
        badge = "HARDWARE TÁCTIL · CMF",
        recommendedSkin = NothingSkin.CMF_STUDIO_CERAMIC,
        recommendedThemeMode = ThemeMode.LIGHT,
        recommendedFontPackName = "SPACE_GROTESK",
        recommendedMotionPresetName = "SNAPPY",
        recommendedWaveStyleName = "DIAL_ARC",
    ),
    CLAUDE_ATELIER(
        codeNumber = "04",
        title = "Claude Editorial Atelier",
        subtitle = "Estética literaria Anthropic en papiro cálido o espresso nocturno · Newsreader Serif · Terracota #D97757 y barra prompt.",
        badge = "ANTHROPIC · PAPIRO & TERRACOTA",
        recommendedSkin = NothingSkin.CLAUDE_ATELIER,
        recommendedThemeMode = ThemeMode.LIGHT,
        recommendedFontPackName = "CLAUDE_EDITORIAL",
        recommendedMotionPresetName = "CALM",
        recommendedWaveStyleName = "NIAGARA_SILK",
    ),
    CLASSIC_AURA(
        codeNumber = "00",
        title = "Aura Modular Clásico",
        subtitle = "Diseño modular original con widgets redimensionables estilo Nova y 3 estilos de dock.",
        badge = "CLÁSICO",
        recommendedSkin = NothingSkin.AUTO_DINAMICO,
        recommendedThemeMode = ThemeMode.AUTO_SYSTEM,
        recommendedFontPackName = "NOTHING_OS",
        recommendedMotionPresetName = "NOTHING",
        recommendedWaveStyleName = "KINETIC_LENS_3D",
    );

    companion object {
        fun fromName(raw: String?): LauncherExperience =
            entries.firstOrNull { it.name == raw } ?: NOTHING_PURE_MATRIX
    }
}

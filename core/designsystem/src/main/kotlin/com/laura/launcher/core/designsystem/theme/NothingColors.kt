package com.laura.launcher.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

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
    GRAFITO_INDUSTRIAL("Grafito Industrial", bgTint = Color(0xFF0E0F11), forceDark = true),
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
}

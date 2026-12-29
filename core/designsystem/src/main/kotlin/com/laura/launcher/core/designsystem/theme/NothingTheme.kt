package com.laura.launcher.core.designsystem.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.laura.launcher.core.designsystem.R
import com.laura.launcher.core.designsystem.motion.MotionConfig
import java.time.LocalTime

val LocalNothingPalette = staticCompositionLocalOf { DarkNothingPalette }
val LocalMotionConfig = staticCompositionLocalOf { MotionConfig() }
val LocalBodyFontFamily = staticCompositionLocalOf { SpaceGroteskFontFamily }
val LocalMonoFontFamily = staticCompositionLocalOf { NType82MonoFontFamily }
val LocalDotFontFamily = staticCompositionLocalOf { Ndot57FontFamily }

val DotoFontFamily = FontFamily(Font(R.font.doto, FontWeight.Normal))
val SpaceGroteskFontFamily = FontFamily(Font(R.font.space_grotesk, FontWeight.Normal))
val Ndot57FontFamily = FontFamily(Font(R.font.ndot_57, FontWeight.Normal))
val NType82FontFamily = FontFamily(Font(R.font.ntype_82, FontWeight.Normal))
val NType82MonoFontFamily = FontFamily(Font(R.font.ntype_82_mono, FontWeight.Normal))
val LetteraMonoFontFamily = FontFamily(Font(R.font.lettera_mono, FontWeight.Normal))
val UbuntuFontFamily = FontFamily(Font(R.font.ubuntu_regular, FontWeight.Normal))
val SanFranciscoFontFamily = FontFamily(Font(R.font.sf_pro, FontWeight.Normal))
val OnePlusSansFontFamily = FontFamily(Font(R.font.oneplus_sans, FontWeight.Normal))

val NewsreaderFontFamily = FontFamily(
    Font(R.font.newsreader, FontWeight.Light, FontStyle.Normal),
    Font(R.font.newsreader, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.newsreader, FontWeight.Medium, FontStyle.Normal),
    Font(R.font.newsreader, FontWeight.SemiBold, FontStyle.Normal),
    Font(R.font.newsreader_italic, FontWeight.Light, FontStyle.Italic),
    Font(R.font.newsreader_italic, FontWeight.Normal, FontStyle.Italic),
    Font(R.font.newsreader_italic, FontWeight.Medium, FontStyle.Italic),
)

val InstrumentSansFontFamily = FontFamily(
    Font(R.font.instrument_sans, FontWeight.Normal),
    Font(R.font.instrument_sans, FontWeight.Medium),
    Font(R.font.instrument_sans, FontWeight.SemiBold),
    Font(R.font.instrument_sans, FontWeight.Bold),
)

val IbmPlexMonoFontFamily = FontFamily(
    Font(R.font.ibm_plex_mono, FontWeight.Normal),
    Font(R.font.ibm_plex_mono_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_mono_medium, FontWeight.SemiBold),
)

val LocalSerifFontFamily = staticCompositionLocalOf { NewsreaderFontFamily }

enum class LauncherFontPack(val label: String) {
    NOTHING_OS("Nothing OS (NType + Ndot)"),
    CLAUDE_EDITORIAL("Claude Editorial (Newsreader + Instrument)"),
    UBUNTU("Ubuntu"),
    SAN_FRANCISCO("San Francisco (iOS)"),
    ONEPLUS_SANS("OnePlus Sans"),
    SPACE_GROTESK("Space Grotesk"),
}

@Composable
fun resolveIsDark(mode: ThemeMode): Boolean = when (mode) {
    ThemeMode.DARK -> true
    ThemeMode.LIGHT -> false
    ThemeMode.AUTO_SYSTEM -> isSystemInDarkTheme()
    ThemeMode.AUTO_SCHEDULE -> {
        val hour = LocalTime.now().hour
        hour >= 19 || hour < 7
    }
}

@Composable
fun NothingNiagaraTheme(
    themeMode: ThemeMode = ThemeMode.AUTO_SYSTEM,
    skin: NothingSkin = NothingSkin.AUTO_DINAMICO,
    fontPack: LauncherFontPack = LauncherFontPack.NOTHING_OS,
    motionConfig: MotionConfig = MotionConfig(),
    content: @Composable () -> Unit,
) {
    val isDark = skin.forceDark ?: resolveIsDark(themeMode)
    val base = if (isDark) {
        skin.darkPaletteOverride ?: DarkNothingPalette
    } else {
        skin.lightPaletteOverride ?: LightNothingPalette
    }
    val targetPalette = base.copy(
        background = skin.bgTint ?: base.background,
        accentRed = skin.accentOverride ?: base.accentRed,
        dotGrid = base.dotGrid.copy(alpha = (base.dotGrid.alpha * skin.dotAlphaMultiplier).coerceIn(0f, 0.5f)),
    )

    val bgAnim by animateColorAsState(targetPalette.background, motionConfig.tweenSpec(280), label = "bg")
    val surfaceAnim by animateColorAsState(targetPalette.surface, motionConfig.tweenSpec(280), label = "surface")
    val glassSurfaceAnim by animateColorAsState(targetPalette.glassSurface, motionConfig.tweenSpec(280), label = "glassSurface")
    val textAnim by animateColorAsState(targetPalette.textPrimary, motionConfig.tweenSpec(280), label = "text")

    val palette = targetPalette.copy(
        background = bgAnim,
        surface = surfaceAnim,
        glassSurface = glassSurfaceAnim,
        textPrimary = textAnim,
    )

    val bodyFont = when (fontPack) {
        LauncherFontPack.NOTHING_OS -> NType82FontFamily
        LauncherFontPack.CLAUDE_EDITORIAL -> InstrumentSansFontFamily
        LauncherFontPack.UBUNTU -> UbuntuFontFamily
        LauncherFontPack.SAN_FRANCISCO -> SanFranciscoFontFamily
        LauncherFontPack.ONEPLUS_SANS -> OnePlusSansFontFamily
        LauncherFontPack.SPACE_GROTESK -> SpaceGroteskFontFamily
    }
    val monoFont = when (fontPack) {
        LauncherFontPack.NOTHING_OS -> NType82MonoFontFamily
        LauncherFontPack.CLAUDE_EDITORIAL -> IbmPlexMonoFontFamily
        else -> LetteraMonoFontFamily
    }

    val typography = Typography(
        displaySmall = TextStyle(
            fontFamily = Ndot57FontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 28.sp,
            letterSpacing = 1.sp,
        ),
        titleLarge = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = 24.sp,
            letterSpacing = (-0.36).sp,
        ),
        titleMedium = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = 18.sp,
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
        ),
        labelSmall = TextStyle(
            fontFamily = monoFont,
            fontWeight = FontWeight.Normal,
            fontSize = 10.sp,
            letterSpacing = 1.2.sp,
        ),
    )

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = palette.textPrimary,
            onPrimary = palette.background,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            error = palette.accentRed,
        )
    } else {
        lightColorScheme(
            primary = palette.textPrimary,
            onPrimary = palette.background,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            error = palette.accentRed,
        )
    }

    CompositionLocalProvider(
        LocalNothingPalette provides palette,
        LocalMotionConfig provides motionConfig,
        LocalBodyFontFamily provides bodyFont,
        LocalMonoFontFamily provides monoFont,
        LocalDotFontFamily provides Ndot57FontFamily,
        LocalSerifFontFamily provides NewsreaderFontFamily,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content,
        )
    }
}

package com.laura.launcher.core.designsystem.motion

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Immutable
import kotlin.math.roundToInt

val CalmSharpEasing: CubicBezierEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

enum class MotionPreset(val label: String) {
    CALM("Calma"),
    NOTHING("Nothing"),
    SNAPPY("Ágil"),
    MINIMAL("Mínimo"),
    OFF("Desactivado"),
}

enum class AppOpenStyle(val label: String) {
    SCALE_FROM_ITEM("Escala"),
    CIRCULAR_REVEAL("Revelado circular"),
    FADE("Fundido"),
    NONE("Instantáneo"),
}

enum class WaveAnimationStyle(val label: String) {
    TYPEWRITER_SNAP("Typewriter Snap"),
    GLYPH_INVERSION("Glyph Inversion"),
    OSCILLOSCOPE_WAVE("Oscilloscope Wave"),
    HARDWARE_BRACKETS("Hardware Brackets"),
    NIAGARA_SILK("Niagara Silk"),
    NOTHING_DOT_MATRIX("Nothing Dot-Matrix"),
    WINDOWS_METRO("Windows Metro"),
    MINIMAL_HORIZON("Minimal Horizon"),
    GLYPH_SNAP("Glyph Snap"),
    KINETIC_LENS_3D("Kinetic Lens 3D"),
    PULSE_RIBBON("Pulse Ribbon"),
    LASER_TETHER("Hilo Láser Rojo"),
    ACCORDION_PUSH("Acordeón Magnético"),
    DIAL_ARC("Arco Orbital"),
    LED_SPOTLIGHT("Foco Dot-Matrix"),
    INERTIA_TILT_3D("Inclinación 3D"),
}

@Immutable
data class MotionConfig(
    val preset: MotionPreset = MotionPreset.NOTHING,
    val speedScale: Float = 1.0f,
    val stiffness: Float = 420f,
    val dampingRatio: Float = 0.78f,
    val waveIntensity: Float = 1.0f,
    val waveStyle: WaveAnimationStyle = WaveAnimationStyle.KINETIC_LENS_3D,
    val staggerMs: Int = 22,
    val appOpenStyle: AppOpenStyle = AppOpenStyle.SCALE_FROM_ITEM,
    val hapticsEnabled: Boolean = true,
    val lock144Hz: Boolean = true,
    val dotGridRippleEnabled: Boolean = false,
    val folderStaggerUnfold: Boolean = false,
    val atmosphericDotGridEnabled: Boolean = true,
    val launchRippleEnabled: Boolean = true,
    val oledContrastVignetteEnabled: Boolean = true,
    val oledChromaMood: String = "OLED_PURO",
    val oledVignetteIntensity: Float = 0.65f,
    val oledDotMaskEnabled: Boolean = true,
    val glyphEdgesEnabled: Boolean = true,
) {
    val isOff: Boolean get() = preset == MotionPreset.OFF

    fun withPresetPreservingToggles(newPreset: MotionPreset): MotionConfig =
        fromPreset(newPreset).copy(
            oledContrastVignetteEnabled = oledContrastVignetteEnabled,
            oledChromaMood = oledChromaMood,
            oledVignetteIntensity = oledVignetteIntensity,
            oledDotMaskEnabled = oledDotMaskEnabled,
            dotGridRippleEnabled = dotGridRippleEnabled,
            folderStaggerUnfold = folderStaggerUnfold,
            atmosphericDotGridEnabled = atmosphericDotGridEnabled,
            launchRippleEnabled = launchRippleEnabled,
            waveStyle = waveStyle,
            hapticsEnabled = hapticsEnabled,
            lock144Hz = lock144Hz,
            glyphEdgesEnabled = glyphEdgesEnabled,
        )

    fun scaledMs(baseMs: Int): Int =
        if (isOff) 0 else (baseMs / speedScale.coerceIn(0.5f, 2.0f)).roundToInt().coerceAtLeast(1)

    /** Tip #10 (Doherty Threshold): garantiza que el feedback interactivo responda en < 400 ms. */
    fun dohertyMs(baseMs: Int): Int =
        if (isOff) 0 else scaledMs(baseMs).coerceAtMost(360)

    fun <T> springSpec(visibilityThreshold: T? = null): FiniteAnimationSpec<T> =
        if (isOff) {
            snap()
        } else {
            spring(
                dampingRatio = dampingRatio.coerceIn(0.4f, 1.0f),
                stiffness = (stiffness * speedScale).coerceIn(100f, 1500f),
                visibilityThreshold = visibilityThreshold,
            )
        }

    fun <T> tweenSpec(baseMs: Int = 220): FiniteAnimationSpec<T> =
        if (isOff) snap() else tween(durationMillis = scaledMs(baseMs))

    fun <T> enterTweenSpec(baseMs: Int = 240): FiniteAnimationSpec<T> =
        if (isOff) snap() else tween(durationMillis = scaledMs(baseMs), easing = EnterEasing)

    fun <T> exitTweenSpec(baseMs: Int = 160): FiniteAnimationSpec<T> =
        if (isOff) snap() else tween(durationMillis = scaledMs(baseMs), easing = ExitEasing)

    companion object {
        private val EnterEasing = CalmSharpEasing
        private val ExitEasing = CubicBezierEasing(0.7f, 0f, 0.84f, 0f)
        fun fromPreset(preset: MotionPreset): MotionConfig = when (preset) {
            MotionPreset.CALM -> MotionConfig(
                preset = preset,
                speedScale = 0.8f,
                stiffness = 260f,
                dampingRatio = 0.88f,
                waveIntensity = 0.75f,
                staggerMs = 34,
                appOpenStyle = AppOpenStyle.FADE,
                hapticsEnabled = true,
                lock144Hz = false,
            )
            MotionPreset.NOTHING -> MotionConfig(
                preset = preset,
                speedScale = 1.0f,
                stiffness = 420f,
                dampingRatio = 0.78f,
                waveIntensity = 1.0f,
                staggerMs = 22,
                appOpenStyle = AppOpenStyle.SCALE_FROM_ITEM,
                hapticsEnabled = true,
                lock144Hz = true,
            )
            MotionPreset.SNAPPY -> MotionConfig(
                preset = preset,
                speedScale = 1.4f,
                stiffness = 780f,
                dampingRatio = 0.72f,
                waveIntensity = 1.25f,
                staggerMs = 12,
                appOpenStyle = AppOpenStyle.SCALE_FROM_ITEM,
                hapticsEnabled = true,
                lock144Hz = true,
            )
            MotionPreset.MINIMAL -> MotionConfig(
                preset = preset,
                speedScale = 1.2f,
                stiffness = Spring.StiffnessMedium,
                dampingRatio = Spring.DampingRatioNoBouncy,
                waveIntensity = 0.35f,
                staggerMs = 0,
                appOpenStyle = AppOpenStyle.FADE,
                hapticsEnabled = false,
                lock144Hz = false,
            )
            MotionPreset.OFF -> MotionConfig(
                preset = preset,
                speedScale = 2.0f,
                stiffness = Spring.StiffnessHigh,
                dampingRatio = 1.0f,
                waveIntensity = 0f,
                staggerMs = 0,
                appOpenStyle = AppOpenStyle.NONE,
                hapticsEnabled = false,
                lock144Hz = false,
            )
        }
    }
}

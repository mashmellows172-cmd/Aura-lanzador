package com.laura.launcher.core.data.model

import android.os.UserHandle
import kotlinx.serialization.Serializable

data class AppEntry(
    val packageName: String,
    val activityName: String,
    val label: String,
    val customLabel: String = "",
    val userHandle: UserHandle? = null,
    val isFavorite: Boolean = false,
    val favoriteOrder: Int = Int.MAX_VALUE,
    val isHidden: Boolean = false,
) {
    val displayLabel: String
        get() = customLabel.ifBlank { label }

    val sortKey: Char
        get() = displayLabel.trim().firstOrNull()?.uppercaseChar()?.let {
            if (it in 'A'..'Z') it else '#'
        } ?: '#'
}

@Serializable
data class AppFolder(
    val id: String,
    val name: String,
    val packages: List<String> = emptyList(),
)

@Serializable
data class DockSlotSpec(
    val type: String,
    val packageName: String = "",
    val label: String = "",
)

const val DEFAULT_DOCK_SLOTS_JSON =
    """[{"type":"AI"},{"type":"TORCH"},{"type":"CALC"}]"""

const val DEFAULT_WIDGET_LAYOUT_JSON =
    """[{"id":"NOTHING_KINETIC_ACCORDION","enabled":true,"order":0,"heightDp":110,"widthFraction":1.0},{"id":"CMF_DOCK","enabled":false,"order":1,"heightDp":116,"widthFraction":1.0},{"id":"CMF_SPLIT","enabled":false,"order":2,"heightDp":124,"widthFraction":1.0}]"""

@Serializable
data class LauncherPreferences(
    val themeModeName: String = "AUTO_SYSTEM",
    val skinName: String = "AUTO_DINAMICO",
    val fontPackName: String = "NOTHING_OS",
    val motionPresetName: String = "NOTHING",
    val speedScale: Float = 1.0f,
    val stiffness: Float = 420f,
    val dampingRatio: Float = 0.78f,
    val waveIntensity: Float = 1.0f,
    val waveStyleName: String = "KINETIC_LENS_3D",
    val staggerMs: Int = 22,
    val appOpenStyleName: String = "SCALE_FROM_ITEM",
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
    val leftHandedScroller: Boolean = false,
    val showTempNotificationApps: Boolean = false,
    val showDrawerIcons: Boolean = true,
    val showHomeIcons: Boolean = true,
    val showWidgetIcons: Boolean = true,
    val appTextScale: Float = 1.0f,
    val clockScale: Float = 1.0f,
    val showMonochromeIcons: Boolean = false,
    val showDotMatrixIcons: Boolean = false,
    val dockPillStyleName: String = "GLYPH_CAPSULE",
    val dockRightTool: String = "CALC",
    val swipeDownAction: String = "NOTIFICACIONES",
    val swipeUpAction: String = "GEMINI",
    val doubleTapAction: String = "AJUSTES",
    val torchHoldOnly: Boolean = false,
    val oledNightGuardEnabled: Boolean = true,
    val appUsageCounts: Map<String, Int> = emptyMap(),
    val azRailHeightFraction: Float = 0.62f,
    val azRailBottomOffsetDp: Int = 92,
    val favoritePackages: List<String> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val geminiModel: String = "gemini-2.5-flash",
    val appAliases: Map<String, String> = emptyMap(),
    val foldersJson: String = "[]",
    val widgetLayoutJson: String = DEFAULT_WIDGET_LAYOUT_JSON,
    val profileMode: String = "AUTO",
    val experienceName: String = "NOTHING_PURE_MATRIX",
    val selectedAiProvider: String = "CLAUDE",
    val dockSlotsJson: String = DEFAULT_DOCK_SLOTS_JSON,
)

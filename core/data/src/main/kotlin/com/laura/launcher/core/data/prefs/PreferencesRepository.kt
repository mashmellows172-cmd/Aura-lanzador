package com.laura.launcher.core.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.laura.launcher.core.data.model.DEFAULT_DOCK_SLOTS_JSON
import com.laura.launcher.core.data.model.DEFAULT_WIDGET_LAYOUT_JSON
import com.laura.launcher.core.data.model.LauncherPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "nothing_niagara_prefs")

@Singleton
class PreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SKIN = stringPreferencesKey("skin")
        val FONT_PACK = stringPreferencesKey("font_pack")
        val MOTION_PRESET = stringPreferencesKey("motion_preset")
        val SPEED_SCALE = floatPreferencesKey("speed_scale")
        val STIFFNESS = floatPreferencesKey("stiffness")
        val DAMPING = floatPreferencesKey("damping")
        val WAVE_INTENSITY = floatPreferencesKey("wave_intensity")
        val WAVE_STYLE = stringPreferencesKey("wave_style")
        val STAGGER_MS = intPreferencesKey("stagger_ms")
        val APP_OPEN_STYLE = stringPreferencesKey("app_open_style")
        val HAPTICS = booleanPreferencesKey("haptics")
        val LOCK_144HZ = booleanPreferencesKey("lock_144hz")
        val DOT_GRID_RIPPLE = booleanPreferencesKey("dot_grid_ripple")
        val FOLDER_UNFOLD = booleanPreferencesKey("folder_unfold")
        val ATMOS_DOT_GRID = booleanPreferencesKey("atmos_dot_grid")
        val LAUNCH_RIPPLE = booleanPreferencesKey("launch_ripple")
        val OLED_CONTRAST_VIGNETTE = booleanPreferencesKey("oled_contrast_vignette")
        val OLED_CHROMA_MOOD = stringPreferencesKey("oled_chroma_mood")
        val OLED_VIGNETTE_INTENSITY = floatPreferencesKey("oled_vignette_intensity")
        val OLED_DOT_MASK = booleanPreferencesKey("oled_dot_mask")
        val GLYPH_EDGES = booleanPreferencesKey("glyph_edges")
        val LEFT_HANDED = booleanPreferencesKey("left_handed")
        val TEMP_NOTIF_APPS = booleanPreferencesKey("temp_notif_apps")
        val DRAWER_ICONS = booleanPreferencesKey("drawer_icons")
        val HOME_ICONS = booleanPreferencesKey("home_icons")
        val WIDGET_ICONS = booleanPreferencesKey("widget_icons")
        val APP_TEXT_SCALE = floatPreferencesKey("app_text_scale")
        val CLOCK_SCALE = floatPreferencesKey("clock_scale")
        val MONO_ICONS = booleanPreferencesKey("mono_icons")
        val DOT_MATRIX_ICONS = booleanPreferencesKey("dot_matrix_icons")
        val DOCK_PILL_STYLE = stringPreferencesKey("dock_pill_style")
        val DOCK_RIGHT_TOOL = stringPreferencesKey("dock_right_tool")
        val SWIPE_DOWN = stringPreferencesKey("swipe_down")
        val SWIPE_UP = stringPreferencesKey("swipe_up")
        val DOUBLE_TAP = stringPreferencesKey("double_tap")
        val TORCH_HOLD_ONLY = booleanPreferencesKey("torch_hold_only")
        val OLED_NIGHT_GUARD = booleanPreferencesKey("oled_night_guard")
        val APP_USAGE_JSON = stringPreferencesKey("app_usage_json")
        val AZ_RAIL_HEIGHT = floatPreferencesKey("az_rail_height")
        val AZ_RAIL_BOTTOM = intPreferencesKey("az_rail_bottom")
        val FAVORITES = stringPreferencesKey("favorites_csv")
        val HIDDEN = stringPreferencesKey("hidden_csv")
        val GEMINI_MODEL = stringPreferencesKey("gemini_model")
        val APP_ALIASES = stringPreferencesKey("app_aliases_json")
        val FOLDERS_JSON = stringPreferencesKey("folders_json")
        val WIDGET_LAYOUT_JSON = stringPreferencesKey("widget_layout_json")
        val PROFILE_MODE = stringPreferencesKey("profile_mode")
        val SIMPLIFIED_HOME_V1 = booleanPreferencesKey("simplified_home_v1")
        val EXPERIENCE = stringPreferencesKey("launcher_experience")
        val SELECTED_AI_PROVIDER = stringPreferencesKey("selected_ai_provider")
        val DOCK_SLOTS_JSON = stringPreferencesKey("dock_slots_json")
    }

    val preferences: Flow<LauncherPreferences> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { p ->
        LauncherPreferences(
            themeModeName = p[Keys.THEME_MODE] ?: "AUTO_SYSTEM",
            skinName = p[Keys.SKIN] ?: "AUTO_DINAMICO",
            fontPackName = p[Keys.FONT_PACK] ?: "NOTHING_OS",
            motionPresetName = p[Keys.MOTION_PRESET] ?: "NOTHING",
            speedScale = p[Keys.SPEED_SCALE] ?: 1.0f,
            stiffness = p[Keys.STIFFNESS] ?: 420f,
            dampingRatio = p[Keys.DAMPING] ?: 0.78f,
            waveIntensity = p[Keys.WAVE_INTENSITY] ?: 1.0f,
            waveStyleName = p[Keys.WAVE_STYLE] ?: "KINETIC_LENS_3D",
            staggerMs = p[Keys.STAGGER_MS] ?: 22,
            appOpenStyleName = p[Keys.APP_OPEN_STYLE] ?: "SCALE_FROM_ITEM",
            hapticsEnabled = p[Keys.HAPTICS] ?: true,
            lock144Hz = p[Keys.LOCK_144HZ] ?: true,
            dotGridRippleEnabled = p[Keys.DOT_GRID_RIPPLE] ?: false,
            folderStaggerUnfold = p[Keys.FOLDER_UNFOLD] ?: false,
            atmosphericDotGridEnabled = p[Keys.ATMOS_DOT_GRID] ?: true,
            launchRippleEnabled = p[Keys.LAUNCH_RIPPLE] ?: true,
            oledContrastVignetteEnabled = p[Keys.OLED_CONTRAST_VIGNETTE] ?: true,
            oledChromaMood = p[Keys.OLED_CHROMA_MOOD] ?: "OLED_PURO",
            oledVignetteIntensity = (p[Keys.OLED_VIGNETTE_INTENSITY] ?: 0.65f).coerceIn(0f, 1f),
            oledDotMaskEnabled = p[Keys.OLED_DOT_MASK] ?: true,
            glyphEdgesEnabled = p[Keys.GLYPH_EDGES] ?: true,
            leftHandedScroller = p[Keys.LEFT_HANDED] ?: false,
            showTempNotificationApps = p[Keys.TEMP_NOTIF_APPS] ?: false,
            showDrawerIcons = p[Keys.DRAWER_ICONS] ?: true,
            showHomeIcons = p[Keys.HOME_ICONS] ?: true,
            showWidgetIcons = p[Keys.WIDGET_ICONS] ?: true,
            appTextScale = (p[Keys.APP_TEXT_SCALE] ?: 1.0f).coerceIn(0.80f, 1.35f),
            clockScale = (p[Keys.CLOCK_SCALE] ?: 1.0f).coerceIn(0.75f, 1.30f),
            showMonochromeIcons = p[Keys.MONO_ICONS] ?: false,
            showDotMatrixIcons = p[Keys.DOT_MATRIX_ICONS] ?: false,
            dockPillStyleName = p[Keys.DOCK_PILL_STYLE] ?: "GLYPH_CAPSULE",
            dockRightTool = p[Keys.DOCK_RIGHT_TOOL] ?: "CALC",
            swipeDownAction = p[Keys.SWIPE_DOWN] ?: "BUSQUEDA",
            swipeUpAction = p[Keys.SWIPE_UP] ?: "GEMINI",
            doubleTapAction = p[Keys.DOUBLE_TAP] ?: "AJUSTES",
            torchHoldOnly = p[Keys.TORCH_HOLD_ONLY] ?: false,
            oledNightGuardEnabled = p[Keys.OLED_NIGHT_GUARD] ?: true,
            appUsageCounts = decodeUsageCounts(p[Keys.APP_USAGE_JSON]),
            azRailHeightFraction = (p[Keys.AZ_RAIL_HEIGHT] ?: 0.62f).coerceIn(0.38f, 0.84f),
            azRailBottomOffsetDp = (p[Keys.AZ_RAIL_BOTTOM] ?: 92).coerceIn(64, 220),
            favoritePackages = p[Keys.FAVORITES]?.split(",")?.filter { it.isNotBlank() }.orEmpty(),
            hiddenPackages = p[Keys.HIDDEN]?.split(",")?.filter { it.isNotBlank() }?.toSet().orEmpty(),
            geminiModel = p[Keys.GEMINI_MODEL] ?: "deepseek-chat",
            appAliases = decodeAliases(p[Keys.APP_ALIASES]),
            foldersJson = p[Keys.FOLDERS_JSON]?.takeIf { it.isNotBlank() } ?: "[]",
            widgetLayoutJson = if (p[Keys.SIMPLIFIED_HOME_V1] == true) {
                p[Keys.WIDGET_LAYOUT_JSON]?.takeIf { it.isNotBlank() } ?: DEFAULT_WIDGET_LAYOUT_JSON
            } else {
                DEFAULT_WIDGET_LAYOUT_JSON
            },
            profileMode = p[Keys.PROFILE_MODE] ?: "AUTO",
            experienceName = p[Keys.EXPERIENCE] ?: "NOTHING_PURE_MATRIX",
            selectedAiProvider = p[Keys.SELECTED_AI_PROVIDER] ?: "CLAUDE",
            dockSlotsJson = p[Keys.DOCK_SLOTS_JSON]?.takeIf { it.isNotBlank() } ?: DEFAULT_DOCK_SLOTS_JSON,
        )
    }

    private fun decodeAliases(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching { json.decodeFromString<Map<String, String>>(raw) }.getOrDefault(emptyMap())
    }

    private fun decodeUsageCounts(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching { json.decodeFromString<Map<String, Int>>(raw) }.getOrDefault(emptyMap())
    }

    suspend fun updateThemeMode(modeName: String) {
        context.dataStore.edit { it[Keys.THEME_MODE] = modeName }
    }

    suspend fun updateSkin(skinName: String) {
        context.dataStore.edit { it[Keys.SKIN] = skinName }
    }

    suspend fun updateFontPack(fontPackName: String) {
        context.dataStore.edit { it[Keys.FONT_PACK] = fontPackName }
    }

    suspend fun updateMotion(
        presetName: String,
        speedScale: Float,
        stiffness: Float,
        dampingRatio: Float,
        waveIntensity: Float,
        staggerMs: Int,
        appOpenStyleName: String,
        hapticsEnabled: Boolean,
        lock144Hz: Boolean,
        dotGridRippleEnabled: Boolean = false,
        folderStaggerUnfold: Boolean = false,
        atmosphericDotGridEnabled: Boolean = true,
        launchRippleEnabled: Boolean = true,
        oledContrastVignetteEnabled: Boolean = true,
        oledChromaMood: String = "OLED_PURO",
        oledVignetteIntensity: Float = 0.65f,
        oledDotMaskEnabled: Boolean = true,
    ) {
        context.dataStore.edit {
            it[Keys.MOTION_PRESET] = presetName
            it[Keys.SPEED_SCALE] = speedScale
            it[Keys.STIFFNESS] = stiffness
            it[Keys.DAMPING] = dampingRatio
            it[Keys.WAVE_INTENSITY] = waveIntensity
            it[Keys.STAGGER_MS] = staggerMs
            it[Keys.APP_OPEN_STYLE] = appOpenStyleName
            it[Keys.HAPTICS] = hapticsEnabled
            it[Keys.LOCK_144HZ] = lock144Hz
            it[Keys.DOT_GRID_RIPPLE] = dotGridRippleEnabled
            it[Keys.FOLDER_UNFOLD] = folderStaggerUnfold
            it[Keys.ATMOS_DOT_GRID] = atmosphericDotGridEnabled
            it[Keys.LAUNCH_RIPPLE] = launchRippleEnabled
            it[Keys.OLED_CONTRAST_VIGNETTE] = oledContrastVignetteEnabled
            it[Keys.OLED_CHROMA_MOOD] = oledChromaMood
            it[Keys.OLED_VIGNETTE_INTENSITY] = oledVignetteIntensity.coerceIn(0f, 1f)
            it[Keys.OLED_DOT_MASK] = oledDotMaskEnabled
        }
    }

    suspend fun setWaveStyle(styleName: String) {
        context.dataStore.edit { it[Keys.WAVE_STYLE] = styleName }
    }

    suspend fun toggleFavorite(packageName: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES]?.split(",")?.filter { it.isNotBlank() }?.toMutableList()
                ?: mutableListOf()
            if (current.contains(packageName)) {
                current.remove(packageName)
            } else {
                current.add(packageName)
            }
            prefs[Keys.FAVORITES] = current.joinToString(",")
        }
    }

    suspend fun moveFavorite(packageName: String, direction: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES]?.split(",")?.filter { it.isNotBlank() }?.toMutableList()
                ?: return@edit
            val idx = current.indexOf(packageName)
            if (idx < 0) return@edit
            val targetIdx = (idx + direction).coerceIn(0, current.lastIndex)
            if (targetIdx == idx) return@edit
            val item = current.removeAt(idx)
            current.add(targetIdx, item)
            prefs[Keys.FAVORITES] = current.joinToString(",")
        }
    }

    suspend fun setTorchHoldOnly(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TORCH_HOLD_ONLY] = enabled }
    }

    suspend fun setOledNightGuard(enabled: Boolean) {
        context.dataStore.edit { it[Keys.OLED_NIGHT_GUARD] = enabled }
    }

    suspend fun setAzRailPosture(heightFraction: Float, bottomOffsetDp: Int) {
        context.dataStore.edit {
            it[Keys.AZ_RAIL_HEIGHT] = heightFraction.coerceIn(0.38f, 0.84f)
            it[Keys.AZ_RAIL_BOTTOM] = bottomOffsetDp.coerceIn(64, 220)
        }
    }

    suspend fun recordAppLaunch(packageName: String) {
        context.dataStore.edit { prefs ->
            val current = decodeUsageCounts(prefs[Keys.APP_USAGE_JSON]).toMutableMap()
            current[packageName] = (current[packageName] ?: 0) + 1
            prefs[Keys.APP_USAGE_JSON] = json.encodeToString(current)
        }
    }

    suspend fun toggleHidden(packageName: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.HIDDEN]?.split(",")?.filter { it.isNotBlank() }?.toMutableSet()
                ?: mutableSetOf()
            if (!current.add(packageName)) current.remove(packageName)
            prefs[Keys.HIDDEN] = current.joinToString(",")
        }
    }

    suspend fun setLeftHandedScroller(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LEFT_HANDED] = enabled }
    }

    suspend fun setGlyphEdgesEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.GLYPH_EDGES] = enabled }
    }

    suspend fun setShowTempNotificationApps(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TEMP_NOTIF_APPS] = enabled }
    }

    suspend fun setShowDrawerIcons(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DRAWER_ICONS] = enabled }
    }

    suspend fun setShowHomeIcons(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HOME_ICONS] = enabled }
    }

    suspend fun setShowWidgetIcons(enabled: Boolean) {
        context.dataStore.edit { it[Keys.WIDGET_ICONS] = enabled }
    }

    suspend fun setAppTextScale(scale: Float) {
        context.dataStore.edit { it[Keys.APP_TEXT_SCALE] = scale.coerceIn(0.80f, 1.35f) }
    }

    suspend fun setClockScale(scale: Float) {
        context.dataStore.edit { it[Keys.CLOCK_SCALE] = scale.coerceIn(0.75f, 1.30f) }
    }

    suspend fun setShowMonochromeIcons(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MONO_ICONS] = enabled }
    }

    suspend fun setShowDotMatrixIcons(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DOT_MATRIX_ICONS] = enabled }
    }

    suspend fun setDockPillStyle(styleName: String) {
        context.dataStore.edit { it[Keys.DOCK_PILL_STYLE] = styleName }
    }

    suspend fun setDockRightTool(toolId: String) {
        context.dataStore.edit { it[Keys.DOCK_RIGHT_TOOL] = toolId }
    }

    suspend fun setGestures(swipeDown: String, swipeUp: String, doubleTap: String) {
        context.dataStore.edit {
            it[Keys.SWIPE_DOWN] = swipeDown
            it[Keys.SWIPE_UP] = swipeUp
            it[Keys.DOUBLE_TAP] = doubleTap
        }
    }

    suspend fun setGeminiModel(model: String) {
        context.dataStore.edit { it[Keys.GEMINI_MODEL] = model }
    }

    suspend fun setSelectedAiProvider(providerId: String) {
        context.dataStore.edit { it[Keys.SELECTED_AI_PROVIDER] = providerId }
    }

    suspend fun saveDockSlotsJson(jsonStr: String) {
        context.dataStore.edit {
            it[Keys.DOCK_SLOTS_JSON] = jsonStr.ifBlank { DEFAULT_DOCK_SLOTS_JSON }
        }
    }

    suspend fun setAppAlias(packageName: String, alias: String) {
        context.dataStore.edit { prefs ->
            val current = decodeAliases(prefs[Keys.APP_ALIASES]).toMutableMap()
            val trimmed = alias.trim()
            if (trimmed.isEmpty()) {
                current.remove(packageName)
            } else {
                current[packageName] = trimmed
            }
            prefs[Keys.APP_ALIASES] = json.encodeToString(current)
        }
    }

    suspend fun saveFoldersJson(json: String) {
        context.dataStore.edit { it[Keys.FOLDERS_JSON] = json.ifBlank { "[]" } }
    }

    suspend fun saveWidgetLayoutJson(json: String) {
        context.dataStore.edit {
            it[Keys.WIDGET_LAYOUT_JSON] = json.ifBlank { DEFAULT_WIDGET_LAYOUT_JSON }
            it[Keys.SIMPLIFIED_HOME_V1] = true
        }
    }

    suspend fun setProfileMode(mode: String) {
        context.dataStore.edit { it[Keys.PROFILE_MODE] = mode }
    }

    suspend fun applyCompleteExperience(
        experienceName: String,
        skinName: String,
        themeModeName: String,
        fontPackName: String,
        motionPresetName: String,
        waveStyleName: String,
    ) {
        context.dataStore.edit {
            it[Keys.EXPERIENCE] = experienceName
            it[Keys.SKIN] = skinName
            it[Keys.THEME_MODE] = themeModeName
            it[Keys.FONT_PACK] = fontPackName
            it[Keys.MOTION_PRESET] = motionPresetName
            it[Keys.WAVE_STYLE] = waveStyleName
        }
    }

    fun exportConfigJson(prefs: LauncherPreferences): String = json.encodeToString(prefs)

    suspend fun importConfigJson(raw: String): Boolean {
        val imported = runCatching { json.decodeFromString<LauncherPreferences>(raw) }.getOrNull()
            ?: return false
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = imported.themeModeName
            prefs[Keys.SKIN] = imported.skinName
            prefs[Keys.FONT_PACK] = imported.fontPackName
            prefs[Keys.MOTION_PRESET] = imported.motionPresetName
            prefs[Keys.SPEED_SCALE] = imported.speedScale
            prefs[Keys.STIFFNESS] = imported.stiffness
            prefs[Keys.DAMPING] = imported.dampingRatio
            prefs[Keys.WAVE_INTENSITY] = imported.waveIntensity
            prefs[Keys.WAVE_STYLE] = imported.waveStyleName
            prefs[Keys.STAGGER_MS] = imported.staggerMs
            prefs[Keys.APP_OPEN_STYLE] = imported.appOpenStyleName
            prefs[Keys.HAPTICS] = imported.hapticsEnabled
            prefs[Keys.LOCK_144HZ] = imported.lock144Hz
            prefs[Keys.DOT_GRID_RIPPLE] = imported.dotGridRippleEnabled
            prefs[Keys.FOLDER_UNFOLD] = imported.folderStaggerUnfold
            prefs[Keys.ATMOS_DOT_GRID] = imported.atmosphericDotGridEnabled
            prefs[Keys.LAUNCH_RIPPLE] = imported.launchRippleEnabled
            prefs[Keys.OLED_CONTRAST_VIGNETTE] = imported.oledContrastVignetteEnabled
            prefs[Keys.OLED_CHROMA_MOOD] = imported.oledChromaMood
            prefs[Keys.OLED_VIGNETTE_INTENSITY] = imported.oledVignetteIntensity.coerceIn(0f, 1f)
            prefs[Keys.OLED_DOT_MASK] = imported.oledDotMaskEnabled
            prefs[Keys.GLYPH_EDGES] = imported.glyphEdgesEnabled
            prefs[Keys.LEFT_HANDED] = imported.leftHandedScroller
            prefs[Keys.TEMP_NOTIF_APPS] = imported.showTempNotificationApps
            prefs[Keys.DRAWER_ICONS] = imported.showDrawerIcons
            prefs[Keys.HOME_ICONS] = imported.showHomeIcons
            prefs[Keys.WIDGET_ICONS] = imported.showWidgetIcons
            prefs[Keys.APP_TEXT_SCALE] = imported.appTextScale.coerceIn(0.80f, 1.35f)
            prefs[Keys.CLOCK_SCALE] = imported.clockScale.coerceIn(0.75f, 1.30f)
            prefs[Keys.MONO_ICONS] = imported.showMonochromeIcons
            prefs[Keys.DOT_MATRIX_ICONS] = imported.showDotMatrixIcons
            prefs[Keys.DOCK_PILL_STYLE] = imported.dockPillStyleName
            prefs[Keys.DOCK_RIGHT_TOOL] = imported.dockRightTool
            prefs[Keys.SWIPE_DOWN] = imported.swipeDownAction
            prefs[Keys.SWIPE_UP] = imported.swipeUpAction
            prefs[Keys.DOUBLE_TAP] = imported.doubleTapAction
            prefs[Keys.TORCH_HOLD_ONLY] = imported.torchHoldOnly
            prefs[Keys.OLED_NIGHT_GUARD] = imported.oledNightGuardEnabled
            prefs[Keys.APP_USAGE_JSON] = json.encodeToString(imported.appUsageCounts)
            prefs[Keys.AZ_RAIL_HEIGHT] = imported.azRailHeightFraction.coerceIn(0.38f, 0.84f)
            prefs[Keys.AZ_RAIL_BOTTOM] = imported.azRailBottomOffsetDp.coerceIn(64, 220)
            prefs[Keys.FAVORITES] = imported.favoritePackages.joinToString(",")
            prefs[Keys.HIDDEN] = imported.hiddenPackages.joinToString(",")
            prefs[Keys.GEMINI_MODEL] = imported.geminiModel
            prefs[Keys.APP_ALIASES] = json.encodeToString(imported.appAliases)
            prefs[Keys.FOLDERS_JSON] = imported.foldersJson.ifBlank { "[]" }
            prefs[Keys.WIDGET_LAYOUT_JSON] =
                imported.widgetLayoutJson.ifBlank { DEFAULT_WIDGET_LAYOUT_JSON }
            prefs[Keys.SIMPLIFIED_HOME_V1] = true
            prefs[Keys.PROFILE_MODE] = imported.profileMode
            prefs[Keys.EXPERIENCE] = imported.experienceName
            prefs[Keys.SELECTED_AI_PROVIDER] = imported.selectedAiProvider
            prefs[Keys.DOCK_SLOTS_JSON] = imported.dockSlotsJson.ifBlank { DEFAULT_DOCK_SLOTS_JSON }
        }
        return true
    }
}

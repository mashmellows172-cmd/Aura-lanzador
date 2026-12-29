package com.laura.launcher

import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.graphics.Rect
import android.graphics.drawable.Drawable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.laura.launcher.core.data.apps.AppsRepository
import com.laura.launcher.core.data.battery.BatteryFleetState
import com.laura.launcher.core.data.battery.DeviceBatteryMonitor
import com.laura.launcher.core.data.model.AppEntry
import com.laura.launcher.core.data.model.AppFolder
import com.laura.launcher.core.data.model.DEFAULT_DOCK_SLOTS_JSON
import com.laura.launcher.core.data.model.DockSlotSpec
import com.laura.launcher.core.data.model.LauncherPreferences
import com.laura.launcher.core.data.prefs.PreferencesRepository
import com.laura.launcher.core.data.prefs.SecureApiKeyStore
import com.laura.launcher.core.data.weather.WeatherRepository
import com.laura.launcher.core.data.weather.WeatherState
import com.laura.launcher.core.designsystem.motion.AppOpenStyle
import com.laura.launcher.core.designsystem.motion.MotionConfig
import com.laura.launcher.core.designsystem.motion.MotionPreset
import com.laura.launcher.core.designsystem.motion.WaveAnimationStyle
import com.laura.launcher.core.designsystem.theme.LauncherExperience
import com.laura.launcher.core.designsystem.theme.LauncherFontPack
import com.laura.launcher.core.designsystem.theme.NothingSkin
import com.laura.launcher.core.designsystem.theme.ThemeMode
import com.laura.launcher.feature.gemini.GeminiClient
import com.laura.launcher.feature.home.HomeWidgetSpec
import com.laura.launcher.feature.home.defaultHomeWidgetSpecs
import com.laura.launcher.feature.notifications.ActiveMediaState
import com.laura.launcher.feature.notifications.LauncherNotification
import com.laura.launcher.feature.notifications.MediaMonitor
import com.laura.launcher.feature.notifications.NotificationQuickAction
import com.laura.launcher.feature.notifications.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject

data class LauncherUiState(
    val prefs: LauncherPreferences = LauncherPreferences(),
    val experience: LauncherExperience = LauncherExperience.NOTHING_PURE_MATRIX,
    val themeMode: ThemeMode = ThemeMode.AUTO_SYSTEM,
    val skin: NothingSkin = NothingSkin.AUTO_DINAMICO,
    val fontPack: LauncherFontPack = LauncherFontPack.NOTHING_OS,
    val motionConfig: MotionConfig = MotionConfig(),
    val allApps: List<AppEntry> = emptyList(),
    val favoriteApps: List<AppEntry> = emptyList(),
    val folders: List<AppFolder> = emptyList(),
    val tempNotificationApps: List<AppEntry> = emptyList(),
    val notificationsByPackage: Map<String, List<LauncherNotification>> = emptyMap(),
    val activeMedia: ActiveMediaState? = null,
    val weather: WeatherState = WeatherState(),
    val batteryFleet: BatteryFleetState = BatteryFleetState(),
    val widgetSpecs: List<HomeWidgetSpec> = defaultHomeWidgetSpecs(),
    val dockSlots: List<DockSlotSpec> = listOf(DockSlotSpec("AI"), DockSlotSpec("TORCH"), DockSlotSpec("CALC")),
    val notificationsConnected: Boolean = false,
    val hasGeminiKey: Boolean = false,
    val activeProfileLabel: String = "CASA",
)

@HiltViewModel
class LauncherViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appsRepository: AppsRepository,
    private val prefsRepository: PreferencesRepository,
    private val notificationRepository: NotificationRepository,
    private val mediaMonitor: MediaMonitor,
    private val weatherRepository: WeatherRepository,
    private val batteryMonitor: DeviceBatteryMonitor,
    val apiKeyStore: SecureApiKeyStore,
    val geminiClient: GeminiClient,
) : ViewModel() {

    private val baseFlow = combine(
        prefsRepository.preferences,
        appsRepository.apps,
        notificationRepository.byPackage,
        notificationRepository.listenerConnected,
        apiKeyStore.hasKey,
    ) { prefs, apps, notifs, notifConnected, hasKey ->
        val visibleApps = apps
            .filterNot { prefs.hiddenPackages.contains(it.packageName) }
            .map { app ->
                val alias = prefs.appAliases[app.packageName]?.takeIf { it.isNotBlank() }
                if (alias != null) app.copy(label = alias, customLabel = alias) else app
            }
            .sortedBy { it.label.lowercase() }
        val favMap = prefs.favoritePackages.withIndex().associate { it.value to it.index }
        val favorites = visibleApps
            .filter { favMap.containsKey(it.packageName) }
            .sortedBy { favMap[it.packageName] ?: Int.MAX_VALUE }
        val tempApps = if (prefs.showTempNotificationApps) {
            visibleApps
                .filter { !favMap.containsKey(it.packageName) && notifs.containsKey(it.packageName) }
                .sortedByDescending { app ->
                    notifs[app.packageName]?.maxOfOrNull { n -> n.timestamp } ?: 0L
                }
        } else {
            emptyList()
        }
        val theme = runCatching { ThemeMode.valueOf(prefs.themeModeName) }.getOrDefault(ThemeMode.AUTO_SYSTEM)
        val folders = runCatching {
            Json { ignoreUnknownKeys = true }.decodeFromString<List<AppFolder>>(prefs.foldersJson)
        }.getOrDefault(emptyList())
        val parsedWidgets = runCatching {
            Json { ignoreUnknownKeys = true }.decodeFromString<List<HomeWidgetSpec>>(prefs.widgetLayoutJson)
        }.getOrNull()?.takeIf { it.isNotEmpty() } ?: defaultHomeWidgetSpecs()
        val widgetSpecs = if (parsedWidgets.none { it.id == com.laura.launcher.feature.home.WIDGET_ID_KINETIC_ACCORDION }) {
            listOf(HomeWidgetSpec(id = com.laura.launcher.feature.home.WIDGET_ID_KINETIC_ACCORDION, enabled = true, heightDp = 128, widthFraction = 1.0f)) + parsedWidgets
        } else {
            parsedWidgets
        }
        val experience = LauncherExperience.fromName(prefs.experienceName)
        val dockSlots = runCatching {
            Json { ignoreUnknownKeys = true }.decodeFromString<List<DockSlotSpec>>(prefs.dockSlotsJson)
        }.getOrNull()?.takeIf { it.size == 3 } ?: listOf(
            DockSlotSpec("AI"),
            DockSlotSpec("TORCH"),
            DockSlotSpec("CALC"),
        )
        val skin = runCatching { NothingSkin.valueOf(prefs.skinName) }.getOrDefault(NothingSkin.AUTO_DINAMICO)
        val fontPack = when (prefs.fontPackName) {
            "CLEAN_SANS" -> LauncherFontPack.SAN_FRANCISCO
            "TECH_MONO" -> LauncherFontPack.SPACE_GROTESK
            else -> runCatching { LauncherFontPack.valueOf(prefs.fontPackName) }.getOrDefault(LauncherFontPack.NOTHING_OS)
        }
        val preset = runCatching { MotionPreset.valueOf(prefs.motionPresetName) }.getOrDefault(MotionPreset.NOTHING)
        val openStyle = runCatching { AppOpenStyle.valueOf(prefs.appOpenStyleName) }.getOrDefault(AppOpenStyle.SCALE_FROM_ITEM)
        val waveStyle = runCatching { WaveAnimationStyle.valueOf(prefs.waveStyleName) }.getOrDefault(WaveAnimationStyle.KINETIC_LENS_3D)
        val motion = MotionConfig(
            preset = preset,
            speedScale = prefs.speedScale,
            stiffness = prefs.stiffness,
            dampingRatio = prefs.dampingRatio,
            waveIntensity = prefs.waveIntensity,
            waveStyle = waveStyle,
            staggerMs = prefs.staggerMs,
            appOpenStyle = openStyle,
            hapticsEnabled = prefs.hapticsEnabled,
            lock144Hz = prefs.lock144Hz,
            dotGridRippleEnabled = prefs.dotGridRippleEnabled,
            folderStaggerUnfold = prefs.folderStaggerUnfold,
            atmosphericDotGridEnabled = prefs.atmosphericDotGridEnabled,
            launchRippleEnabled = prefs.launchRippleEnabled,
            oledContrastVignetteEnabled = prefs.oledContrastVignetteEnabled,
            oledChromaMood = prefs.oledChromaMood,
            oledVignetteIntensity = prefs.oledVignetteIntensity,
            oledDotMaskEnabled = prefs.oledDotMaskEnabled,
        )
        LauncherUiState(
            prefs = prefs,
            experience = experience,
            themeMode = theme,
            skin = skin,
            fontPack = fontPack,
            motionConfig = motion,
            allApps = visibleApps,
            favoriteApps = favorites,
            folders = folders,
            widgetSpecs = widgetSpecs,
            dockSlots = dockSlots,
            tempNotificationApps = tempApps,
            notificationsByPackage = notifs,
            notificationsConnected = notifConnected,
            hasGeminiKey = hasKey,
        )
    }

    val hiddenApps: StateFlow<List<AppEntry>> = combine(
        prefsRepository.preferences,
        appsRepository.apps,
    ) { prefs, apps ->
        apps
            .filter { prefs.hiddenPackages.contains(it.packageName) }
            .map { app ->
                val alias = prefs.appAliases[app.packageName]?.takeIf { it.isNotBlank() }
                if (alias != null) app.copy(label = alias, customLabel = alias) else app
            }
            .sortedBy { it.label.lowercase() }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val uiState: StateFlow<LauncherUiState> = combine(
        baseFlow,
        mediaMonitor.media,
        weatherRepository.weather,
        batteryMonitor.state,
    ) { state, media, weather, batteryFleet ->
        val activeProfile = resolveActiveProfile(state.prefs.profileMode, batteryFleet)
        val orderedFavorites = if (state.prefs.profileMode == "AUTO") {
            state.favoriteApps
        } else {
            prioritizeFavorites(state.favoriteApps, activeProfile)
        }
        state.copy(
            activeMedia = media,
            weather = weather,
            batteryFleet = batteryFleet,
            activeProfileLabel = activeProfile,
            favoriteApps = orderedFavorites,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LauncherUiState())

    private fun resolveActiveProfile(mode: String, batteryFleet: BatteryFleetState): String {
        if (mode != "AUTO") return mode
        if (batteryFleet.devices.isNotEmpty()) return "MOVILIDAD"
        val now = java.time.LocalDateTime.now()
        return if (now.dayOfWeek.value in 1..5 && now.hour in 9..18) "TRABAJO" else "CASA"
    }

    private fun prioritizeFavorites(favorites: List<AppEntry>, profile: String): List<AppEntry> {
        val keywords = when (profile) {
            "MOVILIDAD" -> listOf("music", "música", "spotify", "ytmusic", "maps", "mapa", "waze", "phone", "teléfono", "dialer", "camera", "cámara")
            "TRABAJO" -> listOf("mail", "gmail", "outlook", "slack", "teams", "calendar", "calendario", "note", "nota", "keep", "docs", "drive", "meet")
            else -> return favorites
        }
        return favorites.sortedBy { app ->
            val haystack = "${app.displayLabel} ${app.packageName}".lowercase()
            if (keywords.any { haystack.contains(it) }) 0 else 1
        }
    }

    fun cycleProfileMode() {
        val order = listOf("AUTO", "TRABAJO", "CASA", "MOVILIDAD")
        val current = uiState.value.prefs.profileMode
        val next = order[(order.indexOf(current) + 1) % order.size]
        viewModelScope.launch { prefsRepository.setProfileMode(next) }
    }

    private var lastWeatherRefreshMs: Long = 0L

    init {
        reloadApps()
        mediaMonitor.refresh()
        refreshWeather()
        batteryMonitor.refresh()
    }

    fun onAppResumed() {
        batteryMonitor.refresh()
        val now = System.currentTimeMillis()
        if (!uiState.value.weather.isLoaded || now - lastWeatherRefreshMs >= 15 * 60 * 1000L) {
            refreshWeather()
        }
    }

    fun refreshBattery() {
        batteryMonitor.refresh()
    }

    fun updateWidgetSpec(id: String, heightDp: Int, widthFraction: Float) {
        val current = uiState.value.widgetSpecs
        val updated = current.map { spec ->
            if (spec.id == id) {
                spec.copy(
                    heightDp = heightDp.coerceIn(96, 280),
                    widthFraction = widthFraction.coerceIn(0.60f, 1.0f),
                )
            } else {
                spec
            }
        }
        saveWidgetSpecs(updated)
    }

    fun moveWidget(id: String, direction: Int) {
        val current = uiState.value.widgetSpecs.toMutableList()
        val idx = current.indexOfFirst { it.id == id }
        if (idx < 0) return
        val target = (idx + direction).coerceIn(0, current.lastIndex)
        if (target == idx) return
        val item = current.removeAt(idx)
        current.add(target, item)
        saveWidgetSpecs(current)
    }

    fun setWidgetEnabled(id: String, enabled: Boolean) {
        val current = uiState.value.widgetSpecs
        val updated = current.map { spec ->
            if (spec.id == id) spec.copy(enabled = enabled) else spec
        }
        saveWidgetSpecs(updated)
    }

    fun resetWidgets() {
        saveWidgetSpecs(defaultHomeWidgetSpecs())
    }

    private fun saveWidgetSpecs(specs: List<HomeWidgetSpec>) {
        viewModelScope.launch {
            prefsRepository.saveWidgetLayoutJson(Json.encodeToString(specs))
        }
    }

    fun refreshWeather() {
        lastWeatherRefreshMs = System.currentTimeMillis()
        viewModelScope.launch { weatherRepository.refresh() }
    }

    fun reloadApps() {
        viewModelScope.launch { appsRepository.reloadApps() }
    }

    fun launchApp(entry: AppEntry, sourceBounds: Rect? = null) {
        appsRepository.launchApp(entry, sourceBounds)
        viewModelScope.launch { prefsRepository.recordAppLaunch(entry.packageName) }
    }

    fun getAppIcon(packageName: String): Drawable? = appsRepository.getAppIcon(packageName)

    fun getShortcuts(entry: AppEntry): List<ShortcutInfo> = appsRepository.getAppShortcuts(entry)

    fun launchShortcut(shortcut: ShortcutInfo) {
        appsRepository.launchShortcut(shortcut)
    }

    fun openAppInfo(entry: AppEntry) {
        appsRepository.openAppInfo(entry.packageName)
    }

    fun toggleFavorite(entry: AppEntry) {
        viewModelScope.launch { prefsRepository.toggleFavorite(entry.packageName) }
    }

    fun hideApp(entry: AppEntry) {
        viewModelScope.launch { prefsRepository.toggleHidden(entry.packageName) }
    }

    fun unhideApp(packageName: String) {
        if (!uiState.value.prefs.hiddenPackages.contains(packageName)) return
        viewModelScope.launch { prefsRepository.toggleHidden(packageName) }
    }

    fun renameApp(entry: AppEntry, newName: String) {
        viewModelScope.launch { prefsRepository.setAppAlias(entry.packageName, newName) }
    }

    fun saveFoldersJson(json: String) {
        viewModelScope.launch { prefsRepository.saveFoldersJson(json) }
    }

    fun addAppToFolder(folderName: String, packageName: String) {
        val cleanName = folderName.trim()
        if (cleanName.isBlank()) return
        val current = uiState.value.folders.toMutableList()
        val idx = current.indexOfFirst { it.name.equals(cleanName, ignoreCase = true) }
        if (idx >= 0) {
            val f = current[idx]
            if (!f.packages.contains(packageName)) {
                current[idx] = f.copy(packages = f.packages + packageName)
            }
        } else {
            current.add(
                AppFolder(
                    id = "f_${System.currentTimeMillis()}",
                    name = cleanName,
                    packages = listOf(packageName),
                ),
            )
        }
        saveFoldersJson(Json.encodeToString(current))
    }

    fun removeAppFromFolder(folderId: String, packageName: String) {
        val updated = uiState.value.folders.mapNotNull { f ->
            if (f.id != folderId) f
            else {
                val pkgs = f.packages.filterNot { it == packageName }
                if (pkgs.isEmpty()) null else f.copy(packages = pkgs)
            }
        }
        saveFoldersJson(Json.encodeToString(updated))
    }

    fun deleteFolder(folderId: String) {
        val updated = uiState.value.folders.filterNot { it.id == folderId }
        saveFoldersJson(Json.encodeToString(updated))
    }

    fun exportBackup(): String = prefsRepository.exportConfigJson(uiState.value.prefs)

    fun importBackup(json: String, onResult: ((Boolean) -> Unit)? = null) {
        viewModelScope.launch {
            val ok = prefsRepository.importConfigJson(json)
            onResult?.invoke(ok)
        }
    }

    fun selectExperience(experience: LauncherExperience) {
        viewModelScope.launch {
            prefsRepository.applyCompleteExperience(
                experienceName = experience.name,
                skinName = experience.recommendedSkin.name,
                themeModeName = experience.recommendedThemeMode.name,
                fontPackName = experience.recommendedFontPackName,
                motionPresetName = experience.recommendedMotionPresetName,
                waveStyleName = experience.recommendedWaveStyleName,
            )
        }
    }

    fun selectTheme(mode: ThemeMode) {
        viewModelScope.launch { prefsRepository.updateThemeMode(mode.name) }
    }

    fun selectSkin(skin: NothingSkin) {
        viewModelScope.launch { prefsRepository.updateSkin(skin.name) }
    }

    fun selectFontPack(pack: LauncherFontPack) {
        viewModelScope.launch { prefsRepository.updateFontPack(pack.name) }
    }

    fun updateMotion(config: MotionConfig) {
        viewModelScope.launch {
            prefsRepository.updateMotion(
                presetName = config.preset.name,
                speedScale = config.speedScale,
                stiffness = config.stiffness,
                dampingRatio = config.dampingRatio,
                waveIntensity = config.waveIntensity,
                staggerMs = config.staggerMs,
                appOpenStyleName = config.appOpenStyle.name,
                hapticsEnabled = config.hapticsEnabled,
                lock144Hz = config.lock144Hz,
                dotGridRippleEnabled = config.dotGridRippleEnabled,
                folderStaggerUnfold = config.folderStaggerUnfold,
                atmosphericDotGridEnabled = config.atmosphericDotGridEnabled,
                launchRippleEnabled = config.launchRippleEnabled,
                oledContrastVignetteEnabled = config.oledContrastVignetteEnabled,
                oledChromaMood = config.oledChromaMood,
                oledVignetteIntensity = config.oledVignetteIntensity,
                oledDotMaskEnabled = config.oledDotMaskEnabled,
            )
        }
    }

    fun setWaveStyle(style: WaveAnimationStyle) {
        viewModelScope.launch { prefsRepository.setWaveStyle(style.name) }
    }

    fun moveFavorite(packageName: String, direction: Int) {
        viewModelScope.launch { prefsRepository.moveFavorite(packageName, direction) }
    }

    fun setTorchHoldOnly(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setTorchHoldOnly(enabled) }
    }

    fun setOledNightGuard(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setOledNightGuard(enabled) }
    }

    fun setAzRailPosture(heightFraction: Float, bottomOffsetDp: Int) {
        viewModelScope.launch { prefsRepository.setAzRailPosture(heightFraction, bottomOffsetDp) }
    }

    fun setLeftHanded(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setLeftHandedScroller(enabled) }
    }

    fun setGlyphEdgesEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setGlyphEdgesEnabled(enabled) }
    }

    fun setShowTempApps(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setShowTempNotificationApps(enabled) }
    }

    fun setShowDrawerIcons(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setShowDrawerIcons(enabled) }
    }

    fun setShowHomeIcons(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setShowHomeIcons(enabled) }
    }

    fun setShowWidgetIcons(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setShowWidgetIcons(enabled) }
    }

    fun setAppTextScale(scale: Float) {
        viewModelScope.launch { prefsRepository.setAppTextScale(scale) }
    }

    fun setClockScale(scale: Float) {
        viewModelScope.launch { prefsRepository.setClockScale(scale) }
    }

    fun setShowMonochromeIcons(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setShowMonochromeIcons(enabled) }
    }

    fun setShowDotMatrixIcons(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setShowDotMatrixIcons(enabled) }
    }

    fun setDockPillStyle(styleName: String) {
        viewModelScope.launch { prefsRepository.setDockPillStyle(styleName) }
    }

    fun setDockRightTool(toolId: String) {
        viewModelScope.launch { prefsRepository.setDockRightTool(toolId) }
    }

    fun refreshNotifications() {
        notificationRepository.refreshActive()
        mediaMonitor.refresh()
    }

    fun setGestures(swipeDown: String, swipeUp: String, doubleTap: String) {
        viewModelScope.launch { prefsRepository.setGestures(swipeDown, swipeUp, doubleTap) }
    }

    fun saveGeminiKey(key: String) {
        apiKeyStore.setGeminiApiKey(key)
    }

    fun clearGeminiKey() {
        apiKeyStore.clearGeminiApiKey()
    }

    fun setGeminiModel(model: String) {
        viewModelScope.launch { prefsRepository.setGeminiModel(model) }
    }

    fun setSelectedAiProvider(providerId: String) {
        viewModelScope.launch { prefsRepository.setSelectedAiProvider(providerId) }
    }

    fun setDockSlot(index: Int, newSpec: DockSlotSpec) {
        val current = uiState.value.dockSlots.toMutableList()
        if (index !in current.indices) return
        val dupIndex = current.indexOfFirst { idxSpec ->
            idxSpec.type == newSpec.type &&
                (newSpec.type != "APP" || idxSpec.packageName == newSpec.packageName)
        }
        if (dupIndex >= 0 && dupIndex != index) {
            val displaced = current[index]
            current[index] = newSpec
            current[dupIndex] = displaced
        } else {
            current[index] = newSpec
        }
        viewModelScope.launch {
            prefsRepository.saveDockSlotsJson(Json.encodeToString(current))
        }
    }

    fun moveDockSlot(index: Int, direction: Int) {
        val current = uiState.value.dockSlots.toMutableList()
        val target = index + direction
        if (index !in current.indices || target !in current.indices) return
        val tmp = current[index]
        current[index] = current[target]
        current[target] = tmp
        viewModelScope.launch {
            prefsRepository.saveDockSlotsJson(Json.encodeToString(current))
        }
    }

    fun resetDockSlots() {
        viewModelScope.launch {
            prefsRepository.saveDockSlotsJson(DEFAULT_DOCK_SLOTS_JSON)
        }
    }

    fun openNotification(notif: LauncherNotification) {
        if (!notificationRepository.open(notif)) {
            runCatching {
                context.packageManager
                    .getLaunchIntentForPackage(notif.packageName)
                    ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    ?.let { context.startActivity(it) }
            }
        }
    }

    fun dismissNotification(notif: LauncherNotification) {
        notificationRepository.dismiss(notif.key)
    }

    fun dismissAllForPackage(packageName: String) {
        notificationRepository.dismissAllForPackage(packageName)
    }

    fun dismissAllNotifications() {
        notificationRepository.dismissAllClearable()
    }

    fun sendNotificationQuickAction(
        notif: LauncherNotification,
        action: NotificationQuickAction,
        replyText: String? = null,
    ) {
        notificationRepository.sendQuickAction(notif, action, replyText)
    }

    fun mediaPlayPause() = mediaMonitor.togglePlayPause()

    fun mediaNext() = mediaMonitor.skipNext()

    fun mediaPrev() = mediaMonitor.skipPrevious()

    fun notificationSummary(): String = notificationRepository.summaryTextForPrompt()

    fun openOfficialGemini() {
        val model = uiState.value.prefs.geminiModel
        val preferDeepSeek = model.startsWith("deepseek", ignoreCase = true)
        val opened = if (preferDeepSeek) {
            appsRepository.launchPackage("com.deepseek.chat") ||
                appsRepository.launchPackage("com.google.android.apps.bard")
        } else {
            appsRepository.launchPackage("com.google.android.apps.bard") ||
                appsRepository.launchPackage("com.deepseek.chat")
        }
        if (!opened) {
            val webUrl = if (preferDeepSeek) "https://chat.deepseek.com" else "https://gemini.google.com"
            val webOk = runCatching {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, android.net.Uri.parse(webUrl))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
                true
            }.getOrDefault(false)
            if (!webOk) {
                runCatching {
                    context.startActivity(
                        Intent(Intent.ACTION_ASSIST).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                }
            }
        }
    }

    fun openOfficialGeminiVoice() {
        val voiceOk = runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VOICE_COMMAND).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
            true
        }.getOrDefault(false) || runCatching {
            context.startActivity(
                Intent(android.speech.RecognizerIntent.ACTION_WEB_SEARCH)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
            true
        }.getOrDefault(false)
        if (!voiceOk) openOfficialGemini()
    }
}

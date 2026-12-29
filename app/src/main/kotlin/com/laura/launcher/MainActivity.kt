package com.laura.launcher

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.laura.launcher.core.designsystem.components.AtmosphericCondition
import com.laura.launcher.core.designsystem.components.DotGridSurface
import com.laura.launcher.core.designsystem.components.GlyphEdgeOverlay
import com.laura.launcher.core.designsystem.theme.NothingNiagaraTheme
import com.laura.launcher.feature.gemini.GeminiChatScreen
import com.laura.launcher.feature.home.HomeCallbacks
import com.laura.launcher.feature.home.HomeConfig
import com.laura.launcher.feature.home.HomeScreen
import com.laura.launcher.feature.home.WIDGET_ID_KINETIC_ACCORDION
import com.laura.launcher.feature.settings.SettingsScreen
import dagger.hilt.android.AndroidEntryPoint

private enum class LauncherRoute {
    HOME,
    SETTINGS,
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private var homeReturnSignal by mutableIntStateOf(0)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
            homeReturnSignal++
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val vm: LauncherViewModel = hiltViewModel()
            val state by vm.uiState.collectAsStateWithLifecycle()
            val hiddenApps by vm.hiddenApps.collectAsStateWithLifecycle()
            val lifecycleOwner = LocalLifecycleOwner.current
            var route by remember { mutableStateOf(LauncherRoute.HOME) }
            var geminiOpen by remember { mutableStateOf(false) }
            var geminiVoice by remember { mutableStateOf(false) }
            var geminiPrompt by remember { mutableStateOf<String?>(null) }
            var requestedRuntimePerms by rememberSaveable { mutableStateOf(false) }

            val permissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions(),
            ) { results ->
                if (results.values.any { it }) {
                    vm.onAppResumed()
                }
            }

            LaunchedEffect(requestedRuntimePerms) {
                if (!requestedRuntimePerms) {
                    requestedRuntimePerms = true
                    val missing = buildList {
                        if (ContextCompat.checkSelfPermission(
                                this@MainActivity,
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            add(Manifest.permission.ACCESS_COARSE_LOCATION)
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                            ContextCompat.checkSelfPermission(
                                this@MainActivity,
                                Manifest.permission.BLUETOOTH_CONNECT,
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            add(Manifest.permission.BLUETOOTH_CONNECT)
                        }
                    }
                    if (missing.isNotEmpty()) {
                        permissionLauncher.launch(missing.toTypedArray())
                    }
                }
            }

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        vm.onAppResumed()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

            LaunchedEffect(state.motionConfig.lock144Hz) {
                val display = display ?: return@LaunchedEffect
                val modes = display.supportedModes
                val bestMode = if (state.motionConfig.lock144Hz) {
                    modes.maxByOrNull { it.refreshRate }
                } else {
                    null
                }
                val lp = window.attributes
                lp.preferredDisplayModeId = bestMode?.modeId ?: 0
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                    lp.preferredRefreshRate = bestMode?.refreshRate ?: 0f
                }
                window.attributes = lp
            }

            LaunchedEffect(homeReturnSignal) {
                if (homeReturnSignal > 0) {
                    geminiOpen = false
                    route = LauncherRoute.HOME
                }
            }

            BackHandler(enabled = route != LauncherRoute.HOME) {
                route = LauncherRoute.HOME
            }

            NothingNiagaraTheme(
                themeMode = state.themeMode,
                skin = state.skin,
                fontPack = state.fontPack,
                motionConfig = state.motionConfig,
            ) {
                val atmosphericCondition = remember(
                    state.weather.conditionLabel,
                    state.weather.rainProbPct,
                    state.weather.windKmh,
                    state.motionConfig.atmosphericDotGridEnabled,
                    state.motionConfig.isOff,
                ) {
                    if (!state.motionConfig.atmosphericDotGridEnabled || state.motionConfig.isOff) {
                        AtmosphericCondition.PURE_OLED
                    } else {
                        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
                        val label = state.weather.conditionLabel.uppercase()
                        when {
                            label.contains("LLUVIA") || label.contains("TORMENTA") || state.weather.rainProbPct >= 55 ->
                                AtmosphericCondition.RAIN
                            hour in 17..19 -> AtmosphericCondition.SUNSET
                            state.weather.windKmh >= 24 -> AtmosphericCondition.WIND
                            hour in 0..5 || hour >= 22 -> AtmosphericCondition.PURE_OLED
                            else -> AtmosphericCondition.CLEAR
                        }
                    }
                }
                DotGridSurface(
                    themeKey = state.themeMode to state.skin,
                    atmosphericCondition = atmosphericCondition,
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AnimatedContent(
                            targetState = route,
                            transitionSpec = {
                                if (targetState == LauncherRoute.SETTINGS) {
                                    (slideInHorizontally(state.motionConfig.springSpec()) { it } +
                                        fadeIn(state.motionConfig.tweenSpec(160))) togetherWith
                                        fadeOut(state.motionConfig.tweenSpec(120))
                                } else {
                                    fadeIn(state.motionConfig.tweenSpec(160)) togetherWith
                                        (slideOutHorizontally(state.motionConfig.springSpec()) { it } +
                                            fadeOut(state.motionConfig.tweenSpec(120)))
                                }
                            },
                            label = "launcher_route",
                        ) { target ->
                            when (target) {
                                LauncherRoute.HOME -> HomeScreen(
                                    allApps = state.allApps,
                                    favoriteApps = state.favoriteApps,
                                    folders = state.folders,
                                    favoritePackages = state.prefs.favoritePackages.toSet(),
                                    tempNotificationApps = state.tempNotificationApps,
                                    notificationsByPackage = state.notificationsByPackage,
                                    activeMedia = state.activeMedia,
                                    weather = state.weather,
                                    batteryFleet = state.batteryFleet,
                                    widgetSpecs = state.widgetSpecs,
                                    config = HomeConfig(
                                        experience = state.experience,
                                        leftHanded = state.prefs.leftHandedScroller,
                                        showDrawerIcons = state.prefs.showDrawerIcons,
                                        showHomeIcons = state.prefs.showHomeIcons,
                                        showWidgetIcons = state.prefs.showWidgetIcons,
                                        appTextScale = state.prefs.appTextScale,
                                        clockScale = state.prefs.clockScale,
                                        showMonochromeIcons = state.prefs.showMonochromeIcons,
                                        showDotMatrixIcons = state.prefs.showDotMatrixIcons,
                                        dockPillStyle = state.prefs.dockPillStyleName,
                                        dockRightTool = state.prefs.dockRightTool,
                                        selectedAiProvider = state.prefs.selectedAiProvider,
                                        dockSlots = state.dockSlots,
                                        swipeDownAction = state.prefs.swipeDownAction,
                                        swipeUpAction = state.prefs.swipeUpAction,
                                        doubleTapAction = state.prefs.doubleTapAction,
                                        torchHoldOnly = state.prefs.torchHoldOnly,
                                        oledNightGuardEnabled = state.prefs.oledNightGuardEnabled,
                                        appUsageCounts = state.prefs.appUsageCounts,
                                        azRailHeightFraction = state.prefs.azRailHeightFraction,
                                        azRailBottomOffsetDp = state.prefs.azRailBottomOffsetDp,
                                        activeProfileLabel = if (state.prefs.profileMode == "AUTO") "AUTO · ${state.activeProfileLabel}" else state.activeProfileLabel,
                                        homeReturnSignal = homeReturnSignal,
                                    ),
                                    callbacks = HomeCallbacks(
                                        onCycleProfile = vm::cycleProfileMode,
                                        getIcon = vm::getAppIcon,
                                        getShortcuts = vm::getShortcuts,
                                        onLaunchShortcut = vm::launchShortcut,
                                        onToggleFavorite = vm::toggleFavorite,
                                        onMoveFavorite = vm::moveFavorite,
                                        onHideApp = vm::hideApp,
                                        onRenameApp = vm::renameApp,
                                        onAddToFolder = vm::addAppToFolder,
                                        onRemoveFromFolder = vm::removeAppFromFolder,
                                        onDeleteFolder = vm::deleteFolder,
                                        onAppInfo = vm::openAppInfo,
                                        onRefreshWeather = vm::refreshWeather,
                                        onRefreshBattery = vm::refreshBattery,
                                        onResizeWidget = vm::updateWidgetSpec,
                                        onMoveWidget = vm::moveWidget,
                                        onHideWidget = { id -> vm.setWidgetEnabled(id, false) },
                                        onMediaPlayPause = vm::mediaPlayPause,
                                        onMediaPrev = vm::mediaPrev,
                                        onMediaNext = vm::mediaNext,
                                        onLaunchApp = vm::launchApp,
                                        onOpenGemini = {
                                            geminiVoice = false
                                            geminiPrompt = null
                                            geminiOpen = true
                                        },
                                        onOpenGeminiWithPrompt = { prompt ->
                                            geminiVoice = false
                                            geminiPrompt = prompt
                                            geminiOpen = true
                                        },
                                        onOpenGeminiVoice = {
                                            if (state.hasGeminiKey) {
                                                geminiVoice = true
                                                geminiPrompt = null
                                                geminiOpen = true
                                            } else {
                                                vm.openOfficialGeminiVoice()
                                            }
                                        },
                                        onOpenOfficialGemini = vm::openOfficialGemini,
                                        onSelectDockRightTool = vm::setDockRightTool,
                                        onSelectAiProvider = vm::setSelectedAiProvider,
                                        onSetDockSlot = vm::setDockSlot,
                                        onOpenSettings = { route = LauncherRoute.SETTINGS },
                                        onOpenNotification = vm::openNotification,
                                        onDismissNotification = vm::dismissNotification,
                                        onDismissAllForPackage = vm::dismissAllForPackage,
                                        onDismissAllNotifications = vm::dismissAllNotifications,
                                        onNotificationQuickAction = vm::sendNotificationQuickAction,
                                    ),
                                )
                                LauncherRoute.SETTINGS -> SettingsScreen(
                                    prefs = state.prefs,
                                    motionConfig = state.motionConfig,
                                    notificationsConnected = state.notificationsConnected,
                                    hasGeminiKey = state.hasGeminiKey,
                                    selectedExperience = state.experience,
                                    onSelectExperience = vm::selectExperience,
                                    onSelectTheme = vm::selectTheme,
                                    onSelectSkin = vm::selectSkin,
                                    onSelectFontPack = vm::selectFontPack,
                                    onUpdateMotion = vm::updateMotion,
                                    onSelectWaveStyle = vm::setWaveStyle,
                                    onToggleGlyphEdges = vm::setGlyphEdgesEnabled,
                                    onToggleLeftHanded = vm::setLeftHanded,
                                    onToggleTempApps = vm::setShowTempApps,
                                    onToggleDrawerIcons = vm::setShowDrawerIcons,
                                    onToggleHomeIcons = vm::setShowHomeIcons,
                                    onToggleWidgetIcons = vm::setShowWidgetIcons,
                                    onUpdateAppTextScale = vm::setAppTextScale,
                                    onUpdateClockScale = vm::setClockScale,
                                    onToggleMonochromeIcons = vm::setShowMonochromeIcons,
                                    onToggleDotMatrixIcons = vm::setShowDotMatrixIcons,
                                    onSelectDockPillStyle = vm::setDockPillStyle,
                                    kineticAccordionEnabled = state.widgetSpecs.firstOrNull { it.id == WIDGET_ID_KINETIC_ACCORDION }?.enabled ?: true,
                                    cmfDockEnabled = state.widgetSpecs.firstOrNull { it.id == "CMF_DOCK" }?.enabled ?: true,
                                    cmfSplitEnabled = state.widgetSpecs.firstOrNull { it.id == "CMF_SPLIT" }?.enabled ?: true,
                                    onToggleKineticAccordion = { enabled -> vm.setWidgetEnabled(WIDGET_ID_KINETIC_ACCORDION, enabled) },
                                    onToggleCmfDock = { enabled -> vm.setWidgetEnabled("CMF_DOCK", enabled) },
                                    onToggleCmfSplit = { enabled -> vm.setWidgetEnabled("CMF_SPLIT", enabled) },
                                    onResetCmfWidgets = vm::resetWidgets,
                                    hiddenApps = hiddenApps,
                                    onUnhideApp = vm::unhideApp,
                                    onUpdateGestures = vm::setGestures,
                                    onToggleTorchHoldOnly = vm::setTorchHoldOnly,
                                    onToggleOledNightGuard = vm::setOledNightGuard,
                                    onUpdateAzRailPosture = vm::setAzRailPosture,
                                    onSaveGeminiKey = vm::saveGeminiKey,
                                    onClearGeminiKey = vm::clearGeminiKey,
                                    onSelectGeminiModel = vm::setGeminiModel,
                                    onSelectAiProvider = vm::setSelectedAiProvider,
                                    dockSlots = state.dockSlots,
                                    onSetDockSlot = vm::setDockSlot,
                                    onMoveDockSlot = vm::moveDockSlot,
                                    onResetDockSlots = vm::resetDockSlots,
                                    allApps = state.allApps,
                                    onExportBackup = vm::exportBackup,
                                    onImportBackup = { json, onResult -> vm.importBackup(json, onResult) },
                                    onBack = { route = LauncherRoute.HOME },
                                )
                            }
                        }

                        if (geminiOpen) {
                            BackHandler(enabled = true) {
                                geminiOpen = false
                            }
                        }

                        AnimatedVisibility(
                            visible = geminiOpen,
                            enter = fadeIn(state.motionConfig.tweenSpec(160)) +
                                slideInVertically(state.motionConfig.springSpec()) { it / 2 },
                            exit = fadeOut(state.motionConfig.tweenSpec(120)) +
                                slideOutVertically(state.motionConfig.springSpec()) { it / 2 },
                        ) {
                            GeminiChatScreen(
                                hasApiKey = state.hasGeminiKey,
                                apiKeyProvider = { vm.apiKeyStore.getGeminiApiKey() },
                                model = state.prefs.geminiModel,
                                startWithVoice = geminiVoice,
                                initialPrompt = geminiPrompt,
                                notificationSummaryProvider = vm::notificationSummary,
                                geminiClient = vm.geminiClient,
                                onSaveApiKey = vm::saveGeminiKey,
                                onOpenOfficialGemini = vm::openOfficialGemini,
                                onBack = { geminiOpen = false },
                            )
                        }

                        GlyphEdgeOverlay(
                            activeNotifCount = state.notificationsByPackage.values.sumOf { it.size },
                            isMediaPlaying = state.activeMedia?.isPlaying == true,
                            glyphEdgesEnabled = state.prefs.glyphEdgesEnabled,
                            isCharging = state.batteryFleet.isCharging,
                            batteryPct = state.batteryFleet.phonePct,
                        )
                    }
                }
            }
        }
    }
}

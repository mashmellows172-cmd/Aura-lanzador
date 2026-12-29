package com.laura.launcher.core.data.apps

import android.app.ActivityOptions
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.content.pm.ShortcutInfo
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import android.provider.Settings
import com.laura.launcher.core.data.model.AppEntry
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
    private val userManager = context.getSystemService(Context.USER_SERVICE) as UserManager
    private val iconCache = ConcurrentHashMap<String, Drawable>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _apps = MutableStateFlow<List<AppEntry>>(emptyList())
    val apps: StateFlow<List<AppEntry>> = _apps.asStateFlow()

    private val launcherCallback = object : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String, user: UserHandle) {
            iconCache.remove(packageName)
            triggerReload()
        }

        override fun onPackageAdded(packageName: String, user: UserHandle) {
            iconCache.remove(packageName)
            triggerReload()
        }

        override fun onPackageChanged(packageName: String, user: UserHandle) {
            iconCache.remove(packageName)
            triggerReload()
        }

        override fun onPackagesAvailable(
            packageNames: Array<out String>?,
            user: UserHandle,
            replacing: Boolean,
        ) {
            packageNames?.forEach { iconCache.remove(it) }
            triggerReload()
        }

        override fun onPackagesUnavailable(
            packageNames: Array<out String>?,
            user: UserHandle,
            replacing: Boolean,
        ) {
            packageNames?.forEach { iconCache.remove(it) }
            triggerReload()
        }
    }

    init {
        runCatching { launcherApps.registerCallback(launcherCallback) }
    }

    private fun triggerReload() {
        scope.launch {
            runCatching { reloadApps() }
        }
    }

    suspend fun reloadApps() = withContext(Dispatchers.IO) {
        val selfPkg = context.packageName
        val entries = mutableListOf<AppEntry>()
        for (profile in userManager.userProfiles) {
            val activities = launcherApps.getActivityList(null, profile)
            for (info in activities) {
                val pkg = info.componentName.packageName
                if (pkg == selfPkg) continue
                entries.add(
                    AppEntry(
                        packageName = pkg,
                        activityName = info.componentName.className,
                        label = info.label?.toString().orEmpty().ifBlank { pkg },
                        userHandle = profile,
                    ),
                )
            }
        }
        _apps.value = entries.sortedBy { it.label.lowercase() }
    }

    fun getAppIcon(packageName: String): Drawable? {
        iconCache[packageName]?.let { return it }
        val loaded = runCatching { context.packageManager.getApplicationIcon(packageName) }.getOrNull()
        if (loaded != null) {
            iconCache[packageName] = loaded
        }
        return loaded
    }

    fun getAppShortcuts(entry: AppEntry): List<ShortcutInfo> {
        if (!launcherApps.hasShortcutHostPermission()) return emptyList()
        return runCatching {
            val query = LauncherApps.ShortcutQuery().apply {
                setPackage(entry.packageName)
                setQueryFlags(
                    LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED,
                )
            }
            launcherApps.getShortcuts(query, entry.userHandle ?: Process.myUserHandle())
                .orEmpty()
                .take(4)
        }.getOrDefault(emptyList())
    }

    fun launchShortcut(shortcut: ShortcutInfo): Boolean {
        return runCatching {
            launcherApps.startShortcut(shortcut, null, null)
            true
        }.getOrDefault(false)
    }

    fun launchApp(entry: AppEntry, sourceBounds: Rect? = null): Boolean {
        return runCatching {
            val user = entry.userHandle ?: Process.myUserHandle()
            val opts = if (sourceBounds != null) {
                ActivityOptions.makeBasic().toBundle()
            } else {
                null
            }
            launcherApps.startMainActivity(
                ComponentName(entry.packageName, entry.activityName),
                user,
                sourceBounds,
                opts,
            )
            true
        }.getOrDefault(false)
    }

    fun launchPackage(packageName: String): Boolean {
        val match = _apps.value.firstOrNull { it.packageName == packageName }
        if (match != null) return launchApp(match)
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(launchIntent)
            true
        }.getOrDefault(false)
    }

    fun openAppInfo(packageName: String) {
        runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}

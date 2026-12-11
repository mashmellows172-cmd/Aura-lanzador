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
import android.os.UserManager
import android.provider.Settings
import com.laura.launcher.core.data.model.AppEntry
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
    private val userManager = context.getSystemService(Context.USER_SERVICE) as UserManager
    private val iconCache = mutableMapOf<String, Drawable?>()

    private val _apps = MutableStateFlow<List<AppEntry>>(emptyList())
    val apps: StateFlow<List<AppEntry>> = _apps.asStateFlow()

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

    fun getAppIcon(packageName: String): Drawable? =
        iconCache.getOrPut(packageName) {
            runCatching { context.packageManager.getApplicationIcon(packageName) }.getOrNull()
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
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}

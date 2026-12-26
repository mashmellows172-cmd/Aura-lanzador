package com.laura.launcher.feature.notifications

import android.app.ActivityOptions
import android.app.Notification
import android.app.PendingIntent
import android.app.RemoteInput
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class NotificationQuickAction(
    val title: String,
    val actionIntent: PendingIntent,
    val hasRemoteInput: Boolean,
    val remoteInput: RemoteInput?,
)

data class LauncherNotification(
    val key: String,
    val packageName: String,
    val title: String,
    val text: String,
    val timestamp: Long,
    val contentIntent: PendingIntent?,
    val isClearable: Boolean,
    val quickActions: List<NotificationQuickAction> = emptyList(),
)

@Singleton
class NotificationRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val _byPackage = MutableStateFlow<Map<String, List<LauncherNotification>>>(emptyMap())
    val byPackage: StateFlow<Map<String, List<LauncherNotification>>> = _byPackage.asStateFlow()

    private val _listenerConnected = MutableStateFlow(false)
    val listenerConnected: StateFlow<Boolean> = _listenerConnected.asStateFlow()

    internal var serviceRef: NiagaraNotificationListener? = null

    fun setConnected(connected: Boolean, service: NiagaraNotificationListener?) {
        _listenerConnected.value = connected
        serviceRef = service
        if (!connected) {
            _byPackage.value = emptyMap()
        }
    }

    fun updateFromStatusBar(notifications: Array<StatusBarNotification>?) {
        if (notifications == null) {
            _byPackage.value = emptyMap()
            return
        }
        val selfPackage = serviceRef?.packageName ?: context.packageName
        val grouped = notifications
            .asSequence()
            .filter { sbn ->
                if (sbn.packageName == selfPackage) return@filter false
                val n = sbn.notification
                val flags = n.flags
                val excludedFlags = Notification.FLAG_GROUP_SUMMARY or
                    Notification.FLAG_FOREGROUND_SERVICE or
                    Notification.FLAG_ONGOING_EVENT or
                    Notification.FLAG_LOCAL_ONLY
                if ((flags and excludedFlags) != 0) return@filter false
                val extras = n.extras
                val isMedia = extras.containsKey(Notification.EXTRA_MEDIA_SESSION) ||
                    n.category == Notification.CATEGORY_TRANSPORT
                !isMedia
            }
            .mapNotNull { sbn ->
                val extras = sbn.notification.extras
                val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
                val body = extractBodyText(extras)
                if (title.isBlank() && body.isBlank()) return@mapNotNull null
                LauncherNotification(
                    key = sbn.key,
                    packageName = sbn.packageName,
                    title = title,
                    text = body,
                    timestamp = sbn.postTime,
                    contentIntent = sbn.notification.contentIntent,
                    isClearable = sbn.isClearable,
                    quickActions = extractQuickActions(sbn.notification),
                )
            }
            .sortedByDescending { it.timestamp }
            .groupBy { it.packageName }

        _byPackage.value = grouped
    }

    private fun extractBodyText(extras: Bundle): String {
        extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim()
            ?.takeIf { it.isNotEmpty() }?.let { return it }
        extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)
            ?.asSequence()
            ?.map { it.toString().trim() }
            ?.filter { it.isNotEmpty() }
            ?.take(4)
            ?.joinToString("\n")
            ?.takeIf { it.isNotEmpty() }?.let { return it }
        extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim()
            ?.takeIf { it.isNotEmpty() }?.let { return it }
        return extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()?.trim().orEmpty()
    }

    fun refreshActive() {
        val svc = serviceRef ?: return
        runCatching { updateFromStatusBar(svc.activeNotifications) }
    }

    fun dismiss(key: String) {
        _byPackage.value = _byPackage.value.mapValues { (_, list) ->
            list.filterNot { it.key == key }
        }.filterValues { it.isNotEmpty() }
        runCatching { serviceRef?.cancelNotification(key) }
    }

    fun dismissAllForPackage(packageName: String) {
        val current = _byPackage.value
        val pkgList = current[packageName] ?: return
        val clearableKeys = pkgList.filter { it.isClearable }.map { it.key }
        if (clearableKeys.isEmpty()) return
        val remaining = pkgList.filterNot { it.isClearable }
        _byPackage.value = if (remaining.isEmpty()) {
            current - packageName
        } else {
            current + (packageName to remaining)
        }
        runCatching { serviceRef?.cancelNotifications(clearableKeys.toTypedArray()) }
    }

    fun dismissAllClearable() {
        val current = _byPackage.value
        val keys = current.values.flatten().filter { it.isClearable }.map { it.key }
        if (keys.isEmpty()) return
        _byPackage.value = current.mapValues { (_, list) ->
            list.filterNot { it.isClearable }
        }.filterValues { it.isNotEmpty() }
        runCatching { serviceRef?.cancelNotifications(keys.toTypedArray()) }
    }

    private fun balOptionsBundle(): Bundle? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ActivityOptions.makeBasic()
                .setPendingIntentBackgroundActivityStartMode(
                    ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED,
                )
                .toBundle()
        } else {
            null
        }
    }

    fun open(notification: LauncherNotification): Boolean {
        val intent = notification.contentIntent ?: return false
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                intent.send(null, 0, null, null, null, null, balOptionsBundle())
            } else {
                intent.send()
            }
            true
        }.getOrDefault(false)
    }

    fun sendQuickAction(
        notif: LauncherNotification,
        action: NotificationQuickAction,
        replyText: String? = null,
    ): Boolean {
        return runCatching {
            if (action.hasRemoteInput && action.remoteInput != null) {
                val reply = replyText?.trim().orEmpty()
                if (reply.isEmpty()) return false
                val intent = Intent()
                val results = Bundle().apply {
                    putCharSequence(action.remoteInput.resultKey, reply)
                }
                RemoteInput.addResultsToIntent(arrayOf(action.remoteInput), intent, results)
                RemoteInput.setResultsSource(intent, RemoteInput.SOURCE_FREE_FORM_INPUT)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    action.actionIntent.send(context, 0, intent, null, null, null, balOptionsBundle())
                } else {
                    action.actionIntent.send(context, 0, intent)
                }
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    action.actionIntent.send(context, 0, null, null, null, null, balOptionsBundle())
                } else {
                    action.actionIntent.send()
                }
            }
            true
        }.getOrDefault(false)
    }

    private fun extractQuickActions(notification: Notification): List<NotificationQuickAction> {
        val actions = notification.actions ?: return emptyList()
        return actions
            .asSequence()
            .filter { action -> !isDestructiveAction(action) }
            .mapNotNull { action ->
                val title = action.title?.toString()?.trim().orEmpty()
                val intent = action.actionIntent ?: return@mapNotNull null
                if (title.isBlank()) return@mapNotNull null
                val remoteInput = action.remoteInputs?.firstOrNull { it.allowFreeFormInput }
                    ?: action.remoteInputs?.firstOrNull()
                val priority = when {
                    remoteInput != null || action.semanticAction == Notification.Action.SEMANTIC_ACTION_REPLY -> 0
                    action.semanticAction == Notification.Action.SEMANTIC_ACTION_MARK_AS_READ -> 1
                    else -> 2
                }
                priority to NotificationQuickAction(
                    title = title,
                    actionIntent = intent,
                    hasRemoteInput = remoteInput != null,
                    remoteInput = remoteInput,
                )
            }
            .sortedBy { it.first }
            .map { it.second }
            .take(3)
            .toList()
    }

    private fun isDestructiveAction(action: Notification.Action): Boolean {
        if (action.semanticAction == Notification.Action.SEMANTIC_ACTION_DELETE) return true
        val lower = action.title?.toString()?.trim()?.lowercase().orEmpty()
        return DESTRUCTIVE_ACTION_KEYWORDS.any { keyword -> lower.contains(keyword) }
    }

    private companion object {
        val DESTRUCTIVE_ACTION_KEYWORDS = listOf(
            "delete", "eliminar", "borrar", "remove", "quitar",
            "block", "bloquear", "report", "reportar", "spam",
            "cancel", "cancelar", "dismiss", "descartar", "unsubscribe",
        )
    }

    fun summaryTextForPrompt(): String {
        val entries = _byPackage.value.entries
        if (entries.isEmpty()) return "No hay notificaciones activas."
        return entries.joinToString("\n") { (pkg, list) ->
            val lines = list.take(3).joinToString(" | ") { "${it.title}: ${it.text}".trim(':', ' ') }
            "- $pkg (${list.size}): $lines"
        }
    }
}

class NiagaraNotificationListener : NotificationListenerService() {
    private fun safeActiveNotifications(): Array<StatusBarNotification> =
        runCatching { activeNotifications }.getOrNull() ?: emptyArray()

    override fun onListenerConnected() {
        super.onListenerConnected()
        NotificationBridge.repository?.let { repo ->
            repo.setConnected(true, this)
            repo.updateFromStatusBar(safeActiveNotifications())
        }
        NotificationBridge.mediaMonitor?.refresh()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        NotificationBridge.repository?.setConnected(false, null)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        NotificationBridge.repository?.updateFromStatusBar(safeActiveNotifications())
        NotificationBridge.mediaMonitor?.refresh()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        NotificationBridge.repository?.updateFromStatusBar(safeActiveNotifications())
        NotificationBridge.mediaMonitor?.refresh()
    }
}

object NotificationBridge {
    @Volatile
    var repository: NotificationRepository? = null
    @Volatile
    var mediaMonitor: MediaMonitor? = null
}

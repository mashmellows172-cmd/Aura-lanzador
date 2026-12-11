package com.laura.launcher.feature.notifications

import android.app.Notification
import android.app.PendingIntent
import android.app.RemoteInput
import android.content.Context
import android.content.Intent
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
    }

    fun updateFromStatusBar(notifications: Array<StatusBarNotification>?) {
        if (notifications == null) {
            _byPackage.value = emptyMap()
            return
        }
        val grouped = notifications
            .asSequence()
            .filter { sbn ->
                val flags = sbn.notification.flags
                val isGroupSummary = (flags and Notification.FLAG_GROUP_SUMMARY) != 0
                val isForeground = (flags and Notification.FLAG_FOREGROUND_SERVICE) != 0
                !isGroupSummary && !isForeground
            }
            .mapNotNull { sbn ->
                val extras = sbn.notification.extras
                val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
                val body = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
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

    fun refreshActive() {
        val svc = serviceRef ?: return
        runCatching { updateFromStatusBar(svc.activeNotifications) }
    }

    fun dismiss(key: String) {
        serviceRef?.cancelNotification(key)
    }

    fun dismissAllForPackage(packageName: String) {
        val keys = _byPackage.value[packageName]?.filter { it.isClearable }?.map { it.key }.orEmpty()
        keys.forEach { serviceRef?.cancelNotification(it) }
    }

    fun open(notification: LauncherNotification): Boolean {
        return runCatching {
            notification.contentIntent?.send()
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
                action.actionIntent.send(context, 0, intent)
            } else {
                action.actionIntent.send()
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
                NotificationQuickAction(
                    title = title,
                    actionIntent = intent,
                    hasRemoteInput = remoteInput != null,
                    remoteInput = remoteInput,
                )
            }
            .take(2)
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
    override fun onListenerConnected() {
        super.onListenerConnected()
        NotificationBridge.repository?.let { repo ->
            repo.setConnected(true, this)
            repo.updateFromStatusBar(activeNotifications)
        }
        NotificationBridge.mediaMonitor?.refresh()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        NotificationBridge.repository?.setConnected(false, null)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        NotificationBridge.repository?.updateFromStatusBar(activeNotifications)
        NotificationBridge.mediaMonitor?.refresh()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        NotificationBridge.repository?.updateFromStatusBar(activeNotifications)
        NotificationBridge.mediaMonitor?.refresh()
    }
}

object NotificationBridge {
    @Volatile
    var repository: NotificationRepository? = null
    @Volatile
    var mediaMonitor: MediaMonitor? = null
}

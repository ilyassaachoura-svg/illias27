package com.illias27.launcher.service

import android.app.Notification
import android.app.PendingIntent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.lang.ref.WeakReference

data class IlliasNotification(
    val key: String,
    val packageName: String,
    val appLabel: String,
    val title: String,
    val text: String,
    val timestamp: Long,
    val contentIntent: PendingIntent?,
    val isClearable: Boolean
)

class IlliasNotificationService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        instanceRef = WeakReference(this)
        refreshActiveNotifications()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        instanceRef = null
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        refreshActiveNotifications()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        refreshActiveNotifications()
    }

    private fun refreshActiveNotifications() {
        val pm = packageManager
        val items = runCatching { activeNotifications }
            .getOrNull()
            .orEmpty()
            .asSequence()
            .filter { it.packageName != packageName }
            .mapNotNull { sbn ->
                val extras = sbn.notification.extras
                val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
                val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
                    ?: extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
                    ?: ""
                if (title.isBlank() && text.isBlank()) return@mapNotNull null

                val appLabel = runCatching {
                    val info = pm.getApplicationInfo(sbn.packageName, 0)
                    pm.getApplicationLabel(info).toString()
                }.getOrDefault(sbn.packageName)

                IlliasNotification(
                    key = sbn.key,
                    packageName = sbn.packageName,
                    appLabel = appLabel,
                    title = title.ifBlank { appLabel },
                    text = text,
                    timestamp = sbn.postTime,
                    contentIntent = sbn.notification.contentIntent,
                    isClearable = sbn.isClearable
                )
            }
            .sortedByDescending { it.timestamp }
            .take(40)
            .toList()

        _notifications.value = items
    }

    companion object {
        private var instanceRef: WeakReference<IlliasNotificationService>? = null
        private val _notifications = MutableStateFlow<List<IlliasNotification>>(emptyList())
        val notifications: StateFlow<List<IlliasNotification>> = _notifications.asStateFlow()

        fun dismiss(key: String) {
            instanceRef?.get()?.cancelNotification(key)
        }

        fun clearAll() {
            instanceRef?.get()?.cancelAllNotifications()
        }
    }
}

package com.bousaid.os.applications

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class BousaidNotificationItem(
    val key: String,
    val packageName: String,
    val title: String,
    val text: String,
    val postTime: Long
)

class NotificationBridgeService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        refreshActiveNotifications()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        refreshActiveNotifications()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        refreshActiveNotifications()
    }

    private fun refreshActiveNotifications() {
        val items = runCatching {
            activeNotifications.orEmpty().map { sbn ->
                val extras = sbn.notification.extras
                BousaidNotificationItem(
                    key = sbn.key,
                    packageName = sbn.packageName,
                    title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty(),
                    text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty(),
                    postTime = sbn.postTime
                )
            }.filter { it.title.isNotBlank() || it.text.isNotBlank() }
        }.getOrDefault(emptyList())
        _notifications.value = items
    }

    companion object {
        private val _notifications = MutableStateFlow<List<BousaidNotificationItem>>(emptyList())
        val notifications: StateFlow<List<BousaidNotificationItem>> = _notifications.asStateFlow()
    }
}

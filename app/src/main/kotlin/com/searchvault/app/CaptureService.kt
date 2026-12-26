package com.searchvault.app

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class CaptureService : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val extras = sbn.notification.extras ?: return
        val title = extras.getCharSequence("android.title")?.toString().orEmpty()
        val text = extras.getCharSequence("android.text")?.toString().orEmpty()
        if (title.isBlank() && text.isBlank()) return

        VaultDb(this).insertRecord(
            source = sbn.packageName ?: "notif",
            title = title,
            body = text
        )
    }
}

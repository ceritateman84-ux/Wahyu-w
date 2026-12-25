package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val notificationId = intent.getIntExtra(NotificationHelper.EXTRA_NOTIF_ID, 1001)
        val title = intent.getStringExtra(NotificationHelper.EXTRA_TITLE) ?: "Pengingat Sidang"
        val description = intent.getStringExtra(NotificationHelper.EXTRA_DESC).orEmpty()
        NotificationHelper.showNotification(context, notificationId, title, description)
    }
}

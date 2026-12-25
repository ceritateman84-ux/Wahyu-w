package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.LegalDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) {
            return
        }
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = LegalDatabase.getInstance(context).legalDao()
                val now = System.currentTimeMillis()
                dao.getActiveRemindersOnce()
                    .filter { it.triggerAtMillis > now }
                    .forEach { reminder ->
                        NotificationHelper.scheduleReminder(
                            context = context,
                            notificationId = reminder.notificationId,
                            title = reminder.judul,
                            description = reminder.deskripsi.orEmpty(),
                            triggerAtMillis = reminder.triggerAtMillis
                        )
                    }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

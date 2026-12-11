package com.lana.wifecare.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.lana.wifecare.data.DataManager

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Nhắc nhở từ Lana ❤️"
        val message = intent.getStringExtra(EXTRA_MESSAGE) ?: "Đừng quên dịp đặc biệt sắp tới của vợ nhé!"
        val id = intent.getIntExtra(EXTRA_ID, 1001)
        NotificationHelper.showAnniversaryReminder(context, id, title, message)

        val dm = DataManager(context)
        ReminderScheduler.rescheduleAll(context, dm.getAnniversaries())
    }

    companion object {
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_MESSAGE = "extra_message"
        const val EXTRA_ID = "extra_id"
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action in setOf(
                Intent.ACTION_BOOT_COMPLETED,
                Intent.ACTION_LOCKED_BOOT_COMPLETED,
                Intent.ACTION_MY_PACKAGE_REPLACED,
                Intent.ACTION_TIME_CHANGED,
                Intent.ACTION_TIMEZONE_CHANGED
            )) {
            val dm = DataManager(context)
            ReminderScheduler.rescheduleAll(context, dm.getAnniversaries())
        }
    }
}

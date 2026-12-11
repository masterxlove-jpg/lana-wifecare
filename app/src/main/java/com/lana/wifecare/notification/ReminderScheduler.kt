package com.lana.wifecare.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.lana.wifecare.data.AnniversaryItem
import com.lana.wifecare.data.PrefsProvider
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    private const val PREF_NOTIFICATIONS_ENABLED = "pref_notifications_enabled"
    private const val PREF_SCHEDULED_REQUEST_CODES = "pref_reminder_request_codes"
    private const val WORK_NAME = "lana_reminder_maintenance"

    data class ReminderDatePlan(val targetDate: LocalDate, val triggerDate: LocalDate)

    fun isEnabled(context: Context): Boolean {
        return PrefsProvider.getPreferences(context).getBoolean(PREF_NOTIFICATIONS_ENABLED, true)
    }

    fun setEnabled(context: Context, enabled: Boolean, anniversaries: List<AnniversaryItem>) {
        PrefsProvider.getPreferences(context).edit().putBoolean(PREF_NOTIFICATIONS_ENABLED, enabled).apply()
        if (enabled) {
            rescheduleAll(context, anniversaries)
        } else {
            cancelAll(context, anniversaries)
        }
    }

    fun hasExactAlarmPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return alarmManager.canScheduleExactAlarms()
    }

    fun rescheduleAll(context: Context, anniversaries: List<AnniversaryItem>) {
        if (!isEnabled(context)) {
            cancelAll(context, anniversaries)
            return
        }

        cancelAll(context, anniversaries)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val today = LocalDate.now()
        val nowMillis = System.currentTimeMillis()
        val scheduledCodes = mutableSetOf<String>()

        anniversaries.forEach { item ->
            val plan = buildReminderPlan(item.date, item.reminderDaysBefore, today) ?: return@forEach
            val triggerMillis = LocalDateTime.of(plan.triggerDate, LocalTime.of(9, 0))
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
            if (triggerMillis <= nowMillis) return@forEach

            val requestCode = requestCodeFor(item.id)
            scheduledCodes += requestCode.toString()
            val pendingIntent = buildPendingIntent(context, requestCode, item)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && alarmManager.canScheduleExactAlarms()) {
                runCatching {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
                }.onFailure {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
                }
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
            }
        }

        PrefsProvider.getPreferences(context).edit()
            .putStringSet(PREF_SCHEDULED_REQUEST_CODES, scheduledCodes)
            .apply()
        enqueueMaintenance(context)
    }

    fun cancelAll(context: Context, anniversaries: List<AnniversaryItem>) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val prefs = PrefsProvider.getPreferences(context)
        val known = prefs.getStringSet(PREF_SCHEDULED_REQUEST_CODES, emptySet()).orEmpty().toMutableSet()
        anniversaries.forEach { known += requestCodeFor(it.id).toString() }
        known.mapNotNull { it.toIntOrNull() }.forEach { code ->
            alarmManager.cancel(buildPendingIntent(context, code, AnniversaryItem(title = "", date = "", category = "")))
        }
        prefs.edit().remove(PREF_SCHEDULED_REQUEST_CODES).apply()
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    fun buildReminderPlan(dateStr: String, reminderDaysBefore: Int, today: LocalDate): ReminderDatePlan? {
        val original = runCatching {
            LocalDate.parse(dateStr.trim(), DateTimeFormatter.ISO_LOCAL_DATE)
        }.getOrNull() ?: return null

        val target = nextOccurrence(original, today) ?: return null
        val trigger = target.minusDays(reminderDaysBefore.coerceAtLeast(0).toLong())
        val effectiveTrigger = if (trigger.isBefore(today)) {
            if (target.isBefore(today)) null else target
        } else {
            trigger
        }
        return effectiveTrigger?.let { ReminderDatePlan(target, it) }
    }

    fun nextOccurrence(original: LocalDate, today: LocalDate): LocalDate? {
        var target = if (original.monthValue == 2 && original.dayOfMonth == 29) {
            if (today.year.isLeap()) LocalDate.of(today.year, 2, 29)
            else LocalDate.of(today.year, 2, 28)
        } else {
            runCatching { original.withYear(today.year) }.getOrNull()
        } ?: return null

        if (target.isBefore(today)) {
            val nextYear = today.year + 1
            target = if (original.monthValue == 2 && original.dayOfMonth == 29) {
                if (nextYear.isLeap()) LocalDate.of(nextYear, 2, 29)
                else LocalDate.of(nextYear, 2, 28)
            } else {
                runCatching { original.withYear(nextYear) }.getOrNull() ?: return null
            }
        }
        return target
    }

    private fun Int.isLeap(): Boolean = java.time.Year.isLeap(this.toLong())

    private fun enqueueMaintenance(context: Context) {
        val work = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS, 6, TimeUnit.HOURS)
            .setInitialDelay(Duration.ofMinutes(30))
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            work
        )
    }

    private fun requestCodeFor(id: String): Int = 4000 + (kotlin.math.abs(id.hashCode()) % 50000)

    private fun buildPendingIntent(context: Context, requestCode: Int, item: AnniversaryItem): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_ID, requestCode)
            putExtra(ReminderReceiver.EXTRA_TITLE, "Sắp đến: ${item.title} 🎉")
            putExtra(
                ReminderReceiver.EXTRA_MESSAGE,
                "Còn ${item.reminderDaysBefore} ngày nữa là tới ${item.title}. Gợi ý: ${item.giftIdea.ifBlank { "Chuẩn bị một bất ngờ ngọt ngào nhé!" }}"
            )
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

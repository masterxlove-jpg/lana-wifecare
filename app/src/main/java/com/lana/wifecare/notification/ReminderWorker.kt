package com.lana.wifecare.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.lana.wifecare.data.DataManager

class ReminderWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val dm = DataManager(applicationContext)
        ReminderScheduler.rescheduleAll(applicationContext, dm.getAnniversaries())
        return Result.success()
    }
}

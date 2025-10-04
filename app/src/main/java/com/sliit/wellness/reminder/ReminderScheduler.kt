package com.sliit.wellness.reminder

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    fun scheduleHydration(context: Context, intervalHours: Long = 2) {
        val request = PeriodicWorkRequestBuilder<HydrationWorker>(intervalHours, TimeUnit.HOURS)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            HydrationWorker.UNIQUE,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }
    fun cancelHydration(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(HydrationWorker.UNIQUE)
    }
}

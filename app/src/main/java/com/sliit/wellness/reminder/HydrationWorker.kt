package com.sliit.wellness.reminder

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class HydrationWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        NotificationHelper.showHydration(applicationContext)
        return Result.success()
    }
    companion object { const val UNIQUE = "hydration_worker" }
}

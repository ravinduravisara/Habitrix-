package com.sliit.wellness.sensor

import android.app.Service
import android.content.Intent
import android.os.IBinder

class StepCounterService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Placeholder: Implement step counting via SensorManager if needed
        return START_STICKY
    }
}

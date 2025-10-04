package com.sliit.wellness.utils

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.sliit.wellness.widget.HabitSummaryWidgetProvider

object WidgetUpdater {
    fun refreshHabitSummary(context: Context) {
        try {
            val ids = AppWidgetManager.getInstance(context)
                .getAppWidgetIds(ComponentName(context, HabitSummaryWidgetProvider::class.java))
            if (ids.isNotEmpty()) {
                val intent = Intent(context, HabitSummaryWidgetProvider::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                context.sendBroadcast(intent)
            }
        } catch (_: Exception) { }
    }
}

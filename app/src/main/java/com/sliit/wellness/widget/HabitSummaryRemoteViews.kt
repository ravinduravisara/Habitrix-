package com.sliit.wellness.widget

import android.content.Context
import android.widget.RemoteViews
import com.sliit.wellness.R
import com.sliit.wellness.data.prefs.PrefStore
import com.sliit.wellness.data.repo.HabitRepository
import com.sliit.wellness.domain.CalculateDailyProgress

object HabitSummaryRemoteViews {
    fun build(context: Context): RemoteViews {
        val rv = RemoteViews(context.packageName, R.layout.widget_habit_summary)
        val repo = HabitRepository(PrefStore(context))
        val progress = CalculateDailyProgress(repo).invoke()
        rv.setTextViewText(R.id.txtWidgetProgress, context.getString(R.string.widget_habit_summary) + ": ${progress}%")
        return rv
    }
}

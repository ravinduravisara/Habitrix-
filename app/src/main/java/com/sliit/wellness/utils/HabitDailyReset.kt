package com.sliit.wellness.utils

import android.content.Context
import android.util.Log
import com.sliit.wellness.data.model.Habit
import com.sliit.wellness.data.prefs.PrefKeys
import com.sliit.wellness.data.prefs.PrefStore
import com.sliit.wellness.data.repo.HabitRepository
import java.time.LocalDate

object HabitDailyReset {
    private const val TAG = "HabitDailyReset"
    fun resetIfNeeded(context: Context, repo: HabitRepository, prefStore: PrefStore) {
        try {
            val today = LocalDate.now().toString() // ISO yyyy-MM-dd
            val last = prefStore.getString(PrefKeys.HABITS_LAST_RESET)
            if (last == today) return
            val habits = repo.getAll()
            if (habits.isEmpty()) {
                prefStore.putString(PrefKeys.HABITS_LAST_RESET, today)
                return
            }
            val reset = habits.map { it.copy(completionsToday = 0) }
            repo.updateAll(reset)
            prefStore.putString(PrefKeys.HABITS_LAST_RESET, today)
            Log.d(TAG, "Habits reset for new day")
        } catch (e: Exception) {
            Log.e(TAG, "Reset failed", e)
        }
    }
}

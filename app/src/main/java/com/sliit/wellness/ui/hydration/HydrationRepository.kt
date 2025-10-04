package com.sliit.wellness.ui.hydration

import com.sliit.wellness.data.prefs.PrefKeys
import com.sliit.wellness.data.prefs.PrefStore
import java.time.LocalDate

class HydrationRepository(private val prefs: PrefStore) {
    private fun todayKeyDate(): String = LocalDate.now().toString()

    private fun ensureDateReset() {
        val last = prefs.getString(PrefKeys.HYDRATION_LAST_DATE)
        val today = todayKeyDate()
        if (last != today) {
            prefs.putInt(PrefKeys.HYDRATION_TODAY, 0)
            prefs.putString(PrefKeys.HYDRATION_LAST_DATE, today)
        }
    }

    fun getGoal(): Int = prefs.getInt(PrefKeys.HYDRATION_GOAL, 2000)
    fun setGoal(goal: Int) { prefs.putInt(PrefKeys.HYDRATION_GOAL, goal.coerceAtLeast(0)) }

    fun getIntervalHours(): Int = prefs.getInt(PrefKeys.HYDRATION_INTERVAL_HOURS, 2)
    fun setIntervalHours(hours: Int) { prefs.putInt(PrefKeys.HYDRATION_INTERVAL_HOURS, hours.coerceAtLeast(1)) }

    fun getToday(): Int { ensureDateReset(); return prefs.getInt(PrefKeys.HYDRATION_TODAY, 0) }
    fun add(amount: Int) { ensureDateReset(); prefs.putInt(PrefKeys.HYDRATION_TODAY, (getToday() + amount).coerceAtLeast(0)) }
}


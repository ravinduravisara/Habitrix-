package com.sliit.wellness.domain

import com.sliit.wellness.data.model.Habit
import com.sliit.wellness.data.repo.HabitRepository

class CalculateDailyProgress(private val repo: HabitRepository) {
    operator fun invoke(): Int = compute(repo.getAll())

    companion object {
        fun compute(habits: List<Habit>): Int {
            if (habits.isEmpty()) return 0
            val totalRatio = habits.map { h ->
                if (h.targetPerDay <= 0) 1.0 else (h.completionsToday.toDouble() / h.targetPerDay).coerceAtMost(1.0)
            }.sum()
            return ((totalRatio / habits.size) * 100).toInt()
        }
    }
}

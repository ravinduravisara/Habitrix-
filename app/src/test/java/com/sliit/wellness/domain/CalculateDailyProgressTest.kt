package com.sliit.wellness.domain

import com.sliit.wellness.data.model.Habit
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculateDailyProgressTest {

    @Test
    fun emptyList_returnsZero() {
        val result = CalculateDailyProgress.compute(emptyList())
        assertEquals(0, result)
    }

    @Test
    fun singleHabit_fullCompletion_100() {
        val habits = listOf(Habit(id = "1", title = "Drink Water", targetPerDay = 4, completionsToday = 4))
        val result = CalculateDailyProgress.compute(habits)
        assertEquals(100, result)
    }

    @Test
    fun singleHabit_partialCompletion_computesPercent() {
        val habits = listOf(Habit(id = "1", title = "Pushups", targetPerDay = 10, completionsToday = 5))
        val result = CalculateDailyProgress.compute(habits)
        assertEquals(50, result)
    }

    @Test
    fun multipleHabits_averageOfRatios() {
        // Habit1: 2/4 = 0.5, Habit2: 3/6 = 0.5, Habit3: 5/5 = 1.0 => avg = (0.5+0.5+1.0)/3 = 0.666... => 66
        val habits = listOf(
            Habit(id = "1", title = "H1", targetPerDay = 4, completionsToday = 2),
            Habit(id = "2", title = "H2", targetPerDay = 6, completionsToday = 3),
            Habit(id = "3", title = "H3", targetPerDay = 5, completionsToday = 5)
        )
        val result = CalculateDailyProgress.compute(habits)
        assertEquals(66, result)
    }

    @Test
    fun completionsOverTarget_cappedAt100Each() {
        // Over-completion should cap each habit at ratio 1.0
        val habits = listOf(
            Habit(id = "1", title = "H1", targetPerDay = 3, completionsToday = 10),
            Habit(id = "2", title = "H2", targetPerDay = 2, completionsToday = 5)
        )
        val result = CalculateDailyProgress.compute(habits)
        assertEquals(100, result)
    }

    @Test
    fun zeroTarget_countsAsFullyComplete() {
        // targetPerDay <= 0 treated as 100% by business rule
        val habits = listOf(
            Habit(id = "1", title = "H1", targetPerDay = 0, completionsToday = 0),
            Habit(id = "2", title = "H2", targetPerDay = -5, completionsToday = 0)
        )
        val result = CalculateDailyProgress.compute(habits)
        assertEquals(100, result)
    }
}


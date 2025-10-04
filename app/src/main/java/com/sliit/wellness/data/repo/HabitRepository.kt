package com.sliit.wellness.data.repo

import com.sliit.wellness.data.model.Habit
import com.sliit.wellness.data.prefs.PrefKeys
import com.sliit.wellness.data.prefs.PrefStore
import com.sliit.wellness.utils.Json
import java.util.UUID

class HabitRepository(private val prefs: PrefStore) {
    private fun load(): MutableList<Habit> =
        Json.fromJson<List<Habit>>(prefs.getString(PrefKeys.HABITS)).orEmpty().toMutableList()

    private fun persist(list: List<Habit>) = prefs.putString(PrefKeys.HABITS, Json.toJson(list))

    fun getAll(): List<Habit> = load().filter { !it.archived }

    fun upsert(habit: Habit) {
        val list = load()
        val index = list.indexOfFirst { it.id == habit.id }
        if (index >= 0) list[index] = habit else list.add(habit)
        persist(list)
    }

    fun create(title: String, targetPerDay: Int): Habit {
        val habit = Habit(id = UUID.randomUUID().toString(), title = title, targetPerDay = targetPerDay)
        upsert(habit)
        return habit
    }

    fun incrementToday(id: String) {
        val list = load()
        val idx = list.indexOfFirst { it.id == id }
        if (idx >= 0) {
            val h = list[idx]
            val newCount = (h.completionsToday + 1).coerceAtMost(h.targetPerDay.takeIf { it > 0 } ?: Int.MAX_VALUE)
            list[idx] = h.copy(completionsToday = newCount)
            persist(list)
        }
    }

    fun updateAll(habits: List<Habit>) {
        persist(habits)
    }

    fun delete(id: String) {
        val list = load()
        val idx = list.indexOfFirst { it.id == id }
        if (idx >= 0) {
            list.removeAt(idx)
            persist(list)
        }
    }
}

package com.sliit.wellness.data.repo

import android.content.Context
import com.sliit.wellness.data.db.AppDatabase
import com.sliit.wellness.data.model.Habit
import com.sliit.wellness.data.model.toEntity
import com.sliit.wellness.data.model.toModel
import java.util.UUID

class HabitRepository private constructor(context: Context) {
    private val dao = AppDatabase.get(context).habitDao()

    fun getAll(): List<Habit> = dao.getActive().map { it.toModel() }

    fun upsert(habit: Habit) {
        dao.insert(habit.toEntity())
    }

    fun create(title: String, targetPerDay: Int): Habit {
        val habit = Habit(id = UUID.randomUUID().toString(), title = title, targetPerDay = targetPerDay)
        upsert(habit)
        return habit
    }

    fun incrementToday(id: String) {
        val current = dao.getAll().firstOrNull { it.id == id } ?: return
        val newCount = (current.completionsToday + 1).coerceAtMost(current.targetPerDay.takeIf { it > 0 } ?: Int.MAX_VALUE)
        dao.insert(current.copy(completionsToday = newCount))
    }

    fun updateAll(habits: List<Habit>) {
        dao.insertAll(habits.map { it.toEntity() })
    }

    fun delete(id: String) { dao.delete(id) }
    fun importAll(habits: List<Habit>) { if (habits.isNotEmpty()) dao.insertAll(habits.map { it.toEntity() }) }

    companion object {
        @Volatile private var INSTANCE: HabitRepository? = null
        fun getInstance(context: Context): HabitRepository = INSTANCE ?: synchronized(this) {
            INSTANCE ?: HabitRepository(context.applicationContext).also { INSTANCE = it }
        }
    }
}

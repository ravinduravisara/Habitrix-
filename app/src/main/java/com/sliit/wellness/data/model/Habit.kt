package com.sliit.wellness.data.model

import com.sliit.wellness.data.db.entity.HabitEntity

data class Habit(
    val id: String,
    val title: String,
    val targetPerDay: Int,
    val completionsToday: Int = 0,
    val archived: Boolean = false
)

fun HabitEntity.toModel() = Habit(id, title, targetPerDay, completionsToday, archived)
fun Habit.toEntity() = HabitEntity(id, title, targetPerDay, completionsToday, archived)

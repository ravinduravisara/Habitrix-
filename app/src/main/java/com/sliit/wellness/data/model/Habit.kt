package com.sliit.wellness.data.model

data class Habit(
    val id: String,
    val title: String,
    val targetPerDay: Int,
    val completionsToday: Int = 0,
    val archived: Boolean = false
)

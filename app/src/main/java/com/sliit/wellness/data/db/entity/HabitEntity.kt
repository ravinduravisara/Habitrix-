package com.sliit.wellness.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey val id: String,
    val title: String,
    val targetPerDay: Int,
    val completionsToday: Int,
    val archived: Boolean
)

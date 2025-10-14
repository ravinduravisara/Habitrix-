package com.sliit.wellness.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "moods")
data class MoodEntryEntity(
    @PrimaryKey val id: String,
    val emoji: String,
    val note: String?,
    val timestamp: Long
)

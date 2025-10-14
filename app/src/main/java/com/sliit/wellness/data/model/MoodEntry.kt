package com.sliit.wellness.data.model

import com.sliit.wellness.data.db.entity.MoodEntryEntity
import java.time.Instant

data class MoodEntry(
    val id: String,
    val emoji: String,
    val note: String? = null,
    val timestamp: Long = Instant.now().toEpochMilli()
)

fun MoodEntryEntity.toModel() = MoodEntry(id, emoji, note, timestamp)
fun MoodEntry.toEntity() = MoodEntryEntity(id, emoji, note, timestamp)

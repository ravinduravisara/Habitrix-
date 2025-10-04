package com.sliit.wellness.data.model

import java.time.Instant

data class MoodEntry(
    val id: String,
    val emoji: String,
    val note: String? = null,
    val timestamp: Long = Instant.now().toEpochMilli()
)

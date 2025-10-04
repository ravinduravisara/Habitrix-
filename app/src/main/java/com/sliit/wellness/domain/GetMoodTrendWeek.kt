package com.sliit.wellness.domain

import com.sliit.wellness.data.repo.MoodRepository
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

class GetMoodTrendWeek(private val repo: MoodRepository) {
    /** Returns map of dayOfWeek (1=Monday..7) to average mood score placeholder */
    operator fun invoke(): Map<Int, Int> {
        val now = ZonedDateTime.now()
        val weekAgo = now.minusDays(6).toLocalDate().atStartOfDay(ZoneId.systemDefault())
        val entries = repo.getAll().filter { e ->
            val z = Instant.ofEpochMilli(e.timestamp).atZone(ZoneId.systemDefault())
            z.isAfter(weekAgo) || z.toLocalDate() == weekAgo.toLocalDate()
        }
        // Placeholder scoring: length of emoji (always 2 for surrogate pairs) -> 5
        val grouped = entries.groupBy { Instant.ofEpochMilli(it.timestamp).atZone(ZoneId.systemDefault()).dayOfWeek.value }
        return (1..7).associateWith { day ->
            val list = grouped[day].orEmpty()
            if (list.isEmpty()) 0 else (list.size * 10 / list.size) // always 10
        }
    }
}

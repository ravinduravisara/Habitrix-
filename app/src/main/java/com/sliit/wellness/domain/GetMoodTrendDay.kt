package com.sliit.wellness.domain

import com.sliit.wellness.data.repo.MoodRepository
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

/** Returns map of segment (1..5) to a placeholder mood score for the current day.
 * Segments:
 * 1: 00-05 Early
 * 2: 06-11 Morning
 * 3: 12-15 Afternoon
 * 4: 16-19 Evening
 * 5: 20-23 Night
 */
class GetMoodTrendDay(private val repo: MoodRepository) {
    operator fun invoke(): Map<Int, Int> {
        val now = ZonedDateTime.now()
        val startOfDay = now.toLocalDate().atStartOfDay(ZoneId.systemDefault())
        val entriesToday = repo.getAll().filter { e ->
            val z = Instant.ofEpochMilli(e.timestamp).atZone(ZoneId.systemDefault())
            z.toLocalDate() == startOfDay.toLocalDate()
        }
        val grouped = entriesToday.groupBy { e ->
            val hour = Instant.ofEpochMilli(e.timestamp).atZone(ZoneId.systemDefault()).hour
            when (hour) {
                in 0..5 -> 1
                in 6..11 -> 2
                in 12..15 -> 3
                in 16..19 -> 4
                else -> 5
            }
        }
        return (1..5).associateWith { seg ->
            val list = grouped[seg].orEmpty()
            if (list.isEmpty()) 0 else 10 // placeholder constant score
        }
    }
}


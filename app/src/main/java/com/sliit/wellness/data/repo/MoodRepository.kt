package com.sliit.wellness.data.repo

import com.sliit.wellness.data.model.MoodEntry
import com.sliit.wellness.data.prefs.PrefKeys
import com.sliit.wellness.data.prefs.PrefStore
import com.sliit.wellness.utils.Json
import java.util.UUID

class MoodRepository(private val prefs: PrefStore) {
    private fun load(): MutableList<MoodEntry> =
        Json.fromJson<List<MoodEntry>>(prefs.getString(PrefKeys.MOODS)).orEmpty().toMutableList()

    private fun persist(list: List<MoodEntry>) = prefs.putString(PrefKeys.MOODS, Json.toJson(list))

    fun getAll(): List<MoodEntry> = load().sortedByDescending { it.timestamp }

    fun add(emoji: String, note: String?): MoodEntry {
        val entry = MoodEntry(id = UUID.randomUUID().toString(), emoji = emoji, note = note)
        val list = load()
        list.add(entry)
        persist(list)
        return entry
    }
}

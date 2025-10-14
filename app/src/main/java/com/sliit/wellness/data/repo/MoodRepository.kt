package com.sliit.wellness.data.repo

import android.content.Context
import android.util.Log
import com.sliit.wellness.data.db.AppDatabase
import com.sliit.wellness.data.model.MoodEntry
import com.sliit.wellness.data.model.toEntity
import com.sliit.wellness.data.model.toModel
import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

class MoodRepository private constructor(context: Context) {
    private val dao = AppDatabase.get(context).moodDao()
    private val io: CoroutineDispatcher = Dispatchers.IO

    fun getAll(): List<MoodEntry> = dao.getAll().map { it.toModel() }

    fun observeAll(): Flow<List<MoodEntry>> = dao.observeAll().map { list -> list.map { it.toModel() } }

    suspend fun addAsync(emoji: String, note: String?): MoodEntry = withContext(io) {
        val entry = MoodEntry(id = UUID.randomUUID().toString(), emoji = emoji, note = note, timestamp = Instant.now().toEpochMilli())
        dao.insert(entry.toEntity())
        Log.d("MoodRepository", "Inserted mood id=${entry.id} emoji=${entry.emoji}")
        entry
    }

    // Legacy synchronous add retained for seeding only
    fun add(emoji: String, note: String?): MoodEntry {
        val entry = MoodEntry(id = UUID.randomUUID().toString(), emoji = emoji, note = note, timestamp = Instant.now().toEpochMilli())
        // Use runBlocking to call suspend insert safely (small number of calls)
        kotlinx.coroutines.runBlocking { dao.insert(entry.toEntity()) }
        Log.d("MoodRepository", "Inserted mood (sync) id=${entry.id}")
        return entry
    }

    fun importAll(entries: List<MoodEntry>) {
        if (entries.isNotEmpty()) kotlinx.coroutines.runBlocking {
            entries.forEach { dao.insert(it.toEntity()) }
        }
    }

    fun getCount(): Int = dao.getAll().size

    companion object {
        @Volatile private var INSTANCE: MoodRepository? = null
        fun getInstance(context: Context): MoodRepository = INSTANCE ?: synchronized(this) {
            INSTANCE ?: MoodRepository(context.applicationContext).also { INSTANCE = it }
        }
    }
}

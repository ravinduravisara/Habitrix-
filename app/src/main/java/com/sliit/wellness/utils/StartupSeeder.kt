package com.sliit.wellness.utils

import android.content.Context
import android.util.Log
import com.sliit.wellness.data.prefs.PrefStore
import com.sliit.wellness.data.repo.HabitRepository
import com.sliit.wellness.data.repo.MoodRepository

object StartupSeeder {
    private const val TAG = "StartupSeeder"
    private const val SEEDED_KEY = "seeded_flag_v1"

    fun seedIfEmpty(context: Context) {
        val prefs = context.getSharedPreferences("internal_flags", Context.MODE_PRIVATE)
        if (prefs.getBoolean(SEEDED_KEY, false)) return
        try {
            val prefStore = PrefStore(context)
            val habitRepo = HabitRepository(prefStore)
            val moodRepo = MoodRepository(prefStore)
            if (habitRepo.getAll().isEmpty()) {
                habitRepo.create("Drink Water", 8)
                habitRepo.create("Read Pages", 20)
                habitRepo.create("Walk", 5)
            }
            if (moodRepo.getAll().isEmpty()) {
                moodRepo.add("😊", "Feeling good starting out")
                moodRepo.add("😐", "Neutral afternoon")
            }
            prefs.edit().putBoolean(SEEDED_KEY, true).apply()
            Log.d(TAG, "Seed data inserted")
        } catch (e: Exception) {
            Log.e(TAG, "Seeding failed", e)
        }
    }
}

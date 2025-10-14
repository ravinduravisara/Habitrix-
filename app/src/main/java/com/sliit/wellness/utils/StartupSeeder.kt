package com.sliit.wellness.utils

import android.content.Context
import android.util.Log
import com.sliit.wellness.data.prefs.PrefKeys
import com.sliit.wellness.data.prefs.PrefStore
import com.sliit.wellness.data.repo.HabitRepository
import com.sliit.wellness.data.repo.MoodRepository
import com.sliit.wellness.data.model.Habit
import com.sliit.wellness.data.model.MoodEntry
import com.sliit.wellness.utils.Json

object StartupSeeder {
    private const val TAG = "StartupSeeder"
    private const val SEEDED_KEY = "seeded_flag_v1"

    fun seedIfEmpty(context: Context) {
        val prefs = context.getSharedPreferences("internal_flags", Context.MODE_PRIVATE)
        if (prefs.getBoolean(SEEDED_KEY, false)) return
        try {
            val prefStore = PrefStore(context)
            val habitRepo = HabitRepository.getInstance(context)
            val moodRepo = MoodRepository.getInstance(context)
            if (habitRepo.getAll().isEmpty()) {
                habitRepo.create("Drink Water", 8)
                habitRepo.create("Read Pages", 20)
                habitRepo.create("Walk", 5)
            }
            if (moodRepo.getAll().isEmpty()) {
                moodRepo.add("😊", "Feeling good starting out")
                moodRepo.add("😐", "Neutral afternoon")
            }
            // Legacy JSON migration (from PrefStore to Room)
            try {
                if (habitRepo.getAll().isEmpty()) {
                    val legacyHabitsJson = prefStore.getString(PrefKeys.HABITS)
                    val legacyHabits = Json.fromJson<List<Habit>>(legacyHabitsJson).orEmpty()
                    if (legacyHabits.isNotEmpty()) habitRepo.importAll(legacyHabits)
                }
                if (moodRepo.getAll().isEmpty()) {
                    val legacyMoodsJson = prefStore.getString(PrefKeys.MOODS)
                    val legacyMoods = Json.fromJson<List<MoodEntry>>(legacyMoodsJson).orEmpty()
                    if (legacyMoods.isNotEmpty()) moodRepo.importAll(legacyMoods)
                }
            } catch (_: Exception) { }
            prefs.edit().putBoolean(SEEDED_KEY, true).apply()
            Log.d(TAG, "Seed data inserted")
        } catch (e: Exception) {
            Log.e(TAG, "Seeding failed", e)
        }
    }
}

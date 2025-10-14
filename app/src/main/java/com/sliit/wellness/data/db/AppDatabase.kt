package com.sliit.wellness.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.sliit.wellness.data.db.dao.HabitDao
import com.sliit.wellness.data.db.dao.MoodDao
import com.sliit.wellness.data.db.entity.HabitEntity
import com.sliit.wellness.data.db.entity.MoodEntryEntity

@Database(
    entities = [HabitEntity::class, MoodEntryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun moodDao(): MoodDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun get(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "wellness.db"
            )
                .fallbackToDestructiveMigration()
                .allowMainThreadQueries()
                .build()
                .also { INSTANCE = it }
        }
    }
}

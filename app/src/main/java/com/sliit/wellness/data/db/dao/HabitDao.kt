package com.sliit.wellness.data.db.dao

import androidx.room.*
import com.sliit.wellness.data.db.entity.HabitEntity

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE archived = 0")
    fun getActive(): List<HabitEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entity: HabitEntity)

    @Update
    fun update(entity: HabitEntity)

    @Query("DELETE FROM habits WHERE id = :id")
    fun delete(id: String)

    @Query("SELECT * FROM habits")
    fun getAll(): List<HabitEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(list: List<HabitEntity>)
}

package com.buildkt.habit.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PredefinedHabitDao {

    @Query("SELECT * FROM predefined_habits WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): PredefinedHabitEntity?

    @Query("SELECT * FROM predefined_habits ORDER BY name ASC")
    suspend fun getAll(): List<PredefinedHabitEntity>

    @Query(
        """
        SELECT * FROM predefined_habits
        WHERE LOWER(name) LIKE '%' || LOWER(:query) || '%'
           OR LOWER(description) LIKE '%' || LOWER(:query) || '%'
        ORDER BY name ASC
        """,
    )
    suspend fun search(query: String): List<PredefinedHabitEntity>

    @Query("SELECT COUNT(*) FROM predefined_habits")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(habits: List<PredefinedHabitEntity>)
}

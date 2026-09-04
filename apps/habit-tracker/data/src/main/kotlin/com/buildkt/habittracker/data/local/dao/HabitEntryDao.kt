package com.buildkt.habittracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.buildkt.habittracker.data.local.entity.HabitEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitEntryDao {
    @Query("SELECT * FROM habit_entries WHERE habitId = :habitId ORDER BY timestamp DESC")
    fun observeEntries(habitId: String): Flow<List<HabitEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: HabitEntryEntity)

    @Query("SELECT SUM(value) as total, timestamp FROM habit_entries WHERE habitId = :habitId GROUP BY DATE(timestamp / 1000, 'unixepoch') ORDER BY timestamp DESC LIMIT :days")
    fun observeDailyTotals(habitId: String, days: Int): Flow<List<DailyTotal>>

    @Query("SELECT AVG(daily_total) FROM (SELECT SUM(value) as daily_total FROM habit_entries WHERE habitId = :habitId GROUP BY DATE(timestamp / 1000, 'unixepoch'))")
    fun observeDailyAverage(habitId: String): Flow<Float>
}

data class DailyTotal(
    val total: Float,
    val timestamp: Long
)

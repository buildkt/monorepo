package com.buildkt.habittrack.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitEntryDao {

    @Query(
        """
        SELECT * FROM habit_entries WHERE habitId = :habitId AND date = :date AND isDeleted = 0
        ORDER BY loggedAt DESC
        """
    )
    fun observeByDate(habitId: String, date: LocalDate): Flow<List<HabitEntryEntity>>

    /** The habit's totals from [from] (or its first entry) to [to], both included. Days without entries are left out. */
    @Query(
        """
        SELECT habitId, date, SUM(amount) AS total FROM habit_entries
        WHERE habitId = :habitId AND (:from IS NULL OR date >= :from) AND date <= :to AND isDeleted = 0
        GROUP BY date
        """
    )
    fun observeDailyTotals(habitId: String, from: LocalDate?, to: LocalDate): Flow<List<DailyTotal>>

    /** Every habit's total on [date]. Habits without entries are left out. */
    @Query(
        """
        SELECT habitId, date, SUM(amount) AS total FROM habit_entries
        WHERE date = :date AND isDeleted = 0 GROUP BY habitId
        """
    )
    fun observeTotals(date: LocalDate): Flow<List<DailyTotal>>

    @Query("SELECT * FROM habit_entries WHERE id = :id AND isDeleted = 0")
    suspend fun getById(id: String): HabitEntryEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM habit_entries WHERE habitId = :habitId AND isDeleted = 0)")
    suspend fun hasEntries(habitId: String): Boolean

    @Upsert
    suspend fun upsert(entry: HabitEntryEntity)

    @Query(
        """
        UPDATE habit_entries SET isDeleted = 1, pendingSyncState = 'PENDING_DELETE', updatedAtMillis = :updatedAtMillis
        WHERE id = :id AND isDeleted = 0
        """
    )
    suspend fun markDeleted(id: String, updatedAtMillis: Long)

    @Query(
        """
        UPDATE habit_entries SET isDeleted = 1, pendingSyncState = 'PENDING_DELETE', updatedAtMillis = :updatedAtMillis
        WHERE habitId = :habitId AND isDeleted = 0
        """
    )
    suspend fun markAllDeleted(habitId: String, updatedAtMillis: Long)
}

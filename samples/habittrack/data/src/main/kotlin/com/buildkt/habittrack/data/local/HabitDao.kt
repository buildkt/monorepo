package com.buildkt.habittrack.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/** Habits and their goals. */
@Dao
interface HabitDao {

    @Query("$SELECT_WITH_GOAL AND h.isArchived = 0 ORDER BY h.position ASC, h.name ASC")
    fun observeActive(): Flow<List<HabitWithGoal>>

    @Query("$SELECT_WITH_GOAL AND h.isArchived = 1 ORDER BY h.name COLLATE NOCASE ASC")
    fun observeArchived(): Flow<List<HabitWithGoal>>

    @Query("$SELECT_WITH_GOAL AND h.id = :id")
    fun observeById(id: String): Flow<HabitWithGoal?>

    @Query("SELECT * FROM habits WHERE id = :id AND isDeleted = 0")
    suspend fun getById(id: String): HabitEntity?

    /** The active habits, in the same order as [observeActive]. */
    @Query("SELECT * FROM habits WHERE isDeleted = 0 AND isArchived = 0 ORDER BY position ASC, name ASC")
    suspend fun getActive(): List<HabitEntity>

    @Query("SELECT COALESCE(MAX(position), -1) + 1 FROM habits WHERE isDeleted = 0")
    suspend fun nextPosition(): Int

    @Upsert
    suspend fun upsert(habit: HabitEntity)

    @Query(
        """
        UPDATE habits SET isDeleted = 1, pendingSyncState = 'PENDING_DELETE', updatedAtMillis = :updatedAtMillis
        WHERE id = :id AND isDeleted = 0
        """
    )
    suspend fun markDeleted(id: String, updatedAtMillis: Long)

    /** The habit's goals, oldest first. */
    @Query("SELECT * FROM habit_goals WHERE habitId = :habitId AND isDeleted = 0 ORDER BY effectiveFrom ASC")
    fun observeGoals(habitId: String): Flow<List<HabitGoalEntity>>

    @Query(
        """
        SELECT * FROM habit_goals WHERE habitId = :habitId AND isDeleted = 0
        ORDER BY effectiveFrom DESC LIMIT 1
        """
    )
    suspend fun getCurrentGoal(habitId: String): HabitGoalEntity?

    @Upsert
    suspend fun upsertGoal(goal: HabitGoalEntity)

    @Query(
        """
        UPDATE habit_goals SET isDeleted = 1, pendingSyncState = 'PENDING_DELETE', updatedAtMillis = :updatedAtMillis
        WHERE habitId = :habitId AND isDeleted = 0
        """
    )
    suspend fun markGoalsDeleted(habitId: String, updatedAtMillis: Long)

    private companion object {
        const val SELECT_WITH_GOAL = """
            SELECT h.*, (
                SELECT g.amount FROM habit_goals g WHERE g.habitId = h.id AND g.isDeleted = 0
                ORDER BY g.effectiveFrom DESC LIMIT 1
            ) AS dailyGoal
            FROM habits h WHERE h.isDeleted = 0
        """
    }
}

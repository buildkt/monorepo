package com.buildkt.habittrack.domain.repository

import com.buildkt.habittrack.domain.Habit
import kotlinx.coroutines.flow.Flow

/** The user's habits. Failures are thrown as [com.buildkt.habittrack.domain.AppErrorException]. */
interface HabitRepository {

    /** The habits that aren't archived, in the user's order. */
    fun observeActive(): Flow<List<Habit>>

    /** The archived habits, by name. */
    fun observeArchived(): Flow<List<Habit>>

    /** The habit, archived or not, or `null` when it doesn't exist. */
    fun observeById(id: String): Flow<Habit?>

    /** Adds [habit] at the end of the list, and returns it with its ID (a new one when blank) and position. */
    suspend fun create(habit: Habit): Habit

    /** Saves [habit]. A changed goal takes effect today and leaves past days as they were. */
    suspend fun update(habit: Habit)

    /** Moves an active habit to [toIndex] in the user's order: its index in [observeActive] afterwards. */
    suspend fun move(id: String, toIndex: Int)

    /** Archives the habit, which keeps its history, or restores it to the end of the user's order. */
    suspend fun setArchived(id: String, isArchived: Boolean)

    /** Deletes the habit with its goals and entries. */
    suspend fun delete(id: String)
}

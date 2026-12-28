package com.buildkt.habittrack.domain.repository

import com.buildkt.habittrack.domain.HabitDay
import com.buildkt.habittrack.domain.HabitEntry
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/** What the user logged. Failures are thrown as [com.buildkt.habittrack.domain.AppErrorException]. */
interface HabitEntryRepository {

    /** A habit's entries on [date], latest first. */
    fun observeEntries(habitId: String, date: LocalDate): Flow<List<HabitEntry>>

    /**
     * Every day from [from] to [to], both included, in order. Days without entries have a total of 0. When [from] is
     * `null` they start on the habit's first day: that of its first goal or entry, whichever is earlier.
     */
    fun observeDays(habitId: String, from: LocalDate?, to: LocalDate): Flow<List<HabitDay>>

    /** Each habit's total on [date], by habit ID. Habits without entries that day aren't in the map. */
    fun observeTotals(date: LocalDate): Flow<Map<String, Long>>

    /** Whether anything is logged for the habit, on any day. Its type can't change then. */
    suspend fun hasEntries(habitId: String): Boolean

    /** Logs [entry], and returns it with its ID (a new one when blank). */
    suspend fun add(entry: HabitEntry): HabitEntry

    suspend fun update(entry: HabitEntry)

    suspend fun delete(id: String)
}

package com.buildkt.habittrack.domain.repository

import com.buildkt.habittrack.domain.HabitDay
import com.buildkt.habittrack.domain.HabitEntry
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/** What the user logged. Failures are thrown as [com.buildkt.habittrack.domain.AppErrorException]. */
interface HabitEntryRepository {

    /** A habit's entries on [date], latest first. */
    fun observeEntries(habitId: String, date: LocalDate): Flow<List<HabitEntry>>

    /** Every day from [from] to [to], both included, in order. Days without entries have a total of 0. */
    fun observeDays(habitId: String, from: LocalDate, to: LocalDate): Flow<List<HabitDay>>

    /** Each habit's total on [date], by habit ID. Habits without entries that day aren't in the map. */
    fun observeTotals(date: LocalDate): Flow<Map<String, Long>>

    /** Logs [entry], and returns it with its ID (a new one when blank). */
    suspend fun add(entry: HabitEntry): HabitEntry

    suspend fun update(entry: HabitEntry)

    suspend fun delete(id: String)
}

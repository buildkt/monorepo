package com.buildkt.habit.domain.repository

import com.buildkt.habit.domain.PredefinedHabit

/**
 * Repository for accessing predefined habits.
 *
 * This interface defines the contract for fetching and searching
 * a curated list of suggested habits that users can choose from.
 */
interface PredefinedHabitRepository {

    suspend fun getHabits(): List<PredefinedHabit>

    suspend fun getHabit(id: String): PredefinedHabit?

    suspend fun searchHabits(query: String): List<PredefinedHabit>
}

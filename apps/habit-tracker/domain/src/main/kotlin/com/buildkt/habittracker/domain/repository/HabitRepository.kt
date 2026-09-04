package com.buildkt.habittracker.domain.repository

import com.buildkt.habittracker.domain.Habit
import kotlinx.coroutines.flow.Flow

interface HabitRepository {
    fun observeHabits(): Flow<List<Habit>>
    suspend fun saveHabit(habit: Habit)
    suspend fun deleteHabit(id: String)
    suspend fun getHabit(id: String): Habit?
    suspend fun ensurePresets()
}

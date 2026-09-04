package com.buildkt.habittracker.domain.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

interface HabitTrackingRepository {
    fun observeDailyTotals(habitId: String, days: Int): Flow<List<Pair<LocalDate, Float>>>
    suspend fun addEntry(habitId: String, value: Float)
    fun getDailyAverage(habitId: String): Flow<Float>
}

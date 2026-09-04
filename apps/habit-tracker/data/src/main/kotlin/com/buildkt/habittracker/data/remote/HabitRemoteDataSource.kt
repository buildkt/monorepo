package com.buildkt.habittracker.data.remote

import com.buildkt.habittracker.data.remote.dto.HabitDto

interface HabitRemoteDataSource {
    suspend fun getHabits(): List<HabitDto>
    suspend fun upsertHabit(habit: HabitDto)
    suspend fun deleteHabit(id: String)
}

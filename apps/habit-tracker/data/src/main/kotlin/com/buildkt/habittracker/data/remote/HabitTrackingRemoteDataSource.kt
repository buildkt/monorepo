package com.buildkt.habittracker.data.remote

import com.buildkt.habittracker.data.remote.dto.HabitEntryDto

interface HabitTrackingRemoteDataSource {
    suspend fun getEntries(habitId: String? = null): List<HabitEntryDto>
    suspend fun addEntry(entry: HabitEntryDto)
}

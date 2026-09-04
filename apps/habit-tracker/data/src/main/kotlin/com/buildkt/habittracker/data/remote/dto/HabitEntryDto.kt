package com.buildkt.habittracker.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class HabitEntryDto(
    val id: String,
    val habit_id: String,
    val value: Float,
    val timestamp: String,
    val user_id: String? = null
)

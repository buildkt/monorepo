package com.buildkt.habittracker.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class HabitDto(
    val id: String,
    val name: String,
    val unit: String,
    val color_hex: String,
    val is_preset: Boolean,
    val user_id: String? = null
)

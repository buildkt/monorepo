package com.buildkt.habittracker.domain

data class Habit(
    val id: String,
    val name: String,
    val unit: String,
    val colorHex: String,
    val isPreset: Boolean = false
)

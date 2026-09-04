package com.buildkt.habittracker.domain

import kotlinx.datetime.Instant

data class HabitTrackingEntry(
    val id: String,
    val habitId: String,
    val value: Float,
    val timestamp: Instant
)

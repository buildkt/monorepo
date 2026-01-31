package com.buildkt.feature.habit.domain

data class Reminder(
    val id: String,
    val weekdays: Set<Int>, // 1=Mon .. 7=Sun
    val hour: Int,
    val minute: Int,
    val isPm: Boolean,
)

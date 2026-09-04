package com.buildkt.habittracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habit_entries")
data class HabitEntryEntity(
    @PrimaryKey val id: String,
    val habitId: String,
    val value: Float,
    val timestamp: Long,
    val isSynced: Boolean = true
)

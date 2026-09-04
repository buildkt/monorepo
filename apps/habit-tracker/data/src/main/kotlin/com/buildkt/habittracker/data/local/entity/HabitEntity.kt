package com.buildkt.habittracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey val id: String,
    val name: String,
    val unit: String,
    val colorHex: String,
    val isPreset: Boolean,
    val isSynced: Boolean = true
)

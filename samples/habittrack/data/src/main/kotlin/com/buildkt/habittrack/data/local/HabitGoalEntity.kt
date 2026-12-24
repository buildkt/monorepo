package com.buildkt.habittrack.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

/** A habit's daily goal from [effectiveFrom] until its next goal. The one with the latest date is the current goal. */
@Entity(
    tableName = "habit_goals",
    indices = [Index(value = ["habitId", "effectiveFrom"], unique = true)],
)
data class HabitGoalEntity(
    @PrimaryKey val id: String,
    val habitId: String,
    val amount: Long,
    val effectiveFrom: LocalDate,
    val updatedAtMillis: Long,
    val pendingSyncState: PendingSyncState,
    val isDeleted: Boolean = false,
)

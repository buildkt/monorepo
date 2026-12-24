package com.buildkt.habittrack.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.buildkt.habittrack.domain.HabitEntry
import java.time.Instant
import java.time.LocalDate

@Entity(
    tableName = "habit_entries",
    indices = [Index(value = ["habitId", "date"]), Index(value = ["date"])],
)
data class HabitEntryEntity(
    @PrimaryKey val id: String,
    val habitId: String,
    val amount: Long,
    val date: LocalDate,
    val loggedAt: Instant,
    val updatedAtMillis: Long,
    val pendingSyncState: PendingSyncState,
    val isDeleted: Boolean = false,
) {
    fun toDomain(): HabitEntry = HabitEntry(
        id = id,
        habitId = habitId,
        amount = amount,
        date = date,
        loggedAt = loggedAt,
    )
}

fun HabitEntry.toEntity(updatedAtMillis: Long, pendingSyncState: PendingSyncState): HabitEntryEntity =
    HabitEntryEntity(
        id = id,
        habitId = habitId,
        amount = amount,
        date = date,
        loggedAt = loggedAt,
        updatedAtMillis = updatedAtMillis,
        pendingSyncState = pendingSyncState,
    )

/** The sum of a habit's entries on one day. */
data class DailyTotal(val habitId: String, val date: LocalDate, val total: Long)

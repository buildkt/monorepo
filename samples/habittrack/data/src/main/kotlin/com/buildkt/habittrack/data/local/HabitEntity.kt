package com.buildkt.habittrack.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitIcon
import com.buildkt.habittrack.domain.HabitType

/** A habit without its goal, which has a history: see [HabitGoalEntity]. */
@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey val id: String,
    val name: String,
    val icon: HabitIcon,
    val type: HabitType,
    val unitLabel: String?,
    val quickAddAmounts: List<Long>,
    val position: Int,
    val isArchived: Boolean,
    val updatedAtMillis: Long,
    val pendingSyncState: PendingSyncState,
    val isDeleted: Boolean = false,
)

/** A habit with its current goal. */
data class HabitWithGoal(@Embedded val habit: HabitEntity, val dailyGoal: Long) {

    fun toDomain(): Habit = Habit(
        id = habit.id,
        name = habit.name,
        icon = habit.icon,
        type = habit.type,
        unitLabel = habit.unitLabel,
        dailyGoal = dailyGoal,
        quickAddAmounts = habit.quickAddAmounts,
        position = habit.position,
        isArchived = habit.isArchived,
    )
}

fun Habit.toEntity(updatedAtMillis: Long, pendingSyncState: PendingSyncState): HabitEntity = HabitEntity(
    id = id,
    name = name,
    icon = icon,
    type = type,
    unitLabel = unitLabel,
    quickAddAmounts = quickAddAmounts,
    position = position,
    isArchived = isArchived,
    updatedAtMillis = updatedAtMillis,
    pendingSyncState = pendingSyncState,
)

package com.buildkt.habit.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.buildkt.habit.domain.PredefinedHabit

@Entity(tableName = "predefined_habits")
data class PredefinedHabitEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
) {
    fun toDomain(): PredefinedHabit =
        PredefinedHabit(
            id = id,
            name = name,
            description = description,
        )
}

fun PredefinedHabit.toEntity(): PredefinedHabitEntity =
    PredefinedHabitEntity(
        id = id,
        name = name,
        description = description,
    )

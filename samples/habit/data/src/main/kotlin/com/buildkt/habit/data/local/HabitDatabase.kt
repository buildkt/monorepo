package com.buildkt.habit.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        PredefinedHabitEntity::class,
        HabitEntity::class,
        CompletionEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class HabitDatabase : RoomDatabase() {

    abstract fun habitDao(): HabitDao

    abstract fun predefinedHabitDao(): PredefinedHabitDao
}

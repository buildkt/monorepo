package com.buildkt.habittrack.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        HabitEntity::class,
        HabitGoalEntity::class,
        HabitEntryEntity::class,
    ],
    version = HabitTrackMigrations.VERSION,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class HabitTrackDatabase : RoomDatabase() {

    abstract fun habitDao(): HabitDao

    abstract fun habitEntryDao(): HabitEntryDao
}

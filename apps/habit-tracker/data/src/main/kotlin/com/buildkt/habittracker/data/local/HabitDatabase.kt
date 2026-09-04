package com.buildkt.habittracker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.buildkt.habittracker.data.local.dao.HabitDao
import com.buildkt.habittracker.data.local.dao.HabitEntryDao
import com.buildkt.habittracker.data.local.entity.HabitEntity
import com.buildkt.habittracker.data.local.entity.HabitEntryEntity

@Database(
    entities = [HabitEntity::class, HabitEntryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class HabitDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun habitEntryDao(): HabitEntryDao
}

package com.buildkt.feature.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [DomainEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class FeatureDatabase : RoomDatabase() {
    abstract fun featureDao(): FeatureDao
}

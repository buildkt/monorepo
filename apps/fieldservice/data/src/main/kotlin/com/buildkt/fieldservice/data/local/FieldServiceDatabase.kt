package com.buildkt.fieldservice.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        JobEntity::class,
        ClientEntity::class,
        LocationEntity::class,
        ChecklistItemEntity::class,
        PhotoEntity::class,
        ProfileEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FieldServiceDatabase : RoomDatabase() {
    abstract fun jobDao(): JobDao
    abstract fun clientDao(): ClientDao
    abstract fun profileDao(): ProfileDao
}

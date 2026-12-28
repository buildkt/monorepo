package com.buildkt.pricetrack.data.local

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor

@Database(
    entities = [
        ProductEntity::class,
        ProductFtsEntity::class,
        SupermarketEntity::class,
        PriceEntity::class,
        SyncStateEntity::class,
    ],
    version = PriceTrackMigrations.VERSION,
    exportSchema = true,
)
@ConstructedBy(PriceTrackDatabaseConstructor::class)
abstract class PriceTrackDatabase : RoomDatabase() {

    abstract fun priceDao(): PriceDao

    abstract fun productDao(): ProductDao

    abstract fun supermarketDao(): SupermarketDao

    abstract fun syncStateDao(): SyncStateDao
}

/** Room's compiler generates the `actual` for each target. */
@Suppress("KotlinNoActualForExpect")
expect object PriceTrackDatabaseConstructor : RoomDatabaseConstructor<PriceTrackDatabase> {
    override fun initialize(): PriceTrackDatabase
}

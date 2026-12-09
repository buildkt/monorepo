package com.buildkt.pricetrack.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProductEntity::class,
        ProductFtsEntity::class,
        ProductRemoteKeysEntity::class,
        SupermarketEntity::class,
        PriceEntity::class,
    ],
    version = PriceTrackMigrations.VERSION,
    exportSchema = true,
)
abstract class PriceTrackDatabase : RoomDatabase() {

    abstract fun priceDao(): PriceDao

    abstract fun productDao(): ProductDao

    abstract fun productRemoteKeysDao(): ProductRemoteKeysDao

    abstract fun supermarketDao(): SupermarketDao
}

package com.buildkt.pricetrack.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProductEntity::class,
        SupermarketEntity::class,
        PriceEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class PriceTrackDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun supermarketDao(): SupermarketDao
    abstract fun priceDao(): PriceDao
}

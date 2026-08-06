package com.buildkt.pricetrack.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.buildkt.pricetrack.data.local.price.PriceDao
import com.buildkt.pricetrack.data.local.price.PriceEntity
import com.buildkt.pricetrack.data.local.product.ProductDao
import com.buildkt.pricetrack.data.local.product.ProductEntity
import com.buildkt.pricetrack.data.local.product.ProductRemoteKeysDao
import com.buildkt.pricetrack.data.local.product.ProductRemoteKeysEntity
import com.buildkt.pricetrack.data.local.supermarket.SupermarketDao
import com.buildkt.pricetrack.data.local.supermarket.SupermarketEntity

@Database(
    entities = [
        ProductEntity::class,
        ProductRemoteKeysEntity::class,
        SupermarketEntity::class,
        PriceEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class PriceTrackDatabase : RoomDatabase() {

    abstract fun priceDao(): PriceDao

    abstract fun productDao(): ProductDao

    abstract fun productRemoteKeysDao(): ProductRemoteKeysDao

    abstract fun supermarketDao(): SupermarketDao
}

package com.buildkt.feature.billinginfo.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [AddressDto::class, BuyerInfoDto::class],
    version = 1,
    exportSchema = false // Set to true for production apps to track schema history
)
abstract class BillingInfoDatabase : RoomDatabase() {

    abstract fun addressDao(): AddressDao

    abstract fun buyerInfoDao(): BuyerInfoDao
}
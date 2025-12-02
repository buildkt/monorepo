package com.buildkt.flow.account.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [AddressDto::class, BuyerInfoDto::class],
    version = 1,
    exportSchema = false // Set to true for production apps to track schema history
)
abstract class AccountDatabase : RoomDatabase() {

    abstract fun addressDao(): AddressDao

    abstract fun buyerInfoDao(): BuyerInfoDao
}
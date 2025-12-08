package com.buildkt.playground

import androidx.room.Database
import androidx.room.RoomDatabase
import com.buildkt.feature.address.data.local.AddressDao
import com.buildkt.feature.address.data.local.AddressDto
import com.buildkt.feature.userinfo.data.local.UserInfoDao
import com.buildkt.feature.userinfo.data.local.UserInfoDto

@Database(
    entities = [AddressDto::class, UserInfoDto::class],
    version = 1,
    exportSchema = false // Set to true for production apps to track schema history
)
abstract class MainDatabase : RoomDatabase() {

    abstract fun addressDao(): AddressDao

    abstract fun userInfoDao(): UserInfoDao
}
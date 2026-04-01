package com.buildkt.feature.userinfo.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface UserInfoDao {

    @Delete
    suspend fun deleteBuyer(buyer: UserInfoDto)

    @Query("SELECT * FROM user_info WHERE id = :id")
    suspend fun getBuyerById(id: Long): UserInfoDto?

    @Query("SELECT * FROM user_info ORDER BY lastName, name ASC")
    fun getAllBuyers(): Flow<List<UserInfoDto>>

    @Upsert
    suspend fun upsertBuyerInfo(buyer: UserInfoDto): Long
}

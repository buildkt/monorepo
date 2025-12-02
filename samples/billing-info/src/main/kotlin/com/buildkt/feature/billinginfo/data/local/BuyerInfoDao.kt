package com.buildkt.feature.billinginfo.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface BuyerInfoDao {

    @Delete
    suspend fun deleteBuyer(buyer: BuyerInfoDto)

    @Query("SELECT * FROM buyers WHERE id = :id")
    suspend fun getBuyerById(id: Long): BuyerInfoDto?

    @Query("SELECT * FROM buyers ORDER BY lastName, name ASC")
    fun getAllBuyers(): Flow<List<BuyerInfoDto>>

    @Upsert
    suspend fun upsertBuyerInfo(buyer: BuyerInfoDto): Long
}
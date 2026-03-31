package com.buildkt.supermarket.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.buildkt.supermarket.domain.PromotionType

@Dao
interface PromotionDao {

    @Query("SELECT * FROM promotions WHERE validFrom <= :now AND validUntil >= :now ORDER BY validUntil ASC")
    suspend fun getActive(now: Long = System.currentTimeMillis()): List<PromotionEntity>

    @Query(
        "SELECT * FROM promotions WHERE promotionType = :type AND validFrom <= :now AND validUntil >= :now ORDER BY validUntil ASC"
    )
    suspend fun getByType(type: PromotionType, now: Long = System.currentTimeMillis()): List<PromotionEntity>

    @Query("SELECT * FROM promotions WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): PromotionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PromotionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<PromotionEntity>)

    @Query("DELETE FROM promotions WHERE id = :id")
    suspend fun deleteById(id: String)
}

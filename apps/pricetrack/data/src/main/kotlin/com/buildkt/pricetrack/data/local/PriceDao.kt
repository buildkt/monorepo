package com.buildkt.pricetrack.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PriceDao {

    @Query("SELECT * FROM product_prices WHERE productId = :productId AND isDeleted = 0 ORDER BY recordedAtMillis DESC")
    suspend fun getByProductId(productId: String): List<PriceEntity>

    @Query("SELECT * FROM product_prices WHERE id = :id AND isDeleted = 0 LIMIT 1")
    suspend fun getById(id: String): PriceEntity?

    @Query("SELECT * FROM product_prices WHERE id = :id LIMIT 1")
    suspend fun getByIdRaw(id: String): PriceEntity?

    @Query("SELECT * FROM product_prices WHERE pendingSyncState != 'SYNCED'")
    suspend fun getPendingSyncPrices(): List<PriceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(price: PriceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(prices: List<PriceEntity>)

    @Query(
        "UPDATE product_prices SET isDeleted = 1, pendingSyncState = 'PENDING_DELETE', updatedAtMillis = :updatedAtMillis WHERE id = :id"
    )
    suspend fun markDeleted(id: String, updatedAtMillis: Long = System.currentTimeMillis())

    @Query("DELETE FROM product_prices WHERE id = :id")
    suspend fun deleteById(id: String)
}

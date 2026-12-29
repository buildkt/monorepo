package com.buildkt.pricetrack.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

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

    /** Never REPLACE: that deletes the old row first, and with a product or supermarket its prices. */
    @Upsert
    suspend fun upsert(price: PriceEntity)

    @Query(
        "UPDATE product_prices SET isDeleted = 1, pendingSyncState = 'PENDING_DELETE', updatedAtMillis = MAX(:nowMillis, updatedAtMillis + 1) WHERE id = :id"
    )
    suspend fun markDeleted(id: String, nowMillis: Long = System.currentTimeMillis())

    @Query("DELETE FROM product_prices WHERE id = :id")
    suspend fun deleteById(id: String)

    /** Deletes those of [ids] that have no edits waiting to sync. */
    @Query("DELETE FROM product_prices WHERE id IN (:ids) AND pendingSyncState = 'SYNCED'")
    suspend fun deleteSynced(ids: List<String>)

    @Query("DELETE FROM product_prices WHERE pendingSyncState = 'SYNCED'")
    suspend fun deleteAllSynced()
}

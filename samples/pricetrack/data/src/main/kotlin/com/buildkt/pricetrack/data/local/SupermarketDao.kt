package com.buildkt.pricetrack.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface SupermarketDao {

    @Query("SELECT * FROM supermarkets WHERE isDeleted = 0 ORDER BY name ASC")
    suspend fun getAll(): List<SupermarketEntity>

    @Query("SELECT * FROM supermarkets WHERE id = :id AND isDeleted = 0 LIMIT 1")
    suspend fun getById(id: String): SupermarketEntity?

    @Query("SELECT * FROM supermarkets WHERE id = :id LIMIT 1")
    suspend fun getByIdRaw(id: String): SupermarketEntity?

    @Query("SELECT * FROM supermarkets WHERE pendingSyncState != 'SYNCED'")
    suspend fun getPendingSyncSupermarkets(): List<SupermarketEntity>

    /** Never REPLACE: that deletes the old row first, and with a product or supermarket its prices. */
    @Upsert
    suspend fun upsert(supermarket: SupermarketEntity)

    @Query(
        "UPDATE supermarkets SET isDeleted = 1, pendingSyncState = 'PENDING_DELETE', updatedAtMillis = MAX(:nowMillis, updatedAtMillis + 1) WHERE id = :id"
    )
    suspend fun markDeleted(id: String, nowMillis: Long = System.currentTimeMillis())

    @Query("DELETE FROM supermarkets WHERE id = :id")
    suspend fun deleteById(id: String)

    /** Deletes those of [ids] that have no edits waiting to sync. */
    @Query("DELETE FROM supermarkets WHERE id IN (:ids) AND pendingSyncState = 'SYNCED'")
    suspend fun deleteSynced(ids: List<String>)

    /** Keeps those a price still refers to, as deleting them would delete the price too. */
    @Query(
        "DELETE FROM supermarkets WHERE pendingSyncState = 'SYNCED' AND id NOT IN (SELECT supermarketId FROM product_prices)"
    )
    suspend fun deleteAllSyncedWithoutPrices()
}

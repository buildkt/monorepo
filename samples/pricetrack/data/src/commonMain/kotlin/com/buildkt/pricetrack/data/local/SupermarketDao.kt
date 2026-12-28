package com.buildkt.pricetrack.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(supermarket: SupermarketEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(supermarkets: List<SupermarketEntity>)

    @Query(
        "UPDATE supermarkets SET isDeleted = 1, pendingSyncState = 'PENDING_DELETE', updatedAtMillis = :updatedAtMillis WHERE id = :id"
    )
    suspend fun markDeleted(id: String, updatedAtMillis: Long = System.currentTimeMillis())

    @Query("DELETE FROM supermarkets WHERE id = :id")
    suspend fun deleteById(id: String)
}

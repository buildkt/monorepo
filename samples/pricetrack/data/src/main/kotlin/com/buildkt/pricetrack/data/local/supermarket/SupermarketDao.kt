package com.buildkt.pricetrack.data.local.supermarket

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface SupermarketDao {

    @Query("SELECT * FROM supermarkets ORDER BY name ASC")
    suspend fun getAll(): List<SupermarketEntity>

    @Query("SELECT * FROM supermarkets WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): SupermarketEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(supermarket: SupermarketEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(supermarkets: List<SupermarketEntity>)

    @Query("DELETE FROM supermarkets WHERE id = :id")
    suspend fun deleteById(id: String)
}

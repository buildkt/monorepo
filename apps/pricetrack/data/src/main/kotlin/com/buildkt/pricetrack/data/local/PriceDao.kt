package com.buildkt.pricetrack.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PriceDao {

    @Query("SELECT * FROM product_prices WHERE productId = :productId ORDER BY recordedAtMillis DESC")
    suspend fun getByProductId(productId: String): List<PriceEntity>

    @Query("SELECT * FROM product_prices WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): PriceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(price: PriceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(prices: List<PriceEntity>)

    @Query("DELETE FROM product_prices WHERE id = :id")
    suspend fun deleteById(id: String)
}

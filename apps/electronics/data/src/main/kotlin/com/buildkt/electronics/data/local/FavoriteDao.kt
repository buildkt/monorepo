package com.buildkt.electronics.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface FavoriteDao {

    @Query("SELECT * FROM favorites WHERE userId = :userId ORDER BY addedAtMillis DESC")
    suspend fun getByUserId(userId: String): List<FavoriteEntity>

    @Query(
        "SELECT p.* FROM products p INNER JOIN favorites f ON p.id = f.productId WHERE f.userId = :userId ORDER BY f.addedAtMillis DESC"
    )
    suspend fun getFavoriteProducts(userId: String): List<ProductEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE userId = :userId AND productId = :productId)")
    suspend fun isFavorite(userId: String, productId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE userId = :userId AND productId = :productId")
    suspend fun delete(userId: String, productId: String)
}

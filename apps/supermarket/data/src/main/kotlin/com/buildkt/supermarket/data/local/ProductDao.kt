package com.buildkt.supermarket.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.buildkt.supermarket.domain.ProductCategory

@Dao
interface ProductDao {

    @Query("SELECT * FROM products WHERE isAvailable = 1 ORDER BY title ASC")
    suspend fun getAll(): List<ProductEntity>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ProductEntity?

    @Query("SELECT * FROM products WHERE category = :category AND isAvailable = 1 ORDER BY title ASC")
    suspend fun getByCategory(category: ProductCategory): List<ProductEntity>

    @Query(
        "SELECT * FROM products WHERE (title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%') AND isAvailable = 1 ORDER BY title ASC"
    )
    suspend fun search(query: String): List<ProductEntity>

    @Query("SELECT * FROM products WHERE originalPrice IS NOT NULL AND isAvailable = 1 ORDER BY title ASC")
    suspend fun getOnSale(): List<ProductEntity>

    @Query("SELECT * FROM products WHERE isFeatured = 1 AND isAvailable = 1 ORDER BY title ASC")
    suspend fun getFeatured(): List<ProductEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<ProductEntity>)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteById(id: String)
}

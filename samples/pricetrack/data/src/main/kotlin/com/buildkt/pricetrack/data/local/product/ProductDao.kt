package com.buildkt.pricetrack.data.local.product

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ProductDao {

    @Query("SELECT * FROM products ORDER BY COALESCE(name, helperText, '') ASC")
    suspend fun getAll(): List<ProductEntity>

    @Query("SELECT * FROM products ORDER BY COALESCE(name, '') ASC")
    fun getPagedAll(): PagingSource<Int, ProductEntity>

    @Query(
        """
        SELECT products.*, MIN(product_prices.amountCents) as minPriceCents
        FROM products
        LEFT JOIN product_prices ON products.id = product_prices.productId
        GROUP BY products.id
        ORDER BY COALESCE(products.name, '') ASC
        """
    )
    fun getPagedAllWithMinPrice(): PagingSource<Int, ProductWithMinPrice>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: ProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntity>)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM products")
    suspend fun clearAll()
}

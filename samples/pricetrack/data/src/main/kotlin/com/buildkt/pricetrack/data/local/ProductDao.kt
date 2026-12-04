package com.buildkt.pricetrack.data.local

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ProductDao {

    @Query("SELECT * FROM products WHERE isDeleted = 0 ORDER BY COALESCE(name, '') ASC")
    fun getPagedAll(): PagingSource<Int, ProductEntity>

    @Query(
        """
        SELECT products.*, MIN(product_prices.amountCents) as minPriceCents
        FROM products
        LEFT JOIN product_prices ON products.id = product_prices.productId AND product_prices.isDeleted = 0
        WHERE products.isDeleted = 0
        GROUP BY products.id
        ORDER BY COALESCE(products.name, '') ASC
        """
    )
    fun getPagedAllWithMinPrice(): PagingSource<Int, ProductWithMinPrice>

    @Query(
        """
        SELECT products.*, MIN(product_prices.amountCents) as minPriceCents
        FROM products
        JOIN products_fts ON products.name = products_fts.name
        LEFT JOIN product_prices ON products.id = product_prices.productId AND product_prices.isDeleted = 0
        WHERE products_fts MATCH :query AND products.isDeleted = 0
        GROUP BY products.id
        ORDER BY COALESCE(products.name, '') ASC
        """
    )
    fun searchPagedAllWithMinPrice(query: String): PagingSource<Int, ProductWithMinPrice>

    @Query(
        """
        SELECT products.*, MIN(product_prices.amountCents) as minPriceCents
        FROM products
        JOIN products_fts ON products.name = products_fts.name
        LEFT JOIN product_prices ON products.id = product_prices.productId AND product_prices.isDeleted = 0
        WHERE products_fts MATCH :query AND products.brand = :brand AND products.isDeleted = 0
        GROUP BY products.id
        ORDER BY COALESCE(products.name, '') ASC
        """
    )
    fun searchPagedAllWithMinPriceAndBrand(query: String, brand: String): PagingSource<Int, ProductWithMinPrice>

    @Query(
        """
        SELECT products.*, MIN(product_prices.amountCents) as minPriceCents
        FROM products
        LEFT JOIN product_prices ON products.id = product_prices.productId AND product_prices.isDeleted = 0
        WHERE products.brand = :brand AND products.isDeleted = 0
        GROUP BY products.id
        ORDER BY COALESCE(products.name, '') ASC
        """
    )
    fun getPagedAllWithMinPriceAndBrand(brand: String): PagingSource<Int, ProductWithMinPrice>

    @Query(
        "SELECT DISTINCT brand FROM products WHERE brand IS NOT NULL AND brand != '' AND isDeleted = 0 ORDER BY brand ASC"
    )
    suspend fun getBrands(): List<String>

    @Query("SELECT * FROM products WHERE id = :id AND isDeleted = 0 LIMIT 1")
    suspend fun getById(id: String): ProductEntity?

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getByIdRaw(id: String): ProductEntity?

    @Query("SELECT * FROM products WHERE pendingSyncState != 'SYNCED'")
    suspend fun getPendingSyncProducts(): List<ProductEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: ProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntity>)

    @Query(
        "UPDATE products SET isDeleted = 1, pendingSyncState = 'PENDING_DELETE', updatedAtMillis = :updatedAtMillis WHERE id = :id"
    )
    suspend fun markDeleted(id: String, updatedAtMillis: Long = System.currentTimeMillis())

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM products")
    suspend fun clearAll()
}

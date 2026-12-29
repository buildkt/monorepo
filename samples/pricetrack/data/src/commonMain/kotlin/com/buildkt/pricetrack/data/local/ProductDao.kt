package com.buildkt.pricetrack.data.local

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert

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

    /** Never REPLACE: that deletes the old row first, and with a product or supermarket its prices. */
    @Upsert
    suspend fun upsert(product: ProductEntity)

    /** Replaces the row with what [change] makes of it, with no other write in between. */
    @Transaction
    suspend fun edit(id: String, change: (ProductEntity?) -> ProductEntity) = upsert(change(getByIdRaw(id)))

    @Query("SELECT * FROM products WHERE pendingImage IS NOT NULL AND isDeleted = 0")
    suspend fun getWithPendingImage(): List<ProductEntity>

    /** Every [ProductEntity.pendingImage] in use, those of deleted products included. */
    @Query("SELECT pendingImage FROM products WHERE pendingImage IS NOT NULL")
    suspend fun getPendingImages(): List<String>

    /** The upload of [pendingImage] is settled. Does nothing if another image was picked since. */
    @Query(
        "UPDATE products SET imagePath = :imagePath, pendingImage = NULL " +
            "WHERE id = :id AND pendingImage = :pendingImage"
    )
    suspend fun setUploadedImage(id: String, pendingImage: String, imagePath: String?)

    @Query(
        "UPDATE products SET isDeleted = 1, pendingSyncState = 'PENDING_DELETE', updatedAtMillis = MAX(:nowMillis, updatedAtMillis + 1) WHERE id = :id"
    )
    suspend fun markDeleted(id: String, nowMillis: Long = System.currentTimeMillis())

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteById(id: String)

    /** Deletes those of [ids] that have no edits waiting to sync. */
    @Query("DELETE FROM products WHERE id IN (:ids) AND pendingSyncState = 'SYNCED'")
    suspend fun deleteSynced(ids: List<String>)

    /** Keeps those a price still refers to, as deleting them would delete the price too. */
    @Query(
        "DELETE FROM products WHERE pendingSyncState = 'SYNCED' AND id NOT IN (SELECT productId FROM product_prices)"
    )
    suspend fun deleteAllSyncedWithoutPrices()
}

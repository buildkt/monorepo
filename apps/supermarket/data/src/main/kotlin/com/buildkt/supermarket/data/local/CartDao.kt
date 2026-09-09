package com.buildkt.supermarket.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CartDao {

    @Query(
        """
        SELECT ci.*, 
            p.id AS product_id,
            p.title AS product_title,
            p.description AS product_description,
            p.imageUrl AS product_imageUrl,
            p.price AS product_price,
            p.originalPrice AS product_originalPrice,
            p.category AS product_category,
            p.isAvailable AS product_isAvailable,
            p.nutritionInfo AS product_nutritionInfo,
            p.unit AS product_unit,
            p.isFeatured AS product_isFeatured
        FROM cart_items ci
        INNER JOIN products p ON ci.productId = p.id
        ORDER BY ci.id ASC
        """
    )
    fun getCartItemsWithProducts(): Flow<List<CartItemWithProduct>>

    @Query("SELECT SUM(quantity) FROM cart_items")
    fun getCartItemCount(): Flow<Int?>

    @Query(
        """
        SELECT SUM(ci.quantity * p.price)
        FROM cart_items ci
        INNER JOIN products p ON ci.productId = p.id
        """
    )
    fun getCartTotal(): Flow<Double?>

    @Query("SELECT * FROM cart_items WHERE productId = :productId LIMIT 1")
    suspend fun getByProductId(productId: String): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CartItemEntity)

    @Query("UPDATE cart_items SET quantity = :quantity WHERE id = :id")
    suspend fun updateQuantity(id: String, quantity: Int)

    @Query("DELETE FROM cart_items WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM cart_items")
    suspend fun clearAll()
}

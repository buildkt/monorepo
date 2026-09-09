package com.buildkt.electronics.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface OrderDao {

    @Query("SELECT * FROM orders WHERE buyerId = :buyerId ORDER BY createdAtMillis DESC")
    suspend fun getByBuyerId(buyerId: String): List<OrderEntity>

    @Query("SELECT * FROM orders WHERE sellerId = :sellerId ORDER BY createdAtMillis DESC")
    suspend fun getBySellerId(sellerId: String): List<OrderEntity>

    @Query("SELECT * FROM orders WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): OrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(order: OrderEntity)

    @Query("UPDATE orders SET status = :status WHERE id = :orderId")
    suspend fun updateStatus(orderId: String, status: String)
}

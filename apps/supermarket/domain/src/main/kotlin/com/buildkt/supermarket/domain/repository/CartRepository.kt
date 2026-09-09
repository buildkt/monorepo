package com.buildkt.supermarket.domain.repository

import com.buildkt.supermarket.domain.CartItem
import com.buildkt.supermarket.domain.Product
import kotlinx.coroutines.flow.Flow

interface CartRepository {
    fun getCartItems(): Flow<List<CartItem>>
    fun getCartItemCount(): Flow<Int>
    fun getCartTotal(): Flow<Double>
    suspend fun addItem(product: Product, quantity: Int)
    suspend fun updateItemQuantity(itemId: String, quantity: Int)
    suspend fun removeItem(itemId: String)
    suspend fun clearCart()
}

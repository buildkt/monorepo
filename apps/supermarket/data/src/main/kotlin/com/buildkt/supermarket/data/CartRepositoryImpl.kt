package com.buildkt.supermarket.data

import com.buildkt.supermarket.data.local.CartDao
import com.buildkt.supermarket.data.local.CartItemEntity
import com.buildkt.supermarket.data.local.ProductDao
import com.buildkt.supermarket.data.local.toEntity
import com.buildkt.supermarket.domain.CartItem
import com.buildkt.supermarket.domain.Product
import com.buildkt.supermarket.domain.repository.CartRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class CartRepositoryImpl(
    private val cartDao: CartDao,
    private val productDao: ProductDao,
) : CartRepository {

    override fun getCartItems(): Flow<List<CartItem>> =
        cartDao.getCartItemsWithProducts().map { items ->
            items.map { it.toDomain() }
        }

    override fun getCartItemCount(): Flow<Int> =
        cartDao.getCartItemCount().map { it ?: 0 }

    override fun getCartTotal(): Flow<Double> =
        cartDao.getCartTotal().map { it ?: 0.0 }

    override suspend fun addItem(product: Product, quantity: Int) {
        productDao.insert(product.toEntity())

        val existing = cartDao.getByProductId(product.id)
        if (existing != null) {
            cartDao.updateQuantity(existing.id, existing.quantity + quantity)
        } else {
            val cartItem = CartItemEntity(
                id = UUID.randomUUID().toString(),
                productId = product.id,
                quantity = quantity,
            )
            cartDao.insert(cartItem)
        }
    }

    override suspend fun updateItemQuantity(itemId: String, quantity: Int) {
        if (quantity <= 0) {
            cartDao.deleteById(itemId)
        } else {
            cartDao.updateQuantity(itemId, quantity)
        }
    }

    override suspend fun removeItem(itemId: String) {
        cartDao.deleteById(itemId)
    }

    override suspend fun clearCart() {
        cartDao.clearAll()
    }
}

package com.fabrik.feature.product.domain.repository

import androidx.paging.PagingData
import com.fabrik.feature.product.domain.Product
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal

interface ProductRepository {
    fun getProducts(): Flow<PagingData<Product>>

    suspend fun getProduct(productId: Long): Product

    suspend fun addProduct(
        name: String,
        description: String,
        price: BigDecimal,
    ): Product

    suspend fun updateProduct(product: Product)

    suspend fun deleteProduct(productId: Long)
}

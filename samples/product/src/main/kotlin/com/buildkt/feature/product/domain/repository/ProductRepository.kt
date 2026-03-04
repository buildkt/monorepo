package com.buildkt.feature.product.domain.repository

import androidx.paging.PagingData
import com.buildkt.feature.product.domain.Product
import java.math.BigDecimal
import kotlinx.coroutines.flow.Flow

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

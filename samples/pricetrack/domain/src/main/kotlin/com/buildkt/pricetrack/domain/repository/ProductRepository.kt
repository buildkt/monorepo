package com.buildkt.pricetrack.domain.repository

import androidx.paging.PagingData
import com.buildkt.pricetrack.domain.Product
import kotlinx.coroutines.flow.Flow

interface ProductRepository {

    fun getPagedAll(): Flow<PagingData<Product>>

    suspend fun getAll(): List<Product>

    suspend fun getById(id: String): Product?

    suspend fun create(
        name: String,
        helperText: String?,
        imageBytes: ByteArray? = null,
        contentType: String? = null
    ): Product

    suspend fun update(
        product: Product,
        imageBytes: ByteArray? = null,
        contentType: String? = null
    )

    suspend fun delete(id: String)
    suspend fun restore(productId: String): Product?
}

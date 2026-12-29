package com.buildkt.pricetrack.domain.repository

import androidx.paging.PagingData
import com.buildkt.pricetrack.domain.Product
import com.buildkt.pricetrack.domain.ProductInfo
import kotlinx.coroutines.flow.Flow

interface ProductRepository {

    fun getPagedAll(query: String? = null, brand: String? = null): Flow<PagingData<Product>>

    suspend fun getBrands(): List<String>

    suspend fun getProductById(id: String): Product?

    suspend fun getProductInfoByBarcode(barcode: String): ProductInfo?

    suspend fun create(
        name: String,
        helperText: String?,
        barcode: String? = null,
        brand: String? = null,
        imageBytes: ByteArray? = null,
        contentType: String? = null
    ): Product

    /** Saves [product]. Its image stays as it is, unless [imageBytes] brings a new one. */
    suspend fun update(
        product: Product,
        imageBytes: ByteArray? = null,
        contentType: String? = null
    )

    suspend fun delete(id: String)
    suspend fun restore(productId: String): Product?
}

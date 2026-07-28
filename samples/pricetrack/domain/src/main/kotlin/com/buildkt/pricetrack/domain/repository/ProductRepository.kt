package com.buildkt.pricetrack.domain.repository

import com.buildkt.pricetrack.domain.Product

interface ProductRepository {

    suspend fun getAll(): List<Product>

    suspend fun getById(id: String): Product?

    suspend fun create(name: String, helperText: String?): Product

    suspend fun update(product: Product)

    suspend fun delete(id: String)
    suspend fun restore(productId: String): Product?
}

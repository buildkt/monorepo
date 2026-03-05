package com.buildkt.electronics.domain.repository

import com.buildkt.electronics.domain.Product
import com.buildkt.electronics.domain.ProductCategory

interface ProductRepository {

    suspend fun getAll(): List<Product>

    suspend fun getById(id: String): Product?

    suspend fun getByCategory(category: ProductCategory): List<Product>

    suspend fun search(query: String): List<Product>

    suspend fun getBySellerId(sellerId: String): List<Product>

    suspend fun create(product: Product): Product

    suspend fun update(product: Product)

    suspend fun delete(id: String)
}

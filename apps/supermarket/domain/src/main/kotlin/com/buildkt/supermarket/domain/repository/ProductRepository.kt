package com.buildkt.supermarket.domain.repository

import com.buildkt.supermarket.domain.Product
import com.buildkt.supermarket.domain.ProductCategory

interface ProductRepository {
    suspend fun getAll(): List<Product>
    suspend fun getById(id: String): Product?
    suspend fun getByCategory(category: ProductCategory): List<Product>
    suspend fun search(query: String): List<Product>
    suspend fun getOnSale(): List<Product>
    suspend fun getFeatured(): List<Product>
}

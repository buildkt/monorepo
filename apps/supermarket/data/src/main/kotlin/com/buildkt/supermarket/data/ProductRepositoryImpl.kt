package com.buildkt.supermarket.data

import com.buildkt.supermarket.data.local.ProductDao
import com.buildkt.supermarket.domain.Product
import com.buildkt.supermarket.domain.ProductCategory
import com.buildkt.supermarket.domain.repository.ProductRepository

class ProductRepositoryImpl(
    private val productDao: ProductDao,
) : ProductRepository {

    override suspend fun getAll(): List<Product> =
        productDao.getAll().map { it.toDomain() }

    override suspend fun getById(id: String): Product? =
        productDao.getById(id)?.toDomain()

    override suspend fun getByCategory(category: ProductCategory): List<Product> =
        productDao.getByCategory(category).map { it.toDomain() }

    override suspend fun search(query: String): List<Product> =
        productDao.search(query).map { it.toDomain() }

    override suspend fun getOnSale(): List<Product> =
        productDao.getOnSale().map { it.toDomain() }

    override suspend fun getFeatured(): List<Product> =
        productDao.getFeatured().map { it.toDomain() }
}

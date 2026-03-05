package com.buildkt.electronics.data

import com.buildkt.electronics.data.local.ProductDao
import com.buildkt.electronics.data.local.toEntity
import com.buildkt.electronics.domain.Product
import com.buildkt.electronics.domain.ProductCategory
import com.buildkt.electronics.domain.repository.ProductRepository
import java.util.UUID

class ProductRepositoryImpl(
    private val productDao: ProductDao,
) : ProductRepository {

    override suspend fun getAll(): List<Product> =
        productDao.getAll().map { it.toDomain() }

    override suspend fun getById(id: String): Product? =
        productDao.getById(id)?.toDomain()

    override suspend fun getByCategory(category: ProductCategory): List<Product> =
        productDao.getByCategory(category.name).map { it.toDomain() }

    override suspend fun search(query: String): List<Product> =
        productDao.search(query).map { it.toDomain() }

    override suspend fun getBySellerId(sellerId: String): List<Product> =
        productDao.getBySellerId(sellerId).map { it.toDomain() }

    override suspend fun create(product: Product): Product {
        val withId = product.copy(id = UUID.randomUUID().toString())
        productDao.insert(withId.toEntity())
        return withId
    }

    override suspend fun update(product: Product) {
        productDao.update(product.toEntity())
    }

    override suspend fun delete(id: String) {
        productDao.deleteById(id)
    }
}

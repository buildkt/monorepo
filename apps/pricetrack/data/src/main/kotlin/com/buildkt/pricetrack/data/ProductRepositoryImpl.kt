package com.buildkt.pricetrack.data

import com.buildkt.pricetrack.data.local.ProductDao
import com.buildkt.pricetrack.data.local.toEntity
import com.buildkt.pricetrack.domain.Product
import com.buildkt.pricetrack.domain.repository.ProductRepository
import java.util.UUID

class ProductRepositoryImpl(
    private val productDao: ProductDao,
) : ProductRepository {

    override suspend fun getAll(): List<Product> =
        productDao.getAll().map { it.toDomain() }

    override suspend fun getById(id: String): Product? =
        productDao.getById(id)?.toDomain()

    override suspend fun create(product: Product): Product {
        val withId = product.copy(id = UUID.randomUUID().toString())
        productDao.insert(withId.toEntity())
        return withId
    }

    override suspend fun update(product: Product) {
        productDao.insert(product.toEntity())
    }

    override suspend fun delete(id: String) {
        productDao.deleteById(id)
    }
}

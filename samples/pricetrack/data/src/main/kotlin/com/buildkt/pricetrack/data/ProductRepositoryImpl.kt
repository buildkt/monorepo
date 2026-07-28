package com.buildkt.pricetrack.data

import com.buildkt.pricetrack.data.local.ProductDao
import com.buildkt.pricetrack.data.local.ProductEntity
import com.buildkt.pricetrack.data.local.toEntity
import com.buildkt.pricetrack.domain.Product
import com.buildkt.pricetrack.domain.repository.ProductRepository
import java.util.UUID

class ProductRepositoryImpl(
    private val productDao: ProductDao,
) : ProductRepository {

    private val _deletedProductCache = mutableMapOf<String, Product>()

    override suspend fun getAll(): List<Product> =
        productDao.getAll().map { it.toDomain() }

    override suspend fun getById(id: String): Product? =
        productDao.getById(id)?.toDomain()

    override suspend fun create(name: String, helperText: String?): Product {
        val productEntity = ProductEntity(
            id = UUID.randomUUID().toString(),
            name = name,
            helperText = helperText
        )
        productDao.insert(product = productEntity)

        return productEntity.toDomain()
    }

    override suspend fun update(product: Product) {
        productDao.insert(product.toEntity())
    }

    override suspend fun delete(id: String) {
        val product = getById(id)
        if (product != null) {
            productDao.deleteById(id)
            _deletedProductCache[id] = product
        }
    }

    override suspend fun restore(productId: String): Product? {
        val product = _deletedProductCache[productId]

        return when (product != null) {
            true -> {
                productDao.insert(product = product.toEntity())
                _deletedProductCache.remove(key = productId)
                product
            }

            else -> null
        }
    }
}

package com.buildkt.pricetrack.data

import com.buildkt.pricetrack.data.local.price.PriceDao
import com.buildkt.pricetrack.data.local.product.ProductDao
import com.buildkt.pricetrack.data.local.product.ProductEntity
import com.buildkt.pricetrack.data.local.product.toEntity
import com.buildkt.pricetrack.domain.Product
import com.buildkt.pricetrack.domain.repository.ProductRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import java.math.BigDecimal
import java.util.UUID

class ProductRepositoryImpl(
    private val productDao: ProductDao,
    private val priceDao: PriceDao,
) : ProductRepository {

    private val _deletedProductCache = mutableMapOf<String, Product>()

    override suspend fun getAll(): List<Product> = coroutineScope {
        val productEntities = productDao.getAll()
        val deferredPrices = productEntities.map { productEntity ->
            async { priceDao.getByProductId(productId = productEntity.id) }
        }
        val pricesPerProduct = deferredPrices.awaitAll()

        productEntities.zip(other = pricesPerProduct).map { (productEntity, prices) ->
            val minPriceCents = prices.minOfOrNull { it.amountCents }
            val sincePrice = minPriceCents?.let { BigDecimal.valueOf(it).movePointLeft(2) }

            productEntity.toDomain(sincePrice = sincePrice)
        }
    }

    override suspend fun getById(id: String): Product? = coroutineScope {
        val productDeferred = async { productDao.getById(id) }
        val pricesDeferred = async { priceDao.getByProductId(productId = id) }

        val entity = productDeferred.await() ?: return@coroutineScope null
        val prices = pricesDeferred.await()

        val minPriceCents = prices.minOfOrNull { it.amountCents }
        val sincePrice = minPriceCents?.let { BigDecimal.valueOf(it).movePointLeft(2) }

        entity.toDomain(sincePrice = sincePrice)
    }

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

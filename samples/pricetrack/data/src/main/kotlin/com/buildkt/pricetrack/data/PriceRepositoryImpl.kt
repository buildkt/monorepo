package com.buildkt.pricetrack.data

import com.buildkt.pricetrack.data.local.price.PriceDao
import com.buildkt.pricetrack.data.local.supermarket.SupermarketDao
import com.buildkt.pricetrack.data.local.price.toEntity
import com.buildkt.pricetrack.domain.PriceWithSupermarket
import com.buildkt.pricetrack.domain.ProductPrice
import com.buildkt.pricetrack.domain.repository.PriceRepository
import java.util.UUID

class PriceRepositoryImpl(
    private val priceDao: PriceDao,
    private val supermarketDao: SupermarketDao,
) : PriceRepository {

    override suspend fun getPricesForProduct(productId: String): List<PriceWithSupermarket> {
        val supermarkets = supermarketDao.getAll().associateBy { it.id }
        return priceDao.getByProductId(productId).mapNotNull { priceEntity ->
            val supermarketEntity = supermarkets[priceEntity.supermarketId] ?: return@mapNotNull null
            PriceWithSupermarket(
                price = priceEntity.toDomain(),
                supermarket = supermarketEntity.toDomain(),
            )
        }
    }

    override suspend fun getById(id: String): ProductPrice? =
        priceDao.getById(id)?.toDomain()

    override suspend fun create(price: ProductPrice): ProductPrice {
        val withId = price.copy(id = UUID.randomUUID().toString())
        priceDao.insert(withId.toEntity())
        return withId
    }

    override suspend fun update(price: ProductPrice) {
        priceDao.insert(price.toEntity())
    }

    override suspend fun delete(id: String) {
        priceDao.deleteById(id)
    }
}

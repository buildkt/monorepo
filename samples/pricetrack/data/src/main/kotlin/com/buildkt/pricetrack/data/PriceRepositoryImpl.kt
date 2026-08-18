package com.buildkt.pricetrack.data

import com.buildkt.coroutines.IoDispatcher
import com.buildkt.pricetrack.data.local.PriceDao
import com.buildkt.pricetrack.data.local.SupermarketDao
import com.buildkt.pricetrack.data.local.toEntity
import com.buildkt.pricetrack.data.mapper.runDataCatching
import com.buildkt.pricetrack.domain.PriceWithSupermarket
import com.buildkt.pricetrack.domain.ProductPrice
import com.buildkt.pricetrack.domain.repository.PriceRepository
import java.util.UUID
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class PriceRepositoryImpl(
    private val priceDao: PriceDao,
    private val supermarketDao: SupermarketDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : PriceRepository {

    override suspend fun getPricesForProduct(productId: String): List<PriceWithSupermarket> = withContext(ioDispatcher) {
        runDataCatching {
            val supermarkets = supermarketDao.getAll().associateBy { it.id }
            priceDao.getByProductId(productId).mapNotNull { priceEntity ->
                val supermarketEntity = supermarkets[priceEntity.supermarketId] ?: return@mapNotNull null
                PriceWithSupermarket(
                    price = priceEntity.toDomain(),
                    supermarket = supermarketEntity.toDomain(),
                )
            }
        }
    }

    override suspend fun getById(id: String): ProductPrice? = withContext(ioDispatcher) {
        runDataCatching {
            priceDao.getById(id)?.toDomain()
        }
    }

    override suspend fun create(price: ProductPrice): ProductPrice = withContext(ioDispatcher) {
        runDataCatching {
            val withId = price.copy(id = UUID.randomUUID().toString())
            priceDao.insert(withId.toEntity())
            withId
        }
    }

    override suspend fun update(price: ProductPrice): Unit = withContext(ioDispatcher) {
        runDataCatching {
            priceDao.insert(price.toEntity())
        }
    }

    override suspend fun delete(id: String): Unit = withContext(ioDispatcher) {
        runDataCatching {
            priceDao.deleteById(id)
        }
    }
}

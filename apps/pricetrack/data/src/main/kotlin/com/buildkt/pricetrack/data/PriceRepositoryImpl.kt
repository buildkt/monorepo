package com.buildkt.pricetrack.data

import com.buildkt.coroutines.IoDispatcher
import com.buildkt.pricetrack.data.local.PriceDao
import com.buildkt.pricetrack.data.local.SupermarketDao
import com.buildkt.pricetrack.data.local.toEntity
import com.buildkt.pricetrack.data.mapper.runDataCatching
import com.buildkt.pricetrack.data.remote.PriceRemoteDataSource
import com.buildkt.pricetrack.data.remote.toEntity
import com.buildkt.pricetrack.domain.PriceWithSupermarket
import com.buildkt.pricetrack.domain.ProductPrice
import com.buildkt.pricetrack.domain.repository.PriceRepository
import java.util.UUID
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class PriceRepositoryImpl(
    private val priceDao: PriceDao,
    private val supermarketDao: SupermarketDao,
    private val remoteDataSource: PriceRemoteDataSource,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : PriceRepository {

    override suspend fun getPricesForProduct(productId: String): List<PriceWithSupermarket> = withContext(
        ioDispatcher
    ) {
        runDataCatching {
            try {
                val remotePrices = remoteDataSource.getPrices(productId)
                priceDao.insertAll(remotePrices.map { it.toEntity() })
            } catch (_: Exception) {
                // Ignore remote errors
            }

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
            try {
                remoteDataSource.getPrice(id)?.let {
                    priceDao.insert(it.toEntity())
                }
            } catch (_: Exception) {
                // Ignore remote errors
            }
            priceDao.getById(id)?.toDomain()
        }
    }

    override suspend fun create(price: ProductPrice): ProductPrice = withContext(ioDispatcher) {
        runDataCatching {
            val id = UUID.randomUUID().toString()
            val withId = price.copy(id = id)

            // Optimistic local insert
            priceDao.insert(withId.toEntity())

            try {
                val remoteDto = remoteDataSource.createPrice(
                    id = id,
                    productId = price.productId,
                    supermarketId = price.supermarketId,
                    amountCents = price.amountCents,
                    recordedAtMillis = price.recordedAtMillis,
                )
                priceDao.insert(remoteDto.toEntity())
                remoteDto.toEntity().toDomain()
            } catch (e: Exception) {
                throw e
            }
        }
    }

    override suspend fun update(price: ProductPrice): Unit = withContext(ioDispatcher) {
        runDataCatching {
            // Optimistic local update
            priceDao.insert(price.toEntity())

            remoteDataSource.updatePrice(
                id = price.id,
                amountCents = price.amountCents,
                recordedAtMillis = price.recordedAtMillis,
            )
        }
    }

    override suspend fun delete(id: String): Unit = withContext(ioDispatcher) {
        runDataCatching {
            remoteDataSource.deletePrice(id)
            priceDao.deleteById(id)
        }
    }
}

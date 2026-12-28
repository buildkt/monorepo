package com.buildkt.pricetrack.data

import com.buildkt.coroutines.IoDispatcher
import com.buildkt.pricetrack.data.local.PendingSyncState
import com.buildkt.pricetrack.data.local.PriceDao
import com.buildkt.pricetrack.data.local.SupermarketDao
import com.buildkt.pricetrack.data.local.toEntity
import com.buildkt.pricetrack.data.mapper.runDataCatching
import com.buildkt.pricetrack.data.remote.PriceRemoteDataSource
import com.buildkt.pricetrack.data.remote.toEntity
import com.buildkt.pricetrack.data.sync.SyncManager
import com.buildkt.pricetrack.domain.PriceWithSupermarket
import com.buildkt.pricetrack.domain.ProductPrice
import com.buildkt.pricetrack.domain.repository.PriceRepository
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class PriceRepositoryImpl @Inject constructor(
    private val priceDao: PriceDao,
    private val supermarketDao: SupermarketDao,
    private val remoteDataSource: PriceRemoteDataSource,
    private val syncManager: SyncManager,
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
            val id = if (price.id.isBlank()) UUID.randomUUID().toString() else price.id
            val withId = price.copy(id = id)

            val entity = withId.toEntity(
                updatedAtMillis = System.currentTimeMillis(),
                pendingSyncState = PendingSyncState.PENDING_CREATE,
                isDeleted = false,
            )
            priceDao.insert(entity)

            syncManager.requestSync()

            entity.toDomain()
        }
    }

    override suspend fun update(price: ProductPrice): Unit = withContext(ioDispatcher) {
        runDataCatching {
            val entity = price.toEntity(
                updatedAtMillis = System.currentTimeMillis(),
                pendingSyncState = PendingSyncState.PENDING_UPDATE,
                isDeleted = false,
            )
            priceDao.insert(entity)

            syncManager.requestSync()
        }
    }

    override suspend fun delete(id: String): Unit = withContext(ioDispatcher) {
        runDataCatching {
            priceDao.markDeleted(id, updatedAtMillis = System.currentTimeMillis())

            syncManager.requestSync()
        }
    }
}

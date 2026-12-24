package com.buildkt.pricetrack.data

import com.buildkt.coroutines.IoDispatcher
import com.buildkt.pricetrack.data.local.PendingSyncState
import com.buildkt.pricetrack.data.local.SupermarketDao
import com.buildkt.pricetrack.data.local.toEntity
import com.buildkt.pricetrack.data.mapper.runDataCatching
import com.buildkt.pricetrack.data.remote.SupermarketRemoteDataSource
import com.buildkt.pricetrack.data.remote.toEntity
import com.buildkt.pricetrack.data.sync.SyncManager
import com.buildkt.pricetrack.domain.Supermarket
import com.buildkt.pricetrack.domain.repository.SupermarketRepository
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class SupermarketRepositoryImpl @Inject constructor(
    private val supermarketDao: SupermarketDao,
    private val supermarketRemoteDataSource: SupermarketRemoteDataSource,
    private val syncManager: SyncManager,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : SupermarketRepository {

    override suspend fun getAll(): List<Supermarket> = withContext(ioDispatcher) {
        runDataCatching {
            try {
                val remoteSupermarkets = supermarketRemoteDataSource.getSupermarkets()
                supermarketDao.insertAll(remoteSupermarkets.map { it.toEntity() })
            } catch (_: Exception) {
                // Ignore remote errors if offline
            }

            supermarketDao.getAll().map { it.toDomain() }
        }
    }

    override suspend fun getById(id: String): Supermarket? = withContext(ioDispatcher) {
        runDataCatching {
            supermarketDao.getById(id)?.toDomain()
        }
    }

    override suspend fun create(supermarket: Supermarket): Supermarket = withContext(ioDispatcher) {
        runDataCatching {
            val id = if (supermarket.id.isBlank()) UUID.randomUUID().toString() else supermarket.id
            val withId = supermarket.copy(id = id)

            val entity = withId.toEntity(
                updatedAtMillis = System.currentTimeMillis(),
                pendingSyncState = PendingSyncState.PENDING_CREATE,
                isDeleted = false,
            )
            supermarketDao.insert(entity)

            syncManager.requestSync()

            entity.toDomain()
        }
    }

    override suspend fun update(supermarket: Supermarket): Unit = withContext(ioDispatcher) {
        runDataCatching {
            val entity = supermarket.toEntity(
                updatedAtMillis = System.currentTimeMillis(),
                pendingSyncState = PendingSyncState.PENDING_UPDATE,
                isDeleted = false,
            )
            supermarketDao.insert(entity)

            syncManager.requestSync()
        }
    }

    override suspend fun delete(id: String): Unit = withContext(ioDispatcher) {
        runDataCatching {
            supermarketDao.markDeleted(id, updatedAtMillis = System.currentTimeMillis())

            syncManager.requestSync()
        }
    }
}

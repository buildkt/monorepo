package com.buildkt.pricetrack.data

import com.buildkt.coroutines.IoDispatcher
import com.buildkt.pricetrack.data.local.PendingSyncState
import com.buildkt.pricetrack.data.local.SessionManager
import com.buildkt.pricetrack.data.local.SupermarketDao
import com.buildkt.pricetrack.data.local.editTime
import com.buildkt.pricetrack.data.local.toEntity
import com.buildkt.pricetrack.data.mapper.runDataCatching
import com.buildkt.pricetrack.data.sync.SyncManager
import com.buildkt.pricetrack.data.sync.SyncScheduler
import com.buildkt.pricetrack.domain.Supermarket
import com.buildkt.pricetrack.domain.repository.SupermarketRepository
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class SupermarketRepositoryImpl @Inject constructor(
    private val supermarketDao: SupermarketDao,
    private val sessionManager: SessionManager,
    private val syncManager: SyncManager,
    private val syncScheduler: SyncScheduler,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : SupermarketRepository {

    override suspend fun getAll(): List<Supermarket> = withContext(ioDispatcher) {
        runDataCatching {
            // None at all, not even the shared ones: the first sync hasn't finished yet
            supermarketDao.getAll()
                .ifEmpty {
                    syncManager.sync()
                    supermarketDao.getAll()
                }
                .map { it.toDomain() }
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
                userId = sessionManager.getSession()?.userId,
                updatedAtMillis = editTime(previous = null),
                pendingSyncState = PendingSyncState.PENDING_CREATE,
                isDeleted = false,
            )
            supermarketDao.upsert(entity)

            syncScheduler.requestSync()

            entity.toDomain()
        }
    }

    override suspend fun update(supermarket: Supermarket): Unit = withContext(ioDispatcher) {
        runDataCatching {
            val previous = supermarketDao.getByIdRaw(supermarket.id)
            val entity = supermarket.toEntity(
                userId = previous?.userId,
                updatedAtMillis = editTime(previous = previous?.updatedAtMillis),
                pendingSyncState = PendingSyncState.PENDING_UPDATE,
                isDeleted = false,
            )
            supermarketDao.upsert(entity)

            syncScheduler.requestSync()
        }
    }

    override suspend fun delete(id: String): Unit = withContext(ioDispatcher) {
        runDataCatching {
            supermarketDao.markDeleted(id)

            syncScheduler.requestSync()
        }
    }
}

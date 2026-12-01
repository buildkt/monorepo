package com.buildkt.pricetrack.data.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.buildkt.coroutines.IoDispatcher
import com.buildkt.pricetrack.data.local.PendingSyncState
import com.buildkt.pricetrack.data.local.PriceDao
import com.buildkt.pricetrack.data.local.ProductDao
import com.buildkt.pricetrack.data.local.SupermarketDao
import com.buildkt.pricetrack.data.remote.PriceRemoteDataSource
import com.buildkt.pricetrack.data.remote.ProductRemoteDataSource
import com.buildkt.pricetrack.data.remote.SupermarketRemoteDataSource
import com.buildkt.pricetrack.data.remote.toEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

@Singleton
open class SyncManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val productDao: ProductDao,
    private val priceDao: PriceDao,
    private val supermarketDao: SupermarketDao,
    private val productRemoteDataSource: ProductRemoteDataSource,
    private val priceRemoteDataSource: PriceRemoteDataSource,
    private val supermarketRemoteDataSource: SupermarketRemoteDataSource,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {

    open fun requestSync() {
        try {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                SYNC_WORK_NAME,
                ExistingWorkPolicy.KEEP,
                syncRequest,
            )
        } catch (_: Exception) {
            // Ignore if WorkManager is not initialized yet in unit test
        }
    }

    suspend fun sync(): Boolean = withContext(ioDispatcher) {
        try {
            pushPendingSupermarkets()
            pushPendingProducts()
            pushPendingPrices()

            pullRemoteData()
            true
        } catch (e: Exception) {
            false
        }
    }

    private suspend fun pushPendingSupermarkets() {
        val pending = supermarketDao.getPendingSyncSupermarkets()
        for (item in pending) {
            try {
                when (item.pendingSyncState) {
                    PendingSyncState.PENDING_CREATE -> {
                        val dto = supermarketRemoteDataSource.createSupermarket(
                            id = item.id,
                            name = item.name,
                            logoUri = item.logoUri,
                            mapsLink = item.mapsLink,
                        )
                        supermarketDao.insert(dto.toEntity().copy(pendingSyncState = PendingSyncState.SYNCED))
                    }
                    PendingSyncState.PENDING_UPDATE -> {
                        supermarketRemoteDataSource.updateSupermarket(
                            id = item.id,
                            name = item.name,
                            logoUri = item.logoUri,
                            mapsLink = item.mapsLink,
                        )
                        supermarketDao.insert(item.copy(pendingSyncState = PendingSyncState.SYNCED))
                    }
                    PendingSyncState.PENDING_DELETE -> {
                        supermarketRemoteDataSource.deleteSupermarket(item.id)
                        supermarketDao.deleteById(item.id)
                    }
                    PendingSyncState.SYNCED -> {}
                }
            } catch (_: Exception) {
                // Ignore per-item push failures, will retry on next sync
            }
        }
    }

    private suspend fun pushPendingProducts() {
        val pending = productDao.getPendingSyncProducts()
        for (item in pending) {
            try {
                when (item.pendingSyncState) {
                    PendingSyncState.PENDING_CREATE -> {
                        val dto = productRemoteDataSource.createProduct(
                            id = item.id,
                            name = item.name,
                            helperText = item.helperText,
                            barcode = item.barcode,
                            brand = item.brand,
                            imagePath = item.imagePath,
                        )
                        productDao.insert(dto.toEntity().copy(pendingSyncState = PendingSyncState.SYNCED))
                    }
                    PendingSyncState.PENDING_UPDATE -> {
                        productRemoteDataSource.updateProduct(
                            id = item.id,
                            name = item.name,
                            helperText = item.helperText,
                            barcode = item.barcode,
                            brand = item.brand,
                            imagePath = item.imagePath,
                        )
                        productDao.insert(item.copy(pendingSyncState = PendingSyncState.SYNCED))
                    }
                    PendingSyncState.PENDING_DELETE -> {
                        productRemoteDataSource.deleteProduct(item.id)
                        productDao.deleteById(item.id)
                    }
                    PendingSyncState.SYNCED -> {}
                }
            } catch (_: Exception) {
                // Ignore per-item push failures, will retry on next sync
            }
        }
    }

    private suspend fun pushPendingPrices() {
        val pending = priceDao.getPendingSyncPrices()
        for (item in pending) {
            try {
                when (item.pendingSyncState) {
                    PendingSyncState.PENDING_CREATE -> {
                        val dto = priceRemoteDataSource.createPrice(
                            id = item.id,
                            productId = item.productId,
                            supermarketId = item.supermarketId,
                            amountCents = item.amountCents,
                            recordedAtMillis = item.recordedAtMillis,
                        )
                        priceDao.insert(dto.toEntity().copy(pendingSyncState = PendingSyncState.SYNCED))
                    }
                    PendingSyncState.PENDING_UPDATE -> {
                        priceRemoteDataSource.updatePrice(
                            id = item.id,
                            amountCents = item.amountCents,
                            recordedAtMillis = item.recordedAtMillis,
                        )
                        priceDao.insert(item.copy(pendingSyncState = PendingSyncState.SYNCED))
                    }
                    PendingSyncState.PENDING_DELETE -> {
                        priceRemoteDataSource.deletePrice(item.id)
                        priceDao.deleteById(item.id)
                    }
                    PendingSyncState.SYNCED -> {}
                }
            } catch (_: Exception) {
                // Ignore per-item push failures, will retry on next sync
            }
        }
    }

    private suspend fun pullRemoteData() {
        // Pull supermarkets
        try {
            val remoteSupermarkets = supermarketRemoteDataSource.getSupermarkets()
            for (remoteDto in remoteSupermarkets) {
                val remoteEntity = remoteDto.toEntity()
                val localEntity = supermarketDao.getByIdRaw(remoteEntity.id)
                val resolved = ConflictResolver.resolveSupermarket(localEntity, remoteEntity)
                if (resolved != null) {
                    supermarketDao.insert(resolved)
                }
            }
        } catch (_: Exception) {}

        // Pull products
        try {
            val remoteProducts = productRemoteDataSource.getProducts(limit = 100, offset = 0)
            for (remoteDto in remoteProducts) {
                val remoteEntity = remoteDto.toEntity()
                val localEntity = productDao.getByIdRaw(remoteEntity.id)
                val resolved = ConflictResolver.resolveProduct(localEntity, remoteEntity)
                if (resolved != null) {
                    productDao.insert(resolved)
                }
            }
        } catch (_: Exception) {}
    }

    companion object {
        const val SYNC_WORK_NAME = "pricetrack_sync_work"
    }
}

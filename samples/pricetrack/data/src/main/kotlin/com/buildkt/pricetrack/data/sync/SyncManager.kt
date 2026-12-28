package com.buildkt.pricetrack.data.sync

import android.content.Context
import androidx.room.withTransaction
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.buildkt.coroutines.IoDispatcher
import com.buildkt.pricetrack.api.ApiRoutes.Sync
import com.buildkt.pricetrack.api.ErrorCodes
import com.buildkt.pricetrack.api.SyncChangesDto
import com.buildkt.pricetrack.api.SyncEntity
import com.buildkt.pricetrack.api.SyncOperationDto
import com.buildkt.pricetrack.api.SyncOutcome
import com.buildkt.pricetrack.api.SyncResultDto
import com.buildkt.pricetrack.data.local.PendingImages
import com.buildkt.pricetrack.data.local.PendingSyncState
import com.buildkt.pricetrack.data.local.PriceEntity
import com.buildkt.pricetrack.data.local.PriceTrackDatabase
import com.buildkt.pricetrack.data.local.ProductEntity
import com.buildkt.pricetrack.data.local.SessionManager
import com.buildkt.pricetrack.data.local.SyncStateEntity
import com.buildkt.pricetrack.data.remote.ProductRemoteDataSource
import com.buildkt.pricetrack.data.remote.SyncCursorExpiredException
import com.buildkt.pricetrack.data.remote.SyncRemoteDataSource
import com.buildkt.pricetrack.data.remote.toEntity
import com.buildkt.pricetrack.data.remote.toSyncOperation
import dagger.hilt.android.qualifiers.ApplicationContext
import io.ktor.client.plugins.ClientRequestException
import io.ktor.http.HttpStatusCode
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Keeps Room and the server the same: sends the images and edits made on this device, then pulls what changed elsewhere
 * since the last time. The last edit wins ([ConflictResolver] here, the same rule on the server). Every step can be
 * repeated, so a sync that was interrupted just runs again.
 */
@Singleton
class SyncManager @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val database: PriceTrackDatabase,
    private val remoteDataSource: SyncRemoteDataSource,
    private val productRemoteDataSource: ProductRemoteDataSource,
    private val pendingImages: PendingImages,
    private val sessionManager: SessionManager,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {
    private val mutex = Mutex()
    private val products = database.productDao()
    private val supermarkets = database.supermarketDao()
    private val prices = database.priceDao()
    private val syncState = database.syncStateDao()

    /** Syncs in the background as soon as there's a network. */
    fun requestSync() {
        try {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(constraints)
                .build()

            // REPLACE, not KEEP: a running sync that already sent its edits wouldn't send the one just made
            WorkManager.getInstance(context).enqueueUniqueWork(
                SYNC_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                syncRequest,
            )
        } catch (_: IllegalStateException) {
            // WorkManager isn't initialized in unit tests
        }
    }

    /** [syncNow] for background work: whether it succeeded, so it can be retried later. */
    suspend fun sync(): Boolean = try {
        syncNow()
        true
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        false
    }

    /** Syncs now and fails if it can't. Does nothing if nobody is signed in. */
    suspend fun syncNow(): Unit = withContext(ioDispatcher) {
        mutex.withLock {
            val userId = sessionManager.getSession()?.userId ?: return@withLock
            try {
                val failedUpload = uploadImages(userId)
                push(userId)
                pull(userId)
                pendingImages.deleteUnused(used = products.getPendingImages().toSet())
                // Only now, so an image that doesn't get through holds up nothing but its product
                failedUpload?.let { throw it }
            } catch (_: SessionChangedException) {
                // The answer was for a user who's no longer signed in
            }
        }
    }

    /** Uploads the images picked on this device. Returns why one failed, if trying again later can help. */
    private suspend fun uploadImages(userId: String): Exception? {
        var failure: Exception? = null
        products.getWithPendingImage().forEach { product ->
            val image = product.pendingImage ?: return@forEach
            try {
                val imagePath = upload(product, image)
                writeFor(userId) { products.setUploadedImage(product.id, image, imagePath) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: SessionChangedException) {
                throw e
            } catch (e: Exception) {
                failure = e
            }
        }
        return failure
    }

    /** The path of [product]'s image on the server: the new one's or, if the server refuses that, the old one's. */
    private suspend fun upload(product: ProductEntity, image: String): String? {
        val bytes = pendingImages.read(image) ?: return product.imagePath
        return try {
            productRemoteDataSource.uploadProductImage(product.id, bytes, pendingImages.contentType(image))
        } catch (e: ClientRequestException) {
            if (e.response.status !in REFUSED_IMAGE) throw e
            product.imagePath
        }
    }

    private suspend fun push(userId: String) {
        pendingOperations().chunked(Sync.MAX_OPERATIONS).forEach { operations ->
            val results = remoteDataSource.push(operations)
            writeFor(userId) {
                operations.zip(results).forEach { (operation, result) -> applyResult(operation, result) }
            }
        }
    }

    /**
     * Parents before the prices that refer to them; for deletes, the other way around. A product whose image still has
     * to be uploaded waits for it.
     */
    private suspend fun pendingOperations(): List<SyncOperationDto> {
        val operations = supermarkets.getPendingSyncSupermarkets().map { it.toSyncOperation() } +
            products.getPendingSyncProducts().filter { it.isDeleted || it.pendingImage == null }
                .map { it.toSyncOperation() } +
            prices.getPendingSyncPrices().map { it.toSyncOperation() }
        val (deletes, writes) = operations.partition { it.isDelete }
        return writes + deletes.asReversed()
    }

    /** Takes over what the server holds after the operation, unless the row was edited again since it was sent. */
    private suspend fun applyResult(operation: SyncOperationDto, result: SyncResultDto) {
        // The server couldn't make sense of the edit. Keep it: a later app version may send it right
        if (result.outcome == SyncOutcome.REJECTED && result.errorCode !in FINAL_REJECTIONS) return

        val id = operation.id
        when (operation.entity) {
            SyncEntity.PRODUCT -> {
                if (products.getByIdRaw(id)?.updatedAtMillis != operation.updatedAtMillis) return
                result.product?.let { products.upsert(it.toEntity()) } ?: products.deleteById(id)
            }
            SyncEntity.SUPERMARKET -> {
                if (supermarkets.getByIdRaw(id)?.updatedAtMillis != operation.updatedAtMillis) return
                result.supermarket?.let { supermarkets.upsert(it.toEntity()) } ?: supermarkets.deleteById(id)
            }
            SyncEntity.PRICE -> {
                val local = prices.getByIdRaw(id)
                if (local == null || local.updatedAtMillis != operation.updatedAtMillis) return
                val remote = result.price?.toEntity()
                when {
                    // If its product or supermarket is missing here, the pull brings them all
                    remote != null -> if (hasParents(remote)) prices.upsert(remote)
                    // Refused only because its product or supermarket hasn't reached the server yet
                    result.outcome == SyncOutcome.REJECTED && hasPendingParent(local) -> Unit
                    else -> prices.deleteById(id)
                }
            }
        }
    }

    private suspend fun hasPendingParent(price: PriceEntity): Boolean {
        val states = listOf(
            products.getByIdRaw(price.productId)?.pendingSyncState,
            supermarkets.getByIdRaw(price.supermarketId)?.pendingSyncState,
        )
        return states.any { it != null && it != PendingSyncState.SYNCED }
    }

    private suspend fun hasParents(price: PriceEntity): Boolean =
        products.getByIdRaw(price.productId) != null && supermarkets.getByIdRaw(price.supermarketId) != null

    private suspend fun pull(userId: String) {
        var cursor = syncState.getCursor()
        do {
            val page = try {
                remoteDataSource.changes(cursor)
            } catch (e: SyncCursorExpiredException) {
                if (cursor == null) throw e
                cursor = null
                remoteDataSource.changes(cursor = null)
            }
            val startsOver = cursor == null
            // The changes and the cursor together, so an interrupted pull continues after the last page it stored
            writeFor(userId) {
                if (startsOver) deleteSynced()
                applyChanges(page)
                syncState.save(SyncStateEntity(cursor = page.nextCursor))
            }
            cursor = page.nextCursor
        } while (page.hasMore)
    }

    /** Everything is coming again, except what was deleted while this device wasn't looking. */
    private suspend fun deleteSynced() {
        prices.deleteAllSynced()
        products.deleteAllSyncedWithoutPrices()
        supermarkets.deleteAllSyncedWithoutPrices()
    }

    private suspend fun applyChanges(changes: SyncChangesDto) {
        changes.supermarkets.map { it.toEntity() }.forEach { remote ->
            supermarkets.upsert(ConflictResolver.resolveSupermarket(supermarkets.getByIdRaw(remote.id), remote))
        }
        changes.products.map { it.toEntity() }.forEach { remote ->
            products.upsert(ConflictResolver.resolveProduct(products.getByIdRaw(remote.id), remote))
        }
        changes.prices.map { it.toEntity() }.forEach { remote ->
            // The server sends a price's product and supermarket along, unless they were deleted
            if (hasParents(remote)) {
                prices.upsert(ConflictResolver.resolvePrice(prices.getByIdRaw(remote.id), remote))
            }
        }
        // Rows with edits that haven't been sent stay: the next push settles them
        prices.deleteSynced(changes.deletedPriceIds)
        products.deleteSynced(changes.deletedProductIds)
        supermarkets.deleteSynced(changes.deletedSupermarketIds)
    }

    /** Runs [block] in a transaction, unless [userId] signed out while the request ran. */
    private suspend fun writeFor(userId: String, block: suspend () -> Unit) = database.withTransaction {
        // Inside the transaction: signing out ends the session first and then clears the tables, which waits for this
        if (sessionManager.getSession()?.userId != userId) throw SessionChangedException()
        block()
    }

    private class SessionChangedException : Exception()

    companion object {
        const val SYNC_WORK_NAME = "pricetrack_sync_work"

        /** Trying again can't help: too large, not an image the server takes, or a product that isn't this user's. */
        private val REFUSED_IMAGE = setOf(
            HttpStatusCode.BadRequest,
            HttpStatusCode.Forbidden,
            HttpStatusCode.PayloadTooLarge,
            HttpStatusCode.UnsupportedMediaType,
        )

        /** Trying again can't help: the row isn't this user's to change, or what it refers to is gone. */
        private val FINAL_REJECTIONS = setOf(
            ErrorCodes.FORBIDDEN,
            ErrorCodes.NOT_FOUND,
            ErrorCodes.UNKNOWN_PRODUCT,
            ErrorCodes.UNKNOWN_SUPERMARKET,
        )
    }
}

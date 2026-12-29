package com.buildkt.pricetrack.data

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.buildkt.coroutines.IoDispatcher
import com.buildkt.pricetrack.data.local.PendingImages
import com.buildkt.pricetrack.data.local.PendingSyncState
import com.buildkt.pricetrack.data.local.PriceDao
import com.buildkt.pricetrack.data.local.ProductDao
import com.buildkt.pricetrack.data.local.ProductEntity
import com.buildkt.pricetrack.data.local.editTime
import com.buildkt.pricetrack.data.local.toEntity
import com.buildkt.pricetrack.data.mapper.runDataCatching
import com.buildkt.pricetrack.data.remote.ApiEndpoint
import com.buildkt.pricetrack.data.remote.OpenFoodFactsRemoteDataSource
import com.buildkt.pricetrack.data.sync.ProductSyncMediator
import com.buildkt.pricetrack.data.sync.SyncManager
import com.buildkt.pricetrack.data.sync.SyncScheduler
import com.buildkt.pricetrack.domain.Product
import com.buildkt.pricetrack.domain.ProductInfo
import com.buildkt.pricetrack.domain.repository.ProductRepository
import java.math.BigDecimal
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class ProductRepositoryImpl @Inject constructor(
    private val productDao: ProductDao,
    private val priceDao: PriceDao,
    private val pendingImages: PendingImages,
    private val openFoodFactsRemoteDataSource: OpenFoodFactsRemoteDataSource,
    private val syncManager: SyncManager,
    private val syncScheduler: SyncScheduler,
    private val apiEndpoint: ApiEndpoint,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : ProductRepository {

    private val deletedProductCache = mutableMapOf<String, ProductEntity>()

    @OptIn(ExperimentalPagingApi::class)
    override fun getPagedAll(query: String?, brand: String?): Flow<PagingData<Product>> = Pager(
        config = PagingConfig(
            pageSize = 20,
            enablePlaceholders = false
        ),
        remoteMediator = ProductSyncMediator(
            syncManager = syncManager,
            syncOnStart = query.isNullOrBlank() && brand.isNullOrBlank(),
        ),
        pagingSourceFactory = {
            when {
                !query.isNullOrBlank() && !brand.isNullOrBlank() -> productDao.searchPagedAllWithMinPriceAndBrand(
                    query = "*$query*",
                    brand
                )
                !query.isNullOrBlank() -> productDao.searchPagedAllWithMinPrice(query = "*$query*")
                !brand.isNullOrBlank() -> productDao.getPagedAllWithMinPriceAndBrand(brand)
                else -> productDao.getPagedAllWithMinPrice()
            }
        }
    ).flow.map { pagingData -> pagingData.map { it.toDomain(imageUrl = imageUrl(it.pendingImage, it.imagePath)) } }

    override suspend fun getBrands(): List<String> = withContext(ioDispatcher) {
        runDataCatching { productDao.getBrands() }
    }

    override suspend fun getProductById(id: String): Product? = withContext(ioDispatcher) {
        runDataCatching {
            coroutineScope {
                val productDeferred = async { productDao.getById(id) }
                val pricesDeferred = async { priceDao.getByProductId(productId = id) }

                val entity = productDeferred.await() ?: return@coroutineScope null
                val prices = pricesDeferred.await()

                val minPriceCents = prices.minOfOrNull { it.amountCents }
                val sincePrice = minPriceCents?.let { BigDecimal.valueOf(it).movePointLeft(2) }

                entity.toDomain(
                    sincePrice = sincePrice,
                    imageUrl = imageUrl(entity.pendingImage, entity.imagePath)
                )
            }
        }
    }

    override suspend fun getProductInfoByBarcode(barcode: String): ProductInfo? = withContext(ioDispatcher) {
        runDataCatching {
            openFoodFactsRemoteDataSource.getProductInfo(barcode)?.let {
                ProductInfo(
                    barcode = barcode,
                    name = it.productName,
                    brand = it.brands,
                    imageUrl = it.imageFrontUrl ?: it.imageUrl
                )
            }
        }
    }

    override suspend fun create(
        name: String,
        helperText: String?,
        barcode: String?,
        brand: String?,
        imageBytes: ByteArray?,
        contentType: String?
    ): Product = withContext(ioDispatcher) {
        runDataCatching {
            val entity = ProductEntity(
                id = UUID.randomUUID().toString(),
                name = name,
                helperText = helperText,
                barcode = barcode,
                brand = brand,
                updatedAtMillis = editTime(previous = null),
                pendingSyncState = PendingSyncState.PENDING_CREATE,
                isDeleted = false,
                pendingImage = imageBytes?.let { pendingImages.save(it, contentType) },
            )
            productDao.upsert(entity)

            syncScheduler.requestSync()

            entity.toDomain(imageUrl = imageUrl(entity.pendingImage, entity.imagePath))
        }
    }

    override suspend fun update(
        product: Product,
        imageBytes: ByteArray?,
        contentType: String?
    ): Unit = withContext(ioDispatcher) {
        runDataCatching {
            val newImage = imageBytes?.let { pendingImages.save(it, contentType) }
            productDao.edit(product.id) { current ->
                product.toEntity(
                    updatedAtMillis = editTime(previous = current?.updatedAtMillis),
                    pendingSyncState = PendingSyncState.PENDING_UPDATE,
                    isDeleted = false,
                ).copy(
                    imagePath = current?.imagePath ?: product.imagePath,
                    pendingImage = newImage ?: current?.pendingImage,
                )
            }

            syncScheduler.requestSync()
        }
    }

    override suspend fun delete(id: String): Unit = withContext(ioDispatcher) {
        runDataCatching {
            productDao.getById(id)?.let { deletedProductCache[id] = it }
            productDao.markDeleted(id)

            syncScheduler.requestSync()
        }
    }

    override suspend fun restore(productId: String): Product? = withContext(ioDispatcher) {
        runDataCatching {
            val deleted = deletedProductCache[productId]
            if (deleted != null) {
                val entity = deleted.copy(
                    updatedAtMillis = editTime(previous = productDao.getByIdRaw(productId)?.updatedAtMillis),
                    pendingSyncState = PendingSyncState.PENDING_CREATE,
                    isDeleted = false,
                )
                productDao.upsert(entity)
                deletedProductCache.remove(productId)

                syncScheduler.requestSync()
                entity.toDomain(imageUrl = imageUrl(entity.pendingImage, entity.imagePath))
            } else {
                null
            }
        }
    }

    /** The image picked on this device until it's uploaded, then the server's. */
    private fun imageUrl(pendingImage: String?, imagePath: String?): String? =
        pendingImage?.let(pendingImages::url) ?: imagePath?.let(apiEndpoint::imageUrl)
}

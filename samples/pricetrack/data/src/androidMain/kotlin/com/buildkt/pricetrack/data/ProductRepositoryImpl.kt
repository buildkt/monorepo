package com.buildkt.pricetrack.data

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.buildkt.coroutines.IoDispatcher
import com.buildkt.pricetrack.data.local.PendingSyncState
import com.buildkt.pricetrack.data.local.PriceDao
import com.buildkt.pricetrack.data.local.PriceTrackDatabase
import com.buildkt.pricetrack.data.local.ProductDao
import com.buildkt.pricetrack.data.local.ProductEntity
import com.buildkt.pricetrack.data.local.toEntity
import com.buildkt.pricetrack.data.mapper.runDataCatching
import com.buildkt.pricetrack.data.remote.OpenFoodFactsRemoteDataSource
import com.buildkt.pricetrack.data.remote.ProductRemoteDataSource
import com.buildkt.pricetrack.data.remote.ProductRemoteMediator
import com.buildkt.pricetrack.data.remote.toEntity
import com.buildkt.pricetrack.data.sync.SyncManager
import com.buildkt.pricetrack.domain.Product
import com.buildkt.pricetrack.domain.ProductInfo
import com.buildkt.pricetrack.domain.repository.ProductRepository
import io.ktor.http.ContentType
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
    private val database: PriceTrackDatabase,
    private val productDao: ProductDao,
    private val priceDao: PriceDao,
    private val remoteDataSource: ProductRemoteDataSource,
    private val openFoodFactsRemoteDataSource: OpenFoodFactsRemoteDataSource,
    private val syncManager: SyncManager,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : ProductRepository {

    private val deletedProductCache = mutableMapOf<String, Product>()

    @OptIn(ExperimentalPagingApi::class)
    override fun getPagedAll(query: String?, brand: String?): Flow<PagingData<Product>> = Pager(
        config = PagingConfig(
            pageSize = 20,
            enablePlaceholders = false
        ),
        remoteMediator = ProductRemoteMediator(
            database = database,
            remoteDataSource = remoteDataSource,
            query = query,
            brand = brand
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
    ).flow.map { pagingData -> pagingData.map { it.toDomain(imageUrl = buildImageUrl(it.imagePath)) } }

    override suspend fun getBrands(): List<String> = withContext(ioDispatcher) {
        runDataCatching { productDao.getBrands() }
    }

    override suspend fun getProductById(id: String): Product? = withContext(ioDispatcher) {
        runDataCatching {
            try {
                remoteDataSource.getProduct(id)?.let {
                    productDao.insert(it.toEntity())
                }
            } catch (_: Exception) {
                // Return from local DB when offline
            }

            coroutineScope {
                val productDeferred = async { productDao.getById(id) }
                val pricesDeferred = async { priceDao.getByProductId(productId = id) }

                val entity = productDeferred.await() ?: return@coroutineScope null
                val prices = pricesDeferred.await()

                val minPriceCents = prices.minOfOrNull { it.amountCents }
                val sincePrice = minPriceCents?.let { BigDecimal.valueOf(it).movePointLeft(2) }

                entity.toDomain(
                    sincePrice = sincePrice,
                    imageUrl = buildImageUrl(entity.imagePath)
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
            val id = UUID.randomUUID().toString()

            var imagePath: String? = null
            if (imageBytes != null) {
                try {
                    val path = "products/$id.jpg"
                    val ktContentType = contentType?.let { ContentType.parse(it) } ?: ContentType.Image.JPEG
                    imagePath = remoteDataSource.uploadProductImage(path, imageBytes, ktContentType)
                } catch (_: Exception) {
                    // Offline upload fallback
                }
            }

            val now = System.currentTimeMillis()
            val entity = ProductEntity(
                id = id,
                name = name,
                helperText = helperText,
                barcode = barcode,
                brand = brand,
                imagePath = imagePath,
                updatedAtMillis = now,
                pendingSyncState = PendingSyncState.PENDING_CREATE,
                isDeleted = false,
            )
            productDao.insert(entity)

            syncManager.requestSync()

            entity.toDomain(imageUrl = buildImageUrl(imagePath))
        }
    }

    override suspend fun update(
        product: Product,
        imageBytes: ByteArray?,
        contentType: String?
    ): Unit = withContext(ioDispatcher) {
        runDataCatching {
            var updatedProduct = product
            if (imageBytes != null) {
                try {
                    val path = "products/${product.id}.jpg"
                    val ktContentType = contentType?.let { ContentType.parse(it) } ?: ContentType.Image.JPEG
                    val imagePath = remoteDataSource.uploadProductImage(path, imageBytes, ktContentType)
                    updatedProduct = product.copy(imagePath = imagePath)
                } catch (_: Exception) {
                    // Offline upload fallback
                }
            }

            val entity = updatedProduct.toEntity(
                updatedAtMillis = System.currentTimeMillis(),
                pendingSyncState = PendingSyncState.PENDING_UPDATE,
                isDeleted = false,
            )
            productDao.insert(entity)

            syncManager.requestSync()
        }
    }

    override suspend fun delete(id: String): Unit = withContext(ioDispatcher) {
        runDataCatching {
            val product = getProductById(id)
            if (product != null) {
                deletedProductCache[id] = product
            }
            productDao.markDeleted(id, updatedAtMillis = System.currentTimeMillis())

            syncManager.requestSync()
        }
    }

    override suspend fun restore(productId: String): Product? = withContext(ioDispatcher) {
        runDataCatching {
            val product = deletedProductCache[productId]
            if (product != null) {
                val entity = product.toEntity(
                    updatedAtMillis = System.currentTimeMillis(),
                    pendingSyncState = PendingSyncState.PENDING_CREATE,
                    isDeleted = false,
                )
                productDao.insert(entity)
                deletedProductCache.remove(productId)

                syncManager.requestSync()
                entity.toDomain(imageUrl = buildImageUrl(entity.imagePath))
            } else {
                null
            }
        }
    }

    private fun buildImageUrl(imagePath: String?): String? =
        imagePath?.let { "${SUPABASE_URL.removeSuffix("/")}/storage/v1/object/public/product-images/$it" }

    companion object {
        private const val SUPABASE_URL = "https://tohdrpumaltxjftpyhef.supabase.co/"
    }
}

package com.buildkt.pricetrack.data

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.buildkt.coroutines.IoDispatcher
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
import com.buildkt.pricetrack.domain.Product
import com.buildkt.pricetrack.domain.ProductInfo
import com.buildkt.pricetrack.domain.repository.ProductRepository
import io.ktor.http.ContentType
import java.math.BigDecimal
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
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
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : ProductRepository {

    private val _deletedProductCache = mutableMapOf<String, Product>()

    @OptIn(ExperimentalPagingApi::class)
    override fun getPagedAll(): Flow<PagingData<Product>> = Pager(
        config = PagingConfig(
            pageSize = 20,
            enablePlaceholders = false
        ),
        remoteMediator = ProductRemoteMediator(
            database = database,
            remoteDataSource = remoteDataSource
        ),
        pagingSourceFactory = { productDao.getPagedAllWithMinPrice() }
    ).flow.map { pagingData -> pagingData.map { it.toDomain(imageUrl = buildImageUrl(it.imagePath)) } }

    override suspend fun getAll(): List<Product> = withContext(ioDispatcher) {
        runDataCatching {
            try {
                val remoteProducts = remoteDataSource.getProducts(offset = 0, limit = 100)
                productDao.insertAll(remoteProducts.map { it.toEntity() })
            } catch (_: Exception) {
                // Log error or handle as needed, but continue to return cached data
            }

            val productEntities = productDao.getAll()
            coroutineScope {
                val deferredPrices = productEntities.map { productEntity ->
                    async { priceDao.getByProductId(productId = productEntity.id) }
                }
                val pricesPerProduct = deferredPrices.awaitAll()

                productEntities.zip(other = pricesPerProduct).map { (productEntity, prices) ->
                    val minPriceCents = prices.minOfOrNull { it.amountCents }
                    val sincePrice = minPriceCents?.let { BigDecimal.valueOf(it).movePointLeft(2) }

                    productEntity.toDomain(
                        sincePrice = sincePrice,
                        imageUrl = buildImageUrl(productEntity.imagePath)
                    )
                }
            }
        }
    }

    override suspend fun getProductById(id: String): Product? = withContext(ioDispatcher) {
        runDataCatching {
            try {
                remoteDataSource.getProduct(id)?.let {
                    productDao.insert(it.toEntity())
                }
            } catch (e: Exception) {
                // Handle error, but try to return from local DB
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
                val path = "products/$id.jpg"
                val ktContentType = contentType?.let { ContentType.parse(it) } ?: ContentType.Image.JPEG
                imagePath = remoteDataSource.uploadProductImage(path, imageBytes, ktContentType)
            }

            // Insert locally first (optimistic)
            productDao.insert(
                product = ProductEntity(
                    id = id,
                    name = name,
                    helperText = helperText,
                    barcode = barcode,
                    brand = brand,
                    imagePath = imagePath,
                )
            )

            try {
                val remoteDto = remoteDataSource.createProduct(
                    id = id,
                    name = name,
                    helperText = helperText,
                    barcode = barcode,
                    brand = brand,
                    imagePath = imagePath
                )
                productDao.insert(remoteDto.toEntity())
            } catch (e: Exception) {
                throw e
            }

            getProductById(id)!!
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
                val path = "products/${product.id}.jpg"
                val ktContentType = contentType?.let { ContentType.parse(it) } ?: ContentType.Image.JPEG
                val imagePath = remoteDataSource.uploadProductImage(path, imageBytes, ktContentType)
                updatedProduct = product.copy(imagePath = imagePath)
            }

            // Optimistic local update
            productDao.insert(updatedProduct.toEntity())

            remoteDataSource.updateProduct(
                id = updatedProduct.id,
                name = updatedProduct.name,
                helperText = updatedProduct.helperText,
                barcode = updatedProduct.barcode,
                brand = updatedProduct.brand,
                imagePath = updatedProduct.imagePath
            )
        }
    }

    override suspend fun delete(id: String): Unit = withContext(ioDispatcher) {
        runDataCatching {
            val product = getProductById(id) ?: return@runDataCatching

            remoteDataSource.deleteProduct(id)
            productDao.deleteById(id)
            _deletedProductCache[id] = product
        }
    }

    override suspend fun restore(productId: String): Product? = withContext(ioDispatcher) {
        runDataCatching {
            val product = _deletedProductCache[productId]

            when (product != null) {
                true -> {
                    productDao.insert(product = product.toEntity())
                    try {
                        remoteDataSource.createProduct(product.id, product.name, product.helperText, product.imagePath)
                        _deletedProductCache.remove(key = productId)
                        product
                    } catch (e: Exception) {
                        throw e
                    }
                }

                else -> null
            }
        }
    }

    private fun buildImageUrl(imagePath: String?): String? =
        imagePath?.let { "${SUPABASE_URL.removeSuffix("/")}/storage/v1/object/public/product-images/$it" }

    companion object {
        private const val SUPABASE_URL = "https://tohdrpumaltxjftpyhef.supabase.co/"
    }
}

package com.buildkt.feature.product.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.buildkt.feature.product.data.remote.FakeProductApiService
import com.buildkt.feature.product.data.remote.ProductApiService
import com.buildkt.feature.product.data.remote.ProductPagingSource
import com.buildkt.feature.product.data.remote.toDomain
import com.buildkt.feature.product.domain.Product
import com.buildkt.feature.product.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import javax.inject.Inject

class ProductRepositoryImpl
    @Inject
    constructor(
        private val apiService: ProductApiService = FakeProductApiService(),
    ) : ProductRepository {
        override fun getProducts(): Flow<PagingData<Product>> =
            Pager(
                config = PagingConfig(pageSize = 20),
                pagingSourceFactory = { ProductPagingSource(apiService) },
            ).flow

        override suspend fun getProduct(productId: Long): Product =
            apiService
                .getProductsFlow()
                .value
                .find { it.id == productId }
                ?.toDomain()
                ?: throw NoSuchElementException("Product with ID $productId not found.")

        override suspend fun addProduct(
            name: String,
            description: String,
            price: BigDecimal,
        ): Product = apiService.addProduct(name, description, price).toDomain()

        override suspend fun updateProduct(product: Product) {
            val dto =
                apiService.getProductsFlow().value.find { it.id == product.id }
                    ?: throw NoSuchElementException("Product with ID ${product.id} not found for update.")

            val updatedDto =
                dto.copy(
                    name = product.name,
                    description = product.description,
                    price = product.price.toDouble(),
                )
            apiService.updateProduct(updatedDto)
        }

        override suspend fun deleteProduct(productId: Long) {
            val success = apiService.deleteProduct(productId)
            if (!success) {
                throw NoSuchElementException("Product with ID $productId not found for deletion.")
            }
        }
    }

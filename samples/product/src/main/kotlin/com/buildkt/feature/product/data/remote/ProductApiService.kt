package com.buildkt.feature.product.data.remote

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import java.math.BigDecimal
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

interface ProductApiService {
    fun getProductsFlow(): MutableStateFlow<List<ProductDto>>

    suspend fun getProducts(
        page: Int,
        limit: Int,
    ): List<ProductDto>

    suspend fun addProduct(
        name: String,
        description: String,
        price: BigDecimal,
    ): ProductDto

    suspend fun updateProduct(product: ProductDto)

    suspend fun deleteProduct(productId: Long): Boolean
}

@Singleton
class FakeProductApiService
    @Inject
    constructor() : ProductApiService {
        private val products =
            MutableStateFlow(
                (1..50).map {
                    ProductDto(
                        id = it.toLong(),
                        name = "Product $it",
                        description = "This is a detailed description for product number $it.",
                        price = (10.0 + it * 1.5),
                        imageUrl = "https://picsum.photos/id/$it/200/200",
                    )
                },
            )

        override fun getProductsFlow(): MutableStateFlow<List<ProductDto>> = products

        override suspend fun getProducts(
            page: Int,
            limit: Int,
        ): List<ProductDto> {
            delay(1500) // Simulate network latency
            val startIndex = (page - 1) * limit
            val endIndex = (startIndex + limit).coerceAtMost(products.value.size)
            return if (startIndex < products.value.size) {
                products.value.subList(startIndex, endIndex)
            } else {
                emptyList()
            }
        }

        override suspend fun addProduct(
            name: String,
            description: String,
            price: BigDecimal,
        ): ProductDto {
            delay(1000)
            val newProduct =
                ProductDto(
                    id = Random.nextLong(1000, 2000),
                    name = name,
                    description = description,
                    price = price.toDouble(),
                    imageUrl = "https://picsum.photos/id/${Random.nextInt(100, 200)}/200/200",
                )
            products.update { it + newProduct }
            return newProduct
        }

        override suspend fun updateProduct(product: ProductDto) {
            delay(1000)
            products.update { products ->
                products.map { if (it.id == product.id) product else it }
            }
        }

        override suspend fun deleteProduct(productId: Long): Boolean {
            delay(1000)
            val initialSize = products.value.size
            products.update { products -> products.filterNot { it.id == productId } }
            return products.value.size < initialSize
        }
    }

package com.buildkt.playground.data

import androidx.paging.PagingData
import com.buildkt.feature.product.domain.Product
import com.buildkt.feature.product.domain.repository.ProductRepository
import java.math.BigDecimal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeProductRepository : ProductRepository {

    private val products = mutableListOf(
        Product(1, "Laptop", "High-performance laptop", BigDecimal("999.99"), "https://picsum.photos/200"),
        Product(2, "Headphones", "Wireless noise-canceling", BigDecimal("299.99"), "https://picsum.photos/201"),
        Product(3, "Keyboard", "Mechanical RGB keyboard", BigDecimal("149.99"), "https://picsum.photos/202"),
    )
    private var nextId = 4L

    override fun getProducts(): Flow<PagingData<Product>> =
        flowOf(PagingData.from(products))

    override suspend fun getProduct(productId: Long): Product =
        products.first { it.id == productId }

    override suspend fun addProduct(
        name: String,
        description: String,
        price: BigDecimal,
    ): Product {
        val product = Product(nextId++, name, description, price, "https://picsum.photos/200")
        products.add(product)
        return product
    }

    override suspend fun updateProduct(product: Product) {
        val index = products.indexOfFirst { it.id == product.id }
        if (index >= 0) products[index] = product
    }

    override suspend fun deleteProduct(productId: Long) {
        products.removeAll { it.id == productId }
    }
}

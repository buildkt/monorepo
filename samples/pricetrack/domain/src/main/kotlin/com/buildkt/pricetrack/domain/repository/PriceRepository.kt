package com.buildkt.pricetrack.domain.repository

import com.buildkt.pricetrack.domain.PriceWithSupermarket
import com.buildkt.pricetrack.domain.ProductPrice

interface PriceRepository {

    suspend fun getPricesForProduct(productId: String): List<PriceWithSupermarket>

    suspend fun getById(id: String): ProductPrice?

    suspend fun create(price: ProductPrice): ProductPrice

    suspend fun update(price: ProductPrice)

    suspend fun delete(id: String)
}

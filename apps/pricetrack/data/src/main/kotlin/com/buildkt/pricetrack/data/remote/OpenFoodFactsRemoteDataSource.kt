package com.buildkt.pricetrack.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import javax.inject.Inject

interface OpenFoodFactsRemoteDataSource {
    suspend fun getProductInfo(barcode: String): OpenFoodFactsProduct?
}

class KtorOpenFoodFactsRemoteDataSource @Inject constructor(
    private val httpClient: HttpClient,
) : OpenFoodFactsRemoteDataSource {

    override suspend fun getProductInfo(barcode: String): OpenFoodFactsProduct? {
        return httpClient
            .get("https://world.openfoodfacts.org/api/v2/product/$barcode")
            .body<OpenFoodFactsResponse>()
            .product
    }
}

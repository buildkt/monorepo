package com.buildkt.pricetrack.data.remote

import com.buildkt.pricetrack.api.ApiRoutes.Prices
import com.buildkt.pricetrack.api.PriceDto
import com.buildkt.pricetrack.api.PriceUpsertDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.HttpStatusCode
import javax.inject.Inject

interface PriceRemoteDataSource {
    /** The signed-in user's prices, optionally of one product. */
    suspend fun getPrices(productId: String? = null): List<PriceDto>

    /** The price, or `null` if the server has none with [id]. */
    suspend fun getPrice(id: String): PriceDto?

    /** Creates the price [id] or replaces it; safe to retry. */
    suspend fun upsertPrice(
        id: String,
        productId: String,
        supermarketId: String,
        amountCents: Long,
        recordedAtMillis: Long
    ): PriceDto

    /** Deletes the price; deleting one that's already gone succeeds. */
    suspend fun deletePrice(id: String)
}

class KtorPriceRemoteDataSource @Inject constructor(private val httpClient: HttpClient) : PriceRemoteDataSource {

    override suspend fun getPrices(productId: String?): List<PriceDto> = httpClient.get(Prices.ALL) {
        if (productId != null) parameter(Prices.PRODUCT_ID, productId)
    }.body()

    override suspend fun getPrice(id: String): PriceDto? = try {
        httpClient.get(Prices.byId(id)).body()
    } catch (e: ClientRequestException) {
        if (e.response.status == HttpStatusCode.NotFound) null else throw e
    }

    override suspend fun upsertPrice(
        id: String,
        productId: String,
        supermarketId: String,
        amountCents: Long,
        recordedAtMillis: Long
    ): PriceDto = httpClient.put(Prices.byId(id)) {
        setBody(PriceUpsertDto(productId, supermarketId, amountCents, recordedAtMillis))
    }.body()

    override suspend fun deletePrice(id: String) {
        httpClient.delete(Prices.byId(id))
    }
}

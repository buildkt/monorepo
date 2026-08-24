package com.buildkt.pricetrack.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import javax.inject.Inject

interface PriceRemoteDataSource {
    suspend fun getPrices(productId: String? = null): List<PriceDto>
    suspend fun getPrice(id: String): PriceDto?
    suspend fun createPrice(
        id: String,
        productId: String,
        supermarketId: String,
        amountCents: Long,
        recordedAtMillis: Long
    ): PriceDto
    suspend fun updatePrice(
        id: String,
        amountCents: Long,
        recordedAtMillis: Long
    ): PriceDto
    suspend fun deletePrice(id: String)
}

class KtorPriceRemoteDataSource @Inject constructor(private val httpClient: HttpClient) : PriceRemoteDataSource {

    override suspend fun getPrices(productId: String?): List<PriceDto> = httpClient.get("rest/v1/product_prices") {
        header("Accept", "application/json")
        if (productId != null) {
            url { parameters.append("product_id", "eq.$productId") }
        }
    }.body()

    override suspend fun getPrice(id: String): PriceDto? {
        val results: List<PriceDto> = httpClient.get("rest/v1/product_prices") {
            url { parameters.append("id", "eq.$id") }
        }.body()
        return results.firstOrNull()
    }

    override suspend fun createPrice(
        id: String,
        productId: String,
        supermarketId: String,
        amountCents: Long,
        recordedAtMillis: Long
    ): PriceDto = httpClient.post("rest/v1/product_prices") {
        contentType(ContentType.Application.Json)
        header("Prefer", "return=representation")
        setBody(
            buildMap {
                put("id", id)
                put("product_id", productId)
                put("supermarket_id", supermarketId)
                put("amount_cents", amountCents)
                put("recorded_at_millis", recordedAtMillis)
            }
        )
    }.body<List<PriceDto>>().first()

    override suspend fun updatePrice(
        id: String,
        amountCents: Long,
        recordedAtMillis: Long
    ): PriceDto = httpClient.patch("rest/v1/product_prices") {
        url { parameters.append("id", "eq.$id") }
        contentType(ContentType.Application.Json)
        header("Prefer", "return=representation")
        setBody(
            buildMap {
                put("amount_cents", amountCents)
                put("recorded_at_millis", recordedAtMillis)
            }
        )
    }.body<List<PriceDto>>().first()

    override suspend fun deletePrice(id: String) {
        httpClient.delete("rest/v1/product_prices") {
            url { parameters.append("id", "eq.$id") }
        }
    }
}

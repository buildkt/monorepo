package com.buildkt.pricetrack.data.remote.product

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

interface ProductRemoteDataSource {
    suspend fun getProducts(offset: Int, limit: Int): List<ProductDto>
    suspend fun getProduct(id: String): ProductDto?
    suspend fun createProduct(id: String, name: String, helperText: String?): ProductDto
    suspend fun updateProduct(id: String, name: String, helperText: String?): ProductDto
    suspend fun deleteProduct(id: String)
}

class KtorProductRemoteDataSource @Inject constructor(
    private val httpClient: HttpClient,
) : ProductRemoteDataSource {

    override suspend fun getProducts(offset: Int, limit: Int): List<ProductDto> {
        return httpClient.get("rest/v1/products") {
            header("Range", "$offset-${offset + limit - 1}")
            header("Prefer", "count=exact")
        }.body()
    }

    override suspend fun getProduct(id: String): ProductDto? {
        val results: List<ProductDto> = httpClient.get("rest/v1/products") {
            url { parameters.append("id", "eq.$id") }
        }.body()
        return results.firstOrNull()
    }

    override suspend fun createProduct(id: String, name: String, helperText: String?): ProductDto {
        return httpClient.post("rest/v1/products") {
            contentType(ContentType.Application.Json)
            header("Prefer", "return=representation")
            setBody(
                mapOf(
                    "id" to id,
                    "name" to name,
                    "helper_text" to helperText
                )
            )
        }.body<List<ProductDto>>().first()
    }

    override suspend fun updateProduct(id: String, name: String, helperText: String?): ProductDto {
        return httpClient.patch("rest/v1/products") {
            url {
                parameters.append("id", "eq.$id")
            }
            contentType(ContentType.Application.Json)
            header("Prefer", "return=representation")
            setBody(
                mapOf(
                    "name" to name,
                    "helper_text" to helperText
                )
            )
        }.body<List<ProductDto>>().first()
    }

    override suspend fun deleteProduct(id: String) {
        httpClient.delete("rest/v1/products") {
            url {
                parameters.append("id", "eq.$id")
            }
        }
    }
}

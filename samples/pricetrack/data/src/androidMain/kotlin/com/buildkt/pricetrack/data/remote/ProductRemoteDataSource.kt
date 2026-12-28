package com.buildkt.pricetrack.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import javax.inject.Inject

interface ProductRemoteDataSource {
    suspend fun getProducts(offset: Int, limit: Int, query: String? = null, brand: String? = null): List<ProductDto>
    suspend fun getProduct(id: String): ProductDto?
    suspend fun createProduct(
        id: String,
        name: String,
        helperText: String?,
        barcode: String? = null,
        brand: String? = null,
        imagePath: String? = null
    ): ProductDto
    suspend fun updateProduct(
        id: String,
        name: String,
        helperText: String?,
        barcode: String? = null,
        brand: String? = null,
        imagePath: String? = null
    ): ProductDto
    suspend fun deleteProduct(id: String)
    suspend fun uploadProductImage(path: String, imageBytes: ByteArray, contentType: ContentType): String
}

class KtorProductRemoteDataSource @Inject constructor(private val httpClient: HttpClient,) : ProductRemoteDataSource {

    override suspend fun getProducts(
        offset: Int,
        limit: Int,
        query: String?,
        brand: String?
    ): List<ProductDto> = httpClient
        .get("rest/v1/products") {
            header("Range", "$offset-${offset + limit - 1}")
            header("Prefer", "count=exact")
            url {
                if (!query.isNullOrBlank()) {
                    parameters.append("or", "(name.ilike.*$query*,brand.ilike.*$query*)")
                }
                if (!brand.isNullOrBlank()) {
                    parameters.append("brand", "eq.$brand")
                }
            }
        }
        .body()

    override suspend fun getProduct(id: String): ProductDto? {
        val results: List<ProductDto> = httpClient.get("rest/v1/products") {
            url { parameters.append("id", "eq.$id") }
        }.body()
        return results.firstOrNull()
    }

    override suspend fun createProduct(
        id: String,
        name: String,
        helperText: String?,
        barcode: String?,
        brand: String?,
        imagePath: String?
    ): ProductDto = httpClient.post(
        "rest/v1/products"
    ) {
        contentType(ContentType.Application.Json)
        header("Prefer", "return=representation")
        setBody(
            ProductDto(
                id = id,
                name = name,
                helperText = helperText,
                barcode = barcode,
                brand = brand,
                imagePath = imagePath
            )
        )
    }.body<List<ProductDto>>().first()

    override suspend fun updateProduct(
        id: String,
        name: String,
        helperText: String?,
        barcode: String?,
        brand: String?,
        imagePath: String?
    ): ProductDto = httpClient.patch(
        "rest/v1/products"
    ) {
        url {
            parameters.append("id", "eq.$id")
        }
        contentType(ContentType.Application.Json)
        header("Prefer", "return=representation")
        setBody(
            ProductUpdateDto(
                name = name,
                helperText = helperText,
                barcode = barcode,
                brand = brand,
                imagePath = imagePath
            )
        )
    }.body<List<ProductDto>>().first()

    override suspend fun deleteProduct(id: String) {
        httpClient.delete("rest/v1/products") {
            url {
                parameters.append("id", "eq.$id")
            }
        }
    }

    override suspend fun uploadProductImage(
        path: String,
        imageBytes: ByteArray,
        contentType: ContentType
    ): String {
        httpClient.put("storage/v1/object/product-images/$path") {
            header("x-upsert", "true")
            contentType(contentType)
            setBody(imageBytes)
        }
        return path
    }
}

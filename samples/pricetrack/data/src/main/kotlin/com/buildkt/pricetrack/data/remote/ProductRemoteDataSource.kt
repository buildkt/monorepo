package com.buildkt.pricetrack.data.remote

import com.buildkt.pricetrack.api.ApiRoutes.Images
import com.buildkt.pricetrack.api.ApiRoutes.Products
import com.buildkt.pricetrack.api.ImageUploadDto
import com.buildkt.pricetrack.api.ProductDto
import com.buildkt.pricetrack.api.ProductUpsertDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import javax.inject.Inject

interface ProductRemoteDataSource {
    suspend fun getProducts(offset: Int, limit: Int, query: String? = null, brand: String? = null): List<ProductDto>

    /** The product, or `null` if the server has none with [id]. */
    suspend fun getProduct(id: String): ProductDto?

    /** Creates the product [id] or replaces it; safe to retry. */
    suspend fun upsertProduct(
        id: String,
        name: String,
        helperText: String?,
        barcode: String? = null,
        brand: String? = null,
        imagePath: String? = null
    ): ProductDto

    /** Deletes the product; deleting one that's already gone succeeds. */
    suspend fun deleteProduct(id: String)

    /** Uploads the image of product [productId] (which may not be on the server yet) and returns its path. */
    suspend fun uploadProductImage(productId: String, imageBytes: ByteArray, contentType: ContentType): String
}

class KtorProductRemoteDataSource @Inject constructor(private val httpClient: HttpClient) : ProductRemoteDataSource {

    override suspend fun getProducts(offset: Int, limit: Int, query: String?, brand: String?): List<ProductDto> =
        httpClient.get(Products.ALL) {
            parameter(Products.OFFSET, offset)
            parameter(Products.LIMIT, limit)
            if (!query.isNullOrBlank()) parameter(Products.QUERY, query)
            if (!brand.isNullOrBlank()) parameter(Products.BRAND, brand)
        }.body()

    override suspend fun getProduct(id: String): ProductDto? = try {
        httpClient.get(Products.byId(id)).body()
    } catch (e: ClientRequestException) {
        if (e.response.status == HttpStatusCode.NotFound) null else throw e
    }

    override suspend fun upsertProduct(
        id: String,
        name: String,
        helperText: String?,
        barcode: String?,
        brand: String?,
        imagePath: String?
    ): ProductDto = httpClient.put(Products.byId(id)) {
        setBody(ProductUpsertDto(name, helperText, barcode, brand, imagePath))
    }.body()

    override suspend fun deleteProduct(id: String) {
        httpClient.delete(Products.byId(id))
    }

    override suspend fun uploadProductImage(
        productId: String,
        imageBytes: ByteArray,
        contentType: ContentType
    ): String = httpClient.put(Images.productUpload(productId)) {
        contentType(contentType)
        setBody(imageBytes)
    }.body<ImageUploadDto>().imagePath
}

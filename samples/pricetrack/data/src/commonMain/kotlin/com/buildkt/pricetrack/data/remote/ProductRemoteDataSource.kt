package com.buildkt.pricetrack.data.remote

import com.buildkt.pricetrack.api.ApiRoutes.Images
import com.buildkt.pricetrack.api.ImageUploadDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import javax.inject.Inject

/** Product images. The products themselves go through [SyncRemoteDataSource]. */
interface ProductRemoteDataSource {

    /** Uploads the image of product [productId] (which may not be on the server yet) and returns its path. */
    suspend fun uploadProductImage(productId: String, imageBytes: ByteArray, contentType: ContentType): String
}

class KtorProductRemoteDataSource @Inject constructor(private val httpClient: HttpClient) : ProductRemoteDataSource {

    override suspend fun uploadProductImage(
        productId: String,
        imageBytes: ByteArray,
        contentType: ContentType
    ): String = httpClient.put(Images.productUpload(productId)) {
        contentType(contentType)
        setBody(imageBytes)
    }.body<ImageUploadDto>().imagePath
}

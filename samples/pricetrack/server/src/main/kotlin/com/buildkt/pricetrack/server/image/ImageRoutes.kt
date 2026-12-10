package com.buildkt.pricetrack.server.image

import com.buildkt.backend.auth.currentUser
import com.buildkt.backend.core.ApiException
import com.buildkt.backend.core.CommonErrorCodes
import com.buildkt.backend.core.uuid
import com.buildkt.backend.storage.ObjectKey
import com.buildkt.backend.storage.ObjectStorage
import com.buildkt.pricetrack.api.ApiRoutes.Images
import com.buildkt.pricetrack.api.ImageUploadDto
import com.buildkt.pricetrack.server.product.ProductService
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.contentLength
import io.ktor.server.request.contentType
import io.ktor.server.request.receive
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.response.respondBytes
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.put

/** Media types accepted for images, with the file extension each is stored under. */
private val IMAGE_TYPES = mapOf(
    ContentType.Image.JPEG to "jpg",
    ContentType.Image.PNG to "png",
    ContentType("image", "webp") to "webp",
)

/**
 * `PUT` [Images.PRODUCT_UPLOAD_PATTERN]: stores the image of a product as `products/<id>.<ext>` and returns that path.
 * The product may not exist yet (the app uploads before it saves a new product); if it does, only its creator may
 * replace the image. Must be inside `authenticate { }`.
 */
fun Route.imageUploadRoutes(storage: ObjectStorage, products: ProductService) {
    put(Images.PRODUCT_UPLOAD_PATTERN) {
        val productId = call.parameters.uuid("productId")
        val contentType = call.request.contentType().withoutParameters()
        val extension = IMAGE_TYPES[contentType] ?: throw ApiException(
            HttpStatusCode.UnsupportedMediaType,
            CommonErrorCodes.UNSUPPORTED_MEDIA_TYPE,
            "Images must be JPEG, PNG or WebP",
        )
        val length = call.request.contentLength()
        if (length != null && length > Images.MAX_BYTES) throw tooLarge()

        products.requireCreatorIfExists(call.currentUser.userId, productId)
        val bytes = call.receive<ByteArray>()
        if (bytes.size > Images.MAX_BYTES) throw tooLarge()
        if (bytes.isEmpty()) throw ApiException.badRequest("The image is empty")

        val key = ObjectKey.parse("products/$productId.$extension")!!
        storage.put(key, bytes, contentType)
        call.respond(ImageUploadDto(imagePath = key.value))
    }
}

/** `GET` [Images.DOWNLOAD_PATTERN]: public, so image loaders need no token. */
fun Route.imageDownloadRoutes(storage: ObjectStorage) {
    get(Images.DOWNLOAD_PATTERN) {
        val path = call.parameters.getAll("path").orEmpty().joinToString("/")
        val key = ObjectKey.parse(path) ?: throw ApiException.notFound("No image $path")
        val image = storage.get(key) ?: throw ApiException.notFound("No image $path")
        // Short: an upload replaces the image under the same path
        call.response.header(HttpHeaders.CacheControl, "public, max-age=$IMAGE_MAX_AGE_SECONDS")
        call.respondBytes(image.bytes, image.contentType)
    }
}

private fun tooLarge() = ApiException(
    HttpStatusCode.PayloadTooLarge,
    CommonErrorCodes.PAYLOAD_TOO_LARGE,
    "Images can have at most ${Images.MAX_BYTES / (1024 * 1024)} MB",
)

private const val IMAGE_MAX_AGE_SECONDS = 300

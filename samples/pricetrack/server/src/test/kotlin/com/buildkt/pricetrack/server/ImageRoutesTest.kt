package com.buildkt.pricetrack.server

import com.buildkt.pricetrack.api.ApiRoutes.Images
import com.buildkt.pricetrack.api.ErrorCodes
import com.buildkt.pricetrack.api.ImageUploadDto
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.readRawBytes
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

class ImageRoutesTest : ServerTest() {

    private val jpeg = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 1, 2, 3)

    @Test
    fun `upload a product image, then anyone can load it`() = api {
        val session = signUp()
        val productId = UUID.randomUUID().toString()

        val upload = client.put(Images.productUpload(productId)) {
            auth(session)
            contentType(ContentType.Image.JPEG)
            setBody(jpeg)
        }
        val path = upload.body<ImageUploadDto>().imagePath
        val download = client.get(Images.download(path))

        assertEquals("products/$productId.jpg", path)
        assertEquals(HttpStatusCode.OK, download.status)
        assertEquals(ContentType.Image.JPEG, download.contentType())
        assertEquals("public, max-age=300", download.headers[HttpHeaders.CacheControl])
        assertContentEquals(jpeg, download.readRawBytes())
    }

    @Test
    fun `uploads need a token, an image type and a sane size`() = api {
        val session = signUp()
        val productId = UUID.randomUUID().toString()

        client.put(Images.productUpload(productId)) {
            contentType(ContentType.Image.JPEG)
            setBody(jpeg)
        }
            .assertError(HttpStatusCode.Unauthorized, ErrorCodes.UNAUTHORIZED)
        client.put(Images.productUpload(productId)) {
            auth(session)
            contentType(ContentType.Text.Plain)
            setBody("hi")
        }
            .assertError(HttpStatusCode.UnsupportedMediaType, ErrorCodes.UNSUPPORTED_MEDIA_TYPE)
        client.put(Images.productUpload(productId)) {
            auth(session)
            contentType(ContentType.Image.PNG)
            setBody(ByteArray(Images.MAX_BYTES + 1))
        }.assertError(HttpStatusCode.PayloadTooLarge, ErrorCodes.PAYLOAD_TOO_LARGE)
    }

    @Test
    fun `only the product's creator replaces its image`() = api {
        val ada = signUp("ada@example.com")
        val bob = signUp("bob@example.com")
        val productId = createProduct(ada, "Milk")

        client.put(Images.productUpload(productId)) {
            auth(bob)
            contentType(ContentType.Image.JPEG)
            setBody(jpeg)
        }
            .assertError(HttpStatusCode.Forbidden, ErrorCodes.FORBIDDEN)
    }

    @Test
    fun `unknown and malformed image paths are 404s`() = api {
        client.get(Images.download("products/none.jpg")).assertError(HttpStatusCode.NotFound, ErrorCodes.NOT_FOUND)
        client.get(Images.download("..%2F..%2Fetc%2Fpasswd")).assertError(HttpStatusCode.NotFound, ErrorCodes.NOT_FOUND)
    }
}

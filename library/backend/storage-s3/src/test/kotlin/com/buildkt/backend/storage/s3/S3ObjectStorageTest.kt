package com.buildkt.backend.storage.s3

import com.buildkt.backend.storage.ObjectKey
import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import io.ktor.http.ContentType
import java.net.InetAddress
import java.net.InetSocketAddress
import java.util.concurrent.ConcurrentHashMap
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import software.amazon.awssdk.services.s3.model.S3Exception

/** Against a small server that answers like S3; it doesn't check signatures, only that requests are signed. */
class S3ObjectStorageTest {

    private class Stored(val bytes: ByteArray, val contentType: String?)

    private val objects = ConcurrentHashMap<String, Stored>()
    private var denied = false
    private val server = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0).apply {
        createContext("/", ::answer)
        start()
    }
    private val settings = S3Settings(
        bucket = "images",
        region = "auto",
        accessKeyId = "test-key-id",
        secretAccessKey = "test-secret",
        endpoint = "http://127.0.0.1:${server.address.port}",
    )
    private val storage = S3ObjectStorage(settings, Dispatchers.Unconfined)
    private val key = ObjectKey.parse("products/42.jpg")!!

    @AfterTest
    fun tearDown() {
        storage.close()
        server.stop(0)
    }

    @Test
    fun `stores, replaces and reads objects with their content type`() = runBlocking {
        storage.put(key, byteArrayOf(1, 2), ContentType.Image.JPEG)
        storage.put(key, byteArrayOf(3), ContentType.Image.PNG)

        assertEquals(setOf("/images/products/42.jpg"), objects.keys.toSet())
        val stored = assertNotNull(storage.get(key))
        assertContentEquals(byteArrayOf(3), stored.bytes)
        assertEquals(ContentType.Image.PNG, stored.contentType)
    }

    @Test
    fun `a missing object is null, any other failure an exception`() = runBlocking {
        assertNull(storage.get(key))

        denied = true
        assertFailsWith<S3Exception> { storage.get(key) }
        Unit
    }

    @Test
    fun `settings never print the secret`() {
        assertFalse("test-secret" in settings.toString())
    }

    private fun answer(exchange: HttpExchange) = exchange.use {
        assertTrue(it.requestHeaders.getFirst("Authorization").startsWith("AWS4-HMAC-SHA256"))
        val path = it.requestURI.path
        when {
            denied -> it.error(403, "AccessDenied")
            it.requestMethod == "PUT" -> {
                objects[path] = Stored(it.requestBody.readBytes(), it.requestHeaders.getFirst("Content-Type"))
                it.sendResponseHeaders(200, -1)
            }
            else -> when (val stored = objects[path]) {
                null -> it.error(404, "NoSuchKey")
                else -> {
                    it.responseHeaders.add("Content-Type", stored.contentType)
                    it.sendResponseHeaders(200, stored.bytes.size.toLong())
                    it.responseBody.write(stored.bytes)
                }
            }
        }
    }

    private fun HttpExchange.error(status: Int, code: String) {
        val body = "<Error><Code>$code</Code><Message>$code</Message></Error>".toByteArray()
        responseHeaders.add("Content-Type", "application/xml")
        sendResponseHeaders(status, body.size.toLong())
        responseBody.write(body)
    }
}

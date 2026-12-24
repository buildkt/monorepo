package com.buildkt.material3.components

import coil3.PlatformContext
import coil3.request.ErrorResult
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.toBitmap
import com.sun.net.httpserver.HttpServer
import java.awt.Color
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.net.InetAddress
import java.net.InetSocketAddress
import javax.imageio.ImageIO
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking

/**
 * Loads images over HTTP, as the app does. Coil is built against an older Skiko than Compose Multiplatform brings, so
 * this is what shows whether the two still work together after an upgrade of either.
 */
class CoilImageLoaderTest {

    private val server = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0)

    @BeforeTest
    fun startServer() {
        serve(path = "/image.png", contentType = "image/png", body = redPng())
        serve(path = "/image.svg", contentType = "image/svg+xml", body = RED_SVG.toByteArray())
        server.start()
    }

    @AfterTest
    fun stopServer() = server.stop(0)

    @Test
    fun `loads a PNG`() = assertLoadsRedImage(path = "/image.png")

    @Test
    fun `loads an SVG`() = assertLoadsRedImage(path = "/image.svg")

    private fun assertLoadsRedImage(path: String) {
        val context = PlatformContext.INSTANCE
        val request = ImageRequest.Builder(context)
            .data("http://${server.address.address.hostAddress}:${server.address.port}$path")
            .build()

        val image = when (val result = runBlocking { CoilImageLoader.newImageLoader(context).execute(request) }) {
            is SuccessResult -> result.image
            is ErrorResult -> throw AssertionError("Coil couldn't load $path", result.throwable)
        }

        val bitmap = image.toBitmap()
        assertEquals(Color.RED.rgb, bitmap.getColor(bitmap.width / 2, bitmap.height / 2))
    }

    private fun serve(path: String, contentType: String, body: ByteArray) {
        server.createContext(path) { exchange ->
            exchange.responseHeaders.add("Content-Type", contentType)
            exchange.sendResponseHeaders(200, body.size.toLong())
            exchange.responseBody.use { it.write(body) }
        }
    }

    private fun redPng(): ByteArray {
        val image = BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_RGB)
        image.createGraphics().apply { color = Color.RED }.fillRect(0, 0, SIZE, SIZE)
        return ByteArrayOutputStream().also { ImageIO.write(image, "png", it) }.toByteArray()
    }

    private companion object {
        const val SIZE = 16
        const val RED_SVG =
            """<svg xmlns="http://www.w3.org/2000/svg" width="16" height="16"><rect width="16" height="16" fill="#f00"/></svg>"""
    }
}

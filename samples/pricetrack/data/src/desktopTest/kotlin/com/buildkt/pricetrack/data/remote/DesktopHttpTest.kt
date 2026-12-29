package com.buildkt.pricetrack.data.remote

import com.buildkt.pricetrack.api.ApiRoutes.Sync
import com.buildkt.pricetrack.domain.Session
import com.sun.net.httpserver.HttpServer
import java.net.InetAddress
import java.net.InetSocketAddress
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

/** The client with its real OkHttp engine, against a server on this machine. */
class DesktopHttpTest {

    private val server = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0)

    @AfterTest
    fun stop() = server.stop(0)

    @Test
    fun `changes are pulled with the session's token`() = runBlocking {
        var authorization: String? = null
        server.createContext("/" + Sync.CHANGES.removePrefix("/")) { exchange ->
            authorization = exchange.requestHeaders.getFirst("Authorization")
            val body = """{"nextCursor":"next","hasMore":false}""".toByteArray()
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.sendResponseHeaders(200, body.size.toLong())
            exchange.responseBody.use { it.write(body) }
        }
        server.start()
        val session = Session("access-token", "refresh-token", userId = "user-1", email = null, expiresAt = null)

        val changes = priceTrackApiClient(
            baseUrl = "http://${server.address.address.hostAddress}:${server.address.port}/",
            sessionStore = FakeSessionStore(session),
        ).use { client -> KtorSyncRemoteDataSource(client).changes(cursor = null) }

        assertEquals("Bearer access-token", authorization)
        assertEquals("next", changes.nextCursor)
        assertTrue(changes.products.isEmpty())
    }
}

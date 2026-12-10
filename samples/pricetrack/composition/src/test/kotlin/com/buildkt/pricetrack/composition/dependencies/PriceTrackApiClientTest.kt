package com.buildkt.pricetrack.composition.dependencies

import android.content.ContextWrapper
import com.buildkt.pricetrack.data.local.SessionManager
import com.buildkt.pricetrack.domain.Session
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.get
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest

class PriceTrackApiClientTest {

    private val session = Session(
        accessToken = "access-token",
        refreshToken = "refresh-token",
        userId = "user-1",
        email = null,
        expiresAt = null,
    )

    @Test
    fun `a signed-in request goes to the base URL with the session's bearer token`() = runTest {
        val requests = mutableListOf<HttpRequestData>()
        val client = client(FakeSessionManager(flowOf(session)), requests, HttpStatusCode.OK)

        client.get("api/v1/products")

        assertEquals("http://api.test/api/v1/products", requests.single().url.toString())
        assertEquals("Bearer access-token", requests.single().headers[HttpHeaders.Authorization])
    }

    @Test
    fun `a signed-out request carries no authorization`() = runTest {
        val requests = mutableListOf<HttpRequestData>()
        val client = client(FakeSessionManager(flowOf(null)), requests, HttpStatusCode.OK)

        client.get("api/v1/auth/login")

        assertNull(requests.single().headers[HttpHeaders.Authorization])
    }

    @Test
    fun `a 401 clears the session`() = runTest {
        val sessionManager = FakeSessionManager(flowOf(session))
        val client = client(sessionManager, mutableListOf(), HttpStatusCode.Unauthorized)

        assertFailsWith<ClientRequestException> { client.get("api/v1/products") }

        assertTrue(sessionManager.cleared)
    }

    @Test
    fun `another error keeps the session`() = runTest {
        val sessionManager = FakeSessionManager(flowOf(session))
        val client = client(sessionManager, mutableListOf(), HttpStatusCode.Forbidden)

        assertFailsWith<ClientRequestException> { client.get("api/v1/products") }

        assertFalse(sessionManager.cleared)
    }

    private fun client(sessionManager: SessionManager, requests: MutableList<HttpRequestData>, status: HttpStatusCode) =
        RemoteModule.priceTrackApiClient(
            engine = MockEngine { request ->
                requests += request
                respond(content = "[]", status = status)
            },
            baseUrl = "http://api.test/",
            sessionManager = sessionManager,
            debugLogging = false, // android.util.Log isn't available in unit tests
        )
}

private class FakeSessionManager(override val session: Flow<Session?>) : SessionManager(allocateContext()) {
    var cleared = false

    override suspend fun clearSession() {
        cleared = true
    }
}

/** A `Context` that's never used: the fake overrides everything that would touch the session's DataStore. */
private fun allocateContext(): ContextWrapper {
    val unsafeClass = Class.forName("sun.misc.Unsafe")
    val unsafe = unsafeClass.getDeclaredField("theUnsafe").apply { isAccessible = true }.get(null)
    return unsafeClass.getMethod("allocateInstance", Class::class.java).invoke(unsafe, ContextWrapper::class.java)
        as ContextWrapper
}

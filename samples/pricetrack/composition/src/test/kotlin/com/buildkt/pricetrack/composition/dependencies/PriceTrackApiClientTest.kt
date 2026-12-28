package com.buildkt.pricetrack.composition.dependencies

import android.content.ContextWrapper
import com.buildkt.pricetrack.data.local.SessionManager
import com.buildkt.pricetrack.domain.Session
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest

class PriceTrackApiClientTest {

    private val session = Session(
        accessToken = "access-token",
        refreshToken = "refresh-token",
        userId = "user-1",
        email = null,
        expiresAt = null,
    )
    private val expired = session.copy(expiresAt = 1)
    private val requests = mutableListOf<HttpRequestData>()

    @Test
    fun `a signed-in request goes to the base URL with the session's bearer token`() = runTest {
        val client = client(FakeSessionManager(session)) { ok() }

        client.get("api/v1/products")

        assertEquals("http://api.test/api/v1/products", requests.single().url.toString())
        assertEquals("Bearer access-token", requests.single().headers[HttpHeaders.Authorization])
    }

    @Test
    fun `a signed-out request carries no authorization`() = runTest {
        val client = client(FakeSessionManager(null)) { ok() }

        client.get("api/v1/products")

        assertNull(requests.single().headers[HttpHeaders.Authorization])
    }

    @Test
    fun `an auth request carries no authorization and never refreshes`() = runTest {
        val client = client(FakeSessionManager(expired)) { ok() }

        client.get("/api/v1/auth/login")

        assertNull(requests.single().headers[HttpHeaders.Authorization])
    }

    @Test
    fun `an expired token is refreshed first, once for all requests`() = runTest {
        val sessionManager = FakeSessionManager(expired)
        val client = client(sessionManager) { request -> if (request.isRefresh) refreshed() else ok() }

        List(3) { async { client.get("api/v1/products") } }.awaitAll()

        assertEquals(1, requests.count { it.isRefresh })
        assertEquals(
            List(3) { "Bearer new-access" },
            requests.filterNot { it.isRefresh }.map { it.headers[HttpHeaders.Authorization] },
        )
        assertEquals("new-refresh", sessionManager.session.value?.refreshToken)
    }

    @Test
    fun `a rejected token is refreshed and the request repeated`() = runTest {
        val client = client(FakeSessionManager(session)) { request ->
            when {
                request.isRefresh -> refreshed()
                request.headers[HttpHeaders.Authorization] == "Bearer new-access" -> ok("answer")
                else -> respond("", HttpStatusCode.Unauthorized)
            }
        }

        assertEquals("answer", client.get("api/v1/products").bodyAsText())
        assertEquals(3, requests.size)
    }

    @Test
    fun `the session ends when the server refuses to refresh it`() = runTest {
        val sessionManager = FakeSessionManager(session)
        val client = client(sessionManager) { respond("", HttpStatusCode.Unauthorized) }

        assertFailsWith<ClientRequestException> { client.get("api/v1/products") }

        assertNull(sessionManager.session.value)
        assertTrue(sessionManager.isSessionExpired.value, "so the login screen can say why")
    }

    @Test
    fun `failing to refresh while offline keeps the session`() = runTest {
        val sessionManager = FakeSessionManager(expired)
        val client = client(sessionManager) { throw IOException("offline") }

        assertFailsWith<IOException> { client.get("api/v1/products") }

        assertEquals(expired, sessionManager.session.value)
    }

    @Test
    fun `another error keeps the session`() = runTest {
        val sessionManager = FakeSessionManager(session)
        val client = client(sessionManager) { respond("", HttpStatusCode.Forbidden) }

        assertFailsWith<ClientRequestException> { client.get("api/v1/products") }

        assertEquals(session, sessionManager.session.value)
        assertEquals(1, requests.size)
    }

    private val HttpRequestData.isRefresh get() = url.encodedPath == "/api/v1/auth/refresh"

    private fun MockRequestHandleScope.ok(body: String = "[]") = respond(body)

    private fun MockRequestHandleScope.refreshed() = respond(
        content = """
            {"accessToken":"new-access","refreshToken":"new-refresh","expiresAt":99999999999,
             "user":{"id":"user-1","email":"a@example.com","emailVerified":true}}
        """.trimIndent(),
        headers = headersOf(HttpHeaders.ContentType, "application/json"),
    )

    private fun client(
        sessionManager: SessionManager,
        answer: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
    ) = RemoteModule.priceTrackApiClient(
        engine = MockEngine { request ->
            synchronized(requests) { requests += request }
            answer(request)
        },
        baseUrl = "http://api.test/",
        sessionManager = sessionManager,
        debugLogging = false, // android.util.Log isn't available in unit tests
    )
}

private class FakeSessionManager(initial: Session?) : SessionManager(allocateContext()) {
    override val session = MutableStateFlow(initial)
    override val isSessionExpired = MutableStateFlow(false)

    override suspend fun saveSession(session: Session) {
        this.session.value = session
    }

    override suspend fun expireSession() {
        session.value = null
        isSessionExpired.value = true
    }
}

/** A `Context` that's never used: the fake overrides everything that would touch the session's DataStore. */
private fun allocateContext(): ContextWrapper {
    val unsafeClass = Class.forName("sun.misc.Unsafe")
    val unsafe = unsafeClass.getDeclaredField("theUnsafe").apply { isAccessible = true }.get(null)
    return unsafeClass.getMethod("allocateInstance", Class::class.java).invoke(unsafe, ContextWrapper::class.java)
        as ContextWrapper
}

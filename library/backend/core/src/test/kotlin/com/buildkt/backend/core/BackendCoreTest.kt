package com.buildkt.backend.core

import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlinx.serialization.Serializable

class BackendCoreTest {

    @Serializable
    private data class Echo(val value: Int)

    private fun withApp(isReady: Boolean = true, block: suspend ApplicationTestBuilder.() -> Unit) = testApplication {
        application {
            installBackendCore()
            routing {
                healthRoutes { isReady }
                get("/conflict") { throw ApiException.conflict("Already there", code = "ALREADY_THERE") }
                get("/crash") { error("secret detail") }
                get("/items/{id}") { call.respond(Echo(call.parameters.int("limit", default = 1, range = 1..5))) }
                post("/echo") { call.respond(call.receive<Echo>()) }
            }
        }
        block()
    }

    private fun ApplicationTestBuilder.jsonClient() = createClient {
        install(ContentNegotiation) { json(BackendJson) }
    }

    @Test
    fun `an ApiException becomes its status and error body`() = withApp {
        val response = jsonClient().get("/conflict")

        assertEquals(HttpStatusCode.Conflict, response.status)
        assertEquals(ErrorBody("ALREADY_THERE", "Already there"), response.body())
    }

    @Test
    fun `an unexpected exception is a 500 that hides its details`() = withApp {
        val response = jsonClient().get("/crash")

        assertEquals(HttpStatusCode.InternalServerError, response.status)
        assertEquals(ErrorBody(CommonErrorCodes.INTERNAL, "Internal server error"), response.body())
    }

    @Test
    fun `a malformed body is a 400`() = withApp {
        val response = jsonClient().post("/echo") {
            contentType(ContentType.Application.Json)
            setBody("""{"value": "not a number"}""")
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertEquals(CommonErrorCodes.BAD_REQUEST, response.body<ErrorBody>().code)
    }

    @Test
    fun `a bad query parameter is a 400`() = withApp {
        val response = jsonClient().get("/items/1?limit=9")

        assertEquals(HttpStatusCode.BadRequest, response.status)
    }

    @Test
    fun `an unknown route is a 404 with an error body`() = withApp {
        val response = jsonClient().get("/nowhere")

        assertEquals(HttpStatusCode.NotFound, response.status)
        assertEquals(CommonErrorCodes.NOT_FOUND, response.body<ErrorBody>().code)
    }

    @Test
    fun `every response carries a request id, the client's when it sends one`() = withApp {
        assertNotNull(client.get("/health").headers[HttpHeaders.XRequestId])
        assertEquals(
            "abc",
            client.get("/health") {
                header(HttpHeaders.XRequestId, "abc")
            }.headers[HttpHeaders.XRequestId]
        )
    }

    @Test
    fun `ready reports unavailable when the check fails`() = withApp(isReady = false) {
        assertEquals(HttpStatusCode.OK, client.get("/health").status)
        assertEquals(HttpStatusCode.ServiceUnavailable, client.get("/ready").status)
    }
}

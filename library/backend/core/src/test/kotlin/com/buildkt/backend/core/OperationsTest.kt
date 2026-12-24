package com.buildkt.backend.core

import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.plugins.origin
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import io.micrometer.prometheusmetrics.PrometheusConfig
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class OperationsTest {

    @Test
    fun `behind one proxy the client is the last forwarded address, whatever the client made up`() = testApplication {
        clientAddress(proxies = 1)

        assertEquals("203.0.113.7", askThrough("1.2.3.4, 203.0.113.7"))
    }

    @Test
    fun `behind two proxies the client is the one before the last`() = testApplication {
        clientAddress(proxies = 2)

        assertEquals("203.0.113.7", askThrough("1.2.3.4, 203.0.113.7, 10.0.0.2"))
    }

    @Test
    fun `without a proxy the header is ignored`() = testApplication {
        clientAddress(proxies = 0)

        assertNotEquals("203.0.113.7", askThrough("203.0.113.7"))
    }

    @Test
    fun `metrics need the token and count requests by route`() = testApplication {
        val registry = PrometheusMeterRegistry(PrometheusConfig.DEFAULT)
        application {
            installBackendCore()
            installMetrics(registry)
            routing {
                metricsRoute(registry, token = "metrics-token")
                get("/things/{id}") { call.respondText("a thing") }
            }
        }
        client.get("/things/1")

        assertEquals(HttpStatusCode.Unauthorized, client.get("/metrics").status)
        assertEquals(HttpStatusCode.Unauthorized, client.get("/metrics") { bearerAuth("other") }.status)
        val metrics = client.get("/metrics") { bearerAuth("metrics-token") }.bodyAsText()
        assertTrue("route=\"/things/{id}\"" in metrics, metrics)
        assertTrue("jvm_memory_used_bytes" in metrics, metrics)
    }

    private fun ApplicationTestBuilder.clientAddress(proxies: Int) = application {
        trustProxies(proxies)
        routing { get("/address") { call.respondText(call.request.origin.remoteAddress) } }
    }

    private suspend fun ApplicationTestBuilder.askThrough(forwardedFor: String) =
        client.get("/address") { header(HttpHeaders.XForwardedFor, forwardedFor) }.bodyAsText()
}

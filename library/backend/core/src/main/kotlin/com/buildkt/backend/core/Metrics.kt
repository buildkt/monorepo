package com.buildkt.backend.core

import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.metrics.micrometer.MicrometerMetrics
import io.ktor.server.request.header
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry
import java.security.MessageDigest

/** Measures every request (count and duration by route and status) and the JVM into [registry]. */
fun Application.installMetrics(registry: PrometheusMeterRegistry) {
    install(MicrometerMetrics) { this.registry = registry }
}

/** `GET /metrics` in Prometheus' format, for whoever sends [token] as bearer token; anyone else gets a 401. */
fun Route.metricsRoute(registry: PrometheusMeterRegistry, token: String) {
    val expected = "Bearer $token".toByteArray()
    get("/metrics") {
        val sent = call.request.header(HttpHeaders.Authorization).orEmpty().toByteArray()
        if (!MessageDigest.isEqual(expected, sent)) {
            throw ApiException(HttpStatusCode.Unauthorized, CommonErrorCodes.UNAUTHORIZED, "Wrong metrics token")
        }
        call.respondText(registry.scrape(), ContentType.parse("text/plain; version=0.0.4"))
    }
}

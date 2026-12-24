package com.buildkt.backend.core

import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import kotlinx.serialization.Serializable

@Serializable
data class HealthBody(val status: String)

/**
 * `GET /health`: the process is up (liveness). `GET /ready`: it can serve requests, as [isReady] decides, typically
 * by reaching the database (readiness). A platform restarts on the first and routes traffic on the second.
 */
fun Route.healthRoutes(isReady: suspend () -> Boolean) {
    get("/health") {
        call.respond(HealthBody(status = "ok"))
    }
    get("/ready") {
        val ready = runCatching { isReady() }.getOrDefault(false)
        if (ready) {
            call.respond(HealthBody(status = "ready"))
        } else {
            call.respond(HttpStatusCode.ServiceUnavailable, HealthBody(status = "unavailable"))
        }
    }
}

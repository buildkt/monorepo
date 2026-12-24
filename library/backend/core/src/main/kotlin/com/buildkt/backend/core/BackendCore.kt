package com.buildkt.backend.core

import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.install
import io.ktor.server.application.log
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.callid.CallId
import io.ktor.server.plugins.callid.callIdMdc
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.defaultheaders.DefaultHeaders
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.request.path
import io.ktor.server.response.respond
import java.util.UUID
import kotlinx.serialization.json.Json

/** The JSON settings of every backend: tolerant reads, so adding a field never breaks an older client or server. */
val BackendJson: Json = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
}

/**
 * Installs what every backend needs before its own routes:
 *
 * - JSON content negotiation ([json]).
 * - A request id (`X-Request-Id`, generated when the client sends none) that every log line of the call carries.
 * - Call logging, without the noise of health checks.
 * - Status pages: an [ApiException] becomes its status and [ErrorBody]; a malformed request a 400; any other
 *   exception a 500 whose details stay in the log. Unmatched routes and 429s get an [ErrorBody] too.
 */
fun Application.installBackendCore(json: Json = BackendJson) {
    install(DefaultHeaders)
    install(ContentNegotiation) { json(json) }

    install(CallId) {
        header(HttpHeaders.XRequestId)
        generate { UUID.randomUUID().toString() }
        verify { it.isNotBlank() && it.length <= MAX_REQUEST_ID_LENGTH }
    }
    install(CallLogging) {
        callIdMdc("requestId")
        filter { call -> !call.request.path().startsWith("/health") && !call.request.path().startsWith("/ready") }
    }

    install(StatusPages) {
        exception<ApiException> { call, cause ->
            call.respond(cause.status, ErrorBody(cause.code, cause.message))
        }
        exception<BadRequestException> { call, cause ->
            call.respondError(HttpStatusCode.BadRequest, CommonErrorCodes.BAD_REQUEST, cause.rootMessage())
        }
        exception<Throwable> { call, cause ->
            call.application.log.error("Unhandled error on ${call.request.path()}", cause)
            call.respondError(HttpStatusCode.InternalServerError, CommonErrorCodes.INTERNAL, "Internal server error")
        }
        status(HttpStatusCode.NotFound) { call, status ->
            call.respondError(status, CommonErrorCodes.NOT_FOUND, "No such resource")
        }
        status(HttpStatusCode.TooManyRequests) { call, status ->
            call.respondError(status, CommonErrorCodes.RATE_LIMITED, "Too many requests, try again later")
        }
    }
}

private suspend fun ApplicationCall.respondError(status: HttpStatusCode, code: String, message: String) =
    respond(status, ErrorBody(code, message))

/** The innermost message: a malformed JSON body surfaces as nested exceptions, and the cause says what's wrong. */
private fun Throwable.rootMessage(): String =
    generateSequence(this) { it.cause }.last().message ?: "Malformed request"

private const val MAX_REQUEST_ID_LENGTH = 128

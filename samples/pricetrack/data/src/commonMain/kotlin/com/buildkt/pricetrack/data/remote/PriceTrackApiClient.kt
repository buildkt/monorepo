package com.buildkt.pricetrack.data.remote

import com.buildkt.pricetrack.data.local.SessionStore
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * The PriceTrack API client: a signed-in request carries the session's access token, refreshed when needed.
 *
 * Pass [debugLog] in debug builds only: see [installDebugLogging]. Tests replace the [engine] with a `MockEngine`.
 */
fun priceTrackApiClient(
    baseUrl: String,
    sessionStore: SessionStore,
    debugLog: ((String) -> Unit)? = null,
    engine: HttpClientEngine = OkHttp.create(),
): HttpClient = HttpClient(engine) {
    expectSuccess = true

    defaultRequest {
        url(urlString = baseUrl)
        contentType(ContentType.Application.Json)
    }

    installLenientJson()
    debugLog?.let { installDebugLogging(it) }
}.apply { useSessionTokens(sessionStore) }

/** JSON that tolerates fields this version doesn't know, so a server can add some. */
fun HttpClientConfig<*>.installLenientJson() {
    install(ContentNegotiation) {
        json(
            Json {
                ignoreUnknownKeys = true
                coerceInputValues = true
            },
        )
    }
}

/**
 * Sends requests and responses to [writeLog], with the bearer token masked. Bodies are logged whole, and those of the
 * auth endpoints hold passwords and tokens, so only install it in debug builds.
 */
fun HttpClientConfig<*>.installDebugLogging(writeLog: (String) -> Unit) {
    install(Logging) {
        level = LogLevel.ALL
        logger = object : Logger {
            override fun log(message: String) = writeLog(message)
        }
        sanitizeHeader { header -> header == HttpHeaders.Authorization }
    }
}

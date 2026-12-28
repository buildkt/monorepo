package com.buildkt.pricetrack.server

import com.buildkt.backend.auth.bearerJwt
import com.buildkt.backend.core.healthRoutes
import com.buildkt.backend.core.installBackendCore
import com.buildkt.backend.core.installMetrics
import com.buildkt.backend.core.metricsRoute
import com.buildkt.backend.core.trustProxies
import com.buildkt.pricetrack.server.auth.authRoutes
import com.buildkt.pricetrack.server.auth.linkRoutes
import com.buildkt.pricetrack.server.image.imageDownloadRoutes
import com.buildkt.pricetrack.server.image.imageUploadRoutes
import com.buildkt.pricetrack.server.price.priceRoutes
import com.buildkt.pricetrack.server.product.productRoutes
import com.buildkt.pricetrack.server.supermarket.supermarketRoutes
import com.buildkt.pricetrack.server.sync.syncRoutes
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.authenticate
import io.ktor.server.plugins.origin
import io.ktor.server.plugins.ratelimit.RateLimit
import io.ktor.server.plugins.ratelimit.RateLimitName
import io.ktor.server.plugins.ratelimit.rateLimit
import io.ktor.server.routing.routing
import io.micrometer.prometheusmetrics.PrometheusConfig
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry
import kotlin.time.Duration.Companion.minutes

private val AUTH_RATE_LIMIT = RateLimitName("auth")

/** The PriceTrack API on top of [dependencies]: shared backend setup, authentication, then the routes. */
fun Application.priceTrackModule(dependencies: ServerDependencies) {
    val config = dependencies.config
    trustProxies(config.trustedProxies)
    installBackendCore()
    val metrics = config.metricsToken?.let { PrometheusMeterRegistry(PrometheusConfig.DEFAULT) }
    metrics?.let { installMetrics(it) }

    install(Authentication) {
        bearerJwt(dependencies.tokens)
    }
    install(RateLimit) {
        register(AUTH_RATE_LIMIT) {
            rateLimiter(limit = config.authRateLimitPerMinute, refillPeriod = 1.minutes)
            requestKey { call -> call.request.origin.remoteAddress }
        }
    }

    routing {
        healthRoutes { dependencies.transactor.isReachable() }
        if (metrics != null) metricsRoute(metrics, config.metricsToken.value)
        rateLimit(AUTH_RATE_LIMIT) {
            authRoutes(dependencies.auth)
        }
        linkRoutes(config.appLinks)
        imageDownloadRoutes(dependencies.storage)

        authenticate {
            productRoutes(dependencies.products)
            supermarketRoutes(dependencies.supermarkets)
            priceRoutes(dependencies.prices)
            syncRoutes(dependencies.sync)
            imageUploadRoutes(dependencies.storage, dependencies.products)
        }
    }
}

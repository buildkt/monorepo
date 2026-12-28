package com.buildkt.backend.core

import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.forwardedheaders.XForwardedHeaders

/**
 * Makes `call.request.origin` the client instead of the proxy in front of the server, from the `X-Forwarded-*` headers,
 * so rate limits count clients. [count] is how many proxies (load balancer, Caddy, …) every request passes through;
 * with 0 the headers are ignored, since anyone could send them.
 *
 * Each proxy appends the address it got the request from, so only the last [count] entries can be trusted: a client can
 * make up the ones before.
 */
fun Application.trustProxies(count: Int) {
    require(count >= 0) { "The number of proxies can't be negative" }
    if (count == 0) return
    install(XForwardedHeaders) {
        if (count == 1) useLastProxy() else skipLastProxies(count - 1)
    }
}

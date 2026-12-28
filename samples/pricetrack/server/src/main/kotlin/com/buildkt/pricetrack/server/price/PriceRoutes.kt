package com.buildkt.pricetrack.server.price

import com.buildkt.backend.auth.currentUser
import com.buildkt.backend.core.text
import com.buildkt.backend.core.uuid
import com.buildkt.pricetrack.api.ApiRoutes.Prices
import com.buildkt.pricetrack.api.PriceUpsertDto
import com.buildkt.pricetrack.server.respondWritten
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.put

/** `GET/PUT/DELETE` of [Prices]. Must be inside `authenticate { }`. */
fun Route.priceRoutes(service: PriceService) {
    get(Prices.ALL) {
        val parameters = call.request.queryParameters
        val productId = parameters.text(Prices.PRODUCT_ID)?.let { parameters.uuid(Prices.PRODUCT_ID) }
        call.respond(service.ownedBy(call.currentUser.userId, productId))
    }
    get(Prices.BY_ID_PATTERN) {
        call.respond(service.get(call.currentUser.userId, call.parameters.uuid("id")))
    }
    put(Prices.BY_ID_PATTERN) {
        val body = call.receive<PriceUpsertDto>()
        call.respondWritten(service.upsert(call.currentUser.userId, call.parameters.uuid("id"), body))
    }
    delete(Prices.BY_ID_PATTERN) {
        service.delete(call.currentUser.userId, call.parameters.uuid("id"))
        call.respond(HttpStatusCode.NoContent)
    }
}

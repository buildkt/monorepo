package com.buildkt.pricetrack.server.supermarket

import com.buildkt.backend.auth.currentUser
import com.buildkt.backend.core.uuid
import com.buildkt.pricetrack.api.ApiRoutes.Supermarkets
import com.buildkt.pricetrack.api.SupermarketUpsertDto
import com.buildkt.pricetrack.server.respondWritten
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.put

/** `GET/PUT/DELETE` of [Supermarkets]. Must be inside `authenticate { }`. */
fun Route.supermarketRoutes(service: SupermarketService) {
    get(Supermarkets.ALL) {
        call.respond(service.visibleTo(call.currentUser.userId))
    }
    get(Supermarkets.BY_ID_PATTERN) {
        call.respond(service.get(call.currentUser.userId, call.parameters.uuid("id")))
    }
    put(Supermarkets.BY_ID_PATTERN) {
        val body = call.receive<SupermarketUpsertDto>()
        call.respondWritten(service.upsert(call.currentUser.userId, call.parameters.uuid("id"), body))
    }
    delete(Supermarkets.BY_ID_PATTERN) {
        service.delete(call.currentUser.userId, call.parameters.uuid("id"))
        call.respond(HttpStatusCode.NoContent)
    }
}

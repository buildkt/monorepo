package com.buildkt.pricetrack.server.product

import com.buildkt.backend.auth.currentUser
import com.buildkt.backend.core.int
import com.buildkt.backend.core.text
import com.buildkt.backend.core.uuid
import com.buildkt.pricetrack.api.ApiRoutes.Products
import com.buildkt.pricetrack.api.ProductUpsertDto
import com.buildkt.pricetrack.server.respondWritten
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.put

/** `GET/PUT/DELETE` of [Products]. Must be inside `authenticate { }`. */
fun Route.productRoutes(service: ProductService) {
    get(Products.ALL) {
        val parameters = call.request.queryParameters
        val products = service.page(
            offset = parameters.int(Products.OFFSET, default = 0, range = 0..Int.MAX_VALUE),
            limit = parameters.int(Products.LIMIT, default = DEFAULT_PAGE_SIZE, range = 1..Products.MAX_LIMIT),
            query = parameters.text(Products.QUERY),
            brand = parameters.text(Products.BRAND),
        )
        call.respond(products)
    }
    get(Products.BY_ID_PATTERN) {
        call.respond(service.get(call.parameters.uuid("id")))
    }
    put(Products.BY_ID_PATTERN) {
        val written = service.upsert(
            call.currentUser.userId,
            call.parameters.uuid("id"),
            call.receive<ProductUpsertDto>()
        )
        call.respondWritten(written)
    }
    delete(Products.BY_ID_PATTERN) {
        service.delete(call.currentUser.userId, call.parameters.uuid("id"))
        call.respond(HttpStatusCode.NoContent)
    }
}

private const val DEFAULT_PAGE_SIZE = 20

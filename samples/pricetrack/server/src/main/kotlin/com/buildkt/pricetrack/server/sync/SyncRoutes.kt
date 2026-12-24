package com.buildkt.pricetrack.server.sync

import com.buildkt.backend.auth.currentUser
import com.buildkt.backend.core.ApiException
import com.buildkt.backend.core.int
import com.buildkt.backend.core.text
import com.buildkt.backend.persistence.ChangeCursor
import com.buildkt.pricetrack.api.ApiRoutes.Sync
import com.buildkt.pricetrack.api.SyncPushDto
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post

/** Delta pull and batched push. Must be inside `authenticate { }`. */
fun Route.syncRoutes(service: SyncService) {
    get(Sync.CHANGES) {
        val parameters = call.request.queryParameters
        val cursor = parameters.text(Sync.SINCE)?.let {
            ChangeCursor.parse(it) ?: throw ApiException.badRequest("Parameter '${Sync.SINCE}' isn't a cursor")
        }
        val changes = service.changes(
            userId = call.currentUser.userId,
            cursor = cursor,
            limit = parameters.int(Sync.LIMIT, default = Sync.MAX_LIMIT, range = 1..Sync.MAX_LIMIT),
        )
        call.respond(changes)
    }
    post(Sync.PUSH) {
        call.respond(service.push(call.currentUser.userId, call.receive<SyncPushDto>().operations))
    }
}

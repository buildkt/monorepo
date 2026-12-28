package com.buildkt.pricetrack.server

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.response.respond

/** The result of an idempotent `PUT`: the stored resource, and whether the call created it (201) or replaced it. */
data class Written<T>(val value: T, val created: Boolean)

internal suspend inline fun <reified T : Any> ApplicationCall.respondWritten(written: Written<T>) =
    respond(if (written.created) HttpStatusCode.Created else HttpStatusCode.OK, written.value)

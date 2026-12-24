package com.buildkt.pricetrack.server

import com.buildkt.backend.auth.AuthErrorCodes
import com.buildkt.backend.core.CommonErrorCodes
import com.buildkt.pricetrack.api.ApiRoutes
import com.buildkt.pricetrack.api.ErrorCodes
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.serialization.json.JsonObject

/** The parts of the API contract the server doesn't get from `api-contract` types alone. */
class ContractTest : ServerTest() {

    @Test
    fun `every error code the backend libraries return is in the contract`() {
        val contract = constants(ErrorCodes::class)
        val server = constants(CommonErrorCodes::class) + constants(AuthErrorCodes::class)

        assertTrue(contract.containsAll(server), "Missing from ErrorCodes: ${server - contract}")
    }

    @Test
    fun `health and readiness answer without a token`() = api {
        assertEquals(HttpStatusCode.OK, client.get(ApiRoutes.HEALTH).status)
        val ready = client.get(ApiRoutes.READY)
        assertEquals(HttpStatusCode.OK, ready.status)
        assertEquals("ready", ready.body<JsonObject>()["status"].toString().trim('"'))
    }

    private fun constants(type: KClass<*>): Set<String> = type.java.declaredFields
        .filter { it.type == String::class.java && java.lang.reflect.Modifier.isStatic(it.modifiers) }
        .map { it.get(null) as String }
        .toSet()
}

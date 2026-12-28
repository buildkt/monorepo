package com.buildkt.pricetrack.server

import com.buildkt.pricetrack.api.ApiRoutes.Prices
import com.buildkt.pricetrack.api.ApiRoutes.Supermarkets
import com.buildkt.pricetrack.api.ErrorCodes
import com.buildkt.pricetrack.api.PriceDto
import com.buildkt.pricetrack.api.PriceUpsertDto
import com.buildkt.pricetrack.api.SessionDto
import com.buildkt.pricetrack.api.SupermarketDto
import com.buildkt.pricetrack.api.SupermarketUpsertDto
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.put
import io.ktor.http.HttpStatusCode
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals

class SupermarketAndPriceRoutesTest : ServerTest() {

    private val sharedId = "00000000-0000-0000-0000-000000000001"

    private fun insertSharedSupermarket() = sql(
        "INSERT INTO supermarkets (id, name, logo_uri, maps_link, owner_id, updated_at_millis) " +
            "VALUES ('$sharedId', 'Big Market', 'https://logo', 'https://maps', NULL, 1)",
    )

    @Test
    fun `users see the shared supermarkets and their own`() = api {
        insertSharedSupermarket()
        val ada = signUp("ada@example.com")
        val bob = signUp("bob@example.com")
        val adas = createSupermarket(ada, "Corner shop")

        val seenByAda = client.get(Supermarkets.ALL) { auth(ada) }.body<List<SupermarketDto>>()
        val seenByBob = client.get(Supermarkets.ALL) { auth(bob) }.body<List<SupermarketDto>>()

        assertEquals(
            listOf("Big Market" to null, "Corner shop" to ada.user.id),
            seenByAda.map {
                it.name to it.ownerId
            }
        )
        assertEquals(listOf("Big Market"), seenByBob.map { it.name })
        client.get(Supermarkets.byId(adas)) { auth(bob) }.assertError(HttpStatusCode.NotFound, ErrorCodes.NOT_FOUND)
    }

    @Test
    fun `only the owner changes a supermarket, nobody changes shared ones`() = api {
        insertSharedSupermarket()
        val ada = signUp("ada@example.com")
        val bob = signUp("bob@example.com")
        val adas = createSupermarket(ada, "Corner shop")

        client.put(Supermarkets.byId(sharedId)) {
            auth(ada)
            json(upsert("Mine now"))
        }
            .assertError(HttpStatusCode.Forbidden, ErrorCodes.FORBIDDEN)
        client.put(Supermarkets.byId(adas)) {
            auth(bob)
            json(upsert("Mine now"))
        }
            .assertError(HttpStatusCode.NotFound, ErrorCodes.NOT_FOUND)
        assertEquals(HttpStatusCode.NoContent, client.delete(Supermarkets.byId(adas)) { auth(bob) }.status)
        assertEquals(HttpStatusCode.OK, client.get(Supermarkets.byId(adas)) { auth(ada) }.status)

        assertEquals(
            HttpStatusCode.OK,
            client.put(Supermarkets.byId(adas)) {
                auth(ada)
                json(upsert("Shop"))
            }.status
        )
        assertEquals(HttpStatusCode.NoContent, client.delete(Supermarkets.byId(adas)) { auth(ada) }.status)
        client.get(Supermarkets.byId(adas)) { auth(ada) }.assertError(HttpStatusCode.NotFound, ErrorCodes.NOT_FOUND)
    }

    @Test
    fun `prices are private to the user who recorded them`() = api {
        insertSharedSupermarket()
        val ada = signUp("ada@example.com")
        val bob = signUp("bob@example.com")
        val milk = createProduct(ada, "Milk")
        val bread = createProduct(ada, "Bread")
        val priceId = UUID.randomUUID().toString()

        val created = client.put(Prices.byId(priceId)) {
            auth(ada)
            json(PriceUpsertDto(milk, sharedId, 199, 1_000))
        }
        client.put(Prices.byId(UUID.randomUUID().toString())) {
            auth(ada)
            json(PriceUpsertDto(bread, sharedId, 99, 2_000))
        }

        assertEquals(HttpStatusCode.Created, created.status)
        assertEquals(listOf(99L, 199L), prices(ada, "").map { it.amountCents })
        assertEquals(listOf(199L), prices(ada, "?productId=$milk").map { it.amountCents })
        assertEquals(emptyList(), prices(bob, ""))
        client.get(Prices.byId(priceId)) { auth(bob) }.assertError(HttpStatusCode.NotFound, ErrorCodes.NOT_FOUND)
        client.put(Prices.byId(priceId)) {
            auth(bob)
            json(PriceUpsertDto(milk, sharedId, 1, 1))
        }
            .assertError(HttpStatusCode.NotFound, ErrorCodes.NOT_FOUND)

        val updated = client.put(Prices.byId(priceId)) {
            auth(ada)
            json(PriceUpsertDto(milk, sharedId, 149, 1_000))
        }
        assertEquals(149, updated.body<PriceDto>().amountCents)
        assertEquals(HttpStatusCode.NoContent, client.delete(Prices.byId(priceId)) { auth(ada) }.status)
        assertEquals(listOf(99L), prices(ada, "").map { it.amountCents })
    }

    @Test
    fun `a price needs a known product and a supermarket the user can see`() = api {
        val ada = signUp("ada@example.com")
        val bob = signUp("bob@example.com")
        val milk = createProduct(ada, "Milk")
        val bobs = createSupermarket(bob, "Bob's shop")
        val adas = createSupermarket(ada, "Ada's shop")
        val id = UUID.randomUUID().toString()

        client.put(Prices.byId(id)) {
            auth(ada)
            json(PriceUpsertDto(UUID.randomUUID().toString(), adas, 1, 1))
        }
            .assertError(HttpStatusCode.BadRequest, ErrorCodes.UNKNOWN_PRODUCT)
        client.put(Prices.byId(id)) {
            auth(ada)
            json(PriceUpsertDto(milk, bobs, 1, 1))
        }
            .assertError(HttpStatusCode.BadRequest, ErrorCodes.UNKNOWN_SUPERMARKET)
        client.put(Prices.byId(id)) {
            auth(ada)
            json(PriceUpsertDto(milk, adas, -1, 1))
        }
            .assertError(HttpStatusCode.BadRequest, ErrorCodes.BAD_REQUEST)
    }

    private fun upsert(name: String) = SupermarketUpsertDto(name, "https://logo", "https://maps")

    private suspend fun Api.createSupermarket(session: SessionDto, name: String): String {
        val id = UUID.randomUUID().toString()
        val response = client.put(Supermarkets.byId(id)) {
            auth(session)
            json(upsert(name))
        }
        assertEquals(HttpStatusCode.Created, response.status)
        return id
    }

    private suspend fun Api.prices(session: SessionDto, query: String): List<PriceDto> =
        client.get(Prices.ALL + query) { auth(session) }.body()
}

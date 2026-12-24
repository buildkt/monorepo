package com.buildkt.pricetrack.server

import com.buildkt.pricetrack.api.ApiRoutes.Products
import com.buildkt.pricetrack.api.ErrorCodes
import com.buildkt.pricetrack.api.ProductDto
import com.buildkt.pricetrack.api.ProductUpsertDto
import com.buildkt.pricetrack.api.SessionDto
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.put
import io.ktor.http.HttpStatusCode
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

class ProductRoutesTest : ServerTest() {

    @Test
    fun `put creates, then replaces, a product`() = api {
        val session = signUp()
        val id = UUID.randomUUID().toString()

        val created = client.put(Products.byId(id)) {
            auth(session)
            json(ProductUpsertDto(name = " Milk "))
        }
        clock.advance(5.seconds)
        val replaced = client.put(Products.byId(id)) {
            auth(session)
            json(ProductUpsertDto(name = "Milk", brand = "Farm", barcode = "123", imagePath = "products/$id.jpg"))
        }

        assertEquals(HttpStatusCode.Created, created.status)
        assertEquals("Milk", created.body<ProductDto>().name)
        assertEquals(HttpStatusCode.OK, replaced.status)
        val product = client.get(Products.byId(id)) { auth(session) }.body<ProductDto>()
        assertEquals(ProductDto(id, "Milk", null, "123", "Farm", "products/$id.jpg", clock.millis()), product)
    }

    @Test
    fun `the list pages, searches name and brand, and filters by brand`() = api {
        val session = signUp()
        listOf("Apple juice" to "Sunny", "Banana" to "Tropic", "Cherry jam" to "Sunny", "100% juice" to null)
            .forEach { (name, brand) -> createProduct(session, name, brand) }

        assertEquals(listOf("100% juice", "Apple juice"), names(session, "?limit=2"))
        assertEquals(listOf("Banana", "Cherry jam"), names(session, "?offset=2&limit=2"))
        assertEquals(listOf("100% juice", "Apple juice"), names(session, "?query=JUICE"))
        assertEquals(listOf("Apple juice", "Cherry jam"), names(session, "?query=sun"))
        assertEquals(listOf("100% juice"), names(session, "?query=0%25"))
        assertEquals(listOf("Apple juice", "Cherry jam"), names(session, "?brand=Sunny"))
        client.get("${Products.ALL}?limit=101") {
            auth(session)
        }.assertError(HttpStatusCode.BadRequest, ErrorCodes.BAD_REQUEST)
    }

    @Test
    fun `delete hides the product, a later put brings it back`() = api {
        val session = signUp()
        val id = createProduct(session, "Milk")

        assertEquals(HttpStatusCode.NoContent, client.delete(Products.byId(id)) { auth(session) }.status)
        assertEquals(HttpStatusCode.NoContent, client.delete(Products.byId(id)) { auth(session) }.status)
        client.get(Products.byId(id)) { auth(session) }.assertError(HttpStatusCode.NotFound, ErrorCodes.NOT_FOUND)
        assertEquals(emptyList(), names(session, ""))

        val restored = client.put(Products.byId(id)) {
            auth(session)
            json(ProductUpsertDto(name = "Milk"))
        }
        assertEquals(HttpStatusCode.Created, restored.status)
        assertEquals(listOf("Milk"), names(session, ""))
    }

    @Test
    fun `everyone reads the catalog, only the creator changes a product`() = api {
        val ada = signUp("ada@example.com")
        val bob = signUp("bob@example.com")
        val id = createProduct(ada, "Milk")

        assertEquals(listOf("Milk"), names(bob, ""))
        client.put(Products.byId(id)) {
            auth(bob)
            json(ProductUpsertDto(name = "Cheese"))
        }
            .assertError(HttpStatusCode.Forbidden, ErrorCodes.FORBIDDEN)
        client.delete(Products.byId(id)) { auth(bob) }.assertError(HttpStatusCode.Forbidden, ErrorCodes.FORBIDDEN)
        assertEquals(listOf("Milk"), names(ada, ""))
    }

    @Test
    fun `invalid input is a 400`() = api {
        val session = signUp()

        client.put(Products.byId(UUID.randomUUID().toString())) {
            auth(session)
            json(ProductUpsertDto(name = " "))
        }
            .assertError(HttpStatusCode.BadRequest, ErrorCodes.BAD_REQUEST)
        client.put(Products.byId("not-a-uuid")) {
            auth(session)
            json(ProductUpsertDto(name = "Milk"))
        }
            .assertError(HttpStatusCode.BadRequest, ErrorCodes.BAD_REQUEST)
        client.put(Products.byId(UUID.randomUUID().toString())) {
            auth(session)
            json(ProductUpsertDto(name = "x".repeat(201)))
        }.assertError(HttpStatusCode.BadRequest, ErrorCodes.BAD_REQUEST)
    }

    private suspend fun Api.names(session: SessionDto, query: String): List<String> =
        client.get(Products.ALL + query) { auth(session) }.body<List<ProductDto>>().map { it.name }
}

suspend fun ServerTest.Api.createProduct(session: SessionDto, name: String, brand: String? = null): String {
    val id = UUID.randomUUID().toString()
    val response = client.put(Products.byId(id)) {
        auth(session)
        json(ProductUpsertDto(name = name, brand = brand))
    }
    assertEquals(HttpStatusCode.Created, response.status)
    return id
}

package com.buildkt.pricetrack.server

import com.buildkt.pricetrack.api.ApiRoutes.Prices
import com.buildkt.pricetrack.api.ApiRoutes.Products
import com.buildkt.pricetrack.api.ApiRoutes.Sync
import com.buildkt.pricetrack.api.ErrorCodes
import com.buildkt.pricetrack.api.PriceUpsertDto
import com.buildkt.pricetrack.api.ProductUpsertDto
import com.buildkt.pricetrack.api.SessionDto
import com.buildkt.pricetrack.api.SupermarketUpsertDto
import com.buildkt.pricetrack.api.SyncChangesDto
import com.buildkt.pricetrack.api.SyncEntity
import com.buildkt.pricetrack.api.SyncOperationDto
import com.buildkt.pricetrack.api.SyncOutcome
import com.buildkt.pricetrack.api.SyncPushDto
import com.buildkt.pricetrack.api.SyncResultDto
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpStatusCode
import java.util.UUID
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class SyncRoutesTest : ServerTest() {

    @Test
    fun `a pull returns what changed since the last one`() = api {
        val session = signUp()
        val milk = createProduct(session, "Milk")
        val first = pull(session)
        assertEquals(listOf("Milk"), first.products.map { it.name })
        assertEquals(SyncChangesDto(nextCursor = first.nextCursor), pull(session, first.nextCursor))

        createProduct(session, "Bread")
        client.delete(Products.byId(milk)) { auth(session) }

        val second = pull(session, first.nextCursor)
        assertEquals(listOf("Bread"), second.products.map { it.name })
        assertEquals(listOf(milk), second.deletedProductIds)
    }

    @Test
    fun `everyone pulls the catalog, only the owner their supermarkets and prices`() = api {
        val ada = signUp("ada@example.com")
        val bob = signUp("bob@example.com")
        sql(
            "INSERT INTO supermarkets (id, name, logo_uri, maps_link, updated_at_millis) " +
                "VALUES ('${UUID.randomUUID()}', 'Shared', 'logo', 'maps', 0)",
        )
        push(ada, supermarket("Ada's"), product("Milk")).let { (shop, milk) ->
            push(ada, price(milk.id, shop.id))
        }

        val forAda = pull(ada)
        assertEquals(setOf("Shared", "Ada's"), forAda.supermarkets.map { it.name }.toSet())
        assertEquals(1, forAda.prices.size)
        val forBob = pull(bob)
        assertEquals(listOf("Shared"), forBob.supermarkets.map { it.name })
        assertEquals(listOf("Milk"), forBob.products.map { it.name })
        assertEquals(emptyList(), forBob.prices)
    }

    @Test
    fun `pages never bring a price before its product and supermarket`() = api {
        val session = signUp()
        val (shop, milk) = push(session, supermarket("Shop"), product("Milk"))
        push(session, price(milk.id, shop.id))
        // Edited after the price, so their changes come after it
        clock.advance(1.seconds)
        push(session, product("Oat milk", milk.id), supermarket("Corner shop", shop.id))

        val page = pull(session, limit = 1)

        assertEquals(1, page.prices.size)
        assertEquals(listOf("Oat milk"), page.products.map { it.name })
        assertEquals(listOf("Corner shop"), page.supermarkets.map { it.name })
        assertTrue(page.hasMore)
    }

    @Test
    fun `the last edit wins, whichever device syncs last`() = api {
        val session = signUp()
        val milk = product("Milk")
        push(session, milk)
        val edited = clock.millis()
        clock.advance(10.minutes)

        val newer = push(session, product("Newer", milk.id, at = edited + 2_000)).single()
        val older = push(session, product("Older", milk.id, at = edited + 1_000)).single()

        assertEquals(SyncOutcome.APPLIED, newer.outcome)
        assertEquals(SyncOutcome.STALE, older.outcome)
        assertEquals("Newer", older.product?.name)
        assertEquals("Newer", pull(session).products.single().name)
    }

    @Test
    fun `a clock set to the future can't block later edits`() = api {
        val session = signUp()
        val milk = product("Milk", at = clock.millis() + 365.days.inWholeMilliseconds)
        push(session, milk)
        clock.advance(1.seconds)

        assertEquals(SyncOutcome.APPLIED, push(session, product("Fixed", milk.id)).single().outcome)
    }

    @Test
    fun `an operation that fails is reported and doesn't stop the rest`() = api {
        val ada = signUp("ada@example.com")
        val bob = signUp("bob@example.com")
        val milk = product("Milk")
        push(ada, milk)

        val results = push(
            bob,
            product("Bob's milk", milk.id),
            product(" "),
            price(UUID.randomUUID().toString(), UUID.randomUUID().toString()),
            SyncOperationDto(SyncEntity.PRODUCT, "not-a-uuid", clock.millis(), isDelete = true),
            SyncOperationDto(SyncEntity.PRODUCT, UUID.randomUUID().toString(), clock.millis()),
            product("Bread"),
        )

        assertEquals(
            listOf(
                ErrorCodes.FORBIDDEN,
                ErrorCodes.BAD_REQUEST,
                ErrorCodes.UNKNOWN_PRODUCT,
                ErrorCodes.BAD_REQUEST,
                ErrorCodes.BAD_REQUEST,
                null,
            ),
            results.map { it.errorCode },
        )
        assertEquals("Milk", results.first().product?.name)
        assertEquals("Bread", results.last().product?.name)
    }

    @Test
    fun `a supermarket without a logo syncs`() = api {
        val session = signUp()
        val shop = supermarket("Shop")

        val result = push(session, shop.copy(supermarket = shop.supermarket?.copy(logoUri = ""))).single()

        assertEquals(SyncOutcome.APPLIED, result.outcome)
        assertEquals("", pull(session).supermarkets.single().logoUri)
    }

    @Test
    fun `a product with only a helper text syncs`() = api {
        val session = signUp()
        val milk = product("Milk")

        val unnamed = milk.copy(product = ProductUpsertDto(name = "", helperText = "The blue carton"))

        assertEquals(SyncOutcome.APPLIED, push(session, unnamed).single().outcome)
        assertEquals("The blue carton", pull(session).products.single().helperText)
    }

    @Test
    fun `another user's price is not there`() = api {
        val ada = signUp("ada@example.com")
        val bob = signUp("bob@example.com")
        val (shop, milk) = push(ada, supermarket("Shop"), product("Milk"))
        val price = price(milk.id, shop.id)
        push(ada, price)

        val deleted = push(bob, price.copy(price = null, isDelete = true)).single()

        assertNull(deleted.price)
        assertEquals(HttpStatusCode.OK, client.get(Prices.byId(price.id)) { auth(ada) }.status)
    }

    @Test
    fun `pushing the same batch twice changes nothing more`() = api {
        val session = signUp()
        val batch = arrayOf(supermarket("Shop"), product("Milk"))

        val first = push(session, *batch)
        assertEquals(first, push(session, *batch))
        assertEquals(1, pull(session).products.size)
    }

    @Test
    fun `a restored product brings its prices back`() = api {
        val session = signUp()
        val (shop, milk) = push(session, supermarket("Shop"), product("Milk"))
        push(session, price(milk.id, shop.id))
        client.delete(Products.byId(milk.id)) { auth(session) }
        val cursor = pull(session).nextCursor

        client.put(Products.byId(milk.id)) {
            auth(session)
            json(ProductUpsertDto("Milk"))
        }

        assertEquals(1, pull(session, cursor).prices.size)
    }

    @Test
    fun `a device that missed purged deletions starts over`() = api {
        val session = signUp()
        val milk = createProduct(session, "Milk")
        val old = pull(session).nextCursor
        client.delete(Products.byId(milk)) { auth(session) }
        createProduct(session, "Bread")
        val current = pull(session).nextCursor
        clock.advance(91.days)
        val fresh = signIn("ada@example.com")

        assertEquals(1, sync.purgeDeleted(90.days))

        client.get("${Sync.CHANGES}?${Sync.SINCE}=$old") { auth(fresh) }
            .assertError(HttpStatusCode.Gone, ErrorCodes.SYNC_CURSOR_EXPIRED)
        assertEquals(current, pull(fresh, current).nextCursor)
        assertEquals(emptyList(), pull(fresh).deletedProductIds)
    }

    @Test
    fun `a new device gets every page after a purge`() = api {
        val session = signUp()
        repeat(3) { createProduct(session, "Product $it") }
        client.delete(Products.byId(createProduct(session, "Gone"))) { auth(session) }
        clock.advance(91.days)
        assertEquals(1, sync.purgeDeleted(90.days))
        val fresh = signIn("ada@example.com")

        val names = mutableListOf<String>()
        var cursor: String? = null
        do {
            val page = pull(fresh, cursor, limit = 1)
            names += page.products.map { it.name }
            cursor = page.nextCursor
        } while (page.hasMore)

        assertEquals(listOf("Product 0", "Product 1", "Product 2"), names)
        assertEquals(cursor, pull(fresh, cursor).nextCursor)
    }

    @Test
    fun `purging what another user deleted doesn't make a device start over`() = api {
        val ada = signUp("ada@example.com")
        val bob = signUp("bob@example.com")
        val (shop, milk) = push(ada, supermarket("Shop"), product("Milk"))
        val price = price(milk.id, shop.id)
        push(ada, price)
        push(ada, price.copy(price = null, isDelete = true))
        val cursor = pull(bob).nextCursor
        clock.advance(91.days)
        assertEquals(1, sync.purgeDeleted(90.days))

        assertEquals(cursor, pull(signIn("bob@example.com"), cursor).nextCursor)
    }

    @Test
    fun `purging keeps a deleted product that still has a price`() = api {
        val session = signUp()
        val (shop, milk) = push(session, supermarket("Shop"), product("Milk"))
        push(session, price(milk.id, shop.id))
        client.delete(Products.byId(milk.id)) { auth(session) }
        clock.advance(91.days)

        assertEquals(0, sync.purgeDeleted(90.days))
    }

    @Test
    fun `sync needs a session and sane parameters`() = api {
        assertEquals(HttpStatusCode.Unauthorized, client.get(Sync.CHANGES).status)
        val session = signUp()
        listOf("${Sync.LIMIT}=501", "${Sync.SINCE}=yesterday").forEach {
            client.get("${Sync.CHANGES}?$it") { auth(session) }
                .assertError(HttpStatusCode.BadRequest, ErrorCodes.BAD_REQUEST)
        }
        val tooMany = List(Sync.MAX_OPERATIONS + 1) { product("Milk") }
        pushRaw(session, tooMany).assertError(HttpStatusCode.BadRequest, ErrorCodes.BAD_REQUEST)
    }

    /** Two devices edit, delete and sync in random order; once both have synced, both hold what the server holds. */
    @Test
    fun `two devices always end up the same`() = api {
        val session = signUp()
        val ids = List(4) { UUID.randomUUID().toString() }
        repeat(5) { seed ->
            val random = Random(seed)
            val devices = List(2) { Device(session) }
            repeat(40) {
                clock.advance(1.seconds)
                val device = devices.random(random)
                when (random.nextInt(4)) {
                    0 -> device.edit(SyncOperationDto(SyncEntity.PRODUCT, ids.random(random), clock.millis(), true))
                    1 -> device.sync(this, limit = random.nextInt(1, 4))
                    else -> device.edit(product("Name $it", ids.random(random)))
                }
            }
            repeat(2) { devices.forEach { it.sync(this, limit = 2) } }

            val server = pull(session).products.associate { it.id to it.name }
            devices.forEach { assertEquals(server, it.products, "seed $seed") }
        }
    }

    private inner class Device(private val session: SessionDto) {
        val products = mutableMapOf<String, String>()
        private val pending = linkedMapOf<String, SyncOperationDto>()
        private var cursor: String? = null

        fun edit(operation: SyncOperationDto) {
            pending[operation.id] = operation
            store(operation.id, operation.product?.name)
        }

        suspend fun sync(api: Api, limit: Int) {
            if (pending.isNotEmpty()) {
                api.push(session, *pending.values.toTypedArray()).forEach { store(it.id, it.product?.name) }
                pending.clear()
            }
            do {
                val changes = api.pull(session, cursor, limit)
                changes.products.forEach { store(it.id, it.name) }
                changes.deletedProductIds.forEach { store(it, null) }
                cursor = changes.nextCursor
            } while (changes.hasMore)
        }

        private fun store(id: String, name: String?) {
            if (name == null) products.remove(id) else products[id] = name
        }
    }

    private fun product(name: String, id: String = UUID.randomUUID().toString(), at: Long = clock.millis()) =
        SyncOperationDto(SyncEntity.PRODUCT, id, at, product = ProductUpsertDto(name))

    private fun supermarket(name: String, id: String = UUID.randomUUID().toString()) = SyncOperationDto(
        SyncEntity.SUPERMARKET,
        id,
        clock.millis(),
        supermarket = SupermarketUpsertDto(name, logoUri = "logo", mapsLink = "maps"),
    )

    private fun price(productId: String, supermarketId: String) = SyncOperationDto(
        SyncEntity.PRICE,
        UUID.randomUUID().toString(),
        clock.millis(),
        price = PriceUpsertDto(productId, supermarketId, amountCents = 199, recordedAtMillis = 1),
    )

    private suspend fun Api.pushRaw(session: SessionDto, operations: List<SyncOperationDto>): HttpResponse =
        client.post(Sync.PUSH) {
            auth(session)
            json(SyncPushDto(operations))
        }

    private suspend fun Api.push(session: SessionDto, vararg operations: SyncOperationDto): List<SyncResultDto> =
        pushRaw(session, operations.toList()).body()

    private suspend fun Api.pull(session: SessionDto, since: String? = null, limit: Int = 500): SyncChangesDto =
        client.get("${Sync.CHANGES}?${Sync.SINCE}=${since.orEmpty()}&${Sync.LIMIT}=$limit") { auth(session) }.body()
}

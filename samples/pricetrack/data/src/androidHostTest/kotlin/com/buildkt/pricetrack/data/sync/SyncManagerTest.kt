package com.buildkt.pricetrack.data.sync

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.buildkt.pricetrack.api.ErrorCodes
import com.buildkt.pricetrack.api.PriceDto
import com.buildkt.pricetrack.api.ProductDto
import com.buildkt.pricetrack.api.SupermarketDto
import com.buildkt.pricetrack.api.SyncChangesDto
import com.buildkt.pricetrack.api.SyncEntity
import com.buildkt.pricetrack.api.SyncOperationDto
import com.buildkt.pricetrack.api.SyncOutcome
import com.buildkt.pricetrack.api.SyncResultDto
import com.buildkt.pricetrack.data.local.PendingSyncState
import com.buildkt.pricetrack.data.local.PriceEntity
import com.buildkt.pricetrack.data.local.PriceTrackDatabase
import com.buildkt.pricetrack.data.local.ProductEntity
import com.buildkt.pricetrack.data.local.SessionManager
import com.buildkt.pricetrack.data.local.SupermarketEntity
import com.buildkt.pricetrack.data.local.SyncStateEntity
import com.buildkt.pricetrack.data.local.UnencryptedTokens
import com.buildkt.pricetrack.data.remote.SyncCursorExpiredException
import com.buildkt.pricetrack.data.remote.SyncRemoteDataSource
import com.buildkt.pricetrack.domain.Session
import java.io.IOException
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36]) // The newest SDK Robolectric 4.16 emulates
class SyncManagerTest {

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val database = Room.inMemoryDatabaseBuilder(context, PriceTrackDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    private val products = database.productDao()
    private val supermarkets = database.supermarketDao()
    private val prices = database.priceDao()
    private val session = FakeSession()
    private val remote = FakeRemote()
    private val sync = SyncManager(context, database, remote, session, Dispatchers.Unconfined)

    @After
    fun tearDown() = database.close()

    @Test
    fun `sends parents before prices and deletes in the opposite order`() = runBlocking<Unit> {
        seed()
        products.upsert(product("p2", pending = PendingSyncState.PENDING_CREATE))
        supermarkets.upsert(supermarket("s2", pending = PendingSyncState.PENDING_CREATE))
        prices.upsert(price("c2", "p2", "s2", pending = PendingSyncState.PENDING_CREATE))
        prices.markDeleted("c1")
        products.markDeleted("p1")
        supermarkets.markDeleted("s1")

        sync.syncNow()

        assertEquals(listOf("s2", "p2", "c2", "c1", "p1", "s1"), remote.pushed.map { it.id })
        assertEquals(listOf(false, false, false, true, true, true), remote.pushed.map { it.isDelete })
        assertEquals(PendingSyncState.SYNCED, prices.getByIdRaw("c2")?.pendingSyncState)
        assertNull(products.getByIdRaw("p1"), "deleted on the server too, so gone here")
    }

    @Test
    fun `many edits go in several batches`() = runBlocking<Unit> {
        repeat(450) { products.upsert(product("p$it", pending = PendingSyncState.PENDING_CREATE)) }

        sync.syncNow()

        assertEquals(listOf(200, 200, 50), remote.batches.map { it.size })
        assertTrue(products.getPendingSyncProducts().isEmpty())
    }

    @Test
    fun `an edit made while the push ran is kept for the next sync`() = runBlocking<Unit> {
        products.upsert(product("p1", name = "First", at = 100, pending = PendingSyncState.PENDING_UPDATE))
        remote.duringPush = {
            products.upsert(product("p1", name = "Second", at = 200, pending = PendingSyncState.PENDING_UPDATE))
        }

        sync.syncNow()
        assertEquals("Second", products.getById("p1")?.name)
        assertEquals(PendingSyncState.PENDING_UPDATE, products.getById("p1")?.pendingSyncState)

        remote.duringPush = {}
        sync.syncNow()
        assertEquals("Second", remote.pushed.last().product?.name)
        assertEquals(PendingSyncState.SYNCED, products.getById("p1")?.pendingSyncState)
    }

    @Test
    fun `when the server has a newer edit, it wins`() = runBlocking<Unit> {
        hasSyncedBefore()
        products.upsert(product("p1", name = "Mine", at = 100, pending = PendingSyncState.PENDING_UPDATE))
        remote.answer = { SyncResultDto(it.id, SyncOutcome.STALE, product = productDto("p1", "Theirs", at = 200)) }

        sync.syncNow()

        assertEquals("Theirs", products.getById("p1")?.name)
        assertEquals(PendingSyncState.SYNCED, products.getById("p1")?.pendingSyncState)
    }

    @Test
    fun `an edit the user may not make is undone, one the server can't read is kept`() = runBlocking<Unit> {
        hasSyncedBefore()
        products.upsert(product("theirs", name = "Mine", pending = PendingSyncState.PENDING_UPDATE))
        products.upsert(product("odd", name = "", pending = PendingSyncState.PENDING_UPDATE))
        remote.answer = {
            if (it.id == "theirs") {
                val original = productDto("theirs", "Original")
                SyncResultDto(it.id, SyncOutcome.REJECTED, ErrorCodes.FORBIDDEN, product = original)
            } else {
                SyncResultDto(it.id, SyncOutcome.REJECTED, ErrorCodes.BAD_REQUEST)
            }
        }

        sync.syncNow()

        assertEquals("Original", products.getById("theirs")?.name)
        assertEquals(listOf("odd"), products.getPendingSyncProducts().map { it.id })
    }

    @Test
    fun `a price waits for its product to reach the server, but not for one that's gone`() = runBlocking<Unit> {
        seed()
        products.upsert(product("odd", pending = PendingSyncState.PENDING_CREATE))
        prices.upsert(price("waits", "odd", "s1", pending = PendingSyncState.PENDING_CREATE))
        prices.upsert(price("orphan", "p1", "s1", pending = PendingSyncState.PENDING_CREATE))
        remote.answer = {
            val code = if (it.entity == SyncEntity.PRICE) ErrorCodes.UNKNOWN_PRODUCT else ErrorCodes.BAD_REQUEST
            SyncResultDto(it.id, SyncOutcome.REJECTED, code)
        }

        sync.syncNow()

        assertNotNull(prices.getById("waits"))
        assertNull(prices.getById("orphan"))
    }

    @Test
    fun `pulls every page and continues from the last cursor next time`() = runBlocking<Unit> {
        remote.pages += SyncChangesDto(
            products = listOf(productDto("p1", "Milk")),
            supermarkets = listOf(supermarketDto("s1")),
            nextCursor = "5",
            hasMore = true,
        )
        remote.pages += SyncChangesDto(prices = listOf(priceDto("c1", "p1", "s1")), nextCursor = "7")
        sync.syncNow()

        remote.pages += SyncChangesDto(deletedPriceIds = listOf("c1"), nextCursor = "9")
        sync.syncNow()

        assertEquals(listOf(null, "5", "7"), remote.cursors)
        assertEquals("Milk", products.getById("p1")?.name)
        assertNull(prices.getByIdRaw("c1"))
        assertEquals("9", database.syncStateDao().getCursor())
    }

    @Test
    fun `updating a product keeps its prices`() = runBlocking<Unit> {
        seed()
        remote.pages += SyncChangesDto(products = listOf(productDto("p1", "Renamed", at = 500)), nextCursor = "2")

        sync.syncNow()

        assertEquals("Renamed", products.getById("p1")?.name)
        assertNotNull(prices.getById("c1"))
    }

    @Test
    fun `a pull keeps edits that haven't been sent`() = runBlocking<Unit> {
        seed()
        products.upsert(product("p1", name = "Unsent", at = 900, pending = PendingSyncState.PENDING_UPDATE))
        remote.answer = { SyncResultDto(it.id, SyncOutcome.REJECTED, ErrorCodes.BAD_REQUEST) }
        remote.pages += SyncChangesDto(products = listOf(productDto("p1", "Older", at = 500)), nextCursor = "2")
        remote.pages += SyncChangesDto(deletedProductIds = listOf("p1"), nextCursor = "3")

        sync.syncNow()
        sync.syncNow()

        assertEquals("Unsent", products.getById("p1")?.name)
    }

    @Test
    fun `an expired cursor starts over, dropping what was deleted meanwhile but no unsent edit`() = runBlocking<Unit> {
        seed()
        products.upsert(product("gone"))
        products.upsert(product("unsent", pending = PendingSyncState.PENDING_CREATE))
        remote.answer = { SyncResultDto(it.id, SyncOutcome.REJECTED, ErrorCodes.BAD_REQUEST) }
        database.syncStateDao().save(SyncStateEntity(cursor = "3"))
        remote.expiredCursor = "3"
        remote.pages += SyncChangesDto(products = listOf(productDto("p1", "Milk")), nextCursor = "40")

        sync.syncNow()

        assertEquals(listOf("3", null), remote.cursors)
        assertNull(products.getByIdRaw("gone"))
        assertNotNull(products.getById("p1"))
        assertNotNull(products.getById("unsent"))
        assertEquals("40", database.syncStateDao().getCursor())
    }

    @Test
    fun `offline nothing is lost and the sync reports it`() = runBlocking<Unit> {
        products.upsert(product("p1", pending = PendingSyncState.PENDING_CREATE))
        remote.answer = { throw IOException("offline") }

        assertFalse(sync.sync())

        assertEquals(listOf("p1"), products.getPendingSyncProducts().map { it.id })
    }

    @Test
    fun `signed out it does nothing, and an answer for a user who left is dropped`() = runBlocking<Unit> {
        remote.pages += SyncChangesDto(products = listOf(productDto("p1", "Milk")), nextCursor = "1")
        remote.duringPull = { session.current.value = null }

        assertTrue(sync.sync())
        assertNull(products.getByIdRaw("p1"))

        assertTrue(sync.sync())
        assertEquals(1, remote.cursors.size, "no request without a session")
    }

    /** Without this, the first pull drops every synced row, as the server is about to send them all. */
    private suspend fun hasSyncedBefore() = database.syncStateDao().save(SyncStateEntity(cursor = "1"))

    /** A product with a price at a supermarket, all synced. */
    private suspend fun seed() {
        hasSyncedBefore()
        products.upsert(product("p1"))
        supermarkets.upsert(supermarket("s1"))
        prices.upsert(price("c1", "p1", "s1"))
    }

    private fun product(
        id: String,
        name: String = "Product $id",
        at: Long = 100,
        pending: PendingSyncState = PendingSyncState.SYNCED,
    ) = ProductEntity(id = id, name = name, helperText = null, updatedAtMillis = at, pendingSyncState = pending)

    private fun supermarket(id: String, pending: PendingSyncState = PendingSyncState.SYNCED) = SupermarketEntity(
        id = id,
        name = "Supermarket $id",
        logoUri = "",
        mapsLink = "",
        userId = null,
        updatedAtMillis = 100,
        pendingSyncState = pending,
    )

    private fun price(
        id: String,
        productId: String,
        supermarketId: String,
        pending: PendingSyncState = PendingSyncState.SYNCED,
    ) = PriceEntity(
        id = id,
        productId = productId,
        supermarketId = supermarketId,
        amountCents = 199,
        recordedAtMillis = 1,
        updatedAtMillis = 100,
        pendingSyncState = pending,
    )
}

private fun productDto(id: String, name: String, at: Long = 100) =
    ProductDto(id = id, name = name, updatedAtMillis = at)

private fun supermarketDto(id: String) =
    SupermarketDto(id = id, name = "Supermarket $id", logoUri = "", mapsLink = "", updatedAtMillis = 100)

private fun priceDto(id: String, productId: String, supermarketId: String) = PriceDto(
    id = id,
    productId = productId,
    supermarketId = supermarketId,
    amountCents = 199,
    recordedAtMillis = 1,
    updatedAtMillis = 100,
)

private class FakeSession : SessionManager(UnusedDataStore, UnencryptedTokens) {
    val current = MutableStateFlow<Session?>(Session("access", "refresh", userId = "user-1"))
    override val session: Flow<Session?> = current
}

private object UnusedDataStore : DataStore<Preferences> {
    override val data: Flow<Preferences> = emptyFlow()

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences) = error("Not needed")
}

/** Applies every operation and has no changes to pull, unless a test says otherwise. */
private class FakeRemote : SyncRemoteDataSource {
    val batches = mutableListOf<List<SyncOperationDto>>()
    val pushed get() = batches.flatten()
    val cursors = mutableListOf<String?>()
    val pages = ArrayDeque<SyncChangesDto>()

    var answer: (SyncOperationDto) -> SyncResultDto = ::applied
    var duringPush: suspend () -> Unit = {}
    var duringPull: suspend () -> Unit = {}
    var expiredCursor: String? = null

    override suspend fun push(operations: List<SyncOperationDto>): List<SyncResultDto> {
        batches += operations
        duringPush()
        return operations.map(answer)
    }

    override suspend fun changes(cursor: String?): SyncChangesDto {
        cursors += cursor
        if (cursor != null && cursor == expiredCursor) throw SyncCursorExpiredException()
        duringPull()
        return pages.removeFirstOrNull() ?: SyncChangesDto(nextCursor = cursor ?: "0")
    }

    private fun applied(operation: SyncOperationDto): SyncResultDto {
        val result = SyncResultDto(operation.id, SyncOutcome.APPLIED)
        if (operation.isDelete) return result
        val at = operation.updatedAtMillis
        return result.copy(
            product = operation.product?.let { ProductDto(id = operation.id, name = it.name, updatedAtMillis = at) },
            supermarket = operation.supermarket?.let {
                SupermarketDto(operation.id, it.name, it.logoUri, it.mapsLink, updatedAtMillis = at)
            },
            price = operation.price?.let {
                PriceDto(operation.id, it.productId, it.supermarketId, it.amountCents, it.recordedAtMillis, at)
            },
        )
    }
}

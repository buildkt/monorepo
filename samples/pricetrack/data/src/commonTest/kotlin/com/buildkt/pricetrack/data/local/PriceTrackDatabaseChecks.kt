package com.buildkt.pricetrack.data.local

import androidx.paging.PagingSource
import androidx.paging.PagingSource.LoadParams
import androidx.paging.PagingSource.LoadResult
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

/*
 * What the app relies on from its database, checked on each platform's SQLite: Android's own and the one bundled with
 * the desktop app. Functions rather than tests, because Robolectric only runs JUnit 4 tests and desktop runs JUnit 5.
 */

/** Changes made offline are readable at once and stay queued for the sync, deletions included. */
internal suspend fun PriceTrackDatabase.checkOfflineSupermarketChanges() {
    val dao = supermarketDao()
    dao.upsert(supermarket(id = "1", name = "Jumbo"))
    dao.upsert(supermarket(id = "2", name = "Albert Heijn", state = PendingSyncState.PENDING_CREATE))
    assertEquals(listOf("Albert Heijn", "Jumbo"), dao.getAll().map { it.name })

    dao.upsert(supermarket(id = "2", name = "AH", state = PendingSyncState.PENDING_UPDATE))
    dao.markDeleted(id = "1", nowMillis = 5)

    assertEquals(listOf("AH"), dao.getAll().map { it.name })
    assertNull(dao.getById("1"))
    assertEquals(
        mapOf("1" to PendingSyncState.PENDING_DELETE, "2" to PendingSyncState.PENDING_UPDATE),
        dao.getPendingSyncSupermarkets().associate { it.id to it.pendingSyncState },
    )
}

/** Full-text search (FTS4), which SQLite has only when it's built with it, and the lowest price of each product. */
internal suspend fun PriceTrackDatabase.checkProductSearch() {
    supermarketDao().upsert(supermarket(id = "s", name = "Jumbo"))
    productDao().upsert(product(id = "1", name = "Whole milk", brand = "Campina"))
    productDao().upsert(product(id = "2", name = "Oat milk", brand = "Oatly"))
    productDao().upsert(product(id = "3", name = "Bread", brand = "Oatly"))
    priceDao().upsert(price(id = "a", productId = "1", cents = 199))
    priceDao().upsert(price(id = "b", productId = "1", cents = 149))

    val milk = productDao().searchPagedAllWithMinPrice(query = "mil*").firstPage()
    assertEquals(listOf("Oat milk" to null, "Whole milk" to 149L), milk.map { it.name to it.minPriceCents })

    val oatlyMilk = productDao().searchPagedAllWithMinPriceAndBrand(query = "mil*", brand = "Oatly").firstPage()
    assertEquals(listOf("Oat milk"), oatlyMilk.map { it.name })
}

/** SQLite ignores foreign keys unless they are turned on for the connection. */
internal suspend fun PriceTrackDatabase.checkPricesGoWithTheirProduct() {
    supermarketDao().upsert(supermarket(id = "s", name = "Jumbo"))
    productDao().upsert(product(id = "1", name = "Milk"))
    priceDao().upsert(price(id = "a", productId = "1", cents = 199))

    productDao().deleteById("1")

    assertNull(priceDao().getByIdRaw("a"))
}

/** A sync writes in a transaction: a failed one leaves nothing behind, and a list on screen shows a successful one. */
internal suspend fun PriceTrackDatabase.checkTransactions() {
    assertFailsWith<IllegalStateException> {
        inTransaction {
            productDao().upsert(product(id = "1", name = "Milk"))
            error("The sync failed")
        }
    }
    assertNull(productDao().getById("1"))

    val list = productDao().getPagedAllWithMinPrice()
    assertEquals(emptyList(), list.firstPage())
    val refreshed = CompletableDeferred<Unit>()
    list.registerInvalidatedCallback { refreshed.complete(Unit) }

    inTransaction { productDao().upsert(product(id = "1", name = "Milk")) }

    // In real time, as Room tells the list from a thread of its own
    withContext(Dispatchers.Default) { withTimeout(10.seconds) { refreshed.await() } }
    assertEquals(listOf("Milk"), productDao().getPagedAllWithMinPrice().firstPage().map { it.name })
}

private fun supermarket(id: String, name: String, state: PendingSyncState = PendingSyncState.SYNCED) =
    SupermarketEntity(id = id, name = name, logoUri = "", mapsLink = "", userId = null, pendingSyncState = state)

private fun product(id: String, name: String, brand: String? = null) =
    ProductEntity(id = id, name = name, helperText = null, brand = brand)

private fun price(id: String, productId: String, cents: Long) =
    PriceEntity(id = id, productId = productId, supermarketId = "s", amountCents = cents, recordedAtMillis = 1)

private suspend fun <T : Any> PagingSource<Int, T>.firstPage(): List<T> {
    val result = load(LoadParams.Refresh(key = null, loadSize = 10, placeholdersEnabled = false))
    return assertIs<LoadResult.Page<Int, T>>(result).data
}

package com.buildkt.pricetrack.data.local

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The shared database on Android's SQLite. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36]) // The newest SDK Robolectric 4.16 emulates
class AndroidDatabaseTest {

    private val database = Room
        .inMemoryDatabaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            PriceTrackDatabase::class.java,
        )
        .build()

    @After
    fun close() = database.close()

    @Test
    fun `offline supermarket changes stay queued`() = runTest { database.checkOfflineSupermarketChanges() }

    @Test
    fun `products are found by the start of a word`() = runTest { database.checkProductSearch() }

    @Test
    fun `deleting a product deletes its prices`() = runTest { database.checkPricesGoWithTheirProduct() }

    @Test
    fun `transactions roll back on failure and refresh lists on success`() = runTest { database.checkTransactions() }
}

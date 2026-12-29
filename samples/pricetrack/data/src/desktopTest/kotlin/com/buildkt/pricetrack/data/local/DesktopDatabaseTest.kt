package com.buildkt.pricetrack.data.local

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.io.TempDir

/** The shared database on the SQLite bundled with the desktop app. */
class DesktopDatabaseTest {

    @TempDir
    lateinit var folder: Path

    @Test
    fun `offline supermarket changes stay queued`() = withDatabase { checkOfflineSupermarketChanges() }

    @Test
    fun `products are found by the start of a word`() = withDatabase { checkProductSearch() }

    @Test
    fun `deleting a product deletes its prices`() = withDatabase { checkPricesGoWithTheirProduct() }

    @Test
    fun `transactions roll back on failure and refresh lists on success`() = withDatabase { checkTransactions() }

    @Test
    fun `data survives a restart, in a folder created on first use`() = runTest {
        val file = folder.resolve("PriceTrack").resolve("price_track.db")
        val supermarket = SupermarketEntity(id = "1", name = "Jumbo", logoUri = "", mapsLink = "", userId = null)

        open(file).use { it.supermarketDao().upsert(supermarket) }

        assertEquals(listOf(supermarket), open(file).use { it.supermarketDao().getAll() })
    }

    /** The desktop counterpart of Android's `PriceTrackMigrationTest`: Room checks the result against the entities. */
    @Test
    fun `every exported version migrates to the current schema`() = runTest {
        for (version in PriceTrackMigrations.FIRST_EXPORTED_VERSION..PriceTrackMigrations.VERSION) {
            val file = folder.resolve("migration-from-$version.db")
            MigrationTestHelper(
                schemaDirectoryPath = Path.of("schemas"),
                databasePath = file,
                driver = BundledSQLiteDriver(),
                databaseClass = PriceTrackDatabase::class,
            ).createDatabase(version).use { connection ->
                connection.execSQL(
                    "INSERT INTO supermarkets " +
                        "(id, name, logoUri, mapsLink, updatedAtMillis, pendingSyncState, isDeleted) " +
                        "VALUES ('1', 'Jumbo', '', '', 1, 'PENDING_CREATE', 0)",
                )
            }

            // Changes still waiting to sync must survive
            val pending = open(file).use { it.supermarketDao().getPendingSyncSupermarkets() }
            assertEquals(listOf("Jumbo"), pending.map { it.name }, "from version $version")
        }
    }

    private fun withDatabase(check: suspend PriceTrackDatabase.() -> Unit) = runTest {
        open(folder.resolve("test.db")).use { it.check() }
    }

    private fun open(file: Path) = openPriceTrackDatabase(file, queryDispatcher = Dispatchers.IO)

    /** `RoomDatabase` isn't `AutoCloseable`. An open file would also stop Windows from deleting the folder. */
    private inline fun <T> PriceTrackDatabase.use(block: (PriceTrackDatabase) -> T): T = try {
        block(this)
    } finally {
        close()
    }
}

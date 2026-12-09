package com.buildkt.pricetrack.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.platform.app.InstrumentationRegistry
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Migrates a database created from every exported schema (`data/schemas/`) to the current version, the way the app
 * opens it: a version bump without a migration in [PriceTrackMigrations.ALL], or a migration that leaves the schema
 * different from the entities, fails here instead of on users' devices.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35]) // Robolectric needs Java 21 for 36; the toolchain is 17
class PriceTrackMigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        PriceTrackDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory(),
    )

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    /**
     * The database's absolute path, used as its name: the helper checks the name it was given against the path it
     * opens, which only matches a bare name where the path separator is `/` (not on Windows).
     */
    private fun databaseFile(name: String): String = context.getDatabasePath(name).absolutePath

    @Test
    fun `every exported version migrates to the current schema`() {
        for (version in PriceTrackMigrations.FIRST_EXPORTED_VERSION..PriceTrackMigrations.VERSION) {
            val name = databaseFile("migration-from-$version.db")
            helper.createDatabase(name, version).close()

            // Opened like the app does, minus the destructive fallback: Room validates the result against the entities
            val database = Room
                .databaseBuilder(context, PriceTrackDatabase::class.java, name)
                .addMigrations(*PriceTrackMigrations.ALL)
                .allowMainThreadQueries()
                .build()
            database.openHelper.writableDatabase
            database.close()
        }
    }

    @Test
    fun `each migration leaves the schema it declares`() {
        PriceTrackMigrations.ALL.forEach { migration ->
            val name = databaseFile("migration-${migration.startVersion}-${migration.endVersion}.db")
            helper.createDatabase(name, migration.startVersion).close()

            helper.runMigrationsAndValidate(name, migration.endVersion, true, migration).close()
        }
    }

    @Test
    fun `the migrations chain from the first exported version to the current one`() {
        val versions = PriceTrackMigrations.ALL.map { it.startVersion to it.endVersion }
        val expected = (PriceTrackMigrations.FIRST_EXPORTED_VERSION until PriceTrackMigrations.VERSION).map {
            it to it + 1
        }

        assertEquals(expected, versions, "Each version bump needs a Migration(n, n + 1) in PriceTrackMigrations.ALL")
    }
}

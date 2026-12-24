package com.buildkt.habittrack.data.local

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
 * Migrates a database created from every exported schema (`data/schemas/`) to the current version: a version bump
 * without a migration in [HabitTrackMigrations.ALL], or a migration that leaves the schema different from the
 * entities, fails here instead of on users' devices.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35]) // Robolectric needs Java 21 for 36; the toolchain is 17
class HabitTrackMigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        HabitTrackDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory(),
    )

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun `every exported version migrates to the current schema`() {
        for (version in 1..HabitTrackMigrations.VERSION) {
            // An absolute path: the helper compares the name with the path it opens, which a bare name fails on Windows
            val name = context.getDatabasePath("migration-from-$version.db").absolutePath
            helper.createDatabase(name, version).close()

            // Room validates the migrated schema against the entities when it opens the database
            val database = Room
                .databaseBuilder(context, HabitTrackDatabase::class.java, name)
                .addMigrations(*HabitTrackMigrations.ALL)
                .allowMainThreadQueries()
                .build()
            database.openHelper.writableDatabase
            database.close()
        }
    }

    @Test
    fun `the migrations chain from the first version to the current one`() {
        val expected = (1 until HabitTrackMigrations.VERSION).map { it to it + 1 }

        assertEquals(expected, HabitTrackMigrations.ALL.map { it.startVersion to it.endVersion })
    }
}

package com.buildkt.pricetrack.data.local

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/**
 * The [PriceTrackDatabase] versions and the migrations between them.
 *
 * Schemas are exported (in `data/schemas/`) from [FIRST_EXPORTED_VERSION] on. Older installs have nothing to migrate
 * from, so they're rebuilt ([DESTRUCTIVE_FROM]); from [FIRST_EXPORTED_VERSION] on, every version bump needs a migration
 * here, as rebuilding would lose changes still waiting to sync. `PriceTrackMigrationTest` fails without one.
 *
 * To change the schema: bump [VERSION], add a `Migration(VERSION - 1, VERSION)` (or an `@AutoMigration`) to [ALL],
 * build to export the new schema, and check in its JSON with the change.
 *
 * Migrations run on Android and on desktop, so override `migrate(connection: SQLiteConnection)` and use
 * `connection.execSQL(…)`. The overload with a `SupportSQLiteDatabase` exists on Android only.
 */
object PriceTrackMigrations {

    /** The current schema version, used by [PriceTrackDatabase]'s `@Database`. */
    const val VERSION = 8

    /** The first version whose schema is exported, so the first one a migration can start from. */
    const val FIRST_EXPORTED_VERSION = 6

    /** Versions from before schemas were exported: there's no migration path, so they're rebuilt. */
    val DESTRUCTIVE_FROM: IntArray = (1 until FIRST_EXPORTED_VERSION).toList().toIntArray()

    /** Delta sync: the server's change cursor replaces the product list's paging keys. */
    private val MIGRATION_6_7 = object : Migration(6, 7) {
        override fun migrate(connection: SQLiteConnection) {
            connection.execSQL(
                "CREATE TABLE IF NOT EXISTS `sync_state` " +
                    "(`id` INTEGER NOT NULL, `cursor` TEXT NOT NULL, PRIMARY KEY(`id`))"
            )
            connection.execSQL("DROP TABLE IF EXISTS `product_remote_keys`")
        }
    }

    /** Images picked offline: which file still has to be uploaded. */
    private val MIGRATION_7_8 = object : Migration(7, 8) {
        override fun migrate(connection: SQLiteConnection) {
            connection.execSQL("ALTER TABLE `products` ADD COLUMN `pendingImage` TEXT")
        }
    }

    /** Every migration from [FIRST_EXPORTED_VERSION] to [VERSION], in order. */
    val ALL: Array<Migration> = arrayOf(MIGRATION_6_7, MIGRATION_7_8)
}

package com.buildkt.habittrack.data.local

import androidx.room.migration.Migration

/**
 * The [HabitTrackDatabase] versions and the migrations between them.
 *
 * The phone holds the only copy of the user's data, so the database is never rebuilt: every version bump needs a
 * migration here. `HabitTrackMigrationTest` fails without one.
 *
 * To change the schema: bump [VERSION], add a `Migration(VERSION - 1, VERSION)` (or an `@AutoMigration`) to [ALL],
 * build to export the new schema to `data/schemas/`, and check in its JSON with the change.
 */
object HabitTrackMigrations {

    /** The current schema version, used by [HabitTrackDatabase]'s `@Database`. */
    const val VERSION = 1

    /** Every migration from version 1 to [VERSION], in order. */
    val ALL: Array<Migration> = emptyArray()
}

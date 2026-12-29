package com.buildkt.pricetrack.data.local

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import java.nio.file.Files
import java.nio.file.Path
import kotlinx.coroutines.CoroutineDispatcher

/**
 * Opens the database in [file], creating it and its folder if needed. Queries run on [queryDispatcher].
 *
 * There is no destructive fallback, unlike on Android: no desktop install is older than the first exported schema.
 */
fun openPriceTrackDatabase(file: Path, queryDispatcher: CoroutineDispatcher): PriceTrackDatabase {
    Files.createDirectories(file.toAbsolutePath().parent)
    return Room
        .databaseBuilder<PriceTrackDatabase>(name = file.toAbsolutePath().toString())
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(queryDispatcher)
        .addMigrations(*PriceTrackMigrations.ALL)
        .build()
}

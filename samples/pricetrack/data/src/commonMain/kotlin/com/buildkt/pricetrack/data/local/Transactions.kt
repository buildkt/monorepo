package com.buildkt.pricetrack.data.local

/**
 * Runs [block] in a transaction, which is rolled back if [block] throws. The DAOs called in it take part.
 *
 * Per platform because Room's `withTransaction` is Android only, and its multiplatform replacement needs a
 * `SQLiteDriver`, which the Android app doesn't use.
 */
internal expect suspend fun <T> PriceTrackDatabase.inTransaction(block: suspend () -> T): T

package com.buildkt.pricetrack.data.local

import androidx.room.withTransaction

internal actual suspend fun <T> PriceTrackDatabase.inTransaction(block: suspend () -> T): T = withTransaction(block)

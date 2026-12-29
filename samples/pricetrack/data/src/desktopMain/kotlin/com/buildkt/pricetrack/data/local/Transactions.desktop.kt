package com.buildkt.pricetrack.data.local

import androidx.room.immediateTransaction
import androidx.room.useWriterConnection

internal actual suspend fun <T> PriceTrackDatabase.inTransaction(block: suspend () -> T): T =
    useWriterConnection { connection -> connection.immediateTransaction { block() } }

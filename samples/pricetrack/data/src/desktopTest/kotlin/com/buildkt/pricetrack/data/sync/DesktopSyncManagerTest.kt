package com.buildkt.pricetrack.data.sync

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.buildkt.pricetrack.data.local.PriceTrackDatabase

class DesktopSyncManagerTest :
    SyncManagerTest(
        Room.inMemoryDatabaseBuilder<PriceTrackDatabase>().setDriver(BundledSQLiteDriver()).build(),
    )

package com.buildkt.pricetrack.data.sync

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.buildkt.pricetrack.data.local.PriceTrackDatabase
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36]) // The newest SDK Robolectric 4.16 emulates
class AndroidSyncManagerTest :
    SyncManagerTest(
        Room
            .inMemoryDatabaseBuilder(
                InstrumentationRegistry.getInstrumentation().targetContext,
                PriceTrackDatabase::class.java,
            )
            .allowMainThreadQueries()
            .build(),
    )

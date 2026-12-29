package com.buildkt.pricetrack.composition

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import com.buildkt.activityprovider.ActivityProvider
import com.buildkt.material3.components.CoilImageLoader
import com.buildkt.pricetrack.data.sync.SyncScheduler
import javax.inject.Inject

open class Application :
    Application(),
    SingletonImageLoader.Factory,
    Configuration.Provider {

    @Inject
    lateinit var activityProvider: ActivityProvider

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var syncScheduler: SyncScheduler

    override fun onCreate() {
        super.onCreate()
        syncScheduler.requestSync()
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun newImageLoader(context: PlatformContext): ImageLoader = CoilImageLoader.newImageLoader(context)
}

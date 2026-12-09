package com.buildkt.pricetrack

import android.content.Context
import androidx.hilt.work.HiltWorkerFactory
import androidx.test.core.app.ApplicationProvider
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import javax.inject.Inject
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * WorkManager builds `SyncWorker` through the app's `HiltWorkerFactory`. The factory only knows the `@HiltWorker`s whose
 * generated modules (`SyncWorker_HiltModule`, in `data`) reach the Hilt graph; when one doesn't, the factory returns
 * null, WorkManager falls back to reflection, and that fails on the worker's `@AssistedInject` constructor, so
 * background sync never runs.
 */
@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@Config(application = HiltTestApplication::class, sdk = [35]) // Robolectric needs Java 21 for 36; the toolchain is 17
class SyncWorkerFactoryTest {

    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun `the Hilt worker factory builds the sync worker`() {
        // No reflection fallback: the factory itself has to know the worker
        val noFallback = object : WorkerFactory() {
            override fun createWorker(
                appContext: Context,
                workerClassName: String,
                workerParameters: WorkerParameters,
            ) = workerFactory.createWorker(appContext, workerClassName, workerParameters)
                ?: error("HiltWorkerFactory doesn't know $workerClassName: its @HiltWorker module isn't in the graph")
        }

        val workerClass = Class.forName(SYNC_WORKER).asSubclass(ListenableWorker::class.java)
        val worker = TestListenableWorkerBuilder.from(context, workerClass)
            .setWorkerFactory(noFallback)
            .build()

        assertEquals(SYNC_WORKER, worker.javaClass.name)
    }

    private companion object {
        // By name, as WorkManager stores it: the app sees `data` only through `composition`
        const val SYNC_WORKER = "com.buildkt.pricetrack.data.sync.SyncWorker"
    }
}

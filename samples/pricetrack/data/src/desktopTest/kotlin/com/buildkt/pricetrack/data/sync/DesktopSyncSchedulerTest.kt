package com.buildkt.pricetrack.data.sync

import com.buildkt.pricetrack.data.local.TokensUnavailableException
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class DesktopSyncSchedulerTest {

    private val syncTimes = mutableListOf<Int>()
    private var onSync: suspend () -> Unit = {}

    @Test
    fun `syncs at start, on an interval and when asked`() = runTest {
        val scheduler = start()
        pass(6.minutes)
        scheduler.requestSync()
        runCurrent()

        assertEquals(listOf(0, 300, 360), syncTimes)
    }

    @Test
    fun `offline it keeps trying, so it syncs within a minute of the network coming back`() = runTest {
        onSync = { throw IOException("offline") }
        start()
        pass(3.minutes)
        assertEquals(listOf(0, 5, 15, 35, 75, 135), syncTimes)

        onSync = {}
        pass(10.minutes)
        assertEquals(listOf(195, 495), syncTimes.drop(6).take(2), "back on the interval after it worked")
    }

    @Test
    fun `edits made during a sync go out in one more sync right after it`() = runTest {
        val running = CompletableDeferred<Unit>()
        onSync = { running.await() }
        val scheduler = start()
        onSync = {}
        repeat(3) { scheduler.requestSync() }
        running.complete(Unit)
        pass(1.seconds)

        assertEquals(listOf(0, 0), syncTimes)
    }

    @Test
    fun `it doesn't ask the credential store again until the next edit`() = runTest {
        onSync = { throw TokensUnavailableException("locked") }
        val scheduler = start()
        pass(60.minutes)
        assertEquals(listOf(0), syncTimes)

        scheduler.requestSync()
        runCurrent()
        assertEquals(2, syncTimes.size)
    }

    /** Starts the loop in the test's virtual time and records when it syncs, in seconds. */
    private fun TestScope.start(): DesktopSyncScheduler {
        val scheduler = DesktopSyncScheduler {
            syncTimes += (currentTime / 1000).toInt()
            onSync()
        }
        backgroundScope.launch { scheduler.run() }
        runCurrent()
        return scheduler
    }

    private fun TestScope.pass(time: Duration) {
        advanceTimeBy(time)
        runCurrent()
    }
}

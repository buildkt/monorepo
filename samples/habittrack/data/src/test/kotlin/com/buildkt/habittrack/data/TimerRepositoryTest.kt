package com.buildkt.habittrack.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.buildkt.habittrack.domain.ActiveTimer
import com.buildkt.habittrack.domain.repository.TimerRepository
import java.io.File
import java.time.Duration
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36]) // The newest SDK Robolectric 4.16 emulates
class TimerRepositoryTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val dispatcher = StandardTestDispatcher()

    private val clock = TestClock(LocalDate.of(2026, 3, 2))

    /** Opens the timer's file, as one run of the app does, and closes it after [block]. */
    private suspend fun <T> withRepository(block: suspend (TimerRepository) -> T): T {
        val job = Job()
        val dataStore = PreferenceDataStoreFactory.create(scope = CoroutineScope(dispatcher + job)) {
            File(folder.root, "timer.preferences_pb")
        }
        return try {
            block(TimerRepositoryImpl(dataStore))
        } finally {
            job.cancelAndJoin()
        }
    }

    private suspend fun savedTimer() = withRepository { it.observeActive().first() }

    @Test
    fun `there's no session on a fresh install`() = runTest(dispatcher) {
        assertNull(savedTimer())
    }

    @Test
    fun `a session survives a restart, running or paused`() = runTest(dispatcher) {
        val running = ActiveTimer.start("meditation", clock)
        withRepository { it.save(running) }
        assertEquals(running, savedTimer())

        val paused = running.pause(clock.instant().plusSeconds(90))
        withRepository { it.save(paused) }
        assertEquals(paused, savedTimer())
        assertEquals(Duration.ofSeconds(90), savedTimer()?.elapsed(clock.instant().plusSeconds(500)))
    }

    @Test
    fun `a cleared session is gone`() = runTest(dispatcher) {
        withRepository {
            it.save(ActiveTimer.start("meditation", clock))
            it.clear()
        }

        assertNull(savedTimer())
    }
}

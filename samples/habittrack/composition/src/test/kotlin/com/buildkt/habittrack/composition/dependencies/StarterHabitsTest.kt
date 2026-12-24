package com.buildkt.habittrack.composition.dependencies

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import com.buildkt.habittrack.data.DeviceClock
import com.buildkt.habittrack.data.HabitRepositoryImpl
import com.buildkt.habittrack.data.local.HabitTrackDatabase
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitIcon
import com.buildkt.habittrack.domain.HabitType
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The app's own database, created and reopened the way the app does it. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35]) // Robolectric needs Java 21 for 36; the toolchain is 17
class StarterHabitsTest {

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    private val dispatcher = StandardTestDispatcher()

    private suspend fun <T> withDatabase(block: suspend (HabitTrackDatabase) -> T): T {
        val database = LocalModule.provideHabitTrackDatabase(context, DeviceClock)
        return try {
            block(database)
        } finally {
            database.close()
        }
    }

    private fun repository(database: HabitTrackDatabase) =
        HabitRepositoryImpl(database, DeviceClock, dispatcher)

    @Test
    fun `a new database has water, meditation and fruit`() = runTest(dispatcher) {
        val expected = listOf(
            Habit("starter-water", "Water", HabitIcon.WATER, HabitType.VOLUME, null, 2_000, listOf(250, 500), 0),
            Habit(
                "starter-meditation",
                "Meditation",
                HabitIcon.MEDITATION,
                HabitType.DURATION,
                null,
                600,
                listOf(300, 600),
                1,
            ),
            Habit("starter-fruit", "Fruit", HabitIcon.FRUIT, HabitType.NUMBER, "pieces", 300, listOf(100), 2),
        )

        assertEquals(expected, withDatabase { repository(it).observeActive().first() })
    }

    @Test
    fun `a deleted ready-made habit doesn't come back when the app restarts`() = runTest(dispatcher) {
        withDatabase { repository(it).delete("starter-fruit") }

        val ids = withDatabase { repository(it).observeActive().first() }.map { it.id }
        assertEquals(listOf("starter-water", "starter-meditation"), ids)
    }
}

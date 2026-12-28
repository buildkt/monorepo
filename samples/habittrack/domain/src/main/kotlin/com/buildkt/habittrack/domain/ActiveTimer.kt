package com.buildkt.habittrack.domain

import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/**
 * A timed session of a [HabitType.DURATION] habit that isn't finished yet. There's one at a time.
 *
 * It's measured by the clock, not by counting, so it goes on while the app is closed and after the phone restarts.
 *
 * @property entryId The ID of the entry it becomes, so that finishing it twice logs it once.
 * @property date The day it counts towards: the one it started on, even if it ends after midnight.
 * @property accumulated The time from before the last pause.
 * @property runningSince When it was started or resumed, or `null` while it's paused.
 */
data class ActiveTimer(
    val entryId: String,
    val habitId: String,
    val date: LocalDate,
    val accumulated: Duration,
    val runningSince: Instant?,
) {

    val isRunning: Boolean get() = runningSince != null

    /** The time so far. Setting the phone's clock back can't take away the time from before the last pause. */
    fun elapsed(now: Instant): Duration = accumulated + timeSinceResumed(now)

    fun pause(now: Instant): ActiveTimer = copy(accumulated = elapsed(now), runningSince = null)

    fun resume(now: Instant): ActiveTimer = if (isRunning) this else copy(runningSince = now)

    private fun timeSinceResumed(now: Instant): Duration =
        runningSince?.let { Duration.between(it, now) }?.takeUnless { it.isNegative } ?: Duration.ZERO

    companion object {

        /** A new session of the habit, running from now. */
        fun start(habitId: String, clock: Clock): ActiveTimer {
            val now = clock.instant()
            return ActiveTimer(
                entryId = UUID.randomUUID().toString(),
                habitId = habitId,
                date = now.atZone(clock.zone).toLocalDate(),
                accumulated = Duration.ZERO,
                runningSince = now,
            )
        }
    }
}

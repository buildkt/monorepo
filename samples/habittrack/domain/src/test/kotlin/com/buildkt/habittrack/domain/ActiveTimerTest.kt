package com.buildkt.habittrack.domain

import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ActiveTimerTest {

    /** 23:50 on March 7 in Amsterdam. */
    private val start = Instant.parse("2026-03-07T22:50:00Z")

    private val timer = ActiveTimer.start("meditation", Clock.fixed(start, ZoneId.of("Europe/Amsterdam")))

    private fun at(minutes: Long): Instant = start.plus(Duration.ofMinutes(minutes))

    @Test
    fun `a session runs from the start, and counts towards the day it started`() {
        assertTrue(timer.isRunning)
        assertEquals(LocalDate.of(2026, 3, 7), timer.date)
        assertEquals(Duration.ZERO, timer.elapsed(start))
        assertEquals(Duration.ofMinutes(20), timer.elapsed(at(20)))
        assertEquals(LocalDate.of(2026, 3, 7), timer.pause(at(20)).date)
    }

    @Test
    fun `time doesn't pass while it's paused`() {
        val paused = timer.pause(at(5))
        assertFalse(paused.isRunning)
        assertEquals(Duration.ofMinutes(5), paused.elapsed(at(60)))

        val resumed = paused.resume(at(60))
        assertTrue(resumed.isRunning)
        assertEquals(Duration.ofMinutes(8), resumed.elapsed(at(63)))
    }

    @Test
    fun `pausing or resuming twice changes nothing`() {
        val paused = timer.pause(at(5))

        assertEquals(paused, paused.pause(at(9)))
        assertEquals(timer, timer.resume(at(9)))
    }

    @Test
    fun `setting the clock back keeps the time from before the last pause`() {
        val resumed = timer.pause(at(5)).resume(at(10))

        assertEquals(Duration.ofMinutes(5), resumed.elapsed(at(-30)))
    }
}

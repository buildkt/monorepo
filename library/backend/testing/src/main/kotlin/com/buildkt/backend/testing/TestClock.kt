package com.buildkt.backend.testing

import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.time.Duration

/** A [Clock] that stands still until a test moves it with [advance]. */
class TestClock(private var now: Instant = Instant.parse("2026-01-01T00:00:00Z")) : Clock() {

    fun advance(duration: Duration) {
        now = now.plusMillis(duration.inWholeMilliseconds)
    }

    override fun instant(): Instant = now

    override fun getZone(): ZoneId = ZoneOffset.UTC

    override fun withZone(zone: ZoneId?): Clock = this
}

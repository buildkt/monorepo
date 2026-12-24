package com.buildkt.habittrack.data

import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

/** A clock stopped at noon on [today], which tests can move. */
class TestClock(var today: LocalDate) : Clock() {

    override fun getZone(): ZoneId = ZoneOffset.UTC

    override fun withZone(zone: ZoneId): Clock = error("Not used")

    override fun instant(): Instant = today.atTime(12, 0).toInstant(ZoneOffset.UTC)
}

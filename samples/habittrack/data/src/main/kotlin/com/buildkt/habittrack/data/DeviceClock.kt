package com.buildkt.habittrack.data

import java.time.Clock
import java.time.Instant
import java.time.ZoneId

/**
 * The device's time in its current time zone. `Clock.systemDefaultZone()` would keep the zone the app started in, and
 * log to the wrong day after a trip.
 */
object DeviceClock : Clock() {

    override fun getZone(): ZoneId = ZoneId.systemDefault()

    override fun withZone(zone: ZoneId): Clock = system(zone)

    override fun instant(): Instant = Instant.now()
}

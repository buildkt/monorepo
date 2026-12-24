package com.buildkt.habittrack.composition.dependencies

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

@Module
@InstallIn(SingletonComponent::class)
internal object ClockModule {

    @Provides
    fun provideClock(): Clock = DeviceClock
}

/**
 * The device's time in its current time zone. `Clock.systemDefaultZone()` would keep the zone the app started in, and
 * log to the wrong day after a trip.
 */
internal object DeviceClock : Clock() {

    override fun getZone(): ZoneId = ZoneId.systemDefault()

    override fun withZone(zone: ZoneId): Clock = system(zone)

    override fun instant(): Instant = Instant.now()
}

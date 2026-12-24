package com.buildkt.habittrack.domain

import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow

/**
 * The current date, and each new one at midnight. The wait doesn't advance while the phone sleeps, which is one reason
 * a screen should collect it again when the user returns to it.
 */
fun Clock.today(): Flow<LocalDate> = flow {
    while (true) {
        val now = instant().atZone(zone)
        val today = now.toLocalDate()
        emit(today)

        val untilMidnight = Duration.between(now, today.plusDays(1).atStartOfDay(zone))
        delay(untilMidnight.toMillis().coerceAtLeast(1))
    }
}.distinctUntilChanged()

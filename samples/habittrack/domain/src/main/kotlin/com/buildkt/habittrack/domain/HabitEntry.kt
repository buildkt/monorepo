package com.buildkt.habittrack.domain

import java.time.Instant
import java.time.LocalDate

/**
 * One amount the user logged. A day's total is the sum of its entries.
 *
 * @property amount In the habit's base unit: see [HabitType].
 * @property date The day it counts towards. It's stored, not derived from [loggedAt], so changing time zone later
 * doesn't move the entry to another day.
 */
data class HabitEntry(
    val id: String,
    val habitId: String,
    val amount: Long,
    val date: LocalDate,
    val loggedAt: Instant,
) {

    /** The rule this entry breaks, or `null` when it's valid. */
    fun validate(): AppError.ValidationError? =
        if (amount <= 0) AppError.ValidationError.AmountNotPositive else null
}

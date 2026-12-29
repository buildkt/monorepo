package com.buildkt.habittrack.feature.habitlist

import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.Habit

/**
 * @property habits The user's habits, or `null` until they're read.
 * @property loadError Why the habits couldn't be read, or `null`.
 * @property message The message to show at the bottom, or `null`.
 */
data class HabitListUiState(
    val habits: HabitLists? = null,
    val loadError: AppError? = null,
    val message: HabitListMessage? = null,
)

/** @property active In the user's order. */
data class HabitLists(val active: List<Habit>, val archived: List<Habit>)

sealed interface HabitListMessage {

    data class Archived(val habit: Habit) : HabitListMessage

    /** The habit can't be archived: its timed session would be out of reach. */
    data class TimerActive(val habit: Habit) : HabitListMessage

    /** A habit couldn't be moved, archived or restored. */
    data class Failed(val error: AppError) : HabitListMessage
}

/** The list with the habit at [fromIndex] moved to [toIndex]. */
internal fun List<Habit>.move(fromIndex: Int, toIndex: Int): List<Habit> =
    toMutableList().apply { add(index = toIndex.coerceIn(0, lastIndex), element = removeAt(fromIndex)) }

package com.buildkt.habittrack.domain

/**
 * Something the user tracks every day. Water, meditation and fruit are ordinary habits, like the ones the user adds.
 *
 * Amounts are whole numbers in the [type]'s base unit; only the UI converts them.
 *
 * @property unitLabel What a [HabitType.NUMBER] habit counts ("pieces", "pages"); `null` for the other types.
 * @property dailyGoal The current goal. Past days keep the goal they had: see [HabitDay.goal].
 * @property quickAddAmounts The amounts offered as one-tap buttons.
 * @property position Where the habit is in the user's list, from the lowest.
 */
data class Habit(
    val id: String,
    val name: String,
    val icon: HabitIcon,
    val type: HabitType,
    val unitLabel: String?,
    val dailyGoal: Long,
    val quickAddAmounts: List<Long>,
    val position: Int = 0,
    val isArchived: Boolean = false,
) {

    /** The first rule this habit breaks, or `null` when it's valid. */
    fun validate(): AppError.ValidationError? = when {
        name.isBlank() -> AppError.ValidationError.EmptyName
        dailyGoal <= 0 -> AppError.ValidationError.GoalNotPositive
        quickAddAmounts.any { it <= 0 } -> AppError.ValidationError.AmountNotPositive
        else -> null
    }
}

/** What a habit measures, and the base unit its amounts are in. */
enum class HabitType {
    /** Milliliters. */
    VOLUME,

    /** Seconds. */
    DURATION,

    /** Hundredths, so that half an apple is 50 and 5.25 km is 525. */
    NUMBER,
}

/** The icons a habit can have. The UI maps each one to a drawable. */
enum class HabitIcon { WATER, MEDITATION, FRUIT, OTHER }

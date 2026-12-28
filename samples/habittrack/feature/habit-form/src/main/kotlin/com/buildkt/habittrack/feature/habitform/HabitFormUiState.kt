package com.buildkt.habittrack.feature.habitform

import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitType

/** How many one-tap buttons a habit can have. */
internal const val QUICK_ADD_COUNT = 3

/**
 * @property isLoaded Whether the fields can be shown: at once for a new habit, once it's read for an existing one.
 * @property loadError Why the habit couldn't be read, or `null`.
 * @property habit The habit being edited, as it was saved, or `null` for a new one.
 * @property isTypeLocked Whether the habit has entries, which its type gives a meaning to.
 * @property goal What the user typed, like each of [quickAddAmounts], in the unit the form asks for: see
 * [com.buildkt.habittrack.domain.parseAmount].
 * @property quickAddAmounts One text per button; a blank one is no button.
 * @property errors The rules the fields break. Each is shown at its field until that changes.
 * @property saveError Why saving failed, when it isn't about a field.
 */
data class HabitFormUiState(
    val isLoaded: Boolean = false,
    val loadError: AppError? = null,
    val habit: Habit? = null,
    val isTypeLocked: Boolean = false,
    val name: String = "",
    val type: HabitType = HabitType.NUMBER,
    val unitLabel: String = "",
    val goal: String = "",
    val quickAddAmounts: List<String> = List(QUICK_ADD_COUNT) { "" },
    val errors: Set<AppError.ValidationError> = emptySet(),
    val saveError: AppError? = null,
    val isSaving: Boolean = false,
)

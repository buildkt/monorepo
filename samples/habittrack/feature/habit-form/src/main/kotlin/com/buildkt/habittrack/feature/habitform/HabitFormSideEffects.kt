package com.buildkt.habittrack.feature.habitform

import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.AppError.ValidationError
import com.buildkt.habittrack.domain.AppErrorException
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitIcon
import com.buildkt.habittrack.domain.parseAmount
import com.buildkt.habittrack.domain.repository.HabitEntryRepository
import com.buildkt.habittrack.domain.repository.HabitRepository
import com.buildkt.habittrack.domain.toAppError
import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.dropWhileRunning
import com.buildkt.mvi.runCatchingCancellable
import com.buildkt.mvi.sideEffect
import javax.inject.Inject
import kotlinx.coroutines.flow.first

@MviSideEffects(uiState = HabitFormUiState::class)
class HabitFormSideEffects @Inject constructor(
    private val habitRepository: HabitRepository,
    private val entryRepository: HabitEntryRepository,
) : HabitFormSideEffectMap() {

    override val load get() = load(habitRepository, entryRepository).dropWhileRunning()

    override val save get() = save(habitRepository).dropWhileRunning()
}

private fun load(habitRepository: HabitRepository, entryRepository: HabitEntryRepository) =
    sideEffect<HabitFormUiState, HabitFormIntent.Load, HabitFormIntent> { state, intent ->
        val habitId = intent.habitId
        // Already loaded when the screen is recreated, after a rotation for example: keep what the user typed
        if (habitId == null || state.isLoaded) return@sideEffect null

        runCatchingCancellable {
            val habit = habitRepository.observeById(habitId).first()
                ?: throw AppErrorException(AppError.Local(AppError.LocalType.NOT_FOUND))
            HabitFormIntent.LoadResult.Success(habit = habit, hasEntries = entryRepository.hasEntries(habitId))
        }.getOrElse { HabitFormIntent.LoadResult.Failure(it.toAppError()) }
    }

private fun save(repository: HabitRepository) =
    sideEffect<HabitFormUiState, HabitFormIntent.Save, HabitFormIntent> { state, _ ->
        // The state from before this intent: already saving means that Save was tapped twice
        if (state.isSaving) return@sideEffect null

        val errors = state.validate()
        if (errors.isNotEmpty()) return@sideEffect HabitFormIntent.SaveResult.Invalid(errors)

        val habit = state.toHabit()
        runCatchingCancellable { if (state.habit == null) repository.create(habit) else repository.update(habit) }.fold(
            onSuccess = { HabitFormIntent.SaveResult.Success },
            onFailure = { HabitFormIntent.SaveResult.Failure(it.toAppError()) },
        )
    }

/** Every rule the fields break, so the user can fix them all at once. */
private fun HabitFormUiState.validate(): Set<ValidationError> = buildSet {
    if (name.isBlank()) add(ValidationError.EmptyName)
    if (parseAmount(goal, type) == null) add(ValidationError.GoalNotPositive)
    if (quickAddAmounts.any { it.isNotBlank() && parseAmount(it, type) == null }) add(ValidationError.AmountNotPositive)
}

/** The habit these fields describe. They must be valid: what [parseAmount] refuses becomes 0, or no button. */
private fun HabitFormUiState.toHabit(): Habit {
    val name = name.trim()
    val unitLabel = unitLabel.trim().takeIf { it.isNotEmpty() && type.hasUnitLabel }
    val dailyGoal = parseAmount(goal, type) ?: 0
    val quickAddAmounts = quickAddAmounts.mapNotNull { parseAmount(it, type) }.distinct()

    return habit?.copy(
        name = name,
        type = type,
        unitLabel = unitLabel,
        dailyGoal = dailyGoal,
        quickAddAmounts = quickAddAmounts,
    ) ?: Habit(
        id = "",
        name = name,
        icon = HabitIcon.OTHER,
        type = type,
        unitLabel = unitLabel,
        dailyGoal = dailyGoal,
        quickAddAmounts = quickAddAmounts,
    )
}

package com.buildkt.habittrack.feature.habitdetail

import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitEntry
import com.buildkt.habittrack.domain.editableAmount
import com.buildkt.habittrack.domain.parseAmount
import com.buildkt.habittrack.domain.repository.HabitEntryRepository
import com.buildkt.habittrack.domain.repository.HabitRepository
import com.buildkt.habittrack.domain.toAppError
import com.buildkt.habittrack.domain.today
import com.buildkt.mvi.IntentSideEffect
import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.SideEffectResult
import com.buildkt.mvi.dropWhileRunning
import com.buildkt.mvi.latest
import com.buildkt.mvi.runCatchingCancellable
import com.buildkt.mvi.sideEffect
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

@MviSideEffects(uiState = HabitDetailUiState::class)
class HabitDetailSideEffects @Inject constructor(
    private val habitRepository: HabitRepository,
    private val entryRepository: HabitEntryRepository,
    private val clock: Clock,
) : HabitDetailSideEffectMap() {

    // The latest one only: every return to the screen loads again
    override val load get() = load(habitRepository, entryRepository, clock).latest()

    override val rangeSelected get() = selectDayInRange

    override val daySelected get() = loadEntries(entryRepository).latest()

    override val entrySaved get() = saveEntry(entryRepository, clock).dropWhileRunning()

    override val entryDeleted get() = deleteEntry(entryRepository)

    override val undoEntryDeleted get() = restoreEntry(entryRepository)

    override val deleteHabitConfirmed get() = deleteHabit(habitRepository).dropWhileRunning()
}

/**
 * The habit with all its days, as the best streak may be long ago. It also selects a day, which loads its entries: the
 * one already selected, or today when the screen opens and when a new day starts.
 */
@OptIn(ExperimentalCoroutinesApi::class)
private fun load(habitRepository: HabitRepository, entryRepository: HabitEntryRepository, clock: Clock) =
    observe<HabitDetailIntent.Load> { state, intent ->
        val selection = state.selectedDate?.let { selected -> state.history?.today?.let { it to selected } }

        clock.today()
            .flatMapLatest { today ->
                val selectedDate = selection?.takeIf { (selectedOn, _) -> selectedOn == today }?.second ?: today

                observeHistory(habitRepository, entryRepository, habitId = intent.habitId, today = today)
                    .onStart { emit(HabitDetailIntent.DaySelected(selectedDate)) }
            }
            .catch { e -> emit(HabitDetailIntent.LoadResult.Failure(e.toAppError())) }
    }

private fun observeHistory(
    habitRepository: HabitRepository,
    entryRepository: HabitEntryRepository,
    habitId: String,
    today: LocalDate,
): Flow<HabitDetailIntent> = combine(
    habitRepository.observeById(habitId),
    entryRepository.observeDays(habitId, from = null, to = today),
) { habit, days ->
    if (habit == null) {
        HabitDetailIntent.LoadResult.Failure(AppError.Local(AppError.LocalType.NOT_FOUND))
    } else {
        HabitDetailIntent.LoadResult.Success(HabitHistory(habit = habit, today = today, days = days))
    }
}

/** Selects today when the selected day isn't in the new range. */
private val selectDayInRange =
    sideEffect<HabitDetailUiState, HabitDetailIntent.RangeSelected, HabitDetailIntent> { state, intent ->
        state.history?.today
            ?.takeIf { today -> state.selectedDate?.isAfter(today.minusDays(intent.range.days.toLong())) == false }
            ?.let { today -> HabitDetailIntent.DaySelected(today) }
    }

private fun loadEntries(repository: HabitEntryRepository) =
    observe<HabitDetailIntent.DaySelected> { state, intent ->
        repository.observeEntries(habitId = state.habitId, date = intent.date)
            .map<_, HabitDetailIntent> { HabitDetailIntent.EntriesLoaded(date = intent.date, entries = it) }
            .catch { e -> emit(HabitDetailIntent.LoadResult.Failure(e.toAppError())) }
    }

private fun saveEntry(repository: HabitEntryRepository, clock: Clock) =
    sideEffect<HabitDetailUiState, HabitDetailIntent.EntrySaved, HabitDetailIntent> { state, _ ->
        val habit = state.history?.habit ?: return@sideEffect null
        // The state from before this intent: already saving means that Save was tapped twice
        val editor = state.editor?.takeUnless { it.isSaving } ?: return@sideEffect null

        val amount = editor.amount(habit)
            ?: return@sideEffect HabitDetailIntent.SaveEntryResult.Failure(AppError.ValidationError.AmountNotPositive)

        runCatchingCancellable {
            if (editor.entry != null) {
                repository.update(editor.entry.copy(amount = amount))
            } else {
                repository.add(
                    HabitEntry(
                        id = "",
                        habitId = habit.id,
                        amount = amount,
                        date = editor.date,
                        loggedAt = clock.instant(),
                    )
                )
            }
        }.fold(
            onSuccess = { HabitDetailIntent.SaveEntryResult.Success },
            onFailure = { HabitDetailIntent.SaveEntryResult.Failure(it.toAppError()) },
        )
    }

/** What was typed, or the entry's own amount when it wasn't changed: its text leaves out leftover seconds. */
private fun EntryEditorUiState.amount(habit: Habit): Long? =
    entry?.amount?.takeIf { text == editableAmount(it, habit.type) } ?: parseAmount(text, habit.type)

private fun deleteEntry(repository: HabitEntryRepository) =
    sideEffect<HabitDetailUiState, HabitDetailIntent.EntryDeleted, HabitDetailIntent> { _, intent ->
        runCatchingCancellable { repository.delete(intent.entry.id) }.fold(
            onSuccess = { HabitDetailIntent.EntryChanged(HabitDetailSnackbar.EntryDeleted(intent.entry)) },
            onFailure = { HabitDetailIntent.EntryChanged(HabitDetailSnackbar.Failed(it.toAppError())) },
        )
    }

/** Adds the entry again, as it was. */
private fun restoreEntry(repository: HabitEntryRepository) =
    sideEffect<HabitDetailUiState, HabitDetailIntent.UndoEntryDeleted, HabitDetailIntent> { _, intent ->
        runCatchingCancellable { repository.add(intent.entry) }.fold(
            onSuccess = { null },
            onFailure = { HabitDetailIntent.EntryChanged(HabitDetailSnackbar.Failed(it.toAppError())) },
        )
    }

private fun deleteHabit(repository: HabitRepository) =
    sideEffect<HabitDetailUiState, HabitDetailIntent.DeleteHabitConfirmed, HabitDetailIntent> { state, _ ->
        runCatchingCancellable { repository.delete(state.habitId) }.fold(
            onSuccess = { HabitDetailIntent.DeleteHabitResult.Success },
            onFailure = { HabitDetailIntent.DeleteHabitResult.Failure(it.toAppError()) },
        )
    }

/** Like `observableSideEffect`, for a flow that needs what its intent carries. */
private fun <T : HabitDetailIntent> observe(block: (state: HabitDetailUiState, intent: T) -> Flow<HabitDetailIntent>) =
    IntentSideEffect<HabitDetailUiState, T, HabitDetailIntent, Nothing> { state, intent ->
        SideEffectResult.NewIntents(intents = block(state, intent))
    }

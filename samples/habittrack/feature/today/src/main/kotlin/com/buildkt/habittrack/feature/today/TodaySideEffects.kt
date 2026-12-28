package com.buildkt.habittrack.feature.today

import com.buildkt.habittrack.domain.ActiveTimer
import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitEntry
import com.buildkt.habittrack.domain.HabitType
import com.buildkt.habittrack.domain.parseAmount
import com.buildkt.habittrack.domain.repository.HabitEntryRepository
import com.buildkt.habittrack.domain.repository.HabitRepository
import com.buildkt.habittrack.domain.repository.TimerRepository
import com.buildkt.habittrack.domain.toAppError
import com.buildkt.habittrack.domain.today
import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.dropWhileRunning
import com.buildkt.mvi.latest
import com.buildkt.mvi.observableSideEffect
import com.buildkt.mvi.runCatchingCancellable
import com.buildkt.mvi.sideEffect
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest

@MviSideEffects(uiState = TodayUiState::class)
class TodaySideEffects @Inject constructor(
    private val habitRepository: HabitRepository,
    private val entryRepository: HabitEntryRepository,
    private val timerRepository: TimerRepository,
    private val clock: Clock,
) : TodaySideEffectMap() {

    // The latest one only: every return to the app loads again
    override val load get() = load(habitRepository, entryRepository, timerRepository, clock).latest()

    override val quickAdd get() = quickAdd(entryRepository, clock)

    override val otherAmountSaved get() = saveOtherAmount(entryRepository, clock).dropWhileRunning()

    override val undoLastEntry get() = undoLastEntry(entryRepository)

    override val startTimer get() = startTimer(timerRepository, clock).dropWhileRunning()
}

@OptIn(ExperimentalCoroutinesApi::class)
private fun load(
    habitRepository: HabitRepository,
    entryRepository: HabitEntryRepository,
    timerRepository: TimerRepository,
    clock: Clock,
) = observableSideEffect<TodayUiState, TodayIntent> {
    clock.today()
        .flatMapLatest { today ->
            combine<_, _, _, TodayIntent>(
                habitRepository.observeActive(),
                entryRepository.observeTotals(today),
                timerRepository.observeActive(),
            ) { habits, totals, timer ->
                // The habit may have been deleted since, or no longer be measured in time
                val activeTimer = timer?.takeIf { habits.any { it.id == timer.habitId && it.isTimed } }
                TodayIntent.LoadResult.Success(
                    habits = habits.map {
                        HabitUiState(habit = it, total = totals[it.id] ?: 0, timer = it.timerStatus(activeTimer))
                    },
                )
            }
        }
        .catch { e -> emit(TodayIntent.LoadResult.Failure(e.toAppError())) }
}

private val Habit.isTimed: Boolean get() = type == HabitType.DURATION

private fun Habit.timerStatus(activeTimer: ActiveTimer?): TimerStatus? = when {
    !isTimed -> null
    activeTimer == null -> TimerStatus.READY
    activeTimer.habitId != id -> null
    activeTimer.isRunning -> TimerStatus.RUNNING
    else -> TimerStatus.PAUSED
}

private fun quickAdd(repository: HabitEntryRepository, clock: Clock) =
    sideEffect<TodayUiState, TodayIntent.QuickAdd, TodayIntent> { state, intent ->
        state.habit(intent.habitId)?.let { habit -> repository.log(habit, intent.amount, clock) }
    }

private fun saveOtherAmount(repository: HabitEntryRepository, clock: Clock) =
    sideEffect<TodayUiState, TodayIntent.OtherAmountSaved, TodayIntent> { state, _ ->
        // The state from before this intent: already saving means that Save was tapped twice
        state.otherAmount?.takeUnless { it.isSaving }?.let { sheet ->
            when (val amount = parseAmount(text = sheet.text, type = sheet.habit.type)) {
                null -> TodayIntent.LogResult.Failure(AppError.ValidationError.AmountNotPositive)
                else -> repository.log(sheet.habit, amount, clock)
            }
        }
    }

private fun undoLastEntry(repository: HabitEntryRepository) =
    sideEffect<TodayUiState, TodayIntent.UndoLastEntry, TodayIntent> { _, intent ->
        runCatchingCancellable { repository.delete(intent.entryId) }
            .fold(onSuccess = { null }, onFailure = { TodayIntent.UndoFailed(it.toAppError()) })
    }

private fun startTimer(repository: TimerRepository, clock: Clock) =
    sideEffect<TodayUiState, TodayIntent.StartTimer, TodayIntent> { _, intent ->
        runCatchingCancellable { repository.save(ActiveTimer.start(habitId = intent.habitId, clock = clock)) }.fold(
            onSuccess = { TodayIntent.OpenTimer(intent.habitId) },
            onFailure = { TodayIntent.StartTimerFailed(it.toAppError()) },
        )
    }

/** Logs [amount] on the day it is now, even if the screen still shows yesterday. */
private suspend fun HabitEntryRepository.log(habit: Habit, amount: Long, clock: Clock): TodayIntent.LogResult {
    val now = clock.instant()
    val entry = HabitEntry(
        id = "",
        habitId = habit.id,
        amount = amount,
        date = now.atZone(clock.zone).toLocalDate(),
        loggedAt = now,
    )

    return runCatchingCancellable { add(entry) }.fold(
        onSuccess = { added ->
            TodayIntent.LogResult.Success(TodaySnackbar.Logged(entryId = added.id, habit = habit, amount = amount))
        },
        onFailure = { TodayIntent.LogResult.Failure(it.toAppError()) },
    )
}

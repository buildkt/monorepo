package com.buildkt.habittrack.feature.today

import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.AppErrorException
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitEntry
import com.buildkt.habittrack.domain.repository.HabitEntryRepository
import com.buildkt.habittrack.domain.repository.HabitRepository
import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.dropWhileRunning
import com.buildkt.mvi.latest
import com.buildkt.mvi.observableSideEffect
import com.buildkt.mvi.runCatchingCancellable
import com.buildkt.mvi.sideEffect
import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow

@MviSideEffects(uiState = TodayUiState::class)
class TodaySideEffects @Inject constructor(
    private val habitRepository: HabitRepository,
    private val entryRepository: HabitEntryRepository,
    private val clock: Clock,
) : TodaySideEffectMap() {

    // The latest one only: every return to the app loads again
    override val load get() = load(habitRepository, entryRepository, clock).latest()

    override val quickAdd get() = quickAdd(entryRepository, clock)

    override val otherAmountSaved get() = saveOtherAmount(entryRepository, clock).dropWhileRunning()

    override val undoLastEntry get() = undoLastEntry(entryRepository)
}

@OptIn(ExperimentalCoroutinesApi::class)
private fun load(habitRepository: HabitRepository, entryRepository: HabitEntryRepository, clock: Clock) =
    observableSideEffect<TodayUiState, TodayIntent> {
        clock.today()
            .flatMapLatest { today ->
                combine<_, _, TodayIntent>(
                    habitRepository.observeActive(),
                    entryRepository.observeTotals(today),
                ) { habits, totals ->
                    TodayIntent.LoadResult.Success(
                        habits = habits.map { HabitUiState(habit = it, total = totals[it.id] ?: 0) },
                    )
                }
            }
            .catch { e -> emit(TodayIntent.LoadResult.Failure(e.toAppError())) }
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

/**
 * The current date, and each new one at midnight. The wait doesn't advance while the phone sleeps, which is one reason
 * the screen loads again when the user returns to it.
 */
private fun Clock.today(): Flow<LocalDate> = flow {
    while (true) {
        val now = instant().atZone(zone)
        val today = now.toLocalDate()
        emit(today)

        val untilMidnight = Duration.between(now, today.plusDays(1).atStartOfDay(zone))
        delay(untilMidnight.toMillis().coerceAtLeast(1))
    }
}.distinctUntilChanged()

private fun Throwable.toAppError(): AppError = (this as? AppErrorException)?.error ?: AppError.Unknown(this)

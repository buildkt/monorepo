package com.buildkt.habittrack.feature.timer

import com.buildkt.habittrack.domain.ActiveTimer
import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitEntry
import com.buildkt.habittrack.domain.HabitType
import com.buildkt.habittrack.domain.repository.HabitEntryRepository
import com.buildkt.habittrack.domain.repository.HabitRepository
import com.buildkt.habittrack.domain.repository.TimerRepository
import com.buildkt.habittrack.domain.toAppError
import com.buildkt.mvi.IntentSideEffect
import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.SideEffectResult
import com.buildkt.mvi.dropWhileRunning
import com.buildkt.mvi.latest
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
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf

private const val MILLIS_PER_SECOND = 1_000L

@MviSideEffects(uiState = TimerUiState::class)
class TimerSideEffects @Inject constructor(
    private val habitRepository: HabitRepository,
    private val entryRepository: HabitEntryRepository,
    private val timerRepository: TimerRepository,
    private val clock: Clock,
) : TimerSideEffectMap() {

    // The latest one only: every return to the screen loads again, and leaving it stops that
    override val load get() = load(habitRepository, entryRepository, timerRepository, clock).latest()

    override val start get() = start(timerRepository, clock)

    override val pause get() = pause(timerRepository, clock)

    override val finish get() = finish(entryRepository, timerRepository, clock).dropWhileRunning()

    override val discardConfirmed get() = discard(timerRepository).dropWhileRunning()
}

@OptIn(ExperimentalCoroutinesApi::class)
private fun load(
    habitRepository: HabitRepository,
    entryRepository: HabitEntryRepository,
    timerRepository: TimerRepository,
    clock: Clock,
) = IntentSideEffect<TimerUiState, TimerIntent.Load, TimerIntent, Nothing> { _, intent ->
    val session = combine(
        habitRepository.observeById(intent.habitId),
        timerRepository.observeActive(),
    ) { habit, timer -> habit to timer?.takeIf { it.habitId == intent.habitId } }
        .flatMapLatest { (habit, timer) -> observeSession(entryRepository, habit, timer, clock) }
        .catch { e -> emit(TimerIntent.LoadResult.Failure(e.toAppError())) }

    SideEffectResult.NewIntents(intents = if (intent.isVisible) session else emptyFlow())
}

private fun observeSession(
    entryRepository: HabitEntryRepository,
    habit: Habit?,
    timer: ActiveTimer?,
    clock: Clock,
): Flow<TimerIntent> {
    if (habit?.type != HabitType.DURATION) {
        return flowOf(TimerIntent.LoadResult.Failure(AppError.Local(AppError.LocalType.NOT_FOUND)))
    }

    val date = timer?.date ?: LocalDate.now(clock)
    return combine(entryRepository.observeTotals(date), timer.observeElapsed(clock)) { totals, elapsed ->
        TimerIntent.LoadResult.Success(
            TimerSession(
                habit = habit,
                timer = timer,
                elapsedSeconds = elapsed.seconds,
                loggedSeconds = totals[habit.id] ?: 0,
            )
        )
    }
}

/** The session's time now, and at each new second while it runs. */
private fun ActiveTimer?.observeElapsed(clock: Clock): Flow<Duration> = flow {
    do {
        val elapsed = this@observeElapsed?.elapsed(clock.instant()) ?: Duration.ZERO
        emit(elapsed)
        delay(MILLIS_PER_SECOND - elapsed.toMillis() % MILLIS_PER_SECOND)
    } while (this@observeElapsed?.isRunning == true)
}

private fun start(repository: TimerRepository, clock: Clock) =
    sideEffect<TimerUiState, TimerIntent.Start, TimerIntent> { state, _ ->
        val timer = state.session?.timer?.resume(clock.instant()) ?: ActiveTimer.start(state.habitId, clock)
        failureOf { repository.save(timer) }
    }

private fun pause(repository: TimerRepository, clock: Clock) =
    sideEffect<TimerUiState, TimerIntent.Pause, TimerIntent> { state, _ ->
        state.session?.timer?.let { timer -> failureOf { repository.save(timer.pause(clock.instant())) } }
    }

/** Logs the time first: if clearing the timer fails, trying again updates the same entry. */
private fun finish(entryRepository: HabitEntryRepository, timerRepository: TimerRepository, clock: Clock) =
    sideEffect<TimerUiState, TimerIntent.Finish, TimerIntent> { state, _ ->
        // The state from before this intent: already ending means that Finish was tapped twice
        val timer = state.session?.timer?.takeUnless { state.isEnding } ?: return@sideEffect null

        val now = clock.instant()
        failureOf {
            entryRepository.add(
                HabitEntry(
                    id = timer.entryId,
                    habitId = timer.habitId,
                    amount = timer.elapsed(now).seconds,
                    date = timer.date,
                    loggedAt = now,
                )
            )
            timerRepository.clear()
        } ?: TimerIntent.SessionEnded
    }

private fun discard(repository: TimerRepository) =
    sideEffect<TimerUiState, TimerIntent.DiscardConfirmed, TimerIntent> { _, _ ->
        failureOf { repository.clear() } ?: TimerIntent.SessionEnded
    }

/** Runs [action], and returns its error or `null`. */
private suspend fun failureOf(action: suspend () -> Unit): TimerIntent.ActionFailed? =
    runCatchingCancellable { action() }.exceptionOrNull()?.let { TimerIntent.ActionFailed(it.toAppError()) }

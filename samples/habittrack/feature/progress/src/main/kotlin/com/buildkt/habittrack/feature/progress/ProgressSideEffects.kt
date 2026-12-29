package com.buildkt.habittrack.feature.progress

import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.repository.HabitEntryRepository
import com.buildkt.habittrack.domain.repository.HabitRepository
import com.buildkt.habittrack.domain.toAppError
import com.buildkt.habittrack.domain.today
import com.buildkt.mvi.IntentSideEffect
import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.SideEffectResult
import com.buildkt.mvi.latest
import java.time.Clock
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import java.time.temporal.WeekFields
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

private const val DAYS_IN_WEEK = 7L

@MviSideEffects(uiState = ProgressUiState::class)
class ProgressSideEffects @Inject constructor(
    private val habitRepository: HabitRepository,
    private val entryRepository: HabitEntryRepository,
    private val clock: Clock,
) : ProgressSideEffectMap() {

    // The latest one only, or an earlier choice could replace the week on screen
    override val weekChanged get() = loadWeek(habitRepository, entryRepository, clock).latest()
}

@OptIn(ExperimentalCoroutinesApi::class)
private fun loadWeek(habitRepository: HabitRepository, entryRepository: HabitEntryRepository, clock: Clock) =
    IntentSideEffect<ProgressUiState, ProgressIntent.WeekChanged, ProgressIntent, Nothing> { _, intent ->
        val weeks = clock.today().flatMapLatest { today ->
            val days = weekOf(today.minusWeeks(intent.weeksAgo.coerceAtLeast(0).toLong()))

            habitRepository.observeActive()
                .flatMapLatest { habits -> observeDays(entryRepository, habits, days) }
                .map { ProgressWeek(days = days, today = today, habits = it) }
        }

        SideEffectResult.NewIntents(
            intents = weeks
                .map<_, ProgressIntent> { ProgressIntent.LoadResult.Success(it) }
                .catch { e -> emit(ProgressIntent.LoadResult.Failure(e.toAppError())) },
        )
    }

private fun observeDays(
    repository: HabitEntryRepository,
    habits: List<Habit>,
    days: List<LocalDate>,
): Flow<List<HabitWeek>> {
    // Combining no flows never emits
    if (habits.isEmpty()) return flowOf(emptyList())

    val weeks = habits.map { habit ->
        repository.observeDays(habit.id, from = days.first(), to = days.last()).map { HabitWeek(habit, it) }
    }
    return combine(weeks) { it.toList() }
}

/** The week [date] is in. It starts on Monday, Sunday or Saturday, depending on where the user lives. */
private fun weekOf(date: LocalDate): List<LocalDate> {
    val firstDay = date.with(TemporalAdjusters.previousOrSame(WeekFields.of(Locale.getDefault()).firstDayOfWeek))

    return (0 until DAYS_IN_WEEK).map { firstDay.plusDays(it) }
}

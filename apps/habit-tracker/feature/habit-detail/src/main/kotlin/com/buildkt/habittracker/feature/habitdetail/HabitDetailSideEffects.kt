package com.buildkt.habittracker.feature.habitdetail

import com.buildkt.habittracker.domain.repository.HabitRepository
import com.buildkt.habittracker.domain.repository.HabitTrackingRepository
import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.sideEffect
import javax.inject.Inject
import kotlinx.coroutines.flow.first

@MviSideEffects(uiState = HabitDetailUiState::class)
class HabitDetailSideEffects @Inject constructor(
    private val habitRepository: HabitRepository,
    private val habitTrackingRepository: HabitTrackingRepository
) : HabitDetailSideEffectMap() {

    override val loadHabitDetail get() = sideEffect<HabitDetailUiState, HabitDetailIntent> { _, intent ->
        if (intent is HabitDetailIntent.LoadHabitDetail) {
            val habit = habitRepository.getHabit(intent.id) ?: return@sideEffect null
            val totals = habitTrackingRepository.observeDailyTotals(intent.id, 30).first()
            val average = habitTrackingRepository.getDailyAverage(intent.id).first()

            HabitDetailIntent.HabitDetailLoaded(habit, totals, average)
        } else {
            null
        }
    }
}

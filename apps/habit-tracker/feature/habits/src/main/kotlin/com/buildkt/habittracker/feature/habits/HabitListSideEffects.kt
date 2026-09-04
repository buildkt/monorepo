package com.buildkt.habittracker.feature.habits

import com.buildkt.habittracker.domain.repository.HabitRepository
import com.buildkt.habittracker.domain.repository.HabitTrackingRepository
import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.observableSideEffect
import com.buildkt.mvi.sideEffect
import javax.inject.Inject
import kotlinx.coroutines.flow.map

import kotlinx.coroutines.flow.onStart

@MviSideEffects(uiState = HabitListUiState::class)
class HabitListSideEffects @Inject constructor(
    private val habitRepository: HabitRepository,
    private val habitTrackingRepository: HabitTrackingRepository
) : HabitListSideEffectMap() {

    override val loadHabits get() = observableSideEffect<HabitListUiState, HabitListIntent> { _ ->
        habitRepository.observeHabits()
            .onStart { habitRepository.ensurePresets() }
            .map { HabitListIntent.HabitsLoaded(it) }
    }

    override val addQuickEntry get() = sideEffect<HabitListUiState, HabitListIntent> { _, intent ->
        if (intent is HabitListIntent.AddQuickEntry) {
            habitTrackingRepository.addEntry(intent.habitId, intent.value)
        }
        null
    }
}

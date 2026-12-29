package com.buildkt.habittrack.feature.habitlist

import com.buildkt.habittrack.domain.repository.HabitRepository
import com.buildkt.habittrack.domain.repository.TimerRepository
import com.buildkt.habittrack.domain.toAppError
import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.latest
import com.buildkt.mvi.observableSideEffect
import com.buildkt.mvi.queued
import com.buildkt.mvi.runCatchingCancellable
import com.buildkt.mvi.sideEffect
import javax.inject.Inject
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

@MviSideEffects(uiState = HabitListUiState::class)
class HabitListSideEffects @Inject constructor(
    private val habitRepository: HabitRepository,
    private val timerRepository: TimerRepository,
) : HabitListSideEffectMap() {

    override val load get() = load(habitRepository).latest()

    // In the order the user made them, as each move is relative to the ones before
    override val habitMoved get() = moveHabit(habitRepository).queued()

    override val archive get() = archiveHabit(habitRepository, timerRepository).queued()

    override val restore get() = restoreHabit(habitRepository).queued()
}

private fun load(repository: HabitRepository) = observableSideEffect<HabitListUiState, HabitListIntent> {
    combine<_, _, HabitListIntent>(repository.observeActive(), repository.observeArchived()) { active, archived ->
        HabitListIntent.LoadResult.Success(HabitLists(active = active, archived = archived))
    }.catch { e -> emit(HabitListIntent.LoadResult.Failure(e.toAppError())) }
}

private fun moveHabit(repository: HabitRepository) =
    sideEffect<HabitListUiState, HabitListIntent.HabitMoved, HabitListIntent> { state, intent ->
        runCatchingCancellable { repository.move(id = intent.habitId, toIndex = intent.toIndex) }.fold(
            onSuccess = { null },
            // The state from before this intent, so with the old order
            onFailure = { HabitListIntent.HabitMoveFailed(it.toAppError(), state.habits?.active.orEmpty()) },
        )
    }

private fun archiveHabit(habitRepository: HabitRepository, timerRepository: TimerRepository) =
    sideEffect<HabitListUiState, HabitListIntent.Archive, HabitListIntent> { state, intent ->
        val habit = state.habits?.active?.firstOrNull { it.id == intent.habitId } ?: return@sideEffect null

        val message = runCatchingCancellable {
            if (timerRepository.observeActive().first()?.habitId == habit.id) {
                HabitListMessage.TimerActive(habit)
            } else {
                habitRepository.setArchived(id = habit.id, isArchived = true)
                HabitListMessage.Archived(habit)
            }
        }
        HabitListIntent.MessageReceived(message.getOrElse { HabitListMessage.Failed(it.toAppError()) })
    }

private fun restoreHabit(repository: HabitRepository) =
    sideEffect<HabitListUiState, HabitListIntent.Restore, HabitListIntent> { _, intent ->
        runCatchingCancellable { repository.setArchived(id = intent.habitId, isArchived = false) }.fold(
            onSuccess = { null },
            onFailure = { HabitListIntent.MessageReceived(HabitListMessage.Failed(it.toAppError())) },
        )
    }

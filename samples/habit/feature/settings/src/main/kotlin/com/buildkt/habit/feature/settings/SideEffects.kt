package com.buildkt.habit.feature.settings

import com.buildkt.habit.domain.repository.HabitRepository
import com.buildkt.mvi.sideEffect

fun loadSetupProgress(repository: HabitRepository) =
    sideEffect<SettingsUiState, SettingsIntent> { _, _ ->
        SettingsIntent.SetupProgressLoaded(setupProgress = repository.getSetupProgress())
    }

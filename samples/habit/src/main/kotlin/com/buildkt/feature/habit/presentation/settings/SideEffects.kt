package com.buildkt.feature.habit.presentation.settings

import com.buildkt.feature.habit.domain.HabitRepository
import com.buildkt.mvi.sideEffect

fun loadSetupProgress(repository: HabitRepository) =
    sideEffect<SettingsUiState, SettingsIntent> { _, _ ->
        SettingsIntent.SetupProgressLoaded(setupProgress = repository.getSetupProgress())
    }

package com.buildkt.feature.habit.presentation.settings

import com.buildkt.mvi.TriggersSideEffect

sealed interface SettingsIntent {
    @TriggersSideEffect
    data object PaneLaunched : SettingsIntent

    @TriggersSideEffect
    data object HabitsTabClicked : SettingsIntent

    @TriggersSideEffect
    data object AnalyticsTabClicked : SettingsIntent

    data class SetupProgressLoaded(val setupProgress: com.buildkt.feature.habit.domain.SetupProgress) : SettingsIntent
}

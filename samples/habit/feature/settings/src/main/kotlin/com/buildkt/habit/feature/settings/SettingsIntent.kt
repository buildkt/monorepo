package com.buildkt.habit.feature.settings

import com.buildkt.habit.domain.SetupProgress
import com.buildkt.mvi.TriggersSideEffect

sealed interface SettingsIntent {
    @TriggersSideEffect
    data object PaneLaunched : SettingsIntent

    @TriggersSideEffect
    data object HabitsTabClicked : SettingsIntent

    @TriggersSideEffect
    data object AnalyticsTabClicked : SettingsIntent

    data class SetupProgressLoaded(val setupProgress: SetupProgress) : SettingsIntent
}

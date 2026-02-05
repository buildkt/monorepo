package com.buildkt.habit.feature.settings

import com.buildkt.habit.domain.Language
import com.buildkt.habit.domain.repository.ThemeMode
import com.buildkt.mvi.TriggersSideEffect

sealed interface SettingsIntent {
    @TriggersSideEffect
    data object PaneLaunched : SettingsIntent

    data object ThemeItemClicked : SettingsIntent

    data object ThemeBottomSheetDismissed : SettingsIntent

    @TriggersSideEffect
    data class ThemeModeSelected(val mode: ThemeMode) : SettingsIntent

    data class ThemeModeLoaded(val mode: ThemeMode) : SettingsIntent

    data object LanguageItemClicked : SettingsIntent

    data object LanguageBottomSheetDismissed : SettingsIntent

    @TriggersSideEffect
    data class LanguageSelected(val language: Language) : SettingsIntent

    data class LanguageLoaded(val language: Language) : SettingsIntent

    data object ArchivedHabitItemClicked : SettingsIntent

    data object ExportDataTabClicked : SettingsIntent

    @TriggersSideEffect
    data object HabitsTabClicked : SettingsIntent

    @TriggersSideEffect
    data object AnalyticsTabClicked : SettingsIntent
}

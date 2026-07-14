package com.buildkt.habit.feature.settings

import com.buildkt.habit.domain.Language
import com.buildkt.habit.domain.repository.ThemeMode
sealed interface SettingsIntent {
    data object PaneLaunched : SettingsIntent

    data object ThemeItemClicked : SettingsIntent

    data object ThemeBottomSheetDismissed : SettingsIntent
    data class ThemeModeSelected(val mode: ThemeMode) : SettingsIntent

    data class ThemeModeLoaded(val mode: ThemeMode) : SettingsIntent

    data object LanguageItemClicked : SettingsIntent

    data object LanguageBottomSheetDismissed : SettingsIntent
    data class LanguageSelected(val language: Language) : SettingsIntent

    data class LanguageLoaded(val language: Language) : SettingsIntent

    data object ArchivedHabitItemClicked : SettingsIntent

    data object ExportDataTabClicked : SettingsIntent
    data object HabitsTabClicked : SettingsIntent
    data object AnalyticsTabClicked : SettingsIntent
}

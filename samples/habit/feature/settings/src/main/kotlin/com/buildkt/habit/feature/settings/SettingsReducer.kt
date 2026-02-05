package com.buildkt.habit.feature.settings

import com.buildkt.mvi.Reducer

fun settingsReducer(): Reducer<SettingsUiState, SettingsIntent> = Reducer { state, intent ->
    when (intent) {
        is SettingsIntent.ThemeItemClicked -> state.copy(
            isThemeBottomSheetVisible = true
        )
        is SettingsIntent.ThemeBottomSheetDismissed -> state.copy(
            isThemeBottomSheetVisible = false
        )
        is SettingsIntent.ThemeModeSelected -> state.copy(
            selectedThemeMode = intent.mode,
            isThemeBottomSheetVisible = false,
        )
        is SettingsIntent.ThemeModeLoaded -> state.copy(
            selectedThemeMode = intent.mode
        )
        is SettingsIntent.LanguageItemClicked -> state.copy(
            isLanguageBottomSheetVisible = true
        )
        is SettingsIntent.LanguageBottomSheetDismissed -> state.copy(
            isLanguageBottomSheetVisible = false
        )
        is SettingsIntent.LanguageSelected -> state.copy(
            selectedLanguage = intent.language,
            isLanguageBottomSheetVisible = false,
        )
        is SettingsIntent.LanguageLoaded -> state.copy(
            selectedLanguage = intent.language
        )
        else -> state
    }
}

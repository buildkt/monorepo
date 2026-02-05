package com.buildkt.habit.feature.settings

import androidx.compose.runtime.Immutable
import com.buildkt.habit.domain.Language
import com.buildkt.habit.domain.repository.ThemeMode

@Immutable
data class SettingsUiState(
    val selectedLanguage: Language = Language.DeviceDefault,
    val selectedThemeMode: ThemeMode = ThemeMode.Auto,
    val isThemeBottomSheetVisible: Boolean = false,
    val isLanguageBottomSheetVisible: Boolean = false,
)

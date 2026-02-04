package com.buildkt.feature.habit.presentation.settings

import androidx.compose.runtime.Immutable
import com.buildkt.feature.habit.domain.SetupProgress

@Immutable
data class SettingsUiState(
    val setupProgress: SetupProgress? = null,
    val languageLabel: String = "ENGLISH",
)

package com.buildkt.habit.feature.settings

import androidx.compose.runtime.Immutable
import com.buildkt.habit.domain.SetupProgress

@Immutable
data class SettingsUiState(
    val setupProgress: SetupProgress? = null,
    val languageLabel: String = "ENGLISH",
)

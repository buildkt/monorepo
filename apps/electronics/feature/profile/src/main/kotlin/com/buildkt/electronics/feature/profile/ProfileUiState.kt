package com.buildkt.electronics.feature.profile

import androidx.compose.runtime.Immutable
import com.buildkt.electronics.domain.Language
import com.buildkt.electronics.domain.ThemeMode

@Immutable
data class ProfileUiState(
    val isLoading: Boolean = true,
    val isLoggedIn: Boolean = false,
    val userName: String = "",
    val userEmail: String = "",
    val selectedThemeMode: ThemeMode = ThemeMode.Auto,
    val selectedLanguage: Language = Language.DeviceDefault,
    val isThemeBottomSheetVisible: Boolean = false,
    val isLanguageBottomSheetVisible: Boolean = false,
    val favoriteCount: Int = 0,
    val orderCount: Int = 0,
    val myItemsCount: Int = 0,
)

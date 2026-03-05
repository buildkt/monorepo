package com.buildkt.supermarket.feature.profile

import androidx.compose.runtime.Immutable

@Immutable
data class ProfileUiState(
    val isLoading: Boolean = true,
    val isLoggedIn: Boolean = false,
    val userName: String? = null,
    val userEmail: String? = null,
    val avatarUrl: String? = null,
    val selectedTheme: ThemeOption = ThemeOption.AUTO,
    val selectedLanguage: LanguageOption = LanguageOption.DEVICE_DEFAULT,
    val notificationsEnabled: Boolean = true,
    val showLogoutDialog: Boolean = false,
    val error: String? = null,
)

enum class ThemeOption(val displayName: String) {
    LIGHT("Light"),
    DARK("Dark"),
    AUTO("Auto"),
}

enum class LanguageOption(val displayName: String) {
    DEVICE_DEFAULT("Device Default"),
    ENGLISH("English"),
    SPANISH("Spanish"),
}

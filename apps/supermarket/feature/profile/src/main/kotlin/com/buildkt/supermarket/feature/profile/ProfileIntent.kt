package com.buildkt.supermarket.feature.profile

sealed interface ProfileIntent {
    data object PaneLaunched : ProfileIntent
    data object LoginClicked : ProfileIntent

    data object ShowLogoutDialog : ProfileIntent

    data object DismissLogoutDialog : ProfileIntent
    data object ConfirmLogout : ProfileIntent

    data class ThemeSelected(val theme: ThemeOption) : ProfileIntent

    data class LanguageSelected(val language: LanguageOption) : ProfileIntent

    data class NotificationsToggled(val enabled: Boolean) : ProfileIntent
    data object MyOrdersClicked : ProfileIntent
    data object MyAddressesClicked : ProfileIntent
    data object PaymentMethodsClicked : ProfileIntent

    data class UserLoaded(
        val isLoggedIn: Boolean,
        val userName: String?,
        val userEmail: String?,
        val avatarUrl: String?,
    ) : ProfileIntent

    data class LogoutResult(val success: Boolean) : ProfileIntent
}

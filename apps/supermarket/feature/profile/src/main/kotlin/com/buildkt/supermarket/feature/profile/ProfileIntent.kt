package com.buildkt.supermarket.feature.profile

import com.buildkt.mvi.TriggersSideEffect

sealed interface ProfileIntent {

    @TriggersSideEffect
    data object PaneLaunched : ProfileIntent

    @TriggersSideEffect
    data object LoginClicked : ProfileIntent

    data object ShowLogoutDialog : ProfileIntent

    data object DismissLogoutDialog : ProfileIntent

    @TriggersSideEffect
    data object ConfirmLogout : ProfileIntent

    data class ThemeSelected(val theme: ThemeOption) : ProfileIntent

    data class LanguageSelected(val language: LanguageOption) : ProfileIntent

    data class NotificationsToggled(val enabled: Boolean) : ProfileIntent

    @TriggersSideEffect
    data object MyOrdersClicked : ProfileIntent

    @TriggersSideEffect
    data object MyAddressesClicked : ProfileIntent

    @TriggersSideEffect
    data object PaymentMethodsClicked : ProfileIntent

    data class UserLoaded(
        val isLoggedIn: Boolean,
        val userName: String?,
        val userEmail: String?,
        val avatarUrl: String?,
    ) : ProfileIntent

    data class LogoutResult(val success: Boolean) : ProfileIntent
}

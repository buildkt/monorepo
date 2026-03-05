package com.buildkt.supermarket.feature.profile

import com.buildkt.mvi.Reducer

val ProfileReducer: Reducer<ProfileUiState, ProfileIntent> = Reducer { state, intent ->
    when (intent) {
        ProfileIntent.PaneLaunched -> state.copy(isLoading = true)

        ProfileIntent.LoginClicked -> state

        ProfileIntent.ShowLogoutDialog -> state.copy(showLogoutDialog = true)

        ProfileIntent.DismissLogoutDialog -> state.copy(showLogoutDialog = false)

        ProfileIntent.ConfirmLogout -> state.copy(
            showLogoutDialog = false,
            isLoading = true,
        )

        is ProfileIntent.ThemeSelected -> state.copy(selectedTheme = intent.theme)

        is ProfileIntent.LanguageSelected -> state.copy(selectedLanguage = intent.language)

        is ProfileIntent.NotificationsToggled -> state.copy(notificationsEnabled = intent.enabled)

        ProfileIntent.MyOrdersClicked,
        ProfileIntent.MyAddressesClicked,
        ProfileIntent.PaymentMethodsClicked -> state

        is ProfileIntent.UserLoaded -> state.copy(
            isLoading = false,
            isLoggedIn = intent.isLoggedIn,
            userName = intent.userName,
            userEmail = intent.userEmail,
            avatarUrl = intent.avatarUrl,
        )

        is ProfileIntent.LogoutResult -> state.copy(
            isLoading = false,
            isLoggedIn = !intent.success,
            userName = if (intent.success) null else state.userName,
            userEmail = if (intent.success) null else state.userEmail,
            avatarUrl = if (intent.success) null else state.avatarUrl,
        )
    }
}

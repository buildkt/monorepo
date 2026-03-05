package com.buildkt.electronics.feature.profile

import com.buildkt.mvi.Reducer

val ProfileReducer: Reducer<ProfileUiState, ProfileIntent> = Reducer { state, intent ->
    when (intent) {
        ProfileIntent.PaneLaunched -> state.copy(isLoading = true)

        ProfileIntent.ThemeItemClicked -> state.copy(isThemeBottomSheetVisible = true)

        ProfileIntent.ThemeBottomSheetDismissed -> state.copy(isThemeBottomSheetVisible = false)

        is ProfileIntent.ThemeModeSelected -> state.copy(
            selectedThemeMode = intent.mode,
            isThemeBottomSheetVisible = false,
        )

        is ProfileIntent.ThemeModeLoaded -> state.copy(selectedThemeMode = intent.mode)

        ProfileIntent.LanguageItemClicked -> state.copy(isLanguageBottomSheetVisible = true)

        ProfileIntent.LanguageBottomSheetDismissed -> state.copy(isLanguageBottomSheetVisible = false)

        is ProfileIntent.LanguageSelected -> state.copy(
            selectedLanguage = intent.language,
            isLanguageBottomSheetVisible = false,
        )

        is ProfileIntent.LanguageLoaded -> state.copy(selectedLanguage = intent.language)

        ProfileIntent.FavoritesClicked -> state

        ProfileIntent.MyOrdersClicked -> state

        ProfileIntent.MyItemsClicked -> state

        ProfileIntent.LoginClicked -> state

        ProfileIntent.LogoutClicked -> state

        ProfileIntent.ListingTabClicked -> state

        ProfileIntent.CreatePublicationTabClicked -> state

        is ProfileIntent.UserLoaded -> state.copy(
            isLoading = false,
            isLoggedIn = intent.isLoggedIn,
            userName = intent.userName,
            userEmail = intent.userEmail,
            favoriteCount = intent.favoriteCount,
            orderCount = intent.orderCount,
            myItemsCount = intent.myItemsCount,
        )

        ProfileIntent.LogoutSuccess -> state.copy(
            isLoggedIn = false,
            userName = "",
            userEmail = "",
            favoriteCount = 0,
            orderCount = 0,
            myItemsCount = 0,
        )
    }
}

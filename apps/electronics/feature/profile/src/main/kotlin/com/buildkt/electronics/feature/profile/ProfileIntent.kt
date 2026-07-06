package com.buildkt.electronics.feature.profile

import com.buildkt.electronics.domain.Language
import com.buildkt.electronics.domain.ThemeMode
sealed interface ProfileIntent {
    data object PaneLaunched : ProfileIntent

    data object ThemeItemClicked : ProfileIntent

    data object ThemeBottomSheetDismissed : ProfileIntent
    data class ThemeModeSelected(val mode: ThemeMode) : ProfileIntent

    data class ThemeModeLoaded(val mode: ThemeMode) : ProfileIntent

    data object LanguageItemClicked : ProfileIntent

    data object LanguageBottomSheetDismissed : ProfileIntent
    data class LanguageSelected(val language: Language) : ProfileIntent

    data class LanguageLoaded(val language: Language) : ProfileIntent
    data object FavoritesClicked : ProfileIntent
    data object MyOrdersClicked : ProfileIntent
    data object MyItemsClicked : ProfileIntent
    data object LoginClicked : ProfileIntent
    data object LogoutClicked : ProfileIntent
    data object ListingTabClicked : ProfileIntent
    data object CreatePublicationTabClicked : ProfileIntent

    data class UserLoaded(
        val isLoggedIn: Boolean,
        val userName: String,
        val userEmail: String,
        val favoriteCount: Int,
        val orderCount: Int,
        val myItemsCount: Int,
    ) : ProfileIntent

    data object LogoutSuccess : ProfileIntent
}

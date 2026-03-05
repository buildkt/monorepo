package com.buildkt.electronics.feature.profile

import com.buildkt.electronics.domain.Language
import com.buildkt.electronics.domain.ThemeMode
import com.buildkt.mvi.TriggersSideEffect

sealed interface ProfileIntent {

    @TriggersSideEffect
    data object PaneLaunched : ProfileIntent

    data object ThemeItemClicked : ProfileIntent

    data object ThemeBottomSheetDismissed : ProfileIntent

    @TriggersSideEffect
    data class ThemeModeSelected(val mode: ThemeMode) : ProfileIntent

    data class ThemeModeLoaded(val mode: ThemeMode) : ProfileIntent

    data object LanguageItemClicked : ProfileIntent

    data object LanguageBottomSheetDismissed : ProfileIntent

    @TriggersSideEffect
    data class LanguageSelected(val language: Language) : ProfileIntent

    data class LanguageLoaded(val language: Language) : ProfileIntent

    @TriggersSideEffect
    data object FavoritesClicked : ProfileIntent

    @TriggersSideEffect
    data object MyOrdersClicked : ProfileIntent

    @TriggersSideEffect
    data object MyItemsClicked : ProfileIntent

    @TriggersSideEffect
    data object LoginClicked : ProfileIntent

    @TriggersSideEffect
    data object LogoutClicked : ProfileIntent

    @TriggersSideEffect
    data object ListingTabClicked : ProfileIntent

    @TriggersSideEffect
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

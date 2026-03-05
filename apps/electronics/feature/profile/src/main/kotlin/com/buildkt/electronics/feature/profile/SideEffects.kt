package com.buildkt.electronics.feature.profile

import com.buildkt.electronics.domain.repository.FavoriteRepository
import com.buildkt.electronics.domain.repository.OrderRepository
import com.buildkt.electronics.domain.repository.ProductRepository
import com.buildkt.electronics.domain.repository.SettingsRepository
import com.buildkt.electronics.domain.repository.UserRepository
import com.buildkt.mvi.sideEffect
import kotlinx.coroutines.flow.first

fun loadProfile(
    userRepository: UserRepository,
    favoriteRepository: FavoriteRepository,
    orderRepository: OrderRepository,
    productRepository: ProductRepository,
) = sideEffect<ProfileUiState, ProfileIntent> { _, _ ->
    val currentUser = userRepository.getCurrentUser()

    if (currentUser == null) {
        ProfileIntent.UserLoaded(
            isLoggedIn = false,
            userName = "",
            userEmail = "",
            favoriteCount = 0,
            orderCount = 0,
            myItemsCount = 0,
        )
    } else {
        val favoriteCount = favoriteRepository.getFavorites(currentUser.id).size
        val orderCount = orderRepository.getByBuyerId(currentUser.id).size
        val myItemsCount = productRepository.getBySellerId(currentUser.id).size

        ProfileIntent.UserLoaded(
            isLoggedIn = true,
            userName = currentUser.name,
            userEmail = currentUser.email,
            favoriteCount = favoriteCount,
            orderCount = orderCount,
            myItemsCount = myItemsCount,
        )
    }
}

fun observeThemeMode(
    settingsRepository: SettingsRepository,
) = sideEffect<ProfileUiState, ProfileIntent> { _, _ ->
    val themeMode = settingsRepository.observeThemeMode().first()
    ProfileIntent.ThemeModeLoaded(themeMode)
}

fun saveThemeMode(
    settingsRepository: SettingsRepository,
) = sideEffect<ProfileUiState, ProfileIntent> { _, intent ->
    val mode = (intent as ProfileIntent.ThemeModeSelected).mode
    settingsRepository.setThemeMode(mode)
    null
}

fun observeLanguage(
    settingsRepository: SettingsRepository,
) = sideEffect<ProfileUiState, ProfileIntent> { _, _ ->
    val language = settingsRepository.observeLanguage().first()
    ProfileIntent.LanguageLoaded(language)
}

fun saveLanguage(
    settingsRepository: SettingsRepository,
) = sideEffect<ProfileUiState, ProfileIntent> { _, intent ->
    val language = (intent as ProfileIntent.LanguageSelected).language
    settingsRepository.setLanguage(language)
    null
}

fun logout(
    userRepository: UserRepository,
) = sideEffect<ProfileUiState, ProfileIntent> { _, _ ->
    userRepository.logout()
    ProfileIntent.LogoutSuccess
}

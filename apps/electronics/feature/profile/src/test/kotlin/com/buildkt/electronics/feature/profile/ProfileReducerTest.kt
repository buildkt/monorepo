package com.buildkt.electronics.feature.profile

import com.buildkt.electronics.domain.Language
import com.buildkt.electronics.domain.ThemeMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ProfileReducerTest {

    private val reducer = ProfileReducer

    @Test
    fun `PaneLaunched sets isLoading to true`() {
        val initial = ProfileUiState(isLoading = false)

        val next = reducer.reduce(initial, ProfileIntent.PaneLaunched)

        assertTrue(next.isLoading)
    }

    @Test
    fun `ThemeItemClicked shows theme bottom sheet`() {
        val initial = ProfileUiState(isThemeBottomSheetVisible = false)

        val next = reducer.reduce(initial, ProfileIntent.ThemeItemClicked)

        assertTrue(next.isThemeBottomSheetVisible)
    }

    @Test
    fun `ThemeBottomSheetDismissed hides theme bottom sheet`() {
        val initial = ProfileUiState(isThemeBottomSheetVisible = true)

        val next = reducer.reduce(initial, ProfileIntent.ThemeBottomSheetDismissed)

        assertFalse(next.isThemeBottomSheetVisible)
    }

    @Test
    fun `ThemeModeSelected updates mode and dismisses sheet`() {
        val initial = ProfileUiState(
            selectedThemeMode = ThemeMode.Auto,
            isThemeBottomSheetVisible = true,
        )

        val next = reducer.reduce(initial, ProfileIntent.ThemeModeSelected(ThemeMode.Dark))

        assertEquals(ThemeMode.Dark, next.selectedThemeMode)
        assertFalse(next.isThemeBottomSheetVisible)
    }

    @Test
    fun `ThemeModeLoaded updates selectedThemeMode`() {
        val initial = ProfileUiState(selectedThemeMode = ThemeMode.Auto)

        val next = reducer.reduce(initial, ProfileIntent.ThemeModeLoaded(ThemeMode.Light))

        assertEquals(ThemeMode.Light, next.selectedThemeMode)
    }

    @Test
    fun `LanguageItemClicked shows language bottom sheet`() {
        val initial = ProfileUiState(isLanguageBottomSheetVisible = false)

        val next = reducer.reduce(initial, ProfileIntent.LanguageItemClicked)

        assertTrue(next.isLanguageBottomSheetVisible)
    }

    @Test
    fun `LanguageBottomSheetDismissed hides language bottom sheet`() {
        val initial = ProfileUiState(isLanguageBottomSheetVisible = true)

        val next = reducer.reduce(initial, ProfileIntent.LanguageBottomSheetDismissed)

        assertFalse(next.isLanguageBottomSheetVisible)
    }

    @Test
    fun `LanguageSelected updates language and dismisses sheet`() {
        val initial = ProfileUiState(
            selectedLanguage = Language.DeviceDefault,
            isLanguageBottomSheetVisible = true,
        )

        val next = reducer.reduce(initial, ProfileIntent.LanguageSelected(Language.Spanish))

        assertEquals(Language.Spanish, next.selectedLanguage)
        assertFalse(next.isLanguageBottomSheetVisible)
    }

    @Test
    fun `LanguageLoaded updates selectedLanguage`() {
        val initial = ProfileUiState()

        val next = reducer.reduce(initial, ProfileIntent.LanguageLoaded(Language.English))

        assertEquals(Language.English, next.selectedLanguage)
    }

    @Test
    fun `UserLoaded clears loading and sets user fields`() {
        val initial = ProfileUiState(isLoading = true)

        val next = reducer.reduce(
            initial,
            ProfileIntent.UserLoaded(
                isLoggedIn = true,
                userName = "Ada",
                userEmail = "ada@example.com",
                favoriteCount = 3,
                orderCount = 2,
                myItemsCount = 1,
            ),
        )

        assertFalse(next.isLoading)
        assertTrue(next.isLoggedIn)
        assertEquals("Ada", next.userName)
        assertEquals("ada@example.com", next.userEmail)
        assertEquals(3, next.favoriteCount)
        assertEquals(2, next.orderCount)
        assertEquals(1, next.myItemsCount)
    }

    @Test
    fun `LogoutSuccess clears user session fields`() {
        val initial = ProfileUiState(
            isLoggedIn = true,
            userName = "Ada",
            userEmail = "ada@example.com",
            favoriteCount = 5,
            orderCount = 4,
            myItemsCount = 3,
        )

        val next = reducer.reduce(initial, ProfileIntent.LogoutSuccess)

        assertFalse(next.isLoggedIn)
        assertEquals("", next.userName)
        assertEquals("", next.userEmail)
        assertEquals(0, next.favoriteCount)
        assertEquals(0, next.orderCount)
        assertEquals(0, next.myItemsCount)
    }

    @Test
    fun `navigation intents do not change state`() {
        val initial = ProfileUiState(userName = "X")

        assertEquals(initial, reducer.reduce(initial, ProfileIntent.FavoritesClicked))
        assertEquals(initial, reducer.reduce(initial, ProfileIntent.MyOrdersClicked))
        assertEquals(initial, reducer.reduce(initial, ProfileIntent.MyItemsClicked))
        assertEquals(initial, reducer.reduce(initial, ProfileIntent.LoginClicked))
        assertEquals(initial, reducer.reduce(initial, ProfileIntent.LogoutClicked))
        assertEquals(initial, reducer.reduce(initial, ProfileIntent.ListingTabClicked))
        assertEquals(initial, reducer.reduce(initial, ProfileIntent.CreatePublicationTabClicked))
    }
}

package com.buildkt.pricetrack.composition.presentation.content

import com.buildkt.pricetrack.domain.Session
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MainReducerTest {

    @Test
    fun `ListenSessionUpdates intent keeps state unchanged`() {
        val initialState = MainUiState()
        val newState = MainReducer.reduce(initialState, MainIntent.ListenSessionUpdates)
        assertEquals(initialState, newState)
    }

    @Test
    fun `TabSelected updates selectedTab when tab changes`() {
        val initialState = MainUiState(selectedTab = MainTab.Products)
        val newState = MainReducer.reduce(initialState, MainIntent.TabSelected(MainTab.Account))
        assertEquals(MainTab.Account, newState.selectedTab)
    }

    @Test
    fun `TabSelected keeps state unchanged when tab is same`() {
        val initialState = MainUiState(selectedTab = MainTab.Products)
        val newState = MainReducer.reduce(initialState, MainIntent.TabSelected(MainTab.Products))
        assertEquals(initialState, newState)
    }

    @Test
    fun `SessionUpdate updates isAuthenticated when session is non-null`() {
        val initialState = MainUiState(isAuthenticated = null)
        val session = Session(accessToken = "access", refreshToken = "refresh", userId = "user1")
        val newState = MainReducer.reduce(initialState, MainIntent.SessionUpdate(session))
        assertEquals(true, newState.isAuthenticated)
    }

    @Test
    fun `SessionUpdate updates isAuthenticated to false when session is null`() {
        val initialState = MainUiState(isAuthenticated = true)
        val newState = MainReducer.reduce(initialState, MainIntent.SessionUpdate(null))
        assertEquals(false, newState.isAuthenticated)
    }

    @Test
    fun `DestinationChanged shows the bottom bar on the Products tab root`() {
        val initialState = MainUiState(showBottomBar = false)
        val newState = MainReducer.reduce(
            initialState,
            MainIntent.DestinationChanged(tab = MainTab.Products),
        )
        assertTrue(newState.showBottomBar)
    }

    @Test
    fun `DestinationChanged shows the bottom bar on the Account tab root`() {
        val initialState = MainUiState(showBottomBar = false)
        val newState = MainReducer.reduce(
            initialState,
            MainIntent.DestinationChanged(tab = MainTab.Account),
        )
        assertTrue(newState.showBottomBar)
    }

    @Test
    fun `DestinationChanged hides the bottom bar on other screens`() {
        val initialState = MainUiState(showBottomBar = true)
        val newState = MainReducer.reduce(
            initialState,
            MainIntent.DestinationChanged(tab = null),
        )
        assertFalse(newState.showBottomBar)
    }
}

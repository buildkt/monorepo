package com.buildkt.habittrack.composition.presentation.content

import com.buildkt.habittrack.domain.AppSettings
import com.buildkt.habittrack.domain.ThemeMode
import com.buildkt.habittrack.domain.ThemePalette
import kotlin.test.Test
import kotlin.test.assertEquals

class MainReducerTest {

    private val saved = MainUiState(settings = AppSettings(ThemeMode.DARK, ThemePalette.SUNSET))

    @Test
    fun `observing the settings again keeps the ones on screen, so the app doesn't go blank`() {
        assertEquals(saved, MainReducer.reduce(saved, MainIntent.ObserveSettings))
    }

    @Test
    fun `new settings replace the old ones`() {
        val changed = AppSettings(ThemeMode.LIGHT, ThemePalette.OCEAN)

        assertEquals(MainUiState(settings = changed), MainReducer.reduce(saved, MainIntent.SettingsChanged(changed)))
    }

    @Test
    fun `the selected tab is the one on screen, not the one tapped`() {
        val today = MainReducer.reduce(saved, MainIntent.DestinationChanged(MainTab.TODAY))

        assertEquals(MainTab.TODAY, MainReducer.reduce(today, MainIntent.TabSelected(MainTab.HABITS)).selectedTab)
        assertEquals(saved, MainReducer.reduce(today, MainIntent.DestinationChanged(tab = null)))
    }
}

package com.buildkt.habittrack.composition.presentation.content

import com.buildkt.habittrack.domain.AppSettings
import com.buildkt.habittrack.domain.ThemeMode
import com.buildkt.habittrack.domain.ThemePalette
import com.buildkt.habittrack.domain.repository.SettingsRepository
import com.buildkt.habittrack.feature.habitlist.HabitListRoute
import com.buildkt.habittrack.feature.today.TodayRoute
import com.buildkt.mvi.DefaultStateHolder
import com.buildkt.mvi.SideEffectResult
import com.buildkt.mvi.android.NavigationEvent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

/** The side effects running with the reducer, as they do in the app. */
@OptIn(ExperimentalCoroutinesApi::class)
class MainSideEffectsTest {

    private val repository = FakeSettingsRepository()

    @Test
    fun `there are no settings until they're read, then every change is followed`() = runTest {
        val holder = stateHolder()
        holder.onIntent(MainIntent.ObserveSettings)
        runCurrent()
        assertNull(holder.uiState.value.settings)

        val saved = AppSettings(themeMode = ThemeMode.DARK, themePalette = ThemePalette.FOREST)
        repository.settings.emit(saved)
        runCurrent()
        assertEquals(saved, holder.uiState.value.settings)

        val changed = saved.copy(themePalette = ThemePalette.LAVENDER)
        repository.settings.emit(changed)
        runCurrent()
        assertEquals(changed, holder.uiState.value.settings)
    }

    @Test
    fun `asking again, as a recreated activity does, keeps the settings and observes them once`() = runTest {
        val holder = stateHolder()
        val saved = AppSettings(themeMode = ThemeMode.LIGHT, themePalette = ThemePalette.SUNSET)
        holder.onIntent(MainIntent.ObserveSettings)
        runCurrent()
        repository.settings.emit(saved)
        runCurrent()

        holder.onIntent(MainIntent.ObserveSettings)
        runCurrent()

        assertEquals(saved, holder.uiState.value.settings)
        assertEquals(1, repository.settings.subscriptionCount.value)
    }

    @Test
    fun `a tab opens above Today, and the open one does nothing`() = runTest {
        val state = MainUiState(selectedTab = MainTab.PROGRESS)
        val tabSelected = MainSideEffects(repository).tabSelected

        assertEquals(
            listOf(
                SideEffectResult.Navigation(NavigationEvent.PopUpTo(route = TodayRoute)),
                SideEffectResult.NoOp,
                SideEffectResult.Navigation(NavigationEvent.To(route = HabitListRoute, popUpToRoute = TodayRoute)),
            ),
            MainTab.entries.map { tabSelected(state, MainIntent.TabSelected(it)) },
        )
    }

    private fun TestScope.stateHolder() = DefaultStateHolder<MainUiState, MainIntent, NavigationEvent>(
        initialState = MainUiState(),
        reducer = MainReducer,
        sideEffects = MainSideEffects(repository),
        coroutineScope = backgroundScope,
    )
}

private class FakeSettingsRepository : SettingsRepository {

    /** Has no value at first, like the settings before they're read from the file. */
    val settings = MutableSharedFlow<AppSettings>()

    override fun observe(): Flow<AppSettings> = settings

    override suspend fun setThemeMode(mode: ThemeMode) = error("Not used")

    override suspend fun setThemePalette(palette: ThemePalette) = error("Not used")
}

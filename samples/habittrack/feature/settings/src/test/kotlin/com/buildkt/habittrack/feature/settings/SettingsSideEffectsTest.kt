package com.buildkt.habittrack.feature.settings

import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.AppErrorException
import com.buildkt.habittrack.domain.AppSettings
import com.buildkt.habittrack.domain.ThemeMode
import com.buildkt.habittrack.domain.ThemePalette
import com.buildkt.habittrack.domain.repository.SettingsRepository
import com.buildkt.mvi.DefaultStateHolder
import com.buildkt.mvi.android.NavigationEvent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

/** The side effects running with the reducer, as they do in the app. */
@OptIn(ExperimentalCoroutinesApi::class)
class SettingsSideEffectsTest {

    private val repository = FakeSettingsRepository()

    private fun TestScope.screen() = Screen(scope = this, sideEffects = SettingsSideEffects(repository))

    @Test
    fun `the mode and the color theme are chosen independently`() = runTest {
        val screen = screen()
        assertEquals(AppSettings(), screen.state.settings)

        screen.send(SettingsIntent.ModeSelected(ThemeMode.DARK))
        screen.send(SettingsIntent.PaletteSelected(ThemePalette.SUNSET))

        assertEquals(AppSettings(ThemeMode.DARK, ThemePalette.SUNSET), screen.state.settings)
    }

    @Test
    fun `the last of several quick choices stays, even when the first is slow to save`() = runTest {
        val screen = screen()
        repository.saveMillis = mapOf(ThemePalette.FOREST to 100, ThemePalette.LAVENDER to 1)

        screen.send(
            SettingsIntent.PaletteSelected(ThemePalette.FOREST),
            SettingsIntent.PaletteSelected(ThemePalette.LAVENDER),
        )
        advanceTimeBy(1_000)

        assertEquals(ThemePalette.LAVENDER, screen.state.settings?.themePalette)
    }

    @Test
    fun `a choice that can't be saved isn't shown as selected, and the next one clears the error`() = runTest {
        val screen = screen()
        val diskFull = AppError.Local(AppError.LocalType.DISK_FULL)

        repository.error = diskFull
        screen.send(SettingsIntent.ModeSelected(ThemeMode.DARK))
        assertEquals(SettingsUiState(settings = AppSettings(), saveError = diskFull), screen.state)

        repository.error = null
        screen.send(SettingsIntent.ModeSelected(ThemeMode.LIGHT))
        assertEquals(ThemeMode.LIGHT, screen.state.settings?.themeMode)
        assertNull(screen.state.saveError)
    }
}

/** The Settings state holder, opened like the app does it. */
@OptIn(ExperimentalCoroutinesApi::class)
private class Screen(private val scope: TestScope, sideEffects: SettingsSideEffects) {

    private val holder = DefaultStateHolder<SettingsUiState, SettingsIntent, NavigationEvent>(
        initialState = SettingsUiState(),
        reducer = SettingsReducer,
        sideEffects = sideEffects,
        coroutineScope = scope.backgroundScope,
    )

    val state: SettingsUiState get() = holder.uiState.value

    init {
        send(SettingsIntent.Load)
    }

    fun send(vararg intents: SettingsIntent) {
        intents.forEach(holder::onIntent)
        scope.runCurrent()
    }
}

private class FakeSettingsRepository : SettingsRepository {

    /** Thrown when saving while it's set. */
    var error: AppError? = null

    /** How long saving each palette takes. */
    var saveMillis: Map<ThemePalette, Long> = emptyMap()

    private val settings = MutableStateFlow(AppSettings())

    override fun observe(): Flow<AppSettings> = settings

    override suspend fun setThemeMode(mode: ThemeMode) {
        error?.let { throw AppErrorException(it) }
        settings.value = settings.value.copy(themeMode = mode)
    }

    override suspend fun setThemePalette(palette: ThemePalette) {
        error?.let { throw AppErrorException(it) }
        delay(saveMillis[palette] ?: 0)
        settings.value = settings.value.copy(themePalette = palette)
    }
}

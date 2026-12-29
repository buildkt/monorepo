package com.buildkt.habittrack.composition.presentation.content

import com.buildkt.habittrack.composition.navigation.navigationEvent
import com.buildkt.habittrack.domain.repository.SettingsRepository
import com.buildkt.mvi.IntentSideEffect
import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.SideEffectResult
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.latest
import com.buildkt.mvi.observableSideEffect
import javax.inject.Inject
import kotlinx.coroutines.flow.map

@MviSideEffects(uiState = MainUiState::class)
class MainSideEffects @Inject constructor(private val settingsRepository: SettingsRepository) : MainSideEffectMap() {

    // The latest one only: a recreated activity asks again
    override val observeSettings get() = observeSettings(settingsRepository).latest()

    override val tabSelected get() = openTab
}

private val openTab =
    IntentSideEffect<MainUiState, MainIntent.TabSelected, MainIntent, NavigationEvent> { state, intent ->
        if (intent.tab == state.selectedTab) {
            SideEffectResult.NoOp
        } else {
            SideEffectResult.Navigation(event = intent.tab.navigationEvent())
        }
    }

private fun observeSettings(repository: SettingsRepository) = observableSideEffect<MainUiState, MainIntent> {
    repository.observe().map { MainIntent.SettingsChanged(settings = it) }
}

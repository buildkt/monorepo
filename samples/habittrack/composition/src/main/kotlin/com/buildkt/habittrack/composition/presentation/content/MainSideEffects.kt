package com.buildkt.habittrack.composition.presentation.content

import com.buildkt.habittrack.domain.repository.SettingsRepository
import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.latest
import com.buildkt.mvi.observableSideEffect
import javax.inject.Inject
import kotlinx.coroutines.flow.map

@MviSideEffects(uiState = MainUiState::class)
class MainSideEffects @Inject constructor(private val settingsRepository: SettingsRepository) : MainSideEffectMap() {

    // The latest one only: a recreated activity asks again
    override val observeSettings get() = observeSettings(settingsRepository).latest()
}

private fun observeSettings(repository: SettingsRepository) = observableSideEffect<MainUiState, MainIntent> {
    repository.observe().map { MainIntent.SettingsChanged(settings = it) }
}

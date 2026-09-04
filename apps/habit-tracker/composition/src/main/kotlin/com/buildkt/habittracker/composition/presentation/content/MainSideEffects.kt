package com.buildkt.habittracker.composition.presentation.content

import com.buildkt.habittracker.data.local.SessionManager
import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.observableSideEffect
import javax.inject.Inject
import kotlinx.coroutines.flow.map

@MviSideEffects(uiState = MainUiState::class)
class MainSideEffects @Inject constructor(
    private val sessionManager: SessionManager
) : MainSideEffectMap() {

    override val listenSessionUpdates get() = observableSideEffect<MainUiState, MainIntent> { _ ->
        sessionManager.session.map { MainIntent.SessionUpdate(it) }
    }
}

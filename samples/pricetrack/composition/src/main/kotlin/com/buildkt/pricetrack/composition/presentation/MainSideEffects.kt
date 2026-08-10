package com.buildkt.pricetrack.composition.presentation

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.SideEffect
import com.buildkt.mvi.observableSideEffect
import com.buildkt.pricetrack.data.local.SessionManager
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@MviSideEffects(uiState = MainUiState::class)
class MainSideEffects @Inject constructor(sessionManager: SessionManager) : MainSideEffectMap() {

    override val listenSessionUpdates: SideEffect<MainUiState, MainIntent> = listenSessionUpdates(sessionManager)

}

private fun listenSessionUpdates(sessionManager: SessionManager) = observableSideEffect<MainUiState, MainIntent> { _ ->
    sessionManager.session.map { session -> MainIntent.SessionUpdate(session)  }
}

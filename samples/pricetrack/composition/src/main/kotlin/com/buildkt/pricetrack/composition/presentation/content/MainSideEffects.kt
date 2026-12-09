package com.buildkt.pricetrack.composition.presentation.content

import com.buildkt.coroutines.IoDispatcher
import com.buildkt.mvi.IntentSideEffect
import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.SideEffect
import com.buildkt.mvi.SideEffectResult
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.observableSideEffect
import com.buildkt.pricetrack.composition.navigation.PriceTrackRoute
import com.buildkt.pricetrack.data.local.PriceTrackDatabase
import com.buildkt.pricetrack.data.local.SessionManager
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@MviSideEffects(uiState = MainUiState::class)
class MainSideEffects @Inject constructor(
    private val sessionManager: SessionManager,
    private val database: PriceTrackDatabase,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : MainSideEffectMap() {

    override val listenSessionUpdates: SideEffect<MainUiState, MainIntent, NavigationEvent> =
        listenSessionUpdates(sessionManager)

    override val sessionUpdate =
        IntentSideEffect<MainUiState, MainIntent.SessionUpdate, MainIntent, NavigationEvent> { _, intent ->
            if (intent.session == null) {
                withContext(ioDispatcher) {
                    database.clearAllTables()
                }
                SideEffectResult.Navigation(
                    event = NavigationEvent.To(
                        route = PriceTrackRoute.Login.route,
                        popUpToRoute = PriceTrackRoute.navGraphRoute,
                        inclusive = true
                    )
                )
            } else {
                SideEffectResult.NoOp
            }
        }

    override val tabSelected =
        IntentSideEffect<MainUiState, MainIntent.TabSelected, MainIntent, NavigationEvent> { state, intent ->
            if (state.selectedTab == intent.tab) {
                SideEffectResult.NoOp
            } else {
                val route = when (intent.tab) {
                    MainTab.Products -> PriceTrackRoute.ProductList.route
                    MainTab.Account -> PriceTrackRoute.AccountMenu.route
                }
                SideEffectResult.Navigation(event = NavigationEvent.To(route))
            }
        }
}

private fun listenSessionUpdates(sessionManager: SessionManager) = observableSideEffect<MainUiState, MainIntent> { _ ->
    sessionManager.session.map { session -> MainIntent.SessionUpdate(session) }
}

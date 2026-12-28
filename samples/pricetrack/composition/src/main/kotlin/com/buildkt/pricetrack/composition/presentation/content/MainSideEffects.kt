package com.buildkt.pricetrack.composition.presentation.content

import com.buildkt.coroutines.IoDispatcher
import com.buildkt.mvi.IntentSideEffect
import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.SideEffect
import com.buildkt.mvi.SideEffectResult
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.observableSideEffect
import com.buildkt.pricetrack.composition.navigation.PriceTrackGraph
import com.buildkt.pricetrack.composition.navigation.linkRoute
import com.buildkt.pricetrack.composition.navigation.route
import com.buildkt.pricetrack.data.local.PriceTrackDatabase
import com.buildkt.pricetrack.data.local.SessionManager
import com.buildkt.pricetrack.feature.authenticationlogin.LoginRoute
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
        IntentSideEffect<MainUiState, MainIntent.SessionUpdate, MainIntent, NavigationEvent> { state, intent ->
            if (intent.session == null) {
                withContext(ioDispatcher) {
                    database.clearAllTables()
                }
                SideEffectResult.Navigation(
                    event = NavigationEvent.To(
                        route = state.pendingLink?.let(::linkRoute) ?: LoginRoute,
                        popUpToRoute = PriceTrackGraph,
                        inclusive = true
                    )
                )
            } else {
                SideEffectResult.NoOp
            }
        }

    override val linkOpened =
        IntentSideEffect<MainUiState, MainIntent.LinkOpened, MainIntent, NavigationEvent> { state, intent ->
            // Before the session is known, the link waits for sessionUpdate or destinationChanged to open it
            openLink(intent.url.takeIf { state.isAuthenticated != null })
        }

    override val destinationChanged =
        IntentSideEffect<MainUiState, MainIntent.DestinationChanged, MainIntent, NavigationEvent> { state, intent ->
            openLink(state.pendingLink.takeIf { intent.tab != null })
        }

    override val tabSelected =
        IntentSideEffect<MainUiState, MainIntent.TabSelected, MainIntent, NavigationEvent> { state, intent ->
            if (state.selectedTab == intent.tab) {
                SideEffectResult.NoOp
            } else {
                SideEffectResult.Navigation(event = NavigationEvent.To(route = intent.tab.route()))
            }
        }
}

private fun openLink(url: String?): SideEffectResult<MainIntent, NavigationEvent> =
    when (val route = url?.let(::linkRoute)) {
        null -> SideEffectResult.NoOp
        else -> SideEffectResult.Navigation(event = NavigationEvent.To(route = route))
    }

private fun listenSessionUpdates(sessionManager: SessionManager) = observableSideEffect<MainUiState, MainIntent> { _ ->
    sessionManager.session.map { session -> MainIntent.SessionUpdate(session) }
}

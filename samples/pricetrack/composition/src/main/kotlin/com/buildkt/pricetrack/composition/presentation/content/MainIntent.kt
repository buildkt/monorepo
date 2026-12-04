package com.buildkt.pricetrack.composition.presentation.content

import com.buildkt.pricetrack.domain.Session

sealed interface MainIntent {

    data object ListenSessionUpdates : MainIntent

    data class TabSelected(val tab: MainTab) : MainIntent

    data class SessionUpdate(val session: Session?) : MainIntent

    data class RouteChanged(val route: String?) : MainIntent
}

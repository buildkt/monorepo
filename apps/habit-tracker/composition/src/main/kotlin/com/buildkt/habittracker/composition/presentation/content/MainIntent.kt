package com.buildkt.habittracker.composition.presentation.content

import com.buildkt.habittracker.domain.Session

sealed interface MainIntent {
    data object ListenSessionUpdates : MainIntent
    data class SessionUpdate(val session: Session?) : MainIntent
    data class RouteChanged(val route: String?) : MainIntent
}

package com.buildkt.pricetrack.composition.presentation.content

import com.buildkt.pricetrack.domain.Session

sealed interface MainIntent {

    data object ListenSessionUpdates : MainIntent

    /** The app was opened with [url], which any app may have sent: see `AccountLink`. */
    data class LinkOpened(val url: String) : MainIntent

    data class TabSelected(val tab: MainTab) : MainIntent

    data class SessionUpdate(val session: Session?) : MainIntent

    /** The destination changed; [tab] is the tab whose root screen it is, or `null` for any other screen. */
    data class DestinationChanged(val tab: MainTab?) : MainIntent
}

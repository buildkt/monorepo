package com.buildkt.habittrack.composition.presentation.content

import com.buildkt.habittrack.domain.AppSettings

sealed interface MainIntent {

    data object ObserveSettings : MainIntent

    data class SettingsChanged(val settings: AppSettings) : MainIntent

    data class TabSelected(val tab: MainTab) : MainIntent

    /** Another screen opened: that of [tab], or `null` for a screen that isn't a tab's. */
    data class DestinationChanged(val tab: MainTab?) : MainIntent
}

package com.buildkt.habittrack.composition.presentation.content

import com.buildkt.habittrack.domain.AppSettings

sealed interface MainIntent {

    data object ObserveSettings : MainIntent

    data class SettingsChanged(val settings: AppSettings) : MainIntent
}

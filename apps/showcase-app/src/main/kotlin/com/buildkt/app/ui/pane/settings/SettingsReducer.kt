//package com.buildkt.app.ui.pane.settings
//
//import com.buildkt.app.data.ColorSchemeRepository
//import com.buildkt.mvi.Reducer
//import com.buildkt.mvi.SideEffect
//
//class SettingsReducer(private val repository: ColorSchemeRepository) :Reducer<SettingsUIState, SettingsIntent>() {
//
//    override fun SettingsUIState.reduce(intent: SettingsIntent) = when (intent) {
//        is SettingsIntent.ObserveColorScheme -> this
//        is SettingsIntent.ColorSchemeLoaded -> copy(
//            firstColor = intent.colorScheme.primary,
//            secondColor = intent.colorScheme.onSurface,
//            thirdColor = intent.colorScheme.surface,
//        )
//    }
//
//    override fun sideEffect(state: SettingsUIState, intent: SettingsIntent) = when (intent) {
//        is SettingsIntent.ObserveColorScheme -> ObserveColorScheme(repository, appId = intent.id)
//        is SettingsIntent.ColorSchemeLoaded -> null
//    }
//
//}

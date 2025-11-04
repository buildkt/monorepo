package com.fabrik.app.ui.pane.settings

import androidx.lifecycle.SavedStateHandle
import com.fabrik.mvi.Reducer
import com.fabrik.mvi.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    reducer: Reducer<SettingsUIState, SettingsIntent>,
    savedStateHandle: SavedStateHandle,
) : ViewModel<SettingsUIState, SettingsIntent>(
    initialState = SettingsUIState(
        appId = checkNotNull(savedStateHandle[SettingsAppNameParameter])
    ),
    reducer = reducer,
) {

    init {
        onIntent(SettingsIntent.ObserveColorScheme(id = state.value.appId))
    }
}

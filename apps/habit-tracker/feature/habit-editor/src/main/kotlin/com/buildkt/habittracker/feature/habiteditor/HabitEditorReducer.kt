package com.buildkt.habittracker.feature.habiteditor

import com.buildkt.mvi.Reducer

val HabitEditorReducer: Reducer<HabitEditorUiState, HabitEditorIntent> = Reducer { state, intent ->
    when (intent) {
        is HabitEditorIntent.NameChanged -> state.copy(name = intent.name)
        is HabitEditorIntent.UnitChanged -> state.copy(unit = intent.unit)
        is HabitEditorIntent.ColorChanged -> state.copy(colorHex = intent.colorHex)
        is HabitEditorIntent.Save -> state.copy(isLoading = true)
    }
}

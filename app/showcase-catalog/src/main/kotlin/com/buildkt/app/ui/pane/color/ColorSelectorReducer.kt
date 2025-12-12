//package com.buildkt.app.ui.pane.color
//
//import com.buildkt.app.data.ColorSchemeRepository
//import com.buildkt.mvi.Reducer
//
//class ColorSelectorReducer(
//    private val repository: ColorSchemeRepository,
//): Reducer<ColorSelectorUIState, ColorSelectorIntent>() {
//
//    override fun ColorSelectorUIState.reduce(intent: ColorSelectorIntent) = when (intent) {
//        is ColorSelectorIntent.ColorChanged -> copy(draftColor = intent.colorHexValue)
//        is ColorSelectorIntent.ValidationFailed -> copy(error = intent.error)
//        is ColorSelectorIntent.ValidationSucceeded -> copy(color = intent.newColor, error = null)
//        is ColorSelectorIntent.SaveColor -> copy(loading = true)
//        is ColorSelectorIntent.ColorSaved -> copy(loading = false, isSaved = true)
//        is ColorSelectorIntent.ColorSavedConsumed -> copy(isSaved = false)
//    }
//
//    override fun sideEffect(state: ColorSelectorUIState, intent: ColorSelectorIntent) = when (intent) {
//        is ColorSelectorIntent.ColorChanged -> validateHexColor(hex = intent.colorHexValue.text)
//        is ColorSelectorIntent.ValidationFailed -> null
//        is ColorSelectorIntent.ValidationSucceeded -> null
//        is ColorSelectorIntent.SaveColor -> saveColor(colorSchemeRepository = repository)
//        is ColorSelectorIntent.ColorSaved -> null
//        is ColorSelectorIntent.ColorSavedConsumed -> null
//    }
//}

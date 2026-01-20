package com.buildkt.feature.featureName.presentation

import com.buildkt.mvi.Reducer

fun createFeatureReducer() : Reducer<CreateFeatureUiState, FeatureNameIntent> = Reducer { state, intent ->
    when (intent) {
        FeatureNameIntent.BackClicked -> TODO()
        is FeatureNameIntent.Field1Changed -> TODO()
        is FeatureNameIntent.Field1ValidationError -> TODO()
        FeatureNameIntent.PaneLaunched -> TODO()
        FeatureNameIntent.SaveDomain -> TODO()
        is FeatureNameIntent.SaveDomainResult.Failure -> TODO()
        FeatureNameIntent.SaveDomainResult.Success -> TODO()
    }
}

package com.buildkt.feature.featureName.presentation

import com.buildkt.mvi.TriggersSideEffect

sealed interface FeatureNameIntent {
    // Pane actions
    @TriggersSideEffect
    data object PaneLaunched : FeatureNameIntent
    @TriggersSideEffect
    data object BackClicked : FeatureNameIntent

    // Input has changed
    @TriggersSideEffect
    data class Field1Changed(
        val value: String,
    ) : FeatureNameIntent

    // Validation results
    data class Field1ValidationError(
        val error: String?,
    ) : FeatureNameIntent

    // Save action and results
    @TriggersSideEffect
    data object SaveDomain : FeatureNameIntent

    sealed interface SaveDomainResult : FeatureNameIntent {
        @TriggersSideEffect
        data object Success : SaveDomainResult

        @TriggersSideEffect
        data class Failure(val message: String) : SaveDomainResult
    }
}

package com.buildkt.feature.featurea

import com.buildkt.mvi.TriggersSideEffect

sealed interface CreateFeatureIntent {

    @TriggersSideEffect
    data object BackClicked : CreateFeatureIntent

    @TriggersSideEffect
    data class Field1Changed(val value: String) : CreateFeatureIntent

    data class Field1ValidationResult(val error: String?) : CreateFeatureIntent

    @TriggersSideEffect
    data object SaveDomain : CreateFeatureIntent

    sealed interface SaveDomainResult : CreateFeatureIntent {
        @TriggersSideEffect
        data object Success : SaveDomainResult

        data class Failure(val message: String) : SaveDomainResult
    }
}

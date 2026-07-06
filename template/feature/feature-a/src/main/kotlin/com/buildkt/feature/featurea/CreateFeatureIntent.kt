package com.buildkt.feature.featurea

sealed interface CreateFeatureIntent {
    data object BackClicked : CreateFeatureIntent
    data class Field1Changed(val value: String) : CreateFeatureIntent

    data class Field1ValidationResult(val error: String?) : CreateFeatureIntent
    data object SaveDomain : CreateFeatureIntent

    sealed interface SaveDomainResult : CreateFeatureIntent {
        data object Success : SaveDomainResult

        data class Failure(val message: String) : SaveDomainResult
    }
}

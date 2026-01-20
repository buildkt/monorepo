package com.buildkt.feature.featureName.presentation

import com.buildkt.feature.domain.Domain
import com.buildkt.feature.domain.repository.Repository
import com.buildkt.mvi.sideEffect

/**
 * A side effect to validate the street field.
 * In a real app, this could check for minimum length or specific patterns.
 */
val validateDomain = sideEffect<CreateFeatureUiState, FeatureNameIntent> { state, _ ->
    val error = when {
        state.field1.isBlank() -> "Field 1 cannot be empty."
        state.field1.length < 3 -> "Field 1 must be at least 3 characters."
        else -> null
    }
    FeatureNameIntent.Field1ValidationError(error = error)
}

/**
 * A simulated side effect for saving the address.
 * It introduces a delay to mimic a network request and can return a success or error result.
 */
fun createDomain(repository: Repository) = sideEffect<CreateFeatureUiState, FeatureNameIntent> { state, _ ->
    try {
        repository.crudAction(domain = Domain(field1 = state.field1))

        FeatureNameIntent.SaveDomainResult.Success
    } catch (_: Exception) {
        FeatureNameIntent.SaveDomainResult.Failure("A network error occurred. Please try again.")
    }
}

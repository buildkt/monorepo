package com.buildkt.feature.featurea

import com.buildkt.feature.domain.Domain
import com.buildkt.feature.domain.repository.FeatureRepository
import com.buildkt.mvi.sideEffect

val validateField = sideEffect<CreateFeatureUiState, CreateFeatureIntent> { state, _ ->
    val error = when {
        state.field1.isBlank() -> "This field is required"
        state.field1.length < 3 -> "Must be at least 3 characters"
        else -> null
    }
    CreateFeatureIntent.Field1ValidationResult(error)
}

fun saveDomain(repository: FeatureRepository) =
    sideEffect<CreateFeatureUiState, CreateFeatureIntent> { state, _ ->
        try {
            val domain = Domain(
                id = "",
                field1 = state.field1,
            )
            repository.create(domain)
            CreateFeatureIntent.SaveDomainResult.Success
        } catch (e: Exception) {
            CreateFeatureIntent.SaveDomainResult.Failure(
                e.message ?: "An error occurred while saving. Please try again."
            )
        }
    }

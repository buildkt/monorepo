package com.buildkt.electronics.feature.createpublication

import com.buildkt.electronics.domain.ProductCategory
import com.buildkt.mvi.TriggersSideEffect

sealed interface CreatePublicationIntent {

    @TriggersSideEffect
    data object PaneLaunched : CreatePublicationIntent

    @TriggersSideEffect
    data object BackClicked : CreatePublicationIntent

    @TriggersSideEffect
    data class NameChanged(val value: String) : CreatePublicationIntent

    data class NameValidationResult(val error: String?) : CreatePublicationIntent

    @TriggersSideEffect
    data class DescriptionChanged(val value: String) : CreatePublicationIntent

    data class DescriptionValidationResult(val error: String?) : CreatePublicationIntent

    @TriggersSideEffect
    data class PriceChanged(val value: String) : CreatePublicationIntent

    data class PriceValidationResult(val error: String?) : CreatePublicationIntent

    data class CategorySelected(val category: ProductCategory) : CreatePublicationIntent

    data class ImageUrlChanged(val url: String) : CreatePublicationIntent

    @TriggersSideEffect
    data object PublishClicked : CreatePublicationIntent

    sealed interface PublishResult : CreatePublicationIntent {
        @TriggersSideEffect
        data object Success : PublishResult

        data class Failure(val message: String) : PublishResult
    }

    @TriggersSideEffect
    data object ListingTabClicked : CreatePublicationIntent

    @TriggersSideEffect
    data object ProfileTabClicked : CreatePublicationIntent

    @TriggersSideEffect
    data object RequiresAuth : CreatePublicationIntent
}

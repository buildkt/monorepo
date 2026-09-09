package com.buildkt.electronics.feature.createpublication

import com.buildkt.electronics.domain.ProductCategory
sealed interface CreatePublicationIntent {
    data object PaneLaunched : CreatePublicationIntent
    data object BackClicked : CreatePublicationIntent
    data class NameChanged(val value: String) : CreatePublicationIntent

    data class NameValidationResult(val error: String?) : CreatePublicationIntent
    data class DescriptionChanged(val value: String) : CreatePublicationIntent

    data class DescriptionValidationResult(val error: String?) : CreatePublicationIntent
    data class PriceChanged(val value: String) : CreatePublicationIntent

    data class PriceValidationResult(val error: String?) : CreatePublicationIntent

    data class CategorySelected(val category: ProductCategory) : CreatePublicationIntent

    data class ImageUrlChanged(val url: String) : CreatePublicationIntent
    data object PublishClicked : CreatePublicationIntent

    sealed interface PublishResult : CreatePublicationIntent {
        data object Success : PublishResult

        data class Failure(val message: String) : PublishResult
    }
    data object ListingTabClicked : CreatePublicationIntent
    data object ProfileTabClicked : CreatePublicationIntent
    data object RequiresAuth : CreatePublicationIntent
}

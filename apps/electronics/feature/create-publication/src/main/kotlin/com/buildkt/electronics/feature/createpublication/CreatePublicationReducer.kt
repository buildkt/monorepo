package com.buildkt.electronics.feature.createpublication

import com.buildkt.mvi.Reducer

val CreatePublicationReducer: Reducer<CreatePublicationUiState, CreatePublicationIntent> =
    Reducer { state, intent ->
        when (intent) {
            CreatePublicationIntent.PaneLaunched -> state

            CreatePublicationIntent.BackClicked -> state

            is CreatePublicationIntent.NameChanged -> state.copy(
                name = intent.value,
                nameError = null,
            )

            is CreatePublicationIntent.NameValidationResult -> state.copy(
                nameError = intent.error,
            )

            is CreatePublicationIntent.DescriptionChanged -> state.copy(
                description = intent.value,
                descriptionError = null,
            )

            is CreatePublicationIntent.DescriptionValidationResult -> state.copy(
                descriptionError = intent.error,
            )

            is CreatePublicationIntent.PriceChanged -> state.copy(
                price = intent.value,
                priceError = null,
            )

            is CreatePublicationIntent.PriceValidationResult -> state.copy(
                priceError = intent.error,
            )

            is CreatePublicationIntent.CategorySelected -> state.copy(
                selectedCategory = intent.category,
                categoryError = null,
            )

            is CreatePublicationIntent.ImageUrlChanged -> state.copy(
                imageUrl = intent.url,
            )

            CreatePublicationIntent.PublishClicked -> state.copy(isLoading = true)

            CreatePublicationIntent.PublishResult.Success -> state.copy(
                isLoading = false,
                isPublished = true,
            )

            is CreatePublicationIntent.PublishResult.Failure -> state.copy(
                isLoading = false,
                error = intent.message,
            )

            CreatePublicationIntent.ListingTabClicked -> state

            CreatePublicationIntent.ProfileTabClicked -> state

            CreatePublicationIntent.RequiresAuth -> state
        }
    }

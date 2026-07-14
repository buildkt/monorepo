package com.buildkt.electronics.feature.createpublication

import com.buildkt.electronics.domain.Product
import com.buildkt.electronics.domain.repository.ProductRepository
import com.buildkt.electronics.domain.repository.UserRepository
import com.buildkt.mvi.sideEffect

fun checkAuthForPublication(
    userRepository: UserRepository,
) = sideEffect<CreatePublicationUiState, CreatePublicationIntent> { _, _ ->
    val currentUser = userRepository.getCurrentUser()
    if (currentUser == null) {
        CreatePublicationIntent.RequiresAuth
    } else {
        null
    }
}

val validateName = sideEffect<CreatePublicationUiState, CreatePublicationIntent> { state, _ ->
    val error = when {
        state.name.isBlank() -> "Name is required"
        state.name.length < 3 -> "Name must be at least 3 characters"
        state.name.length > 100 -> "Name must be less than 100 characters"
        else -> null
    }
    CreatePublicationIntent.NameValidationResult(error)
}

val validateDescription = sideEffect<CreatePublicationUiState, CreatePublicationIntent> { state, _ ->
    val error = when {
        state.description.isBlank() -> "Description is required"
        state.description.length < 10 -> "Description must be at least 10 characters"
        state.description.length > 1000 -> "Description must be less than 1000 characters"
        else -> null
    }
    CreatePublicationIntent.DescriptionValidationResult(error)
}

val validatePrice = sideEffect<CreatePublicationUiState, CreatePublicationIntent> { state, _ ->
    val error = when {
        state.price.isBlank() -> "Price is required"
        state.price.toDoubleOrNull() == null -> "Invalid price format"
        state.price.toDouble() <= 0 -> "Price must be greater than 0"
        state.price.toDouble() > 1000000 -> "Price must be less than $1,000,000"
        else -> null
    }
    CreatePublicationIntent.PriceValidationResult(error)
}

fun publishProduct(
    productRepository: ProductRepository,
    userRepository: UserRepository,
) = sideEffect<CreatePublicationUiState, CreatePublicationIntent> { state, _ ->
    try {
        val currentUser = userRepository.getCurrentUser()
            ?: return@sideEffect CreatePublicationIntent.PublishResult.Failure("Please log in to publish")

        val category = state.selectedCategory
            ?: return@sideEffect CreatePublicationIntent.PublishResult.Failure("Please select a category")

        val price = state.price.toDoubleOrNull()
            ?: return@sideEffect CreatePublicationIntent.PublishResult.Failure("Invalid price")

        val product = Product(
            id = "",
            name = state.name.trim(),
            description = state.description.trim(),
            price = price,
            imageUrl = state.imageUrl.ifBlank { "https://picsum.photos/400" },
            category = category,
            sellerId = currentUser.id,
            createdAtMillis = System.currentTimeMillis(),
        )

        productRepository.create(product)
        CreatePublicationIntent.PublishResult.Success
    } catch (e: Exception) {
        CreatePublicationIntent.PublishResult.Failure(e.message ?: "Failed to publish product")
    }
}

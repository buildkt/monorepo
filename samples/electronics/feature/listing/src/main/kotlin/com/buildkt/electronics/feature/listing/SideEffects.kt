package com.buildkt.electronics.feature.listing

import com.buildkt.electronics.domain.repository.FavoriteRepository
import com.buildkt.electronics.domain.repository.ProductRepository
import com.buildkt.electronics.domain.repository.UserRepository
import com.buildkt.mvi.sideEffect
import java.text.NumberFormat
import java.util.Locale

fun loadProducts(
    productRepository: ProductRepository,
    favoriteRepository: FavoriteRepository,
    userRepository: UserRepository,
) = sideEffect<ListingUiState, ListingIntent> { _, _ ->
    try {
        val products = productRepository.getAll()
        val currentUser = userRepository.getCurrentUser()
        val favoriteIds = currentUser?.let { user ->
            favoriteRepository.getFavorites(user.id).map { it.productId }.toSet()
        } ?: emptySet()

        val formatter = NumberFormat.getCurrencyInstance(Locale.US)

        val uiModels = products.map { product ->
            ProductUiModel(
                id = product.id,
                name = product.name,
                description = product.description,
                price = product.price,
                formattedPrice = formatter.format(product.price),
                imageUrl = product.imageUrl,
                category = product.category,
                isFavorite = favoriteIds.contains(product.id),
                createdAtMillis = product.createdAtMillis,
            )
        }
        ListingIntent.LoadResult.Success(uiModels)
    } catch (e: Exception) {
        ListingIntent.LoadResult.Failure(e.message ?: "Failed to load products")
    }
}

fun toggleFavorite(
    favoriteRepository: FavoriteRepository,
    userRepository: UserRepository,
) = sideEffect<ListingUiState, ListingIntent> { state, intent ->
    val productId = (intent as ListingIntent.FavoriteToggled).productId
    val currentUser = userRepository.getCurrentUser()

    if (currentUser == null) {
        return@sideEffect null
    }

    val currentProduct = state.products.find { it.id == productId }
    val newFavoriteState = !(currentProduct?.isFavorite ?: false)

    favoriteRepository.toggleFavorite(currentUser.id, productId)
    ListingIntent.FavoriteToggleResult(productId, newFavoriteState)
}

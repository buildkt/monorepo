package com.buildkt.electronics.feature.detail

import com.buildkt.electronics.domain.repository.FavoriteRepository
import com.buildkt.electronics.domain.repository.ProductRepository
import com.buildkt.electronics.domain.repository.UserRepository
import com.buildkt.mvi.sideEffect
import java.text.NumberFormat
import java.util.Locale

fun loadProductDetail(
    productRepository: ProductRepository,
    favoriteRepository: FavoriteRepository,
    userRepository: UserRepository,
) = sideEffect<DetailUiState, DetailIntent> { _, intent ->
    val productId = (intent as DetailIntent.PaneLaunched).productId
    try {
        val product = productRepository.getById(productId)
            ?: return@sideEffect DetailIntent.LoadResult.Failure("Product not found")

        val currentUser = userRepository.getCurrentUser()
        val isFavorite = currentUser?.let {
            favoriteRepository.isFavorite(it.id, productId)
        } ?: false

        val formatter = NumberFormat.getCurrencyInstance(Locale.US)

        val uiModel = ProductDetailUiModel(
            id = product.id,
            name = product.name,
            description = product.description,
            price = product.price,
            formattedPrice = formatter.format(product.price),
            imageUrl = product.imageUrl,
            category = product.category,
            categoryDisplayName = product.category.displayName,
            sellerName = "Seller",
            isFavorite = isFavorite,
        )
        DetailIntent.LoadResult.Success(uiModel)
    } catch (e: Exception) {
        DetailIntent.LoadResult.Failure(e.message ?: "Failed to load product")
    }
}

fun toggleDetailFavorite(
    favoriteRepository: FavoriteRepository,
    userRepository: UserRepository,
) = sideEffect<DetailUiState, DetailIntent> { state, _ ->
    val productId = state.product?.id ?: return@sideEffect null
    val currentUser = userRepository.getCurrentUser() ?: return@sideEffect null

    val newFavoriteState = !(state.product.isFavorite)
    favoriteRepository.toggleFavorite(currentUser.id, productId)
    DetailIntent.FavoriteToggleResult(newFavoriteState)
}

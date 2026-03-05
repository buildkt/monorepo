package com.buildkt.electronics.domain.repository

import com.buildkt.electronics.domain.Favorite
import com.buildkt.electronics.domain.Product

interface FavoriteRepository {

    suspend fun getFavorites(userId: String): List<Favorite>

    suspend fun getFavoriteProducts(userId: String): List<Product>

    suspend fun isFavorite(userId: String, productId: String): Boolean

    suspend fun addFavorite(userId: String, productId: String)

    suspend fun removeFavorite(userId: String, productId: String)

    suspend fun toggleFavorite(userId: String, productId: String)
}

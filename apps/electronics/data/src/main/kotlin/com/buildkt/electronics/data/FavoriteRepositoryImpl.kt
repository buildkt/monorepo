package com.buildkt.electronics.data

import com.buildkt.electronics.data.local.FavoriteDao
import com.buildkt.electronics.data.local.FavoriteEntity
import com.buildkt.electronics.domain.Favorite
import com.buildkt.electronics.domain.Product
import com.buildkt.electronics.domain.repository.FavoriteRepository

class FavoriteRepositoryImpl(
    private val favoriteDao: FavoriteDao,
) : FavoriteRepository {

    override suspend fun getFavorites(userId: String): List<Favorite> =
        favoriteDao.getByUserId(userId).map { it.toDomain() }

    override suspend fun getFavoriteProducts(userId: String): List<Product> =
        favoriteDao.getFavoriteProducts(userId).map { it.toDomain() }

    override suspend fun isFavorite(userId: String, productId: String): Boolean =
        favoriteDao.isFavorite(userId, productId)

    override suspend fun addFavorite(userId: String, productId: String) {
        favoriteDao.insert(
            FavoriteEntity(
                userId = userId,
                productId = productId,
                addedAtMillis = System.currentTimeMillis(),
            )
        )
    }

    override suspend fun removeFavorite(userId: String, productId: String) {
        favoriteDao.delete(userId, productId)
    }

    override suspend fun toggleFavorite(userId: String, productId: String) {
        if (isFavorite(userId, productId)) {
            removeFavorite(userId, productId)
        } else {
            addFavorite(userId, productId)
        }
    }
}

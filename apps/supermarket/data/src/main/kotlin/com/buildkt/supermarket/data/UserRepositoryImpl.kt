package com.buildkt.supermarket.data

import com.buildkt.supermarket.data.local.UserDao
import com.buildkt.supermarket.data.local.toEntity
import com.buildkt.supermarket.domain.User
import com.buildkt.supermarket.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class UserRepositoryImpl(
    private val userDao: UserDao,
) : UserRepository {

    override fun getCurrentUser(): Flow<User?> =
        userDao.getCurrentUser().map { it?.toDomain() }

    override suspend fun login(email: String, password: String): User {
        val user = User(
            id = UUID.randomUUID().toString(),
            email = email,
            displayName = email.substringBefore("@"),
            avatarUrl = null,
            defaultAddressId = null,
            defaultPaymentMethodId = null,
        )
        userDao.insert(user.toEntity())
        return user
    }

    override suspend fun register(email: String, password: String, displayName: String): User {
        val user = User(
            id = UUID.randomUUID().toString(),
            email = email,
            displayName = displayName,
            avatarUrl = null,
            defaultAddressId = null,
            defaultPaymentMethodId = null,
        )
        userDao.insert(user.toEntity())
        return user
    }

    override suspend fun logout() {
        userDao.deleteAll()
    }

    override suspend fun updateProfile(user: User) {
        userDao.update(user.toEntity())
    }
}

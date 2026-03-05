package com.buildkt.electronics.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.buildkt.electronics.data.local.UserDao
import com.buildkt.electronics.data.local.UserEntity
import com.buildkt.electronics.domain.User
import com.buildkt.electronics.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.userDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

class UserRepositoryImpl(
    private val context: Context,
    private val userDao: UserDao,
) : UserRepository {

    private val currentUserIdKey = stringPreferencesKey("current_user_id")

    override fun observeCurrentUser(): Flow<User?> =
        context.userDataStore.data.map { prefs ->
            val userId = prefs[currentUserIdKey]
            userId?.let { userDao.getById(it)?.toDomain() }
        }

    override suspend fun getCurrentUser(): User? {
        val userId = context.userDataStore.data.first()[currentUserIdKey]
        return userId?.let { userDao.getById(it)?.toDomain() }
    }

    override suspend fun isLoggedIn(): Boolean =
        context.userDataStore.data.first()[currentUserIdKey] != null

    override suspend fun login(email: String, password: String): Result<User> {
        val user = userDao.getByEmail(email)
        return when {
            user == null -> Result.failure(Exception("User not found"))
            user.passwordHash != password.hashCode().toString() -> Result.failure(Exception("Invalid password"))
            else -> {
                context.userDataStore.edit { prefs ->
                    prefs[currentUserIdKey] = user.id
                }
                Result.success(user.toDomain())
            }
        }
    }

    override suspend fun register(name: String, email: String, password: String): Result<User> {
        val existingUser = userDao.getByEmail(email)
        if (existingUser != null) {
            return Result.failure(Exception("Email already registered"))
        }

        val newUser = UserEntity(
            id = UUID.randomUUID().toString(),
            name = name,
            email = email,
            avatarUrl = null,
            passwordHash = password.hashCode().toString(),
        )
        userDao.insert(newUser)

        context.userDataStore.edit { prefs ->
            prefs[currentUserIdKey] = newUser.id
        }

        return Result.success(newUser.toDomain())
    }

    override suspend fun logout() {
        context.userDataStore.edit { prefs ->
            prefs.remove(currentUserIdKey)
        }
    }

    override suspend fun updateProfile(user: User) {
        val existingUser = userDao.getById(user.id)
        existingUser?.let {
            userDao.update(it.copy(name = user.name, email = user.email, avatarUrl = user.avatarUrl))
        }
    }
}

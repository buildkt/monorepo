package com.buildkt.fieldservice.data

import com.buildkt.coroutines.IoDispatcher
import com.buildkt.fieldservice.data.local.ProfileDao
import com.buildkt.fieldservice.data.local.SessionManager
import com.buildkt.fieldservice.data.mapper.toDomain
import com.buildkt.fieldservice.data.mapper.toEntity
import com.buildkt.fieldservice.data.remote.UserRemoteDataSource
import com.buildkt.fieldservice.domain.Profile
import com.buildkt.fieldservice.domain.Session
import com.buildkt.fieldservice.domain.repository.UserRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val profileDao: ProfileDao,
    private val sessionManager: SessionManager,
    private val remoteDataSource: UserRemoteDataSource,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : UserRepository {

    override fun observeCurrentProfile(): Flow<Profile?> = profileDao.observeCurrentProfile().map { it?.toDomain() }

    override suspend fun login(email: String, password: String): Result<Unit> = withContext(ioDispatcher) {
        kotlin.runCatching {
            val response = remoteDataSource.login(email, password)
            val session = Session(
                accessToken = response.access_token,
                refreshToken = response.refresh_token,
                userId = response.user.id,
                email = response.user.email
            )
            sessionManager.saveSession(session)

            // Fetch and save profile
            val remoteProfile = remoteDataSource.getProfile(response.user.id)
            if (remoteProfile != null) {
                profileDao.insertProfile(remoteProfile.toEntity())
            }
        }
    }

    override suspend fun logout(): Result<Unit> = withContext(ioDispatcher) {
        kotlin.runCatching {
            sessionManager.clearSession()
            profileDao.clearProfile()
        }
    }
}

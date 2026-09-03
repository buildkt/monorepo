package com.buildkt.pricetrack.domain.repository

import com.buildkt.pricetrack.domain.Session
import kotlinx.coroutines.flow.Flow

interface AuthRepository {

    val session: Flow<Session?>

    val isBiometricEnabled: Flow<Boolean>

    suspend fun login(email: String, password: String): Session

    suspend fun logout()

    suspend fun refreshSession()

    suspend fun signUp(email: String, password: String): Session

    suspend fun setBiometricEnabled(enabled: Boolean)
}

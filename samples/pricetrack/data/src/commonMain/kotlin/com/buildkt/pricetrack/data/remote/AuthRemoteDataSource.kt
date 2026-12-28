package com.buildkt.pricetrack.data.remote

import com.buildkt.pricetrack.api.ApiRoutes
import com.buildkt.pricetrack.api.CredentialsDto
import com.buildkt.pricetrack.api.EmailDto
import com.buildkt.pricetrack.api.EmailTokenDto
import com.buildkt.pricetrack.api.GoogleSignInDto
import com.buildkt.pricetrack.api.PasswordResetDto
import com.buildkt.pricetrack.api.RefreshTokenDto
import com.buildkt.pricetrack.api.SessionDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import javax.inject.Inject

interface AuthRemoteDataSource {

    suspend fun login(email: String, password: String): SessionDto

    suspend fun refreshToken(refreshToken: String): SessionDto

    /** Creates the account and has the server email its confirmation link. */
    suspend fun signUp(email: String, password: String)

    suspend fun verifyEmail(token: String): SessionDto

    suspend fun resendVerification(email: String)

    suspend fun requestPasswordReset(email: String)

    suspend fun resetPassword(token: String, newPassword: String)

    suspend fun signInWithGoogle(idToken: String, nonce: String): SessionDto

    /** Ends the login [refreshToken] belongs to. */
    suspend fun logOut(refreshToken: String)
}

class KtorAuthRemoteDataSource @Inject constructor(private val httpClient: HttpClient) : AuthRemoteDataSource {

    override suspend fun login(email: String, password: String): SessionDto =
        httpClient.post(ApiRoutes.Auth.LOG_IN) { setBody(CredentialsDto(email, password)) }.body()

    override suspend fun refreshToken(refreshToken: String): SessionDto =
        httpClient.post(ApiRoutes.Auth.REFRESH) { setBody(RefreshTokenDto(refreshToken)) }.body()

    override suspend fun signUp(email: String, password: String) {
        httpClient.post(ApiRoutes.Auth.SIGN_UP) { setBody(CredentialsDto(email, password)) }
    }

    override suspend fun verifyEmail(token: String): SessionDto =
        httpClient.post(ApiRoutes.Auth.VERIFY_EMAIL) { setBody(EmailTokenDto(token)) }.body()

    override suspend fun resendVerification(email: String) {
        httpClient.post(ApiRoutes.Auth.RESEND_VERIFICATION) { setBody(EmailDto(email)) }
    }

    override suspend fun requestPasswordReset(email: String) {
        httpClient.post(ApiRoutes.Auth.FORGOT_PASSWORD) { setBody(EmailDto(email)) }
    }

    override suspend fun resetPassword(token: String, newPassword: String) {
        httpClient.post(ApiRoutes.Auth.RESET_PASSWORD) { setBody(PasswordResetDto(token, newPassword)) }
    }

    override suspend fun signInWithGoogle(idToken: String, nonce: String): SessionDto =
        httpClient.post(ApiRoutes.Auth.GOOGLE) { setBody(GoogleSignInDto(idToken, nonce)) }.body()

    override suspend fun logOut(refreshToken: String) {
        httpClient.post(ApiRoutes.Auth.LOG_OUT) { setBody(RefreshTokenDto(refreshToken)) }
    }
}

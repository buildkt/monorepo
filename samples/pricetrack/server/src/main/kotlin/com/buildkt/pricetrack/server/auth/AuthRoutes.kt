package com.buildkt.pricetrack.server.auth

import com.buildkt.backend.auth.AuthService
import com.buildkt.backend.auth.AuthSession
import com.buildkt.backend.auth.AuthUser
import com.buildkt.pricetrack.api.ApiRoutes.Auth
import com.buildkt.pricetrack.api.CredentialsDto
import com.buildkt.pricetrack.api.EmailDto
import com.buildkt.pricetrack.api.EmailTokenDto
import com.buildkt.pricetrack.api.GoogleSignInDto
import com.buildkt.pricetrack.api.PasswordResetDto
import com.buildkt.pricetrack.api.RefreshTokenDto
import com.buildkt.pricetrack.api.SessionDto
import com.buildkt.pricetrack.api.UserDto
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post

/** Accounts and sessions ([Auth]): public routes, rate limited by the caller. */
fun Route.authRoutes(service: AuthService) {
    post(Auth.SIGN_UP) {
        val credentials = call.receive<CredentialsDto>()
        call.respond(HttpStatusCode.Created, service.signUp(credentials.email, credentials.password).toDto())
    }
    post(Auth.VERIFY_EMAIL) {
        call.respond(service.verifyEmail(call.receive<EmailTokenDto>().token).toDto())
    }
    post(Auth.RESEND_VERIFICATION) {
        service.resendVerification(call.receive<EmailDto>().email)
        call.respond(HttpStatusCode.Accepted)
    }
    post(Auth.FORGOT_PASSWORD) {
        service.requestPasswordReset(call.receive<EmailDto>().email)
        call.respond(HttpStatusCode.Accepted)
    }
    post(Auth.RESET_PASSWORD) {
        val reset = call.receive<PasswordResetDto>()
        service.resetPassword(reset.token, reset.newPassword)
        call.respond(HttpStatusCode.NoContent)
    }
    post(Auth.GOOGLE) {
        val google = call.receive<GoogleSignInDto>()
        call.respond(service.signInWithGoogle(google.idToken, google.nonce).toDto())
    }
    post(Auth.LOG_IN) {
        val credentials = call.receive<CredentialsDto>()
        call.respond(service.logIn(credentials.email, credentials.password).toDto())
    }
    post(Auth.REFRESH) {
        call.respond(service.refresh(call.receive<RefreshTokenDto>().refreshToken).toDto())
    }
    post(Auth.LOG_OUT) {
        service.logOut(call.receive<RefreshTokenDto>().refreshToken)
        call.respond(HttpStatusCode.NoContent)
    }
}

private fun AuthSession.toDto() = SessionDto(
    accessToken = accessToken.value,
    refreshToken = refreshToken,
    expiresAt = accessToken.expiresAt.epochSecond,
    user = user.toDto(),
)

private fun AuthUser.toDto() = UserDto(id = id.toString(), email = email, emailVerified = emailVerified)

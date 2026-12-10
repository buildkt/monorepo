package com.buildkt.pricetrack.server.auth

import com.buildkt.backend.auth.AuthService
import com.buildkt.backend.auth.AuthSession
import com.buildkt.pricetrack.api.ApiRoutes.Auth
import com.buildkt.pricetrack.api.CredentialsDto
import com.buildkt.pricetrack.api.RefreshTokenDto
import com.buildkt.pricetrack.api.SessionDto
import com.buildkt.pricetrack.api.UserDto
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post

/** Sign up, log in, refresh and log out ([Auth]): public routes, rate limited by the caller. */
fun Route.authRoutes(service: AuthService) {
    post(Auth.SIGN_UP) {
        val credentials = call.receive<CredentialsDto>()
        call.respond(HttpStatusCode.Created, service.signUp(credentials.email, credentials.password).toDto())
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
    user = UserDto(id = user.id.toString(), email = user.email),
)

package com.buildkt.backend.auth

import com.buildkt.backend.core.ApiException
import com.buildkt.backend.core.CommonErrorCodes
import com.buildkt.backend.core.ErrorBody
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.auth.AuthenticationConfig
import io.ktor.server.auth.jwt.jwt
import io.ktor.server.auth.principal
import io.ktor.server.response.respond
import java.util.UUID

/** The signed-in user of a request authenticated with [bearerJwt]. */
data class UserPrincipal(val userId: UUID, val email: String)

/**
 * Registers the `Authorization: Bearer <access token>` scheme as [name] (the default scheme when `null`): routes inside
 * `authenticate { }` get a [UserPrincipal], and requests without a valid, unexpired token get a 401 [ErrorBody].
 */
fun AuthenticationConfig.bearerJwt(tokens: TokenService, name: String? = null) {
    jwt(name) {
        verifier(tokens.verifier)
        validate { credential ->
            val userId = credential.payload.subject?.let { runCatching { UUID.fromString(it) }.getOrNull() }
            val email = credential.payload.getClaim(TokenService.EMAIL_CLAIM).asString()
            if (userId != null && email != null) UserPrincipal(userId, email) else null
        }
        challenge { _, _ ->
            call.respond(
                HttpStatusCode.Unauthorized,
                ErrorBody(CommonErrorCodes.UNAUTHORIZED, "Sign in to continue"),
            )
        }
    }
}

/** The signed-in user. Only call it inside `authenticate { }`. */
val ApplicationCall.currentUser: UserPrincipal
    get() = principal<UserPrincipal>() ?: throw ApiException.unauthorized("Sign in to continue")

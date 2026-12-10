package com.buildkt.backend.auth

import com.buildkt.backend.core.ApiException
import com.buildkt.backend.persistence.Transactor
import com.buildkt.backend.persistence.isUniqueViolation
import java.time.Clock
import java.util.UUID
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.isNull
import org.jetbrains.exposed.v1.core.lowerCase
import org.jetbrains.exposed.v1.jdbc.JdbcTransaction
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update

data class AuthUser(val id: UUID, val email: String)

/** What a successful sign-up, login or refresh returns to the client. */
data class AuthSession(val user: AuthUser, val accessToken: AccessToken, val refreshToken: String)

/** Error codes of the auth endpoints, on top of `CommonErrorCodes`. */
object AuthErrorCodes {
    const val INVALID_EMAIL = "INVALID_EMAIL"
    const val WEAK_PASSWORD = "WEAK_PASSWORD"
    const val EMAIL_TAKEN = "EMAIL_TAKEN"
    const val INVALID_CREDENTIALS = "INVALID_CREDENTIALS"
    const val INVALID_REFRESH_TOKEN = "INVALID_REFRESH_TOKEN"
}

/**
 * Email and password accounts with rotating refresh tokens.
 *
 * - Passwords are hashed on [hashingDispatcher] (Argon2 is deliberately slow and CPU-bound), outside transactions.
 * - A login for an unknown email still verifies a hash, so response times don't reveal which emails have accounts.
 * - Each refresh revokes the presented token and issues a new one in the same family. Presenting a revoked token
 *   again (a stolen copy, or a replay) revokes the whole family, which signs that login out everywhere.
 */
class AuthService(
    private val transactor: Transactor,
    private val hasher: PasswordHasher,
    private val tokens: TokenService,
    private val clock: Clock,
    private val hashingDispatcher: CoroutineDispatcher,
) {

    private val unknownUserHash by lazy { hasher.hash(UUID.randomUUID().toString()) }

    suspend fun signUp(email: String, password: String): AuthSession {
        val normalizedEmail = validateEmail(email)
        validatePassword(password)
        val passwordHash = withContext(hashingDispatcher) { hasher.hash(password) }

        val user = AuthUser(id = UUID.randomUUID(), email = normalizedEmail)
        return try {
            transactor.transaction {
                Users.insert {
                    it[id] = user.id
                    it[Users.email] = user.email
                    it[Users.passwordHash] = passwordHash
                    it[createdAtMillis] = clock.millis()
                }
                newSession(user, familyId = UUID.randomUUID())
            }
        } catch (e: Exception) {
            if (e.isUniqueViolation()) {
                throw ApiException.conflict("An account with this email already exists", AuthErrorCodes.EMAIL_TAKEN)
            }
            throw e
        }
    }

    suspend fun logIn(email: String, password: String): AuthSession {
        val normalizedEmail = email.trim().lowercase()
        val row = transactor.transaction {
            Users.selectAll().where { Users.email.lowerCase() eq normalizedEmail }.singleOrNull()
        }
        val hash = row?.get(Users.passwordHash) ?: unknownUserHash
        val matches = withContext(hashingDispatcher) { hasher.verify(password, hash) }
        if (row == null || !matches) {
            throw ApiException.unauthorized("Wrong email or password", AuthErrorCodes.INVALID_CREDENTIALS)
        }

        val user = AuthUser(id = row[Users.id], email = row[Users.email])
        if (hasher.needsRehash(hash)) {
            val upgraded = withContext(hashingDispatcher) { hasher.hash(password) }
            transactor.transaction { Users.update({ Users.id eq user.id }) { it[passwordHash] = upgraded } }
        }
        return transactor.transaction { newSession(user, familyId = UUID.randomUUID()) }
    }

    suspend fun refresh(refreshToken: String): AuthSession {
        val now = clock.millis()
        val tokenHash = tokens.hash(refreshToken)

        val outcome = transactor.transaction {
            val row = RefreshTokens.selectAll().where { RefreshTokens.tokenHash eq tokenHash }.singleOrNull()
                ?: return@transaction RefreshOutcome.Invalid
            val familyId = row[RefreshTokens.familyId]
            if (row[RefreshTokens.revokedAtMillis] != null) {
                revokeFamily(familyId, now)
                return@transaction RefreshOutcome.Invalid
            }
            if (row[RefreshTokens.expiresAtMillis] <= now) return@transaction RefreshOutcome.Invalid

            // Only one of two concurrent refreshes with the same token wins; the other counts as reuse
            val rotated = RefreshTokens.update({
                (RefreshTokens.id eq row[RefreshTokens.id]) and RefreshTokens.revokedAtMillis.isNull()
            }) { it[revokedAtMillis] = now }
            if (rotated == 0) {
                revokeFamily(familyId, now)
                return@transaction RefreshOutcome.Invalid
            }

            val user = Users.selectAll().where { Users.id eq row[RefreshTokens.userId] }.single()
                .let { AuthUser(id = it[Users.id], email = it[Users.email]) }
            RefreshOutcome.Rotated(newSession(user, familyId))
        }

        return when (outcome) {
            is RefreshOutcome.Rotated -> outcome.session
            RefreshOutcome.Invalid -> throw ApiException.unauthorized(
                "The session expired, sign in again",
                AuthErrorCodes.INVALID_REFRESH_TOKEN,
            )
        }
    }

    /** Ends the login [refreshToken] belongs to. Unknown tokens are ignored, so logging out never fails. */
    suspend fun logOut(refreshToken: String) {
        val tokenHash = tokens.hash(refreshToken)
        transactor.transaction {
            RefreshTokens.selectAll().where { RefreshTokens.tokenHash eq tokenHash }.singleOrNull()
                ?.let { revokeFamily(it[RefreshTokens.familyId], clock.millis()) }
        }
    }

    private fun JdbcTransaction.newSession(user: AuthUser, familyId: UUID): AuthSession {
        val refreshToken = tokens.newRefreshToken()
        val now = clock.millis()
        RefreshTokens.insert {
            it[id] = UUID.randomUUID()
            it[userId] = user.id
            it[RefreshTokens.familyId] = familyId
            it[tokenHash] = tokens.hash(refreshToken)
            it[expiresAtMillis] = now + tokens.refreshTokenTtl.inWholeMilliseconds
            it[createdAtMillis] = now
        }
        return AuthSession(user, tokens.issueAccessToken(user.id, user.email), refreshToken)
    }

    private fun revokeFamily(familyId: UUID, now: Long) {
        RefreshTokens.update({ (RefreshTokens.familyId eq familyId) and RefreshTokens.revokedAtMillis.isNull() }) {
            it[revokedAtMillis] = now
        }
    }

    private fun validateEmail(email: String): String {
        val normalized = email.trim().lowercase()
        if (normalized.length > MAX_EMAIL_LENGTH || !EMAIL.matches(normalized)) {
            throw ApiException.badRequest("Enter a valid email address", AuthErrorCodes.INVALID_EMAIL)
        }
        return normalized
    }

    private fun validatePassword(password: String) {
        if (password.length !in MIN_PASSWORD_LENGTH..MAX_PASSWORD_LENGTH) {
            throw ApiException.badRequest(
                "Passwords need $MIN_PASSWORD_LENGTH to $MAX_PASSWORD_LENGTH characters",
                AuthErrorCodes.WEAK_PASSWORD,
            )
        }
    }

    private sealed interface RefreshOutcome {
        data class Rotated(val session: AuthSession) : RefreshOutcome
        data object Invalid : RefreshOutcome
    }

    companion object {
        const val MIN_PASSWORD_LENGTH = 8
        const val MAX_PASSWORD_LENGTH = 128
        private const val MAX_EMAIL_LENGTH = 254
        private val EMAIL = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    }
}

package com.buildkt.backend.auth

import com.buildkt.backend.core.ApiException
import com.buildkt.backend.persistence.Transactor
import com.buildkt.backend.persistence.isUniqueViolation
import io.ktor.http.HttpStatusCode
import java.time.Clock
import java.util.UUID
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.greater
import org.jetbrains.exposed.v1.core.isNull
import org.jetbrains.exposed.v1.core.lowerCase
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update
import org.slf4j.LoggerFactory

data class AuthUser(val id: UUID, val email: String, val emailVerified: Boolean)

/** What a successful login, email verification or refresh returns to the client. */
data class AuthSession(val user: AuthUser, val accessToken: AccessToken, val refreshToken: String)

/** Error codes of the auth endpoints, on top of `CommonErrorCodes`. */
object AuthErrorCodes {
    const val INVALID_EMAIL = "INVALID_EMAIL"
    const val WEAK_PASSWORD = "WEAK_PASSWORD"
    const val EMAIL_TAKEN = "EMAIL_TAKEN"
    const val INVALID_CREDENTIALS = "INVALID_CREDENTIALS"
    const val INVALID_REFRESH_TOKEN = "INVALID_REFRESH_TOKEN"

    /** The password is right, but the address was never confirmed. */
    const val EMAIL_NOT_VERIFIED = "EMAIL_NOT_VERIFIED"

    /** The link from an email is unknown, expired or already used. */
    const val INVALID_EMAIL_TOKEN = "INVALID_EMAIL_TOKEN"
    const val INVALID_GOOGLE_TOKEN = "INVALID_GOOGLE_TOKEN"
    const val GOOGLE_SIGN_IN_DISABLED = "GOOGLE_SIGN_IN_DISABLED"
}

/**
 * Email and password accounts, and Google sign-in, with rotating refresh tokens.
 *
 * - Signing up doesn't sign in: the address has to be confirmed first, from the link sent to it.
 * - Asking for a verification or reset email never reveals whether the account exists: the call always succeeds, and
 *   emails go out on [emailScope], so its duration doesn't give it away either.
 * - An unconfirmed account proves nothing about who owns the address. When the real owner shows up (Google sign-in or
 *   a password reset), the old password and sessions stop working.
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
    private val emails: AuthEmails,
    private val emailScope: CoroutineScope,
    private val google: GoogleIdTokenVerifier? = null,
) {

    private val log = LoggerFactory.getLogger(AuthService::class.java)
    private val unknownUserHash by lazy { hasher.hash(UUID.randomUUID().toString()) }

    /** Creates the account and emails the link that confirms it. */
    suspend fun signUp(email: String, password: String): AuthUser {
        val normalizedEmail = validateEmail(email)
        validatePassword(password)
        val passwordHash = withContext(hashingDispatcher) { hasher.hash(password) }

        val user = AuthUser(id = UUID.randomUUID(), email = normalizedEmail, emailVerified = false)
        val token = try {
            transactor.transaction {
                Users.insert {
                    it[id] = user.id
                    it[Users.email] = user.email
                    it[Users.passwordHash] = passwordHash
                    it[createdAtMillis] = clock.millis()
                }
                newEmailToken(user.id, EmailPurpose.VERIFY_EMAIL)
            }
        } catch (e: Exception) {
            if (e.isUniqueViolation()) {
                throw ApiException.conflict("An account with this email already exists", AuthErrorCodes.EMAIL_TAKEN)
            }
            throw e
        }
        sendInBackground { emails.sendVerification(user.email, token) }
        return user
    }

    suspend fun logIn(email: String, password: String): AuthSession {
        val row = transactor.transaction { findByEmail(email) }
        val storedHash = row?.get(Users.passwordHash)
        val hash = storedHash ?: unknownUserHash
        val matches = withContext(hashingDispatcher) { hasher.verify(password, hash) }
        if (row == null || storedHash == null || !matches) {
            throw ApiException.unauthorized("Wrong email or password", AuthErrorCodes.INVALID_CREDENTIALS)
        }

        val user = row.toUser()
        if (!user.emailVerified) {
            throw ApiException.forbidden("Confirm your email first", AuthErrorCodes.EMAIL_NOT_VERIFIED)
        }
        if (hasher.needsRehash(hash)) {
            val upgraded = withContext(hashingDispatcher) { hasher.hash(password) }
            transactor.transaction { Users.update({ Users.id eq user.id }) { it[passwordHash] = upgraded } }
        }
        return transactor.transaction { newSession(user, familyId = UUID.randomUUID()) }
    }

    /** Confirms the address a verification [token] was sent to, and signs its owner in. */
    suspend fun verifyEmail(token: String): AuthSession = transactor.transaction {
        consumeEmailToken(token, EmailPurpose.VERIFY_EMAIL)?.let { userId ->
            markVerified(userId)
            newSession(userById(userId), familyId = UUID.randomUUID())
        }
    } ?: throw invalidEmailToken()

    /** Sends a new verification link, if [email] has an account that needs one. */
    suspend fun resendVerification(email: String) {
        val message = transactor.transaction {
            findByEmail(email)
                ?.takeIf { it[Users.emailVerifiedAtMillis] == null }
                ?.takeIf { !wasJustSent(it[Users.id], EmailPurpose.VERIFY_EMAIL) }
                ?.let { it[Users.email] to newEmailToken(it[Users.id], EmailPurpose.VERIFY_EMAIL) }
        } ?: return
        sendInBackground { emails.sendVerification(message.first, message.second) }
    }

    /** Sends a password reset link, if [email] has an account. */
    suspend fun requestPasswordReset(email: String) {
        val message = transactor.transaction {
            findByEmail(email)
                ?.takeIf { !wasJustSent(it[Users.id], EmailPurpose.RESET_PASSWORD) }
                ?.let { it[Users.email] to newEmailToken(it[Users.id], EmailPurpose.RESET_PASSWORD) }
        } ?: return
        sendInBackground { emails.sendPasswordReset(message.first, message.second) }
    }

    /**
     * Sets a new password from a reset [token] and signs the account out everywhere. Receiving the email proves the
     * address, so this confirms it too.
     */
    suspend fun resetPassword(token: String, newPassword: String) {
        validatePassword(newPassword)
        val newHash = withContext(hashingDispatcher) { hasher.hash(newPassword) }
        transactor.transaction {
            consumeEmailToken(token, EmailPurpose.RESET_PASSWORD)?.also { userId ->
                Users.update({ Users.id eq userId }) { it[passwordHash] = newHash }
                markVerified(userId)
                revokeAllAccess(userId)
            }
        } ?: throw invalidEmailToken()
    }

    /**
     * Signs in with a Google ID token: into the account already linked to that Google account, else into the one with
     * the same address (linking it), else into a new one.
     */
    suspend fun signInWithGoogle(idToken: String, nonce: String): AuthSession {
        val verifier = google ?: throw ApiException(
            HttpStatusCode.NotImplemented,
            AuthErrorCodes.GOOGLE_SIGN_IN_DISABLED,
            "Google sign-in isn't configured",
        )
        val identity = verifier.verify(idToken, nonce)?.takeIf { it.emailVerified }
            ?: throw ApiException.unauthorized("Google sign-in failed", AuthErrorCodes.INVALID_GOOGLE_TOKEN)

        return try {
            googleSession(identity)
        } catch (e: Exception) {
            // Two first sign-ins at once: the other one created the account, so this one finds it
            if (e.isUniqueViolation()) googleSession(identity) else throw e
        }
    }

    private suspend fun googleSession(identity: GoogleIdentity): AuthSession = transactor.transaction {
        val linkedId = Users.selectAll().where { Users.googleSubject eq identity.subject }
            .singleOrNull()?.get(Users.id)
        val userId = linkedId
            ?: findByEmail(identity.email)?.let { linkGoogle(it, identity.subject) }
            ?: createGoogleUser(identity)
        newSession(userById(userId), familyId = UUID.randomUUID())
    }

    private fun linkGoogle(existing: ResultRow, subject: String): UUID {
        val userId = existing[Users.id]
        if (existing[Users.emailVerifiedAtMillis] == null) {
            // Whoever signed up never proved the address was theirs; its owner just did
            Users.update({ Users.id eq userId }) { it[passwordHash] = null }
            revokeAllAccess(userId)
            markVerified(userId)
        }
        Users.update({ Users.id eq userId }) { it[googleSubject] = subject }
        return userId
    }

    private fun createGoogleUser(identity: GoogleIdentity): UUID {
        val userId = UUID.randomUUID()
        Users.insert {
            it[id] = userId
            it[email] = identity.email.trim().lowercase()
            it[googleSubject] = identity.subject
            it[emailVerifiedAtMillis] = clock.millis()
            it[createdAtMillis] = clock.millis()
        }
        return userId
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

            RefreshOutcome.Rotated(newSession(userById(row[RefreshTokens.userId]), familyId))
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

    // region Queries: only call these inside a transaction

    private fun findByEmail(email: String): ResultRow? {
        val normalizedEmail = email.trim().lowercase()
        return Users.selectAll().where { Users.email.lowerCase() eq normalizedEmail }.singleOrNull()
    }

    private fun userById(id: UUID): AuthUser = Users.selectAll().where { Users.id eq id }.single().toUser()

    private fun ResultRow.toUser() = AuthUser(
        id = this[Users.id],
        email = this[Users.email],
        emailVerified = this[Users.emailVerifiedAtMillis] != null,
    )

    private fun newSession(user: AuthUser, familyId: UUID): AuthSession {
        val refreshToken = tokens.newOpaqueToken()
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

    private fun markVerified(userId: UUID) {
        Users.update({ (Users.id eq userId) and Users.emailVerifiedAtMillis.isNull() }) {
            it[emailVerifiedAtMillis] = clock.millis()
        }
    }

    /** Ends every session of the user and voids the links in emails already sent. */
    private fun revokeAllAccess(userId: UUID) {
        val now = clock.millis()
        RefreshTokens.update({ (RefreshTokens.userId eq userId) and RefreshTokens.revokedAtMillis.isNull() }) {
            it[revokedAtMillis] = now
        }
        EmailTokens.update({ (EmailTokens.userId eq userId) and EmailTokens.usedAtMillis.isNull() }) {
            it[usedAtMillis] = now
        }
    }

    private fun newEmailToken(userId: UUID, purpose: EmailPurpose): String {
        val token = tokens.newOpaqueToken()
        val now = clock.millis()
        EmailTokens.insert {
            it[id] = UUID.randomUUID()
            it[EmailTokens.userId] = userId
            it[EmailTokens.purpose] = purpose.name
            it[tokenHash] = tokens.hash(token)
            it[expiresAtMillis] = now + purpose.ttl.inWholeMilliseconds
            it[createdAtMillis] = now
        }
        return token
    }

    /** Whether an email of this kind went out in the last minute, so repeated requests can't flood an inbox. */
    private fun wasJustSent(userId: UUID, purpose: EmailPurpose): Boolean {
        val since = clock.millis() - RESEND_INTERVAL.inWholeMilliseconds
        return EmailTokens.selectAll().where {
            (EmailTokens.userId eq userId) and (EmailTokens.purpose eq purpose.name) and
                (EmailTokens.createdAtMillis greater since)
        }.any()
    }

    /** Uses up [token] and returns whose it is, or `null` if it's unknown, expired or already used. */
    private fun consumeEmailToken(token: String, purpose: EmailPurpose): UUID? {
        val now = clock.millis()
        val row = EmailTokens.selectAll().where {
            (EmailTokens.tokenHash eq tokens.hash(token)) and (EmailTokens.purpose eq purpose.name)
        }.singleOrNull() ?: return null
        if (row[EmailTokens.expiresAtMillis] <= now) return null

        val consumed = EmailTokens.update({
            (EmailTokens.id eq row[EmailTokens.id]) and EmailTokens.usedAtMillis.isNull()
        }) { it[usedAtMillis] = now }
        return if (consumed == 1) row[EmailTokens.userId] else null
    }

    // endregion

    private fun sendInBackground(send: suspend () -> Unit) {
        emailScope.launch {
            try {
                send()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                log.error("Couldn't send an account email", e)
            }
        }
    }

    private fun invalidEmailToken() =
        ApiException.badRequest("This link expired or was already used", AuthErrorCodes.INVALID_EMAIL_TOKEN)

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

    private enum class EmailPurpose(val ttl: Duration) {
        VERIFY_EMAIL(24.hours),
        RESET_PASSWORD(30.minutes),
    }

    companion object {
        const val MIN_PASSWORD_LENGTH = 8
        const val MAX_PASSWORD_LENGTH = 128
        private val RESEND_INTERVAL = 1.minutes
        private const val MAX_EMAIL_LENGTH = 254
        private val EMAIL = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    }
}

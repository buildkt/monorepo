package com.buildkt.backend.auth

import com.auth0.jwk.JwkException
import com.auth0.jwk.JwkProvider
import com.auth0.jwk.JwkProviderBuilder
import com.auth0.jwk.SigningKeyNotFoundException
import com.auth0.jwt.JWT
import com.auth0.jwt.JWTVerifier
import com.auth0.jwt.algorithms.Algorithm
import com.auth0.jwt.exceptions.JWTVerificationException
import java.net.URI
import java.security.MessageDigest
import java.security.interfaces.RSAPublicKey
import java.time.Clock
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/** The Google account a valid ID token belongs to. [subject] never changes; the email can. */
data class GoogleIdentity(val subject: String, val email: String, val emailVerified: Boolean)

/** Checks Google ID tokens; `null` means the token isn't valid for this app. */
fun interface GoogleIdTokenVerifier {
    suspend fun verify(idToken: String, nonce: String): GoogleIdentity?
}

/**
 * Verifies the signature against Google's published keys, the issuer, the expiry, that the token was issued to
 * [clientId] (the *web* client id of the Google Cloud project), and the nonce.
 *
 * The app asks Google for a token carrying the SHA-256 of a random nonce and sends the nonce itself only here, so an ID
 * token that leaks on its own can't be replayed.
 */
class JwksGoogleIdTokenVerifier(
    private val clientId: String,
    private val clock: Clock,
    private val ioDispatcher: CoroutineDispatcher,
    private val keys: JwkProvider = googleKeys(),
) : GoogleIdTokenVerifier {

    override suspend fun verify(idToken: String, nonce: String): GoogleIdentity? = withContext(ioDispatcher) {
        try {
            val keyId = JWT.decode(idToken).keyId ?: return@withContext null
            val key = keys.get(keyId).publicKey as? RSAPublicKey ?: return@withContext null
            val verification = JWT.require(Algorithm.RSA256(key, null))
                .withIssuer("https://accounts.google.com", "accounts.google.com")
                .withAudience(clientId)
                .withClaim("nonce", sha256Hex(nonce)) as JWTVerifier.BaseVerification
            val token = verification.build(clock).verify(idToken)

            GoogleIdentity(
                subject = token.subject ?: return@withContext null,
                email = token.getClaim("email").asString() ?: return@withContext null,
                emailVerified = token.getClaim("email_verified").asBoolean() ?: false,
            )
        } catch (_: JWTVerificationException) {
            null
        } catch (_: SigningKeyNotFoundException) {
            null
        } catch (e: JwkException) {
            throw IllegalStateException("Couldn't load Google's signing keys", e)
        }
    }

    companion object {
        /** Google's keys, cached, with a limit on how often unknown key ids can trigger a download. */
        fun googleKeys(): JwkProvider = JwkProviderBuilder(URI("https://www.googleapis.com/oauth2/v3/certs").toURL())
            .cached(10, 6, TimeUnit.HOURS)
            .rateLimited(10, 1, TimeUnit.MINUTES)
            .build()

        /** What the app passes to Google as the nonce. */
        fun sha256Hex(nonce: String): String = MessageDigest.getInstance("SHA-256").digest(nonce.toByteArray())
            .joinToString("") { "%02x".format(it) }
    }
}

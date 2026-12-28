package com.buildkt.backend.auth

import com.auth0.jwk.Jwk
import com.auth0.jwk.JwkProvider
import com.auth0.jwk.SigningKeyNotFoundException
import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.buildkt.backend.testing.TestClock
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.interfaces.RSAPrivateKey
import java.security.interfaces.RSAPublicKey
import java.util.Base64
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest

class JwksGoogleIdTokenVerifierTest {

    private val clock = TestClock()
    private val googleKey = newKey()
    private val keys = JwkProvider { id ->
        if (id == "key-1") jwk(googleKey) else throw SigningKeyNotFoundException("unknown", null)
    }
    private val verifier = JwksGoogleIdTokenVerifier("web-client", clock, Dispatchers.Unconfined, keys)

    @Test
    fun `accepts a token issued to this app with this nonce`() = runTest {
        assertEquals(GoogleIdentity("g-1", "ada@example.com", true), verifier.verify(token(), "nonce"))
    }

    @Test
    fun `rejects every token that isn't exactly that`() = runTest {
        assertNull(verifier.verify(token(), "another nonce"))
        assertNull(verifier.verify(token(audience = "another-app"), "nonce"))
        assertNull(verifier.verify(token(issuer = "https://evil.test"), "nonce"))
        assertNull(verifier.verify(token(expiresInSeconds = -1), "nonce"))
        assertNull(verifier.verify(token(key = newKey()), "nonce"))
        assertNull(verifier.verify(token(keyId = "key-2"), "nonce"))
        assertNull(verifier.verify("not a token", "nonce"))
    }

    private fun token(
        audience: String = "web-client",
        issuer: String = "https://accounts.google.com",
        expiresInSeconds: Long = 60,
        key: KeyPair = googleKey,
        keyId: String = "key-1",
    ): String = JWT.create()
        .withKeyId(keyId)
        .withIssuer(issuer)
        .withAudience(audience)
        .withSubject("g-1")
        .withClaim("email", "ada@example.com")
        .withClaim("email_verified", true)
        .withClaim("nonce", JwksGoogleIdTokenVerifier.sha256Hex("nonce"))
        .withExpiresAt(clock.instant().plusSeconds(expiresInSeconds))
        .sign(Algorithm.RSA256(key.public as RSAPublicKey, key.private as RSAPrivateKey))

    private fun newKey(): KeyPair = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }.generateKeyPair()

    private fun jwk(key: KeyPair): Jwk {
        val public = key.public as RSAPublicKey
        val encoder = Base64.getUrlEncoder().withoutPadding()
        return Jwk.fromValues(
            mapOf(
                "kty" to "RSA",
                "kid" to "key-1",
                "n" to encoder.encodeToString(public.modulus.toByteArray()),
                "e" to encoder.encodeToString(public.publicExponent.toByteArray()),
            ),
        )
    }
}

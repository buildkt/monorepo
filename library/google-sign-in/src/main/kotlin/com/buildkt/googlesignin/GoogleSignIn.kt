package com.buildkt.googlesignin

import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.NoCredentialException
import com.buildkt.activityprovider.ActivityProvider
import com.buildkt.activityprovider.requireCurrentActivity
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * What a server needs to sign the user in: Google's [idToken], which carries the SHA-256 of [nonce]. Send both to the
 * server over HTTPS and keep neither.
 */
data class GoogleIdToken(val idToken: String, val nonce: String) {
    override fun toString() = "GoogleIdToken(***)"
}

/** "Sign in with Google" for apps whose own server verifies the ID token. */
interface GoogleSignIn {
    /** Whether the app has a client id; hide the button when it doesn't. */
    val isAvailable: Boolean

    /**
     * Shows Google's account chooser over the current activity.
     *
     * @throws androidx.credentials.exceptions.GetCredentialException when the user cancels or Google can't help.
     */
    suspend fun requestIdToken(): GoogleIdToken
}

/**
 * [GoogleSignIn] on Credential Manager. [webClientId] is the OAuth client id of type *web application*, the one the
 * server checks tokens against, not the Android one.
 */
class CredentialManagerGoogleSignIn(
    private val credentialManager: CredentialManager,
    private val activityProvider: ActivityProvider,
    private val webClientId: String?,
) : GoogleSignIn {

    override val isAvailable: Boolean get() = webClientId != null

    override suspend fun requestIdToken(): GoogleIdToken {
        val nonce = newNonce()
        val option = GetSignInWithGoogleOption.Builder(checkNotNull(webClientId) { "No Google client id" })
            .setNonce(sha256Hex(nonce))
            .build()
        val credential = credentialManager.getCredential(
            context = activityProvider.requireCurrentActivity(),
            request = GetCredentialRequest(listOf(option)),
        ).credential

        if (credential !is CustomCredential ||
            credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            throw NoCredentialException("Not a Google credential")
        }
        return GoogleIdToken(GoogleIdTokenCredential.createFrom(credential.data).idToken, nonce)
    }
}

private const val NONCE_BYTES = 32

private fun newNonce(): String = ByteArray(NONCE_BYTES).also { SecureRandom().nextBytes(it) }.toHex()

/** Lower-case hex SHA-256, the form the server compares with. */
internal fun sha256Hex(text: String): String =
    MessageDigest.getInstance("SHA-256").digest(text.toByteArray()).toHex()

private fun ByteArray.toHex() = joinToString("") { "%02x".format(it) }

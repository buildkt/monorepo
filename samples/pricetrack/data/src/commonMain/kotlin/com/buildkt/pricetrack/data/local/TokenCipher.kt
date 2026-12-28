package com.buildkt.pricetrack.data.local

/** Protects the session's tokens where [SessionManager] stores them. */
interface TokenCipher {

    /** @throws TokensUnavailableException if there's nowhere safe to keep the key. */
    suspend fun encrypt(token: String): String

    /** @throws TokensUnavailableException if the key can't be read, or isn't the one that encrypted the token. */
    suspend fun decrypt(encrypted: String): String
}

/** For Android, where other apps can't read this app's files. */
object UnencryptedTokens : TokenCipher {

    override suspend fun encrypt(token: String): String = token

    override suspend fun decrypt(encrypted: String): String = encrypted
}

/**
 * Somebody is signed in, but their tokens can't be read. It isn't the same as being signed out: that deletes the user's
 * local data, including edits that haven't synced, and this may pass, for example once a locked keychain is opened.
 */
class TokensUnavailableException(message: String, cause: Throwable? = null) : Exception(message, cause)

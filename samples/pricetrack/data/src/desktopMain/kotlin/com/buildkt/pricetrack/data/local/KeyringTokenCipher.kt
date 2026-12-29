package com.buildkt.pricetrack.data.local

import com.github.javakeyring.Keyring
import java.security.GeneralSecurityException
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Encrypts tokens (AES-256-GCM) with a random key kept in [keyStore]. The credential store holds the key rather than
 * the tokens because Windows limits an entry to 2,560 bytes, which a session can exceed.
 */
internal class KeyringTokenCipher(private val keyStore: KeyStore, private val ioDispatcher: CoroutineDispatcher) :
    TokenCipher {

    private val random = SecureRandom()
    private val mutex = Mutex()
    private var cachedKey: SecretKey? = null

    override suspend fun encrypt(token: String): String {
        val key = key(createIfMissing = true)
        val iv = ByteArray(IV_BYTES).also(random::nextBytes)
        val encrypted = cipher(Cipher.ENCRYPT_MODE, key, iv).doFinal(token.toByteArray())
        return Base64.getEncoder().encodeToString(iv + encrypted)
    }

    override suspend fun decrypt(encrypted: String): String {
        val key = key(createIfMissing = false)
        return try {
            val bytes = Base64.getDecoder().decode(encrypted)
            val iv = bytes.copyOf(IV_BYTES)
            String(cipher(Cipher.DECRYPT_MODE, key, iv).doFinal(bytes, IV_BYTES, bytes.size - IV_BYTES))
        } catch (e: GeneralSecurityException) {
            throw TokensUnavailableException("The tokens were encrypted with another key", e)
        } catch (e: IllegalArgumentException) {
            throw TokensUnavailableException("The stored tokens are damaged", e)
        }
    }

    /**
     * Only encrypting creates a key. The store can't always tell a missing key from one it can't read right now, and
     * then replacing it is harmless: new tokens are about to replace the ones the old key encrypted.
     */
    private suspend fun key(createIfMissing: Boolean): SecretKey = mutex.withLock {
        cachedKey ?: withContext(ioDispatcher) {
            try {
                val stored = keyStore.read()?.let(::decodeKey)
                when {
                    stored != null -> stored
                    createIfMissing -> newKey().also { keyStore.write(it) }
                    else -> throw TokensUnavailableException("The credential store has no readable key")
                }
            } catch (e: KeyStoreException) {
                throw TokensUnavailableException("The credential store isn't available", e)
            }
        }.let { SecretKeySpec(it, "AES") }.also { cachedKey = it }
    }

    private fun newKey() = ByteArray(KEY_BYTES).also(random::nextBytes)

    private fun KeyStore.write(key: ByteArray) = write(Base64.getEncoder().encodeToString(key))

    /** `null` if it isn't a key of ours, so a damaged entry is replaced at the next sign-in. */
    private fun decodeKey(stored: String): ByteArray? = try {
        Base64.getDecoder().decode(stored).takeIf { it.size == KEY_BYTES }
    } catch (_: IllegalArgumentException) {
        null
    }

    private fun cipher(mode: Int, key: SecretKey, iv: ByteArray) =
        Cipher.getInstance("AES/GCM/NoPadding").apply { init(mode, key, GCMParameterSpec(TAG_BITS, iv)) }

    private companion object {
        const val KEY_BYTES = 32
        const val IV_BYTES = 12
        const val TAG_BITS = 128
    }
}

/** Where the key is kept. Calls block, and may ask the user to unlock the store. */
internal interface KeyStore {

    /** The stored value, or `null` if there is none or it can't be read. */
    fun read(): String?

    fun write(value: String)
}

internal class KeyStoreException(cause: Throwable) : Exception(cause)

/** Windows Credential Manager, macOS Keychain, or on Linux the Secret Service (GNOME Keyring) or KWallet. */
internal class OsKeyStore(private val service: String = "PriceTrack", private val account: String = "session-key") :
    KeyStore {

    override fun read(): String? = withKeyring {
        try {
            getPassword(service, account)
        } catch (_: com.github.javakeyring.PasswordAccessException) {
            null // Also how it reports a missing entry
        }
    }

    override fun write(value: String) = withKeyring { setPassword(service, account, value) }

    fun delete() = withKeyring { deletePassword(service, account) }

    private fun <T> withKeyring(block: Keyring.() -> T): T = try {
        Keyring.create().use(block)
    } catch (e: Exception) {
        throw KeyStoreException(e)
    } catch (e: LinkageError) {
        throw KeyStoreException(e) // A native library that doesn't load on this machine
    }
}

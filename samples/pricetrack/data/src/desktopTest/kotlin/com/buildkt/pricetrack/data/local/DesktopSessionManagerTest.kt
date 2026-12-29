package com.buildkt.pricetrack.data.local

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.buildkt.pricetrack.domain.Session
import java.nio.file.Files
import java.nio.file.Path
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.condition.EnabledOnOs
import org.junit.jupiter.api.condition.OS
import org.junit.jupiter.api.io.TempDir

class DesktopSessionManagerTest {

    @TempDir
    lateinit var folder: Path

    private val file get() = folder.resolve("PriceTrack").resolve("session.preferences_pb")
    private val signedIn = Session("access-token", "refresh-token", "user-1", "a@example.com", expiresAt = 1)

    @Test
    fun `a session survives a restart, and its tokens aren't readable in the file`() = runBlocking {
        val keyStore = FakeKeyStore()

        restart(keyStore) { saveSession(signedIn) }

        assertEquals(signedIn, restart(keyStore) { getSession() })
        val content = String(Files.readAllBytes(file), Charsets.ISO_8859_1)
        assertFalse("access-token" in content || "refresh-token" in content, content)
    }

    @Test
    fun `tokens that can't be read aren't a sign-out`() = runBlocking {
        val keyStore = FakeKeyStore()
        restart(keyStore) { saveSession(signedIn) }

        restart(FakeKeyStore()) { assertFailsWith<TokensUnavailableException> { getSession() } }
        restart(FakeKeyStore(available = false)) { assertFailsWith<TokensUnavailableException> { getSession() } }

        assertEquals(signedIn, restart(keyStore) { getSession() }, "The session must still be there")
    }

    @Test
    fun `signing in again replaces tokens whose key is lost`() = runBlocking {
        restart(FakeKeyStore()) { saveSession(signedIn) }
        val keyStore = FakeKeyStore()

        restart(keyStore) { saveSession(signedIn) }

        assertEquals(signedIn, restart(keyStore) { getSession() })
    }

    @Test
    fun `without a credential store nothing is saved`() = runBlocking {
        restart(FakeKeyStore(available = false)) {
            assertFailsWith<TokensUnavailableException> { saveSession(signedIn) }
            assertNull(getSession())
        }
    }

    @Test
    fun `whose data is here is known without the key, also once the server ended the session`() = runBlocking {
        restart(FakeKeyStore()) { saveSession(signedIn) }

        restart(FakeKeyStore(available = false)) {
            assertEquals("user-1", getLocalDataUserId())
            expireSession()
            assertNull(getSession())
            assertTrue(isSessionExpired.first())
            assertEquals("user-1", getLocalDataUserId())
        }
        restart(FakeKeyStore()) {
            saveSession(signedIn)
            assertFalse(isSessionExpired.first())
        }
    }

    /** Leaves nothing behind. Only on Windows: elsewhere the store may be missing, or ask the user something. */
    @Test
    @EnabledOnOs(OS.WINDOWS)
    fun `the key is kept in the Windows Credential Manager`() = runBlocking {
        val keyStore = OsKeyStore(service = "PriceTrack test ${UUID.randomUUID()}")
        assertNull(keyStore.read())
        try {
            restart(keyStore) { saveSession(signedIn) }
            assertEquals(signedIn, restart(keyStore) { getSession() })
        } finally {
            keyStore.delete()
        }
        assertNull(keyStore.read())
    }

    /** Runs [block] as one run of the app: a new [SessionManager] on the same file, closed afterwards. */
    private suspend fun <T> restart(keyStore: KeyStore, block: suspend SessionManager.() -> T): T {
        val job = Job()
        try {
            val dataStore = PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) {
                file.toFile()
            }
            return SessionManager(dataStore, KeyringTokenCipher(keyStore, Dispatchers.IO)).block()
        } finally {
            job.cancelAndJoin()
        }
    }
}

private class FakeKeyStore(private val available: Boolean = true) : KeyStore {
    private var value: String? = null

    override fun read(): String? = if (available) value else throw KeyStoreException(Exception("No store"))

    override fun write(value: String) {
        if (!available) throw KeyStoreException(Exception("No store"))
        this.value = value
    }
}

package com.buildkt.pricetrack.data.local

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import java.nio.file.Path
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope

/**
 * The session in [file], whose name must end in `.preferences_pb`. Its tokens are encrypted with a key kept in the
 * operating system's credential store, as other programs of the user can read the file.
 *
 * Open a file only once at a time. Cancelling [scope] closes it.
 */
fun openSessionManager(file: Path, scope: CoroutineScope, ioDispatcher: CoroutineDispatcher): SessionManager =
    SessionManager(
        dataStore = PreferenceDataStoreFactory.create(scope = scope) { file.toFile() },
        tokenCipher = KeyringTokenCipher(OsKeyStore(), ioDispatcher),
    )

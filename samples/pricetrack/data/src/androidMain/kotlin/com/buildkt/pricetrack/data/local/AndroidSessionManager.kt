package com.buildkt.pricetrack.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "session_prefs")

/** The session in the app's private storage. */
fun openSessionManager(context: Context): SessionManager =
    SessionManager(dataStore = context.sessionDataStore, tokenCipher = UnencryptedTokens)

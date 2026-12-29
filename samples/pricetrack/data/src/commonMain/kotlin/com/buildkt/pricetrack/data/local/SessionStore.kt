package com.buildkt.pricetrack.data.local

import com.buildkt.pricetrack.domain.Session

/** Where the signed-in user's session is kept: see [SessionManager]. */
interface SessionStore {

    /** The current session, or `null` if nobody is signed in. */
    suspend fun getSession(): Session?

    suspend fun saveSession(session: Session)

    /** The server ended the session: nobody is signed in any more. */
    suspend fun expireSession()
}

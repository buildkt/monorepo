package com.buildkt.pricetrack.data.remote

import com.buildkt.pricetrack.api.ApiRoutes
import com.buildkt.pricetrack.api.SessionDto
import com.buildkt.pricetrack.data.local.SessionManager
import com.buildkt.pricetrack.domain.Session
import io.ktor.client.HttpClient
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.plugin
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.encodedPath
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Signs this client's requests with the session's access token, and refreshes the token when it has expired or the
 * server rejects it. The session only ends when the server refuses to refresh it: ending it deletes the user's local
 * data, including edits that haven't synced, so being offline or an expired access token must not.
 */
fun HttpClient.useSessionTokens(sessionManager: SessionManager) {
    val authRemoteDataSource = KtorAuthRemoteDataSource(this)
    val tokens = SessionTokens(sessionManager, authRemoteDataSource::refreshToken)

    plugin(HttpSend).intercept { request ->
        // These need no token, and refreshing it is one of them
        if (request.url.encodedPath.startsWith(ApiRoutes.Auth.ALL)) return@intercept execute(request)

        val session = tokens.current() ?: return@intercept execute(request)
        request.signWith(session)
        val call = execute(request)
        if (call.response.status != HttpStatusCode.Unauthorized) return@intercept call

        val refreshed = tokens.refresh(rejectedAccessToken = session.accessToken) ?: return@intercept call
        request.signWith(refreshed)
        execute(request)
    }
}

private fun HttpRequestBuilder.signWith(session: Session) {
    headers[HttpHeaders.Authorization] = "Bearer ${session.accessToken}"
}

private class SessionTokens(
    private val sessionManager: SessionManager,
    private val requestRefresh: suspend (refreshToken: String) -> SessionDto,
) {
    private val mutex = Mutex()

    /** The session to sign a request with, or `null` if nobody is signed in. */
    suspend fun current(): Session? {
        val session = sessionManager.getSession() ?: return null
        return if (session.isExpired()) refresh(rejectedAccessToken = session.accessToken) else session
    }

    /** The session with a new access token, or `null` if it's over. Fails, keeping the session, if it can't tell. */
    suspend fun refresh(rejectedAccessToken: String): Session? = mutex.withLock {
        val session = sessionManager.getSession() ?: return@withLock null
        // Another request already refreshed it; a refresh token works only once
        if (session.accessToken != rejectedAccessToken) return@withLock session

        // Once the server has exchanged the refresh token, losing its answer would end the session
        withContext(NonCancellable) {
            try {
                val refreshed = requestRefresh(session.refreshToken).toSession()
                if (isCurrent(session)) sessionManager.saveSession(refreshed)
                refreshed
            } catch (e: ClientRequestException) {
                if (e.response.status != HttpStatusCode.Unauthorized) throw e
                if (isCurrent(session)) sessionManager.clearSession()
                null
            }
        }
    }

    /** False if the user signed out, or in again, in the meantime. */
    private suspend fun isCurrent(session: Session) = sessionManager.getSession()?.refreshToken == session.refreshToken
}

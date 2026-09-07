package com.buildkt.fieldservice.composition.dependencies

import android.util.Log
import com.buildkt.fieldservice.data.local.SessionManager
import com.buildkt.fieldservice.data.remote.ClientRemoteDataSource
import com.buildkt.fieldservice.data.remote.JobRemoteDataSource
import com.buildkt.fieldservice.data.remote.KtorClientRemoteDataSource
import com.buildkt.fieldservice.data.remote.KtorJobRemoteDataSource
import com.buildkt.fieldservice.data.remote.KtorUserRemoteDataSource
import com.buildkt.fieldservice.data.remote.UserRemoteDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.HttpRequestPipeline
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object RemoteModule {

    private const val SUPABASE_URL = "https://tohdrpumaltxjftpyhef.supabase.co/"
    private const val SUPABASE_KEY = "sb_publishable_3hV6wLK3J-So4Fmk6oWmvg_y-XRHFr-"

    @Provides
    @Singleton
    fun provideHttpClient(sessionManager: SessionManager): HttpClient = HttpClient(OkHttp) {
        expectSuccess = true

        defaultRequest {
            url(urlString = SUPABASE_URL)
            header("apikey", SUPABASE_KEY)
            contentType(ContentType.Application.Json)
        }

        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    coerceInputValues = true
                }
            )
        }

        HttpResponseValidator {
            handleResponseExceptionWithRequest { exception, _ ->
                val clientException = exception as? ResponseException ?: return@handleResponseExceptionWithRequest
                if (clientException.response.status == HttpStatusCode.Unauthorized) {
                    runBlocking { sessionManager.clearSession() }
                }
            }
        }

        install(Logging) {
            level = LogLevel.ALL
            logger = object : Logger {
                override fun log(message: String) {
                    Log.d("Ktor", message)
                }
            }
        }

        install("AuthInterceptor") {
            requestPipeline.intercept(HttpRequestPipeline.State) {
                val session = runBlocking { sessionManager.session.firstOrNull() }
                if (session != null) {
                    context.header("Authorization", "Bearer ${session.accessToken}")
                } else {
                    context.header("Authorization", "Bearer $SUPABASE_KEY")
                }
                proceed()
            }
        }
    }

    @Provides
    @Singleton
    fun provideJobRemoteDataSource(httpClient: HttpClient): JobRemoteDataSource =
        KtorJobRemoteDataSource(httpClient = httpClient)

    @Provides
    @Singleton
    fun provideClientRemoteDataSource(httpClient: HttpClient): ClientRemoteDataSource =
        KtorClientRemoteDataSource(httpClient = httpClient)

    @Provides
    @Singleton
    fun provideUserRemoteDataSource(httpClient: HttpClient): UserRemoteDataSource =
        KtorUserRemoteDataSource(httpClient = httpClient)
}

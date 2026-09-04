package com.buildkt.habittracker.composition.dependencies

import android.util.Log
import com.buildkt.habittracker.data.local.SessionManager
import com.buildkt.habittracker.data.remote.AuthRemoteDataSource
import com.buildkt.habittracker.data.remote.HabitRemoteDataSource
import com.buildkt.habittracker.data.remote.HabitTrackingRemoteDataSource
import com.buildkt.habittracker.data.remote.KtorAuthRemoteDataSource
import com.buildkt.habittracker.data.remote.KtorHabitRemoteDataSource
import com.buildkt.habittracker.data.remote.KtorHabitTrackingRemoteDataSource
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
import javax.inject.Singleton
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SupabaseHttpClient

@Module
@InstallIn(SingletonComponent::class)
internal object RemoteModule {

    @Provides
    @Singleton
    @SupabaseHttpClient
    fun provideSupabaseHttpClient(sessionManager: SessionManager): HttpClient = HttpClient(OkHttp) {
        val apiKey = "sb_publishable_cEQcRZ6EZW8w_wCigxCGOQ_mwcURHbn"

        expectSuccess = true

        defaultRequest {
            url(urlString = "https://zyqhppwopfhdwqzxecvu.supabase.co")

            header("apikey", apiKey)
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
                    context.header("Authorization", "Bearer $apiKey")
                }
                proceed()
            }
        }
    }

    @Provides
    @Singleton
    fun provideAuthRemoteDataSource(@SupabaseHttpClient httpClient: HttpClient): AuthRemoteDataSource =
        KtorAuthRemoteDataSource(httpClient = httpClient)

    @Provides
    @Singleton
    fun provideHabitRemoteDataSource(@SupabaseHttpClient httpClient: HttpClient): HabitRemoteDataSource =
        KtorHabitRemoteDataSource(httpClient = httpClient)

    @Provides
    @Singleton
    fun provideHabitTrackingRemoteDataSource(@SupabaseHttpClient httpClient: HttpClient): HabitTrackingRemoteDataSource =
        KtorHabitTrackingRemoteDataSource(httpClient = httpClient)
}

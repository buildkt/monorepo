package com.buildkt.pricetrack.composition.dependencies

import android.util.Log
import com.buildkt.pricetrack.composition.BuildConfig
import com.buildkt.pricetrack.data.local.SessionManager
import com.buildkt.pricetrack.data.remote.AuthRemoteDataSource
import com.buildkt.pricetrack.data.remote.KtorAuthRemoteDataSource
import com.buildkt.pricetrack.data.remote.KtorOpenFoodFactsRemoteDataSource
import com.buildkt.pricetrack.data.remote.KtorPriceRemoteDataSource
import com.buildkt.pricetrack.data.remote.KtorProductRemoteDataSource
import com.buildkt.pricetrack.data.remote.KtorSupermarketRemoteDataSource
import com.buildkt.pricetrack.data.remote.OpenFoodFactsRemoteDataSource
import com.buildkt.pricetrack.data.remote.PriceRemoteDataSource
import com.buildkt.pricetrack.data.remote.ProductRemoteDataSource
import com.buildkt.pricetrack.data.remote.SupermarketRemoteDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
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
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import javax.inject.Qualifier
import javax.inject.Singleton
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.serialization.json.Json

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class OpenFoodFactsHttpClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SupabaseHttpClient

@Module
@InstallIn(SingletonComponent::class)
internal object RemoteModule {

    @Provides
    @Singleton
    @OpenFoodFactsHttpClient
    fun provideHttpClient(): HttpClient = HttpClient(OkHttp) {
        expectSuccess = true

        defaultRequest {
            url(urlString = "https://world.openfoodfacts.org/api/v2/")

            header(HttpHeaders.UserAgent, "PriceTrack/1.0 (matiasdelbel@gmail.com)")
            header(HttpHeaders.Accept, "application/json")
        }

        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    coerceInputValues = true
                }
            )
        }

        if (BuildConfig.DEBUG) installDebugLogging()
    }

    @Provides
    @Singleton
    @SupabaseHttpClient
    fun provideSupabaseHttpClient(sessionManager: SessionManager): HttpClient = supabaseHttpClient(
        engine = OkHttp.create(),
        apiKey = BuildConfig.SUPABASE_API_KEY,
        sessionManager = sessionManager,
    )

    /**
     * The Supabase client: every request carries [apiKey] and the session's bearer token (the key when signed out),
     * and a 401 clears the session. Takes the [engine] so tests can run it on a `MockEngine`; [debugLogging] is off in
     * release builds.
     */
    fun supabaseHttpClient(
        engine: HttpClientEngine,
        apiKey: String,
        sessionManager: SessionManager,
        debugLogging: Boolean = BuildConfig.DEBUG,
    ): HttpClient = HttpClient(engine) {
        expectSuccess = true

        defaultRequest {
            url(urlString = "https://tohdrpumaltxjftpyhef.supabase.co/")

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
                    sessionManager.clearSession() // The validator already runs in a coroutine
                }
            }
        }

        if (debugLogging) installDebugLogging()

        install("AuthInterceptor") {
            requestPipeline.intercept(HttpRequestPipeline.State) {
                // Interceptors are suspend functions: read the session without blocking the request thread
                val session = sessionManager.session.firstOrNull()
                if (session != null) {
                    context.header("Authorization", "Bearer ${session.accessToken}")
                } else {
                    context.header("Authorization", "Bearer $apiKey")
                }
                proceed()
            }
        }
    }

    /**
     * Logs requests and responses, with the API key and the bearer token masked. Only installed in debug builds, so a
     * release build never logs and a session's tokens can't reach logcat.
     */
    private fun HttpClientConfig<*>.installDebugLogging() {
        install(Logging) {
            level = LogLevel.ALL
            logger = object : Logger {
                override fun log(message: String) {
                    Log.d("Ktor", message)
                }
            }
            sanitizeHeader { header ->
                header == HttpHeaders.Authorization || header.equals("apikey", ignoreCase = true)
            }
        }
    }

    @Provides
    @Singleton
    fun provideAuthRemoteDataSource(@SupabaseHttpClient httpClient: HttpClient): AuthRemoteDataSource =
        KtorAuthRemoteDataSource(httpClient = httpClient)

    @Provides
    @Singleton
    fun provideOpenFoodFactsRemoteDataSource(
        @OpenFoodFactsHttpClient httpClient: HttpClient
    ): OpenFoodFactsRemoteDataSource =
        KtorOpenFoodFactsRemoteDataSource(httpClient = httpClient)

    @Provides
    @Singleton
    fun provideProductRemoteDataSource(@SupabaseHttpClient httpClient: HttpClient): ProductRemoteDataSource =
        KtorProductRemoteDataSource(httpClient = httpClient)

    @Provides
    @Singleton
    fun provideSupermarketRemoteDataSource(@SupabaseHttpClient httpClient: HttpClient): SupermarketRemoteDataSource =
        KtorSupermarketRemoteDataSource(httpClient = httpClient)

    @Provides
    @Singleton
    fun providePriceRemoteDataSource(@SupabaseHttpClient httpClient: HttpClient): PriceRemoteDataSource =
        KtorPriceRemoteDataSource(httpClient = httpClient)
}

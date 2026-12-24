package com.buildkt.pricetrack.composition.dependencies

import android.util.Log
import com.buildkt.pricetrack.composition.BuildConfig
import com.buildkt.pricetrack.data.local.SessionManager
import com.buildkt.pricetrack.data.remote.ApiEndpoint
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
annotation class PriceTrackApiClient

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
    @PriceTrackApiClient
    fun providePriceTrackApiClient(sessionManager: SessionManager, apiEndpoint: ApiEndpoint): HttpClient =
        priceTrackApiClient(
            engine = OkHttp.create(),
            baseUrl = apiEndpoint.baseUrl,
            sessionManager = sessionManager,
        )

    /** Where the PriceTrack API runs: `BuildConfig.API_BASE_URL`, set from `local.properties` (see the README). */
    @Provides
    @Singleton
    fun provideApiEndpoint(): ApiEndpoint = ApiEndpoint(baseUrl = BuildConfig.API_BASE_URL)

    /**
     * The PriceTrack API client: a signed-in request carries the session's bearer token, and a 401 clears the session.
     * Takes the [engine] so tests can run it on a `MockEngine`; [debugLogging] is off in release builds.
     */
    fun priceTrackApiClient(
        engine: HttpClientEngine,
        baseUrl: String,
        sessionManager: SessionManager,
        debugLogging: Boolean = BuildConfig.DEBUG,
    ): HttpClient = HttpClient(engine) {
        expectSuccess = true

        defaultRequest {
            url(urlString = baseUrl)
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
                    context.header(HttpHeaders.Authorization, "Bearer ${session.accessToken}")
                }
                proceed()
            }
        }
    }

    /**
     * Logs requests and responses, with the bearer token masked. Only installed in debug builds, so a release build
     * never logs and a session's tokens can't reach logcat.
     */
    private fun HttpClientConfig<*>.installDebugLogging() {
        install(Logging) {
            level = LogLevel.ALL
            logger = object : Logger {
                override fun log(message: String) {
                    Log.d("Ktor", message)
                }
            }
            sanitizeHeader { header -> header == HttpHeaders.Authorization }
        }
    }

    @Provides
    @Singleton
    fun provideAuthRemoteDataSource(@PriceTrackApiClient httpClient: HttpClient): AuthRemoteDataSource =
        KtorAuthRemoteDataSource(httpClient = httpClient)

    @Provides
    @Singleton
    fun provideOpenFoodFactsRemoteDataSource(
        @OpenFoodFactsHttpClient httpClient: HttpClient
    ): OpenFoodFactsRemoteDataSource =
        KtorOpenFoodFactsRemoteDataSource(httpClient = httpClient)

    @Provides
    @Singleton
    fun provideProductRemoteDataSource(@PriceTrackApiClient httpClient: HttpClient): ProductRemoteDataSource =
        KtorProductRemoteDataSource(httpClient = httpClient)

    @Provides
    @Singleton
    fun provideSupermarketRemoteDataSource(@PriceTrackApiClient httpClient: HttpClient): SupermarketRemoteDataSource =
        KtorSupermarketRemoteDataSource(httpClient = httpClient)

    @Provides
    @Singleton
    fun providePriceRemoteDataSource(@PriceTrackApiClient httpClient: HttpClient): PriceRemoteDataSource =
        KtorPriceRemoteDataSource(httpClient = httpClient)
}

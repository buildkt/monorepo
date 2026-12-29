package com.buildkt.pricetrack.composition.dependencies

import android.util.Log
import com.buildkt.pricetrack.composition.BuildConfig
import com.buildkt.pricetrack.data.local.SessionManager
import com.buildkt.pricetrack.data.remote.ApiEndpoint
import com.buildkt.pricetrack.data.remote.AuthRemoteDataSource
import com.buildkt.pricetrack.data.remote.KtorAuthRemoteDataSource
import com.buildkt.pricetrack.data.remote.KtorOpenFoodFactsRemoteDataSource
import com.buildkt.pricetrack.data.remote.KtorProductRemoteDataSource
import com.buildkt.pricetrack.data.remote.KtorSyncRemoteDataSource
import com.buildkt.pricetrack.data.remote.OpenFoodFactsRemoteDataSource
import com.buildkt.pricetrack.data.remote.ProductRemoteDataSource
import com.buildkt.pricetrack.data.remote.SyncRemoteDataSource
import com.buildkt.pricetrack.data.remote.installDebugLogging
import com.buildkt.pricetrack.data.remote.installLenientJson
import com.buildkt.pricetrack.data.remote.priceTrackApiClient
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class OpenFoodFactsHttpClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class PriceTrackApiClient

@Module
@InstallIn(SingletonComponent::class)
internal object RemoteModule {

    /** Only in debug builds, so a release build never logs and a session's tokens can't reach logcat. */
    private val debugLog: ((String) -> Unit)? = ::logToLogcat.takeIf { BuildConfig.DEBUG }

    private fun logToLogcat(message: String) {
        Log.d("Ktor", message)
    }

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

        installLenientJson()
        debugLog?.let { installDebugLogging(it) }
    }

    @Provides
    @Singleton
    @PriceTrackApiClient
    fun providePriceTrackApiClient(sessionManager: SessionManager, apiEndpoint: ApiEndpoint): HttpClient =
        priceTrackApiClient(baseUrl = apiEndpoint.baseUrl, sessionStore = sessionManager, debugLog = debugLog)

    /** Where the PriceTrack API runs: `BuildConfig.API_BASE_URL`, set from `local.properties` (see the README). */
    @Provides
    @Singleton
    fun provideApiEndpoint(): ApiEndpoint = ApiEndpoint(baseUrl = BuildConfig.API_BASE_URL)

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
    fun provideSyncRemoteDataSource(@PriceTrackApiClient httpClient: HttpClient): SyncRemoteDataSource =
        KtorSyncRemoteDataSource(httpClient = httpClient)
}

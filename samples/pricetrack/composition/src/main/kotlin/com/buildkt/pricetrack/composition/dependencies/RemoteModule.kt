package com.buildkt.pricetrack.composition.dependencies

import android.util.Log
import com.buildkt.pricetrack.data.local.SessionManager
import com.buildkt.pricetrack.data.remote.AuthRemoteDataSource
import com.buildkt.pricetrack.data.remote.KtorAuthRemoteDataSource
import com.buildkt.pricetrack.data.remote.KtorPriceRemoteDataSource
import com.buildkt.pricetrack.data.remote.KtorProductRemoteDataSource
import com.buildkt.pricetrack.data.remote.KtorSupermarketRemoteDataSource
import com.buildkt.pricetrack.data.remote.PriceRemoteDataSource
import com.buildkt.pricetrack.data.remote.ProductRemoteDataSource
import com.buildkt.pricetrack.data.remote.SupermarketRemoteDataSource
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

@Module
@InstallIn(SingletonComponent::class)
internal object RemoteModule {

    private const val BASE_URL = "https://tohdrpumaltxjftpyhef.supabase.co/"
    private const val API_KEY = "sb_publishable_3hV6wLK3J-So4Fmk6oWmvg_y-XRHFr-"

    @Provides
    @Singleton
    fun provideHttpClient(sessionManager: SessionManager): HttpClient = HttpClient(OkHttp) {
        expectSuccess = true

        defaultRequest {
            url(urlString = BASE_URL)

            header("apikey", API_KEY)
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
                    context.header("Authorization", "Bearer $API_KEY")
                }
                proceed()
            }
        }
    }

    @Provides
    @Singleton
    fun provideAuthRemoteDataSource(httpClient: HttpClient): AuthRemoteDataSource =
        KtorAuthRemoteDataSource(httpClient = httpClient)

    @Provides
    @Singleton
    fun provideProductRemoteDataSource(httpClient: HttpClient): ProductRemoteDataSource =
        KtorProductRemoteDataSource(httpClient = httpClient)

    @Provides
    @Singleton
    fun provideSupermarketRemoteDataSource(httpClient: HttpClient): SupermarketRemoteDataSource =
        KtorSupermarketRemoteDataSource(httpClient = httpClient)

    @Provides
    @Singleton
    fun providePriceRemoteDataSource(httpClient: HttpClient): PriceRemoteDataSource =
        KtorPriceRemoteDataSource(httpClient = httpClient)
}

package com.buildkt.pricetrack.composition.dependencies

import com.buildkt.pricetrack.data.local.SessionManager
import com.buildkt.pricetrack.data.remote.AuthRemoteDataSource
import com.buildkt.pricetrack.data.remote.AuthRemoteDataSourceImpl
import com.buildkt.pricetrack.data.remote.SupermarketRemoteDataSource
import com.buildkt.pricetrack.data.remote.SupermarketRemoteDataSourceImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestPipeline
import io.ktor.client.request.header
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object RemoteModule {

    private const val BASE_URL = "https://tohdrpumaltxjftpyhef.supabase.co/"
    private const val API_KEY = "sb_publishable_3hV6wLK3J-So4Fmk6oWmvg_y-XRHFr-"

    @Provides
    @Singleton
    fun provideHttpClient(sessionManager: SessionManager): HttpClient = HttpClient(OkHttp) {
        defaultRequest {
            url(urlString = BASE_URL)
            header("apikey", API_KEY)
        }

        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    coerceInputValues = true
                }
            )
        }

        install("AuthInterceptor") {
            requestPipeline.intercept(HttpRequestPipeline.State) {
                val session = runBlocking { sessionManager.session.firstOrNull() }
                if (session != null) {
                    context.header("Authorization", "Bearer ${session.accessToken}")
                } else {
                    context.header("Authorization", "Bearer $API_KEY")
                }
            }
        }
    }

    @Provides
    @Singleton
    fun provideSupermarketRemoteDataSource(httpClient: HttpClient): SupermarketRemoteDataSource =
        SupermarketRemoteDataSourceImpl(httpClient = httpClient)

    @Provides
    @Singleton
    fun provideAuthRemoteDataSource(httpClient: HttpClient): AuthRemoteDataSource =
        AuthRemoteDataSourceImpl(httpClient = httpClient)
}

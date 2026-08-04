package com.buildkt.pricetrack.composition.dependencies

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
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(/* ...value = */ SingletonComponent::class)
internal object RemoteModule {

    private const val BASE_URL = "https://tohdrpumaltxjftpyhef.supabase.co/rest/v1/"

    @Provides
    @Singleton
    fun provideHttpClient(): HttpClient = HttpClient(OkHttp) {
        defaultRequest { url(urlString = BASE_URL) }

        install(plugin = ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    coerceInputValues = true
                }
            )
        }
    }

    @Provides
    @Singleton
    fun provideSupermarketRemoteDataSource(httpClient: HttpClient): SupermarketRemoteDataSource =
        SupermarketRemoteDataSourceImpl(httpClient = httpClient)
}

package com.buildkt.pricetrack.composition.dependencies

import com.buildkt.coroutines.IoDispatcher
import com.buildkt.pricetrack.data.AuthRepositoryImpl
import com.buildkt.pricetrack.data.PriceRepositoryImpl
import com.buildkt.pricetrack.data.ProductRepositoryImpl
import com.buildkt.pricetrack.data.SupermarketRepositoryImpl
import com.buildkt.pricetrack.data.local.PendingImages
import com.buildkt.pricetrack.data.local.PriceDao
import com.buildkt.pricetrack.data.local.PriceTrackDatabase
import com.buildkt.pricetrack.data.local.ProductDao
import com.buildkt.pricetrack.data.local.SessionManager
import com.buildkt.pricetrack.data.local.SupermarketDao
import com.buildkt.pricetrack.data.remote.ApiEndpoint
import com.buildkt.pricetrack.data.remote.AuthRemoteDataSource
import com.buildkt.pricetrack.data.remote.OpenFoodFactsRemoteDataSource
import com.buildkt.pricetrack.data.sync.SyncManager
import com.buildkt.pricetrack.domain.repository.AuthRepository
import com.buildkt.pricetrack.domain.repository.PriceRepository
import com.buildkt.pricetrack.domain.repository.ProductRepository
import com.buildkt.pricetrack.domain.repository.SupermarketRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher

@Module
@InstallIn(SingletonComponent::class)
internal object RepositoryModule {

    @Provides
    @Singleton
    fun provideAuthRepository(
        authRemoteDataSource: AuthRemoteDataSource,
        sessionManager: SessionManager,
        database: PriceTrackDatabase,
        pendingImages: PendingImages,
        syncManager: SyncManager,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
    ): AuthRepository = AuthRepositoryImpl(
        authRemoteDataSource = authRemoteDataSource,
        sessionManager = sessionManager,
        database = database,
        pendingImages = pendingImages,
        syncManager = syncManager,
        ioDispatcher = ioDispatcher,
    )

    @Provides
    @Singleton
    fun providePriceRepository(
        priceDao: PriceDao,
        supermarketDao: SupermarketDao,
        syncManager: SyncManager,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
    ): PriceRepository = PriceRepositoryImpl(
        priceDao = priceDao,
        supermarketDao = supermarketDao,
        syncManager = syncManager,
        ioDispatcher = ioDispatcher,
    )

    @Provides
    @Singleton
    fun provideProductRepository(
        priceDao: PriceDao,
        productDao: ProductDao,
        pendingImages: PendingImages,
        openFoodFactsRemoteDataSource: OpenFoodFactsRemoteDataSource,
        syncManager: SyncManager,
        apiEndpoint: ApiEndpoint,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
    ): ProductRepository = ProductRepositoryImpl(
        productDao = productDao,
        priceDao = priceDao,
        pendingImages = pendingImages,
        openFoodFactsRemoteDataSource = openFoodFactsRemoteDataSource,
        apiEndpoint = apiEndpoint,
        syncManager = syncManager,
        ioDispatcher = ioDispatcher,
    )

    @Provides
    @Singleton
    fun provideSupermarketRepository(
        supermarketDao: SupermarketDao,
        sessionManager: SessionManager,
        syncManager: SyncManager,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
    ): SupermarketRepository = SupermarketRepositoryImpl(
        supermarketDao = supermarketDao,
        sessionManager = sessionManager,
        syncManager = syncManager,
        ioDispatcher = ioDispatcher,
    )
}

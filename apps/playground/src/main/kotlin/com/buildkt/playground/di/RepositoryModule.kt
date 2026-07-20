package com.buildkt.playground.di

import com.buildkt.playground.data.*
import com.buildkt.supermarket.domain.repository.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideSupermarketProductRepository(): ProductRepository = FakeSupermarketProductRepository()

    @Provides
    @Singleton
    fun provideSupermarketCartRepository(): CartRepository = FakeSupermarketCartRepository()

    @Provides
    @Singleton
    fun provideSupermarketPromotionRepository(): PromotionRepository = FakeSupermarketPromotionRepository()

    @Provides
    @Singleton
    fun provideSupermarketOrderRepository(): OrderRepository = FakeSupermarketOrderRepository()

    @Provides
    @Singleton
    fun provideSupermarketAddressRepository(): AddressRepository = FakeSupermarketAddressRepository()

    @Provides
    @Singleton
    fun provideSupermarketPaymentMethodRepository(): PaymentMethodRepository = FakeSupermarketPaymentMethodRepository()

    @Provides
    @Singleton
    fun provideSupermarketUserRepository(): UserRepository = FakeSupermarketUserRepository()
}

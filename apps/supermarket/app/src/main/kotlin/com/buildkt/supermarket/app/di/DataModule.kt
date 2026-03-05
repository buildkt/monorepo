package com.buildkt.supermarket.app.di

import android.content.Context
import androidx.room.Room
import com.buildkt.supermarket.data.AddressRepositoryImpl
import com.buildkt.supermarket.data.CartRepositoryImpl
import com.buildkt.supermarket.data.OrderRepositoryImpl
import com.buildkt.supermarket.data.PaymentMethodRepositoryImpl
import com.buildkt.supermarket.data.ProductRepositoryImpl
import com.buildkt.supermarket.data.PromotionRepositoryImpl
import com.buildkt.supermarket.data.UserRepositoryImpl
import com.buildkt.supermarket.data.local.AddressDao
import com.buildkt.supermarket.data.local.CartDao
import com.buildkt.supermarket.data.local.OrderDao
import com.buildkt.supermarket.data.local.PaymentMethodDao
import com.buildkt.supermarket.data.local.ProductDao
import com.buildkt.supermarket.data.local.PromotionDao
import com.buildkt.supermarket.data.local.SupermarketDatabase
import com.buildkt.supermarket.data.local.UserDao
import com.buildkt.supermarket.domain.repository.AddressRepository
import com.buildkt.supermarket.domain.repository.CartRepository
import com.buildkt.supermarket.domain.repository.OrderRepository
import com.buildkt.supermarket.domain.repository.PaymentMethodRepository
import com.buildkt.supermarket.domain.repository.ProductRepository
import com.buildkt.supermarket.domain.repository.PromotionRepository
import com.buildkt.supermarket.domain.repository.UserRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DataModule {

    @Provides
    @Singleton
    fun provideSupermarketDatabase(@ApplicationContext context: Context): SupermarketDatabase =
        Room.databaseBuilder(
            context,
            SupermarketDatabase::class.java,
            "supermarket.db"
        ).build()

    @Provides
    @Singleton
    fun provideProductDao(database: SupermarketDatabase): ProductDao =
        database.productDao()

    @Provides
    @Singleton
    fun provideCartDao(database: SupermarketDatabase): CartDao =
        database.cartDao()

    @Provides
    @Singleton
    fun providePromotionDao(database: SupermarketDatabase): PromotionDao =
        database.promotionDao()

    @Provides
    @Singleton
    fun provideOrderDao(database: SupermarketDatabase): OrderDao =
        database.orderDao()

    @Provides
    @Singleton
    fun provideAddressDao(database: SupermarketDatabase): AddressDao =
        database.addressDao()

    @Provides
    @Singleton
    fun providePaymentMethodDao(database: SupermarketDatabase): PaymentMethodDao =
        database.paymentMethodDao()

    @Provides
    @Singleton
    fun provideUserDao(database: SupermarketDatabase): UserDao =
        database.userDao()

    @Provides
    @Singleton
    fun provideProductRepository(productDao: ProductDao): ProductRepository =
        ProductRepositoryImpl(productDao = productDao)

    @Provides
    @Singleton
    fun provideCartRepository(cartDao: CartDao, productDao: ProductDao): CartRepository =
        CartRepositoryImpl(cartDao = cartDao, productDao = productDao)

    @Provides
    @Singleton
    fun providePromotionRepository(promotionDao: PromotionDao): PromotionRepository =
        PromotionRepositoryImpl(promotionDao = promotionDao)

    @Provides
    @Singleton
    fun provideOrderRepository(orderDao: OrderDao): OrderRepository =
        OrderRepositoryImpl(orderDao = orderDao)

    @Provides
    @Singleton
    fun provideAddressRepository(addressDao: AddressDao): AddressRepository =
        AddressRepositoryImpl(addressDao = addressDao)

    @Provides
    @Singleton
    fun providePaymentMethodRepository(paymentMethodDao: PaymentMethodDao): PaymentMethodRepository =
        PaymentMethodRepositoryImpl(paymentMethodDao = paymentMethodDao)

    @Provides
    @Singleton
    fun provideUserRepository(userDao: UserDao): UserRepository =
        UserRepositoryImpl(userDao = userDao)
}

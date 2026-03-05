package com.buildkt.supermarket.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        ProductEntity::class,
        CartItemEntity::class,
        PromotionEntity::class,
        OrderEntity::class,
        AddressEntity::class,
        PaymentMethodEntity::class,
        UserEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class SupermarketDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun cartDao(): CartDao
    abstract fun promotionDao(): PromotionDao
    abstract fun orderDao(): OrderDao
    abstract fun addressDao(): AddressDao
    abstract fun paymentMethodDao(): PaymentMethodDao
    abstract fun userDao(): UserDao
}

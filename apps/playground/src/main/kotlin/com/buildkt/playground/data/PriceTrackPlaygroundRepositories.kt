package com.buildkt.playground.data

import android.content.Context
import androidx.room.Room
import com.buildkt.pricetrack.data.PriceRepositoryImpl
import com.buildkt.pricetrack.data.ProductRepositoryImpl
import com.buildkt.pricetrack.data.SupermarketRepositoryImpl
import com.buildkt.pricetrack.data.local.PriceTrackDatabase
import com.buildkt.pricetrack.domain.repository.PriceRepository
import com.buildkt.pricetrack.domain.repository.ProductRepository
import com.buildkt.pricetrack.domain.repository.SupermarketRepository

data class PriceTrackPlaygroundRepositories(
    val productRepository: ProductRepository,
    val supermarketRepository: SupermarketRepository,
    val priceRepository: PriceRepository,
)

fun createPriceTrackPlaygroundRepositories(context: Context): PriceTrackPlaygroundRepositories {
    val database = Room.databaseBuilder(
        context.applicationContext,
        PriceTrackDatabase::class.java,
        "pricetrack_playground.db",
    ).build()

    val productDao = database.productDao()
    val supermarketDao = database.supermarketDao()
    val priceDao = database.priceDao()

    return PriceTrackPlaygroundRepositories(
        productRepository = ProductRepositoryImpl(productDao = productDao),
        supermarketRepository = SupermarketRepositoryImpl(supermarketDao = supermarketDao),
        priceRepository = PriceRepositoryImpl(
            priceDao = priceDao,
            supermarketDao = supermarketDao,
        ),
    )
}

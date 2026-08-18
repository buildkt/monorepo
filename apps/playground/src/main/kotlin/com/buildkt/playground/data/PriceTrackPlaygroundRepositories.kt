package com.buildkt.playground.data

import android.content.Context
import androidx.room.Room
import com.buildkt.feature.product.domain.repository.ProductRepository
import com.buildkt.pricetrack.data.PriceRepositoryImpl
import com.buildkt.pricetrack.data.ProductRepositoryImpl
import com.buildkt.pricetrack.data.SupermarketRepositoryImpl
import com.buildkt.pricetrack.data.local.PriceTrackDatabase
import com.buildkt.pricetrack.domain.repository.PriceRepository
import com.buildkt.pricetrack.domain.repository.ProductRepository
import com.buildkt.pricetrack.domain.repository.SupermarketRepository
import kotlinx.coroutines.Dispatchers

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
    val ioDispatcher = Dispatchers.IO

    // Note: This is a playground, we might not have full remote data sources here
    // For now just providing what's needed for the updated constructors,
    // though this file likely needs more work to be functional.

    return PriceTrackPlaygroundRepositories(
        productRepository = ProductRepositoryImpl(
            database = database,
            productDao = productDao,
            priceDao = priceDao,
            remoteDataSource = TODO("Provide mock or real remote data source"),
            ioDispatcher = ioDispatcher
        ),
        supermarketRepository = SupermarketRepositoryImpl(
            supermarketDao = supermarketDao,
            supermarketRemoteDataSource = TODO("Provide mock or real remote data source"),
            ioDispatcher = ioDispatcher
        ),
        priceRepository = PriceRepositoryImpl(
            priceDao = priceDao,
            supermarketDao = supermarketDao,
            ioDispatcher = ioDispatcher
        ),
    )
}

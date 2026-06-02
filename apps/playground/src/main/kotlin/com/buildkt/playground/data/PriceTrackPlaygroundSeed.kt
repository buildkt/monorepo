package com.buildkt.playground.data

import com.buildkt.pricetrack.domain.Product
import com.buildkt.pricetrack.domain.ProductPrice
import com.buildkt.pricetrack.domain.Supermarket
import com.buildkt.pricetrack.domain.repository.PriceRepository
import com.buildkt.pricetrack.domain.repository.ProductRepository
import com.buildkt.pricetrack.domain.repository.SupermarketRepository

suspend fun seedPriceTrackIfEmpty(
    productRepository: ProductRepository,
    supermarketRepository: SupermarketRepository,
    priceRepository: PriceRepository,
) {
    if (productRepository.getAll().isNotEmpty()) return

    val albertHeijn = supermarketRepository.create(
        Supermarket(
            id = "",
            name = "Albert Heijn",
            logoUri = "https://upload.wikimedia.org/wikipedia/commons/thumb/6/69/Albert_Heijn_Logo.svg/320px-Albert_Heijn_Logo.svg.png",
            mapsLink = "https://maps.google.com/?q=Albert+Heijn",
        ),
    )
    val jumbo = supermarketRepository.create(
        Supermarket(
            id = "",
            name = "Jumbo",
            logoUri = "https://upload.wikimedia.org/wikipedia/commons/thumb/1/1f/Jumbo_Logo.svg/320px-Jumbo_Logo.svg.png",
            mapsLink = "https://maps.google.com/?q=Jumbo+supermarket",
        ),
    )

    val milk = productRepository.create(
        Product(
            id = "",
            nameDutch = "Campina melk",
            nameLocal = "Leche Campina",
        ),
    )
    val bread = productRepository.create(
        Product(
            id = "",
            nameDutch = "Volkoren brood",
            nameLocal = null,
        ),
    )

    val now = System.currentTimeMillis()
    priceRepository.create(
        ProductPrice(
            id = "",
            productId = milk.id,
            supermarketId = albertHeijn.id,
            amountCents = 299,
            recordedAtMillis = now - 86_400_000,
        ),
    )
    priceRepository.create(
        ProductPrice(
            id = "",
            productId = milk.id,
            supermarketId = jumbo.id,
            amountCents = 275,
            recordedAtMillis = now,
        ),
    )
    priceRepository.create(
        ProductPrice(
            id = "",
            productId = bread.id,
            supermarketId = albertHeijn.id,
            amountCents = 189,
            recordedAtMillis = now,
        ),
    )
}

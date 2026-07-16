package com.buildkt.pricetrack.launcher

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.pricetrack.composition.PriceTrackRoute
import com.buildkt.pricetrack.composition.priceTrackFlowNavigation
import com.buildkt.pricetrack.domain.repository.PriceRepository
import com.buildkt.pricetrack.domain.repository.ProductRepository
import com.buildkt.pricetrack.domain.repository.SupermarketRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var productRepository: ProductRepository

    @Inject
    lateinit var supermarketRepository: SupermarketRepository

    @Inject
    lateinit var priceRepository: PriceRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            PriceTrackApp(
                productRepository = productRepository,
                supermarketRepository = supermarketRepository,
                priceRepository = priceRepository,
            )
        }
    }
}

@Composable
private fun PriceTrackApp(
    productRepository: ProductRepository,
    supermarketRepository: SupermarketRepository,
    priceRepository: PriceRepository,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()

    LaunchedEffect(Unit) {
        seedPriceTrackIfEmpty(
            productRepository = productRepository,
            supermarketRepository = supermarketRepository,
            priceRepository = priceRepository,
        )
    }

    ExtendedMaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            primary = Color(0xFF00C853),
            secondary = Color(0xff26A69A),
            tertiary = Color(0xFF2979FF),
        )
    ) {
        Surface(
            modifier = modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            NavHost(
                navController = navController,
                startDestination = PriceTrackRoute.navGraphRoute,
            ) {
                priceTrackFlowNavigation(
                    navController = navController,
                    productRepository = productRepository,
                    supermarketRepository = supermarketRepository,
                    priceRepository = priceRepository,
                )
            }
        }
    }
}

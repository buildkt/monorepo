package com.buildkt.playground

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.buildkt.electronics.app.ElectronicsRoute
import com.buildkt.electronics.app.electronicsNavigation
import com.buildkt.feature.address.ADDRESS_FLOW_ROUTE
import com.buildkt.feature.address.addressFlowNavigation
import com.buildkt.feature.card.presentation.CARD_APPLICATION_ROUTE
import com.buildkt.feature.card.presentation.cardApplicationFlowNavigation
import com.buildkt.feature.product.ProductRoutes
import com.buildkt.feature.product.productsFlowNavigation
import com.buildkt.feature.review.presentation.REVIEW_FLOW_ROUTE
import com.buildkt.feature.review.presentation.reviewFlowNavigation
import com.buildkt.feature.signup.AUTH_FLOW_ROUTE
import com.buildkt.feature.signup.authenticationFlowNavigation
import com.buildkt.feature.userinfo.USER_INFO_FLOW_ROUTE
import com.buildkt.feature.userinfo.userInfoFlowNavigation
import com.buildkt.flow.account.ACCOUNT_FLOW_ROUTE
import com.buildkt.flow.account.accountFlowNavigation
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.railguide.app.railGuideNavigation
import com.buildkt.playground.data.FakeAddressRepository
import com.buildkt.playground.data.FakeElectronicsFavoriteRepository
import com.buildkt.playground.data.FakeElectronicsOrderRepository
import com.buildkt.playground.data.FakeElectronicsProductRepository
import com.buildkt.playground.data.FakeElectronicsSettingsRepository
import com.buildkt.playground.data.FakeElectronicsUserRepository
import com.buildkt.playground.data.FakeProductRepository
import com.buildkt.playground.data.FakeSupermarketAddressRepository
import com.buildkt.playground.data.FakeSupermarketCartRepository
import com.buildkt.playground.data.FakeSupermarketOrderRepository
import com.buildkt.playground.data.FakeSupermarketPaymentMethodRepository
import com.buildkt.playground.data.FakeSupermarketProductRepository
import com.buildkt.playground.data.FakeSupermarketPromotionRepository
import com.buildkt.playground.data.FakeSupermarketUserRepository
import com.buildkt.playground.data.FakeUserInfoRepository
import com.buildkt.playground.presentation.SampleLauncherScreen
import com.buildkt.railguide.data.ArticleRepositoryImpl
import com.buildkt.railguide.data.cache.InMemoryArticleCache
import com.buildkt.railguide.data.remote.MockArticleRemoteDataSource
import com.buildkt.supermarket.app.supermarketNavigation

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExtendedMaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    PlaygroundNavigation()
                }
            }
        }
    }
}

private const val LAUNCHER_ROUTE = "launcher"

@Composable
private fun PlaygroundNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    val addressRepository = remember { FakeAddressRepository() }
    val productRepository = remember { FakeProductRepository() }
    val userInfoRepository = remember { FakeUserInfoRepository() }

    val electronicsProductRepository = remember { FakeElectronicsProductRepository() }
    val electronicsOrderRepository = remember { FakeElectronicsOrderRepository() }
    val electronicsUserRepository = remember { FakeElectronicsUserRepository() }
    val electronicsFavoriteRepository = remember { FakeElectronicsFavoriteRepository(electronicsProductRepository) }
    val electronicsSettingsRepository = remember { FakeElectronicsSettingsRepository() }

    val supermarketProductRepository = remember { FakeSupermarketProductRepository() }
    val supermarketCartRepository = remember { FakeSupermarketCartRepository() }
    val supermarketPromotionRepository = remember { FakeSupermarketPromotionRepository() }
    val supermarketOrderRepository = remember { FakeSupermarketOrderRepository() }
    val supermarketAddressRepository = remember { FakeSupermarketAddressRepository() }
    val supermarketPaymentMethodRepository = remember { FakeSupermarketPaymentMethodRepository() }
    val supermarketUserRepository = remember { FakeSupermarketUserRepository() }

    val articleRepository = remember {
        ArticleRepositoryImpl(
            remoteDataSource = MockArticleRemoteDataSource(
                errorProbability = 0.15f,
                simulateNetworkDelay = true,
            ),
            cache = InMemoryArticleCache(),
        )
    }

    NavHost(
        navController = navController,
        startDestination = LAUNCHER_ROUTE,
        modifier = modifier,
    ) {
        composable(LAUNCHER_ROUTE) {
            SampleLauncherScreen(
                onSampleSelected = { sample -> navController.navigate(route = sample.route) }
            )
        }

        accountFlowNavigation(
            navController = navController,
            route = ACCOUNT_FLOW_ROUTE,
            addressRepository = addressRepository,
            userInfoRepository = userInfoRepository,
        )

        addressFlowNavigation(
            navController = navController,
            route = ADDRESS_FLOW_ROUTE,
            addressRepository = addressRepository,
        )

        authenticationFlowNavigation(
            navController = navController,
            route = AUTH_FLOW_ROUTE,
        )

        cardApplicationFlowNavigation(
            navController = navController,
            route = CARD_APPLICATION_ROUTE,
        )

        productsFlowNavigation(
            navController = navController,
            route = ProductRoutes.route,
            productRepository = productRepository,
        )

        reviewFlowNavigation(
            navController = navController,
            route = REVIEW_FLOW_ROUTE,
        )

        userInfoFlowNavigation(
            navController = navController,
            route = USER_INFO_FLOW_ROUTE,
            addressRepository = addressRepository,
            userInfoRepository = userInfoRepository,
        )

        electronicsNavigation(
            navController = navController,
            productRepository = electronicsProductRepository,
            orderRepository = electronicsOrderRepository,
            userRepository = electronicsUserRepository,
            favoriteRepository = electronicsFavoriteRepository,
            settingsRepository = electronicsSettingsRepository,
        )

        railGuideNavigation(
            navController = navController,
            repository = articleRepository,
        )

        supermarketNavigation(
            navController = navController,
            productRepository = supermarketProductRepository,
            cartRepository = supermarketCartRepository,
            promotionRepository = supermarketPromotionRepository,
            orderRepository = supermarketOrderRepository,
            addressRepository = supermarketAddressRepository,
            paymentMethodRepository = supermarketPaymentMethodRepository,
            userRepository = supermarketUserRepository,
        )
    }
}

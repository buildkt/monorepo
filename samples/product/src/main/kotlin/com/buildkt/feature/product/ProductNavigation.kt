package com.buildkt.feature.product

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.buildkt.feature.product.data.ProductRepositoryImpl
import com.buildkt.feature.product.domain.repository.ProductRepository
import com.buildkt.feature.product.presentation.create.createProductPane
import com.buildkt.feature.product.presentation.detail.ProductDetailIntent
import com.buildkt.feature.product.presentation.detail.loadProduct
import com.buildkt.feature.product.presentation.detail.productDetailPane
import com.buildkt.feature.product.presentation.edit.editProductPane
import com.buildkt.feature.product.presentation.list.ProductListIntent
import com.buildkt.feature.product.presentation.list.loadProducts
import com.buildkt.feature.product.presentation.list.productListPane
import com.buildkt.mvi.android.LogMiddleware
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigationSideEffect
import com.buildkt.mvi.android.routeNavigationSideEffect
import com.buildkt.mvi.android.snackbarSideEffect
import kotlin.collections.plus
import com.buildkt.feature.product.presentation.edit.loadProduct as loadProductOnEdition

fun NavGraphBuilder.productsFlowNavigation(
    navController: NavController,
    productRepository: ProductRepository = ProductRepositoryImpl(),
) = navigation(
    route = ProductRoutes.route,
    startDestination = ListProducts.route,
) {
    createProductPane(navController, route = CreateProduct.route) {
        middlewares + LogMiddleware(tag = CreateProduct.route)

        sideEffects {
             backClicked = navigationSideEffect(event = NavigationEvent.PopBack)

            saveClicked = navigationSideEffect(event = NavigationEvent.PopBack)
        }
    }

    productDetailPane(navController, route = DetailProduct.route) {
        middlewares + LogMiddleware(tag = DetailProduct.route)

        sideEffects {
            backClicked = navigationSideEffect(event = NavigationEvent.PopBack)

            paneLaunched = loadProduct(repository = productRepository)

            deleteClicked = snackbarSideEffect(message = "Not implemented yet")

            editClicked =
                routeNavigationSideEffect { _, intent ->
                    intent as ProductDetailIntent.EditClicked
                    EditProduct(productId = intent.productId)
                }
        }
    }

    editProductPane(navController, route = EditProduct.route) {
        middlewares + LogMiddleware(tag = EditProduct.route)

        sideEffects {
            backClicked = navigationSideEffect(event = NavigationEvent.PopBack)

            paneLaunched = loadProductOnEdition(repository = productRepository)

            saveClicked = navigationSideEffect(event = NavigationEvent.PopBack)
        }
    }

    productListPane(navController, route = ListProducts.route) {
        middlewares + LogMiddleware(tag = ListProducts.route)

        sideEffects {
            paneLaunched = loadProducts(repository = productRepository)

            productClicked =
                routeNavigationSideEffect { _, intent ->
                    intent as ProductListIntent.ProductClicked
                    DetailProduct(productId = intent.productId)
                }

            addProductClicked = routeNavigationSideEffect { _, _ -> CreateProduct.route }
        }
    }
}

sealed interface ProductRoutes {
    val route: String

    companion object : ProductRoutes {
        override val route = "product"
    }
}

data object CreateProduct : ProductRoutes {
    override val route = "product/create"
}

data object EditProduct : ProductRoutes {
    override val route = "product/edit?productId={productId}"

    operator fun invoke(productId: Long) = route.replace(oldValue = "{productId}", newValue = productId.toString())
}

data object DetailProduct : ProductRoutes {
    override val route = "product?productId={productId}"

    operator fun invoke(productId: Long) = route.replace(oldValue = "{productId}", newValue = productId.toString())
}

data object ListProducts : ProductRoutes {
    override val route = "product/listing"
}

package com.buildkt.feature.product

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.buildkt.feature.product.domain.repository.ProductRepository
import com.buildkt.feature.product.presentation.create.createProductPane
import com.buildkt.feature.product.presentation.create.createProductReducer
import com.buildkt.feature.product.presentation.detail.ProductDetailIntent
import com.buildkt.feature.product.presentation.detail.loadProduct
import com.buildkt.feature.product.presentation.detail.productDetailPane
import com.buildkt.feature.product.presentation.detail.productDetailReducer
import com.buildkt.feature.product.presentation.edit.editProductPane
import com.buildkt.feature.product.presentation.edit.editProductReducer
import com.buildkt.feature.product.presentation.list.ProductListIntent
import com.buildkt.feature.product.presentation.list.loadProducts
import com.buildkt.feature.product.presentation.list.productListPane
import com.buildkt.feature.product.presentation.list.productListReducer
import com.buildkt.mvi.android.LogMiddleware
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigate
import com.buildkt.mvi.android.routeTo
import com.buildkt.mvi.android.showSnackbar
import kotlin.collections.plus
import com.buildkt.feature.product.presentation.edit.loadProduct as loadProductOnEdition

fun NavGraphBuilder.productsFlowNavigation(
    navController: NavController,
    route: String,
    productRepository: ProductRepository,
) = navigation(
    route = route,
    startDestination = ListProducts.route,
) {
    createProductPane(navController, route = CreateProduct.route) {
        middlewares + LogMiddleware(tag = CreateProduct.route)

        reducer = createProductReducer

        sideEffects {
            backClicked = navigate(event = NavigationEvent.PopBack)

            saveClicked = navigate(event = NavigationEvent.PopBack)
        }
    }

    productDetailPane(navController, route = DetailProduct.route) {
        middlewares + LogMiddleware(tag = DetailProduct.route)

        reducer = productDetailReducer

        sideEffects {
            backClicked = navigate(event = NavigationEvent.PopBack)

            paneLaunched = loadProduct(repository = productRepository)

            deleteClicked = showSnackbar(message = "Not implemented yet")

            editClicked =
                routeTo { _, intent ->
                    intent as ProductDetailIntent.EditClicked
                    EditProduct(productId = intent.productId)
                }
        }
    }

    editProductPane(navController, route = EditProduct.route) {
        middlewares + LogMiddleware(tag = EditProduct.route)

        reducer = editProductReducer

        sideEffects {
            backClicked = navigate(event = NavigationEvent.PopBack)

            paneLaunched = loadProductOnEdition(repository = productRepository)

            saveClicked = navigate(event = NavigationEvent.PopBack)
        }
    }

    productListPane(navController, route = ListProducts.route) {
        middlewares + LogMiddleware(tag = ListProducts.route)

        reducer = productListReducer

        sideEffects {
            paneLaunched = loadProducts(repository = productRepository)

            productClicked =
                routeTo { _, intent ->
                    intent as ProductListIntent.ProductClicked
                    DetailProduct(productId = intent.productId)
                }

            addProductClicked = routeTo { _, _ -> CreateProduct.route }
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

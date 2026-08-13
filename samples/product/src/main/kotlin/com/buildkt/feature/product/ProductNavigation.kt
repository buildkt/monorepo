package com.buildkt.feature.product

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.buildkt.feature.product.domain.repository.ProductRepository
import com.buildkt.feature.product.presentation.create.createProductPane
import com.buildkt.feature.product.presentation.create.createProductReducer
import com.buildkt.feature.product.presentation.detail.ProductDetailIntent
import com.buildkt.feature.product.presentation.detail.ProductDetailIntent.EditClicked
import com.buildkt.feature.product.presentation.detail.ProductDetailUiState
import com.buildkt.feature.product.presentation.detail.loadProduct
import com.buildkt.feature.product.presentation.detail.productDetailPane
import com.buildkt.feature.product.presentation.detail.productDetailReducer
import com.buildkt.feature.product.presentation.edit.editProductPane
import com.buildkt.feature.product.presentation.edit.editProductReducer
import com.buildkt.feature.product.presentation.edit.loadProduct as loadProductOnEdition
import com.buildkt.feature.product.presentation.list.ProductListIntent
import com.buildkt.feature.product.presentation.list.loadProducts
import com.buildkt.feature.product.presentation.list.productListPane
import com.buildkt.feature.product.presentation.list.productListReducer
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigateToEvent
import com.buildkt.mvi.android.navigateToRoute
import com.buildkt.mvi.SideEffectResult
import com.buildkt.mvi.SideEffect

fun NavGraphBuilder.productsFlowNavigation(
    navController: NavController,
    route: String,
    productRepository: ProductRepository,
) = navigation(
    route = route,
    startDestination = ListProducts.route,
) {
    createProductPane(navController, route = CreateProduct.route) {
        reducer = createProductReducer

        sideEffects {
            backClicked = navigateToEvent(event = NavigationEvent.PopBack)

            saveClicked = navigateToEvent(event = NavigationEvent.PopBack)
        }
    }

    productDetailPane(navController, route = DetailProduct.route) {
        reducer = productDetailReducer

        sideEffects {
            backClicked = navigateToEvent(event = NavigationEvent.PopBack)

            paneLaunched = loadProduct(repository = productRepository)

            deleteClicked = SideEffect { _, _ -> SideEffectResult.NewIntent(ProductDetailIntent.ShowMessage(message = "Not implemented yet")) }

            editClicked =
                navigateToRoute<ProductDetailUiState, ProductDetailIntent, EditClicked> { _, intent ->
                    EditProduct(productId = intent.productId)
                }
        }
    }

    editProductPane(navController, route = EditProduct.route) {
        reducer = editProductReducer

        sideEffects {
            backClicked = navigateToEvent(event = NavigationEvent.PopBack)

            paneLaunched = loadProductOnEdition(repository = productRepository)

            saveClicked = navigateToEvent(event = NavigationEvent.PopBack)
        }
    }

    productListPane(navController, route = ListProducts.route) {
        reducer = productListReducer

        sideEffects {
            paneLaunched = loadProducts(repository = productRepository)

            productClicked =
                navigateToRoute { _, intent ->
                    intent as ProductListIntent.ProductClicked
                    DetailProduct(productId = intent.productId)
                }

            addProductClicked = navigateToRoute { _, _ -> CreateProduct.route }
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

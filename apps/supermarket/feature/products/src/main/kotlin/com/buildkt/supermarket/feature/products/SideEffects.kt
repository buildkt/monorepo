package com.buildkt.supermarket.feature.products

import com.buildkt.mvi.android.UiEvent
import com.buildkt.mvi.sideEffect
import com.buildkt.supermarket.domain.ProductCategory
import com.buildkt.supermarket.domain.repository.CartRepository
import com.buildkt.supermarket.domain.repository.ProductRepository

fun loadProducts(repository: ProductRepository) =
    sideEffect<ProductsUiState, ProductsIntent> { state, _ ->
        try {
            val products = when {
                state.searchQuery.isNotBlank() -> repository.search(state.searchQuery)
                state.selectedCategory != null -> repository.getByCategory(state.selectedCategory)
                else -> repository.getAll()
            }

            val categories = ProductCategory.entries.map { category ->
                CategoryChip(
                    category = category,
                    displayName = category.displayName,
                    isSelected = category == state.selectedCategory,
                )
            }

            ProductsIntent.LoadResult.Success(
                products = products.map { ProductListItem.from(it) },
                categories = categories,
            )
        } catch (e: Exception) {
            ProductsIntent.LoadResult.Failure(
                message = e.message ?: "Failed to load products"
            )
        }
    }

fun loadProductDetail(repository: ProductRepository) =
    sideEffect<ProductsUiState, ProductsIntent> { _, intent ->
        if (intent !is ProductsIntent.ProductClicked) return@sideEffect null
        try {
            val product = repository.getById(intent.productId)
            if (product != null) {
                ProductsIntent.ProductDetailResult.Success(ProductDetail.from(product))
            } else {
                ProductsIntent.ProductDetailResult.Failure("Product not found")
            }
        } catch (e: Exception) {
            ProductsIntent.ProductDetailResult.Failure(
                message = e.message ?: "Failed to load product"
            )
        }
    }

fun addToCart(cartRepository: CartRepository) =
    sideEffect<ProductsUiState, ProductsIntent> { state, _ ->
        val product = state.selectedProduct?.product ?: return@sideEffect null
        try {
            cartRepository.addItem(product, state.addToCartQuantity)
            ProductsIntent.AddToCartResult.Success
        } catch (e: Exception) {
            ProductsIntent.AddToCartResult.Failure(
                message = e.message ?: "Failed to add to cart"
            )
        }
    }

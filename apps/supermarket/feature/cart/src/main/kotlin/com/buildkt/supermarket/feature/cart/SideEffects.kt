package com.buildkt.supermarket.feature.cart

import com.buildkt.mvi.sideEffect
import com.buildkt.supermarket.domain.repository.CartRepository
import kotlinx.coroutines.flow.first

private const val TAX_RATE = 0.08

fun observeCart(repository: CartRepository) =
    sideEffect<CartUiState, CartIntent> { _, _ ->
        try {
            val items = repository.getCartItems().first()
            val subtotalValue = items.sumOf { it.subtotal }
            val taxValue = subtotalValue * TAX_RATE
            val totalValue = subtotalValue + taxValue

            CartIntent.CartUpdated(
                items = items.map { CartItemUiModel.from(it) },
                subtotal = "$${String.format("%.2f", subtotalValue)}",
                tax = "$${String.format("%.2f", taxValue)}",
                total = "$${String.format("%.2f", totalValue)}",
            )
        } catch (e: Exception) {
            CartIntent.Error(e.message ?: "Failed to load cart")
        }
    }

fun increaseQuantity(repository: CartRepository) =
    sideEffect<CartUiState, CartIntent> { state, intent ->
        if (intent !is CartIntent.QuantityIncreased) return@sideEffect null
        val item = state.items.find { it.id == intent.itemId } ?: return@sideEffect null
        try {
            repository.updateItemQuantity(item.id, item.quantity + 1)
            null
        } catch (e: Exception) {
            CartIntent.Error(e.message ?: "Failed to update quantity")
        }
    }

fun decreaseQuantity(repository: CartRepository) =
    sideEffect<CartUiState, CartIntent> { state, intent ->
        if (intent !is CartIntent.QuantityDecreased) return@sideEffect null
        val item = state.items.find { it.id == intent.itemId } ?: return@sideEffect null
        try {
            if (item.quantity > 1) {
                repository.updateItemQuantity(item.id, item.quantity - 1)
            } else {
                repository.removeItem(item.id)
            }
            null
        } catch (e: Exception) {
            CartIntent.Error(e.message ?: "Failed to update quantity")
        }
    }

fun removeItem(repository: CartRepository) =
    sideEffect<CartUiState, CartIntent> { _, intent ->
        if (intent !is CartIntent.RemoveItemClicked) return@sideEffect null
        try {
            repository.removeItem(intent.itemId)
            null
        } catch (e: Exception) {
            CartIntent.Error(e.message ?: "Failed to remove item")
        }
    }

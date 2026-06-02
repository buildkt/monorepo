package com.buildkt.pricetrack.feature.editproduct

import com.buildkt.pricetrack.domain.Product
import com.buildkt.pricetrack.domain.repository.ProductRepository
import com.buildkt.mvi.sideEffect

val validateProductNames =
    sideEffect<EditProductUiState, EditProductIntent> { state, _ ->
        val error = when {
            state.nameLocal.isBlank() && state.nameDutch.isBlank() ->
                "Enter at least a local (Spanish) or Dutch name."
            else -> null
        }
        EditProductIntent.NameValidationError(error = error)
    }

fun loadProduct(repository: ProductRepository) =
    sideEffect<EditProductUiState, EditProductIntent> { _, intent ->
        intent as EditProductIntent.PaneLaunched
        val productId = intent.productId ?: return@sideEffect null
        val product = repository.getById(productId)
            ?: return@sideEffect EditProductIntent.LoadProductResult.Failure("Product not found.")
        EditProductIntent.LoadProductResult.Success(
            nameLocal = product.nameLocal.orEmpty(),
            nameDutch = product.nameDutch.orEmpty(),
        )
    }

fun saveProduct(repository: ProductRepository) =
    sideEffect<EditProductUiState, EditProductIntent> { state, _ ->
        if (state.nameLocal.isBlank() && state.nameDutch.isBlank()) {
            return@sideEffect EditProductIntent.NameValidationError(
                error = "Enter at least a local (Spanish) or Dutch name.",
            )
        }
        if (!state.isFormValid) {
            return@sideEffect EditProductIntent.SaveResult.Failure("Fix the form errors first.")
        }
        try {
            val local = state.nameLocal.trim().ifBlank { null }
            val dutch = state.nameDutch.trim().ifBlank { null }
            val productId = state.editingProductId
            if (productId == null) {
                repository.create(
                    Product(id = "", nameLocal = local, nameDutch = dutch),
                )
            } else {
                repository.update(
                    Product(id = productId, nameLocal = local, nameDutch = dutch),
                )
            }
            EditProductIntent.SaveResult.Success
        } catch (e: Exception) {
            EditProductIntent.SaveResult.Failure(e.message.orEmpty())
        }
    }

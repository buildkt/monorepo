package com.buildkt.pricetrack.feature.editproduct

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.sideEffect
import com.buildkt.pricetrack.domain.Product
import com.buildkt.pricetrack.domain.repository.ProductRepository
import javax.inject.Inject

@MviSideEffects(uiState = EditProductUiState::class)
class EditProductSideEffectsImpl @Inject constructor(
    private val productRepository: ProductRepository,
) : EditProductSideEffectMap() {

    override val paneLaunched = loadProduct(productRepository)

    override val nameLocalChanged = validateProductNames

    override val nameDutchChanged = validateProductNames

    override val saveClicked = saveProduct(productRepository)
}

private fun loadProduct(repository: ProductRepository) = sideEffect<EditProductUiState, EditProductIntent> { _, intent ->
    intent as EditProductIntent.PaneLaunched
    val productId = intent.productId ?: return@sideEffect null
    val product = repository
        .getById(productId)
        ?: return@sideEffect EditProductIntent.LoadProductResult.Failure("Product not found.")

    EditProductIntent.LoadProductResult.Success(
        name = product.name,
        helperText = product.helperText.orEmpty()
    )
}

private fun saveProduct(repository: ProductRepository) = sideEffect<EditProductUiState, EditProductIntent> { state, _ ->
    if (state.nameLocal.isBlank() && state.nameDutch.isBlank()) {
        return@sideEffect EditProductIntent.NameValidationError(
            error = "Enter at least a local (Spanish) or Dutch name."
        )
    }

    if (!state.isFormValid) {
        return@sideEffect EditProductIntent.SaveResult.Failure("Fix the form errors first.")
    }

    try {
        val local = state.nameLocal.trim().ifBlank { null }
        val dutch = state.nameDutch.trim().ifBlank { "" }
        val productId = state.editingProductId
        if (productId == null) {
            repository.create(Product(id = "", helperText = local, name = dutch),)
        } else {
            repository.update(Product(id = productId, helperText = local, name = dutch))
        }

        EditProductIntent.SaveResult.Success
    } catch (e: Exception) {
        EditProductIntent.SaveResult.Failure(e.message.orEmpty())
    }
}


private val validateProductNames = sideEffect<EditProductUiState, EditProductIntent> { state, _ ->
    val error = when {
        state.nameLocal.isBlank() && state.nameDutch.isBlank() ->
            "Enter at least a local (Spanish) or Dutch name."
        else -> null
    }
    EditProductIntent.NameValidationError(error = error)
}

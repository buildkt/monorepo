package com.buildkt.pricetrack.feature.productform

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.sideEffect
import com.buildkt.pricetrack.domain.Product
import com.buildkt.pricetrack.domain.repository.ProductRepository
import javax.inject.Inject

@MviSideEffects(uiState = ProductFormUiState::class)
class ProductFormSideEffectsImpl @Inject constructor(private val productRepository: ProductRepository,) :
    ProductFormSideEffectMap() {

    override val helperTextChanged = validateProductNames

    override val loadProduct = loadProduct(productRepository)

    override val nameChanged = validateProductNames

    override val saveChanges = saveProduct(productRepository)
}

private fun loadProduct(repository: ProductRepository) = sideEffect<ProductFormUiState, ProductFormIntent> {
        _,
        intent
    ->
    intent as ProductFormIntent.LoadProduct
    val productId = intent.productId ?: return@sideEffect null
    try {
        val product = repository
            .getById(productId)
            ?: return@sideEffect ProductFormIntent.LoadProductResult.ProductNotFoundError

        ProductFormIntent.LoadProductResult.Success(
            name = product.name,
            helperText = product.helperText.orEmpty()
        )
    } catch (e: Exception) {
        ProductFormIntent.LoadProductResult.Failure(error = e)
    }
}

private fun saveProduct(repository: ProductRepository) = sideEffect<ProductFormUiState, ProductFormIntent> { state, _ ->
    if (state.helperText.isBlank() && state.name.isBlank()) {
        return@sideEffect ProductFormIntent.NameChangeValidationError(
            error = "Enter at least a local (Spanish) or Dutch name."
        )
    }

    if (!state.isFormValid) {
        return@sideEffect ProductFormIntent.SaveChangesResult.FieldsValidationError
    }

    try {
        val local = state.helperText.trim().ifBlank { null }
        val dutch = state.name.trim().ifBlank { "" }
        val productId = state.editingProductId
        if (productId == null) {
            repository.create(helperText = local, name = dutch)
        } else {
            repository.update(Product(id = productId, helperText = local, name = dutch))
        }

        ProductFormIntent.SaveChangesResult.Success
    } catch (e: Exception) {
        ProductFormIntent.SaveChangesResult.Failure(error = e)
    }
}

private val validateProductNames = sideEffect<ProductFormUiState, ProductFormIntent> { state, _ ->
    val error = when {
        state.helperText.isBlank() && state.name.isBlank() ->
            "Enter at least a local (Spanish) or Dutch name."
        else -> null
    }
    ProductFormIntent.NameChangeValidationError(error = error)
}

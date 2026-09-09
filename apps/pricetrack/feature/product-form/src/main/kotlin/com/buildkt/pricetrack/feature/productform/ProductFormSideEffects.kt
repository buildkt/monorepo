package com.buildkt.pricetrack.feature.productform

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.sideEffect
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.AppErrorException
import com.buildkt.pricetrack.domain.Product
import com.buildkt.pricetrack.domain.repository.ProductRepository
import javax.inject.Inject
import kotlinx.coroutines.CancellationException

@MviSideEffects(uiState = ProductFormUiState::class)
class ProductFormSideEffectsImpl @Inject constructor(private val productRepository: ProductRepository,) :
    ProductFormSideEffectMap() {

    override val helperTextChanged = validateProductNames

    override val barcodeScanned = lookupBarcode(productRepository)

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
            .getProductById(productId)
            ?: return@sideEffect ProductFormIntent.LoadProductResult.ProductNotFoundError

        ProductFormIntent.LoadProductResult.Success(
            name = product.name,
            helperText = product.helperText.orEmpty(),
            barcode = product.barcode,
            brand = product.brand,
            imageUrl = product.imageUrl
        )
    } catch (e: AppErrorException) {
        ProductFormIntent.LoadProductResult.Failure(error = e.error)
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        ProductFormIntent.LoadProductResult.Failure(error = AppError.Unknown(e))
    }
}

private fun lookupBarcode(repository: ProductRepository) = sideEffect<ProductFormUiState, ProductFormIntent> {
        _,
        intent
    ->
    intent as ProductFormIntent.BarcodeScanned
    try {
        val info = repository.getProductInfoByBarcode(intent.value)
        if (info != null) {
            ProductFormIntent.BarcodeLookupResult.Success(
                barcode = info.barcode,
                name = info.name,
                brand = info.brand,
                imageUrl = info.imageUrl
            )
        } else {
            ProductFormIntent.BarcodeLookupResult.Failure
        }
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        ProductFormIntent.BarcodeLookupResult.Failure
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
        val brand = state.brand.trim().ifBlank { null }
        val barcode = state.barcode
        val imageUrl = state.imageUrl
        val imageBytes = state.selectedImageBytes
        val contentType = state.selectedImageContentType
        val productId = state.editingProductId

        if (productId == null) {
            repository.create(
                helperText = local,
                name = dutch,
                barcode = barcode,
                brand = brand,
                imageBytes = imageBytes,
                contentType = contentType
            )
        } else {
            repository.update(
                product = Product(
                    id = productId,
                    helperText = local,
                    name = dutch,
                    barcode = barcode,
                    brand = brand,
                    imageUrl = imageUrl
                ),
                imageBytes = imageBytes,
                contentType = contentType
            )
        }

        ProductFormIntent.SaveChangesResult.Success
    } catch (e: AppErrorException) {
        ProductFormIntent.SaveChangesResult.Failure(error = e.error)
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        ProductFormIntent.SaveChangesResult.Failure(error = AppError.Unknown(e))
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

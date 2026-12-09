package com.buildkt.pricetrack.feature.productform

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.buildkt.coroutines.IoDispatcher
import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.sideEffect
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.AppErrorException
import com.buildkt.pricetrack.domain.Product
import com.buildkt.pricetrack.domain.repository.ProductRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

@MviSideEffects(uiState = ProductFormUiState::class)
class ProductFormSideEffectsImpl @Inject constructor(
    private val productRepository: ProductRepository,
    @ApplicationContext private val context: Context,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : ProductFormSideEffectMap() {

    override val helperTextChanged = validateProductNames

    override val barcodeScanned = lookupBarcode(productRepository)

    override val loadProduct = loadProduct(productRepository)

    override val nameChanged = validateProductNames

    override val saveChanges = saveProduct(productRepository)

    override val imageUriPicked = processImageUri(context, ioDispatcher)

    override val takePhotoClicked = prepareCameraCapture(context, ioDispatcher)
}

/** Creates the file the camera writes to, under the `images/` cache path the app's FileProvider shares. */
private fun prepareCameraCapture(
    context: Context,
    ioDispatcher: CoroutineDispatcher,
) = sideEffect<ProductFormUiState, ProductFormIntent> { _, _ ->
    try {
        val file = withContext(ioDispatcher) {
            val directory = File(context.cacheDir, "images").apply { mkdirs() }
            File.createTempFile("product_${System.currentTimeMillis()}", ".jpg", directory)
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        ProductFormIntent.CameraCaptureReady(uriString = uri.toString())
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        null
    }
}

private fun processImageUri(
    context: Context,
    ioDispatcher: CoroutineDispatcher,
) = sideEffect<ProductFormUiState, ProductFormIntent.ImageUriPicked, ProductFormIntent> { _, intent ->
    try {
        val uri = Uri.parse(intent.uriString)
        val bytes = withContext(ioDispatcher) {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        }
        val contentType = context.contentResolver.getType(uri) ?: "image/jpeg"
        if (bytes != null) {
            ProductFormIntent.ImageSelected(bytes = bytes, contentType = contentType)
        } else {
            null
        }
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        null
    }
}

private fun loadProduct(repository: ProductRepository) =
    sideEffect<ProductFormUiState, ProductFormIntent.LoadProduct, ProductFormIntent> { _, intent ->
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

private fun lookupBarcode(repository: ProductRepository) =
    sideEffect<ProductFormUiState, ProductFormIntent.BarcodeScanned, ProductFormIntent> { _, intent ->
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
            error = NameValidationErrorType.NAME_OR_HELPER_TEXT_REQUIRED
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
            NameValidationErrorType.NAME_OR_HELPER_TEXT_REQUIRED
        else -> null
    }
    ProductFormIntent.NameChangeValidationError(error = error)
}

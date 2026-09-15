package com.buildkt.pricetrack.feature.productform

import android.Manifest.permission.CAMERA
import android.content.pm.PackageManager.PERMISSION_GRANTED
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil3.compose.AsyncImage
import com.buildkt.barcode.BarcodeScannerPane
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ButtonStyle
import com.buildkt.material3.components.Icon
import com.buildkt.material3.components.IconButton
import com.buildkt.material3.components.ListItem
import com.buildkt.material3.components.ModalBottomSheet
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextField
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.NavArgument
import com.buildkt.pricetrack.domain.AppError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@MviScreen(
    uiState = ProductFormUiState::class,
    intent = ProductFormIntent::class,
)
@Composable
fun ProductFormPane(
    state: ProductFormUiState,
    onIntent: (ProductFormIntent) -> Unit,
    modifier: Modifier = Modifier,
    @NavArgument productId: String? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    LaunchedEffect(key1 = productId) { onIntent(ProductFormIntent.LoadProduct(productId = productId)) }

    var capturedImageUri by rememberSaveable { mutableStateOf<android.net.Uri?>(null) }
    var showImageSourcePicker by remember { mutableStateOf(false) }

    val handleImageSelection: (android.net.Uri) -> Unit = { uri ->
        onIntent(ProductFormIntent.ImageChanged(value = uri.toString()))
        onIntent(ProductFormIntent.ImageProcessingStarted)
        scope.launch {
            val bytes = withContext(Dispatchers.IO) {
                context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            }
            val contentType = context.contentResolver.getType(uri) ?: "image/jpeg"
            if (bytes != null) {
                onIntent(ProductFormIntent.ImageSelected(bytes = bytes, contentType = contentType))
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                handleImageSelection(uri)
            }
        }
    )

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
        onResult = { success ->
            if (success) {
                capturedImageUri?.let { uri ->
                    handleImageSelection(uri)
                }
            }
        }
    )

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                onIntent(ProductFormIntent.ScanBarcodeClicked)
            }
        }
    )

    if (showImageSourcePicker) {
        ModalBottomSheet(
            onDismissRequest = { showImageSourcePicker = false },
            sheetState = rememberModalBottomSheetState()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = MaterialTheme.spacers.extraLarge)
            ) {
                ListItem(
                    firstLine = stringResource(id = R.string.pricetrack_product_form_image_pick_gallery),
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = null
                        )
                    },
                    onClick = {
                        showImageSourcePicker = false
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                )
                ListItem(
                    firstLine = stringResource(id = R.string.pricetrack_product_form_image_take_photo),
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null
                        )
                    },
                    onClick = {
                        showImageSourcePicker = false
                        val directory = java.io.File(context.cacheDir, "images")
                        directory.mkdirs()
                        val file = java.io.File.createTempFile(
                            "product_${System.currentTimeMillis()}",
                            ".jpg",
                            directory
                        )
                        val uri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            file
                        )
                        capturedImageUri = uri
                        cameraLauncher.launch(uri)
                    }
                )
            }
        }
    }

    ScreenScaffold(
        modifier = modifier,
        title = if (state.isEditMode) {
            stringResource(id = R.string.pricetrack_product_form_edit_screen_title)
        } else {
            stringResource(id = R.string.pricetrack_product_form_add_screen_title)
        },
        isLoading = state.isLoading,
        onBackClicked = { onIntent(ProductFormIntent.NavigateBack) },
        bottomBar = {
            Button(
                onClick = { onIntent(ProductFormIntent.SaveChanges) },
                enabled = state.isFormValid && !state.isLoading && !state.isImageLoading,
                text = if (state.isEditMode) {
                    stringResource(id = R.string.pricetrack_product_form_save_button_label)
                } else {
                    stringResource(id = R.string.pricetrack_product_form_add_button_label)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MaterialTheme.spacers.medium),
            )
        },
        content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(state = rememberScrollState()),
            ) {
                TextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = state.name,
                    onValueChange = { onIntent(ProductFormIntent.NameChanged(value = it)) },
                    label = stringResource(id = R.string.pricetrack_product_form_name_field_label),
                    supportingText = stringResource(id = R.string.pricetrack_product_form_name_field_supporting_text),
                    errorText = state.nameError,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null
                        )
                    },
                )
                TextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = state.barcode.orEmpty(),
                    onValueChange = { onIntent(ProductFormIntent.BarcodeChanged(value = it)) },
                    label = stringResource(id = R.string.pricetrack_product_form_barcode_field_label),
                    supportingText = stringResource(
                        id = R.string.pricetrack_product_form_barcode_field_supporting_text
                    ),
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                if (ContextCompat.checkSelfPermission(context, CAMERA) == PERMISSION_GRANTED) {
                                    onIntent(ProductFormIntent.ScanBarcodeClicked)
                                } else {
                                    permissionLauncher.launch(CAMERA)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = stringResource(
                                    id = R.string.pricetrack_product_form_scan_barcode_label
                                )
                            )
                        }
                    },
                )
                TextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = state.brand,
                    onValueChange = { onIntent(ProductFormIntent.BrandChanged(value = it)) },
                    label = stringResource(id = R.string.pricetrack_product_form_brand_field_label),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Factory,
                            contentDescription = null
                        )
                    },
                )
                TextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = state.helperText,
                    onValueChange = { onIntent(ProductFormIntent.HelperTextChanged(value = it)) },
                    label = stringResource(id = R.string.pricetrack_product_form_helper_text_field_label),
                    supportingText = stringResource(
                        id = R.string.pricetrack_product_form_helper_text_field_supporting_text
                    ),
                    errorText = state.nameError,
                )

                Text(
                    text = stringResource(id = R.string.pricetrack_product_form_image_label),
                    style = TextStyle.BodySubtle,
                    modifier = Modifier.padding(horizontal = MaterialTheme.spacers.medium)
                )

                if (state.imageUrl != null) {
                    AsyncImage(
                        model = state.imageUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .size(240.dp)
                            .clip(shape = MaterialTheme.shapes.large),
                        contentScale = ContentScale.Crop
                    )
                }

                Button(
                    text = stringResource(id = R.string.pricetrack_product_form_add_image_button_label),
                    onClick = { showImageSourcePicker = true },
                    style = ButtonStyle.Outlined,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = MaterialTheme.spacers.medium)
                )

                state.nameError?.let { error ->
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                if (state.isProductFound == false) {
                    Text(
                        text = stringResource(id = R.string.pricetrack_product_form_error_not_found),
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                if (state.error != null) {
                    Text(
                        text = state.error.asString(),
                        color = MaterialTheme.colorScheme.error,
                    )
                } else if (state.isProductSaved == false) {
                    Text(
                        text = stringResource(id = R.string.pricetrack_product_form_error_cannot_save),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
    )

    if (state.isScanning) {
        BarcodeScannerPane(
            onBarcodeDetected = { onIntent(ProductFormIntent.BarcodeScanned(value = it)) },
            onDismiss = { onIntent(ProductFormIntent.ScanningDismissed) }
        )
    }
}

/**
 * Resolves [AppError] into a user-friendly string for the Product Form screen.
 */
@Composable
private fun AppError.asString(): String = when (this) {
    is AppError.Data.Network -> when (type) {
        AppError.Data.NetworkType.NO_INTERNET -> stringResource(R.string.pricetrack_product_form_error_no_internet)
        AppError.Data.NetworkType.FORBIDDEN -> stringResource(R.string.pricetrack_product_form_error_forbidden)
        AppError.Data.NetworkType.BAD_REQUEST -> stringResource(R.string.pricetrack_product_form_error_bad_request)
        AppError.Data.NetworkType.SERVER_ERROR,
        AppError.Data.NetworkType.SERVICE_UNAVAILABLE -> stringResource(
            R.string.pricetrack_product_form_error_server
        )
        else -> stringResource(R.string.pricetrack_product_form_error_unknown)
    }
    is AppError.Data.Local -> stringResource(R.string.pricetrack_product_form_error_unknown)
    is AppError.Auth -> stringResource(R.string.pricetrack_product_form_error_unknown)
    is AppError.Unknown -> stringResource(R.string.pricetrack_product_form_error_unknown)
    is AppError.ValidationError -> stringResource(R.string.pricetrack_product_form_error_unknown)
}

@PreviewLightDark
@Composable
private fun ProductFormPanePreview(
    @PreviewParameter(ProductFormUiStateProvider::class) state: ProductFormUiState,
) {
    ExtendedMaterialTheme { ProductFormPane(state = state, onIntent = {}) }
}

private class ProductFormUiStateProvider : PreviewParameterProvider<ProductFormUiState> {
    override val values: Sequence<ProductFormUiState> = sequenceOf(
        ProductFormUiState(
            isEditMode = false,
        ),
        ProductFormUiState(
            name = "Appel",
            helperText = "Apple",
            isEditMode = false,
        ),
        ProductFormUiState(
            name = "Appel",
            helperText = "Apple",
            nameError = "This product already exists",
            isEditMode = false,
        ),
        ProductFormUiState(
            isEditMode = true,
            name = "Appel",
            helperText = "Apple",
        ),
        ProductFormUiState(
            isLoading = true,
        ),
    )
}

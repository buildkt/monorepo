package com.buildkt.pricetrack.feature.editprice

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.sideEffect
import com.buildkt.pricetrack.domain.ProductPrice
import com.buildkt.pricetrack.domain.repository.PriceRepository
import com.buildkt.pricetrack.domain.repository.SupermarketRepository
import java.text.DateFormat
import java.util.Date
import javax.inject.Inject

@MviSideEffects(uiState = EditPriceUiState::class)
class EditPriceSideEffectsImpl @Inject constructor(
    private val supermarketRepository: SupermarketRepository,
    private val priceRepository: PriceRepository,
) : EditPriceSideEffectMap() {

    override val paneLaunched = loadPriceForm(supermarketRepository, priceRepository)

    override val amountChanged = validatePriceAmount

    override val supermarketSelected = validatePriceSupermarket

    override val saveClicked = savePrice(priceRepository)

    override val deleteClicked = deletePrice(priceRepository)

    override val saveResultSuccess = sideEffect<EditPriceUiState, EditPriceIntent> { _, _ -> EditPriceIntent.BackClicked }

    override val deleteResultSuccess = sideEffect<EditPriceUiState, EditPriceIntent> { _, _ -> EditPriceIntent.BackClicked }
}

fun parseEurosToCents(input: String): Long? {
    val normalized = input.trim().replace(',', '.')
    val value = normalized.toDoubleOrNull() ?: return null
    if (value < 0) return null
    return (value * 100).toLong()
}

val validatePriceAmount =
    sideEffect<EditPriceUiState, EditPriceIntent> { state, _ ->
        val error = when {
            state.amountInput.isBlank() -> "Enter a price."
            parseEurosToCents(state.amountInput) == null -> "Enter a valid amount (e.g. 3 or 3.50)."
            else -> null
        }
        EditPriceIntent.AmountValidationError(error)
    }

val validatePriceSupermarket =
    sideEffect<EditPriceUiState, EditPriceIntent> { state, _ ->
        val error = if (state.selectedSupermarketId.isNullOrBlank()) {
            "Select a supermarket."
        } else {
            null
        }
        EditPriceIntent.SupermarketValidationError(error)
    }

fun loadPriceForm(
    supermarketRepository: SupermarketRepository,
    priceRepository: PriceRepository,
) = sideEffect<EditPriceUiState, EditPriceIntent> { _, intent ->
    intent as EditPriceIntent.PaneLaunched
    try {
        val supermarkets = supermarketRepository.getAll()
        if (supermarkets.isEmpty()) {
            return@sideEffect EditPriceIntent.LoadPriceFormResult.Failure(
                "Add a supermarket first before recording prices.",
            )
        }
        val options = supermarkets.map { it.toOption() }
        val priceId = intent.priceId
        if (priceId == null) {
            return@sideEffect EditPriceIntent.LoadPriceFormResult.Success(
                supermarkets = options,
                selectedSupermarketId = options.firstOrNull()?.id,
                amountInput = "",
                recordedAtLabel = null,
                isEditMode = false,
            )
        }
        val price = priceRepository.getById(priceId)
            ?: return@sideEffect EditPriceIntent.LoadPriceFormResult.Failure("Price not found.")
        val dateFormat = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
        EditPriceIntent.LoadPriceFormResult.Success(
            supermarkets = options,
            selectedSupermarketId = price.supermarketId,
            amountInput = formatEuros(price.amountCents).removePrefix("€"),
            recordedAtLabel = dateFormat.format(Date(price.recordedAtMillis)),
            isEditMode = true,
        )
    } catch (e: Exception) {
        EditPriceIntent.LoadPriceFormResult.Failure(e.message.orEmpty())
    }
}

fun savePrice(priceRepository: PriceRepository) =
    sideEffect<EditPriceUiState, EditPriceIntent> { state, _ ->
        if (!state.isFormValid) {
            return@sideEffect EditPriceIntent.SaveResult.Failure("Fix the form errors first.")
        }
        val cents = parseEurosToCents(state.amountInput)
            ?: return@sideEffect EditPriceIntent.SaveResult.Failure("Invalid price amount.")
        val supermarketId = state.selectedSupermarketId
            ?: return@sideEffect EditPriceIntent.SaveResult.Failure("Select a supermarket.")
        val productId = state.productId
        if (productId.isBlank()) {
            return@sideEffect EditPriceIntent.SaveResult.Failure("Missing product.")
        }
        val priceId = state.editingPriceId
        try {
            if (priceId == null) {
                priceRepository.create(
                    ProductPrice(
                        id = "",
                        productId = productId,
                        supermarketId = supermarketId,
                        amountCents = cents,
                        recordedAtMillis = System.currentTimeMillis(),
                    ),
                )
            } else {
                val existing = priceRepository.getById(priceId)
                    ?: return@sideEffect EditPriceIntent.SaveResult.Failure("Price not found.")
                priceRepository.update(
                    existing.copy(
                        supermarketId = supermarketId,
                        amountCents = cents,
                        recordedAtMillis = System.currentTimeMillis(),
                    ),
                )
            }
            EditPriceIntent.SaveResult.Success
        } catch (e: Exception) {
            EditPriceIntent.SaveResult.Failure(e.message.orEmpty())
        }
    }

fun deletePrice(priceRepository: PriceRepository) =
    sideEffect<EditPriceUiState, EditPriceIntent> { state, _ ->
        val priceId = state.editingPriceId
            ?: return@sideEffect EditPriceIntent.DeleteResult.Failure("Missing price to delete.")
        try {
            priceRepository.delete(priceId)
            EditPriceIntent.DeleteResult.Success
        } catch (e: Exception) {
            EditPriceIntent.DeleteResult.Failure(e.message.orEmpty())
        }
    }


fun formatEuros(amountCents: Long): String = "€%.2f".format(amountCents / 100.0)
